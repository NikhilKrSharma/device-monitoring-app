import { Router, Response } from 'express';
import { sendAlertNotification } from '../services/firebaseService';
import { authenticateToken, AuthRequest } from '../middleware/auth';
import prisma from '../utils/prisma';

const router = Router();

// Get telemetry for a device (Parent)
router.get('/:deviceId', authenticateToken, async (req: AuthRequest, res: Response) => {
  const { deviceId } = req.params;

  try {
    const device = await prisma.childDevice.findUnique({
      where: { id: deviceId, parentId: req.user!.id },
    });

    if (!device) return res.status(404).json({ error: 'Device not found' });

    const keystrokes = await prisma.telemetryKeystroke.findMany({
      where: { deviceId },
      orderBy: { timestamp: 'desc' },
      take: 100
    });

    const locations = await prisma.telemetryLocation.findMany({
      where: { deviceId },
      orderBy: { timestamp: 'desc' },
      take: 50
    });

    const usage = await prisma.telemetryUsage.findMany({
      where: { deviceId },
      orderBy: { timestamp: 'desc' },
      take: 50
    });

    res.json({ keystrokes, locations, usage });
  } catch (error) {
    res.status(500).json({ error: 'Failed to fetch telemetry' });
  }
});

router.post('/batch', async (req, res) => {
  const { deviceId, usage, locations, keystrokes } = req.body;

  try {
    const device = await prisma.childDevice.findUnique({ 
      where: { id: deviceId },
      include: { parent: true }
    });
    if (!device) return res.status(404).json({ error: 'Device not found' });

    // Transaction to ensure all or nothing
    await prisma.$transaction(async (tx) => {
      // ... (previous creation logic)
      if (usage && usage.length > 0) {
        await tx.telemetryUsage.createMany({
          data: usage.map((u: any) => ({ 
            appPackage: u.package,
            durationMs: u.duration,
            timestamp: new Date(u.timestamp),
            deviceId 
          })),
        });
      }

      if (locations && locations.length > 0) {
        await tx.telemetryLocation.createMany({
          data: locations.map((l: any) => ({ 
            latitude: l.lat,
            longitude: l.lng,
            timestamp: new Date(l.timestamp),
            deviceId 
          })),
        });
      }

      if (keystrokes && keystrokes.length > 0) {
        await tx.telemetryKeystroke.createMany({
          data: keystrokes.map((k: any) => ({ 
            appPackage: k.package,
            content: k.content,
            timestamp: new Date(k.timestamp),
            deviceId 
          })),
        });

        // Simple Keyword Alert Checking
        const rules = await tx.alertRule.findMany({
          where: { deviceId, type: 'KEYWORD', active: true },
        });

        for (const stroke of keystrokes) {
          for (const rule of rules) {
            if (stroke.content.toLowerCase().includes(rule.value.toLowerCase())) {
              const event = await tx.alertEvent.create({
                data: {
                  ruleId: rule.id,
                  deviceId,
                  content: `Keyword '${rule.value}' detected in ${stroke.package}: "${stroke.content}"`,
                },
              });

              // Trigger push notification to the parent
              if (device.parent.fcmToken) {
                await sendAlertNotification(
                  device.parent.fcmToken,
                  'Parental Alert',
                  `Keyword '${rule.value}' detected on ${device.alias}`,
                  { eventId: event.id, deviceId: device.id }
                );
              }
            }
          }
        }
      }

      await tx.childDevice.update({
        where: { id: deviceId },
        data: { lastSync: new Date() },
      });
    });

    res.json({ message: 'Telemetry uploaded successfully' });
  } catch (error) {
    console.error(error);
    res.status(500).json({ error: 'Telemetry upload failed' });
  }
});

export default router;
