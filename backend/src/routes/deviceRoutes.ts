import { Router, Response } from 'express';
import { authenticateToken, AuthRequest } from '../middleware/auth';
import { sendSyncSignal } from '../services/firebaseService';
import prisma from '../utils/prisma';

const router = Router();

// Generate pairing code (Parent)
router.post('/pairing-code', authenticateToken, async (req: AuthRequest, res: Response) => {
  const pairingCode = Math.random().toString(36).substring(2, 8).toUpperCase();
  const { alias } = req.body;

  try {
    const device = await prisma.childDevice.create({
      data: {
        parentId: req.user!.id,
        alias: alias || 'New Device',
        pairingCode,
      },
    });
    res.json({ pairingCode, deviceId: device.id });
  } catch (error) {
    res.status(500).json({ error: 'Could not generate pairing code' });
  }
});

// Pair device (Child)
router.post('/pair', async (req, res) => {
  const { pairingCode, fcmToken } = req.body;

  try {
    const device = await prisma.childDevice.findUnique({
      where: { pairingCode },
    });

    if (!device) {
      return res.status(404).json({ error: 'Invalid pairing code' });
    }

    const updatedDevice = await prisma.childDevice.update({
      where: { id: device.id },
      data: {
        fcmToken,
        pairingCode: null, // Consume code
      },
    });

    res.json({ message: 'Device paired successfully', deviceId: updatedDevice.id });
  } catch (error) {
    res.status(500).json({ error: 'Pairing failed' });
  }
});

router.get('/', authenticateToken, async (req: AuthRequest, res: Response) => {
  const devices = await prisma.childDevice.findMany({
    where: { parentId: req.user!.id },
  });
  res.json(devices);
});

// Trigger on-demand sync
router.post('/:id/sync', authenticateToken, async (req: AuthRequest, res: Response) => {
  const { id } = req.params;

  try {
    const device = await prisma.childDevice.findUnique({
      where: { id, parentId: req.user!.id },
    });

    if (!device || !device.fcmToken) {
      return res.status(404).json({ error: 'Device not found or not registered for FCM' });
    }

    await sendSyncSignal(device.fcmToken);
    res.json({ message: 'Sync signal sent' });
  } catch (error) {
    res.status(500).json({ error: 'Failed to send sync signal' });
  }
});

export default router;
