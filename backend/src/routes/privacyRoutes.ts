import { Router, Response } from 'express';
import { authenticateToken, AuthRequest } from '../middleware/auth';
import { exportDeviceData } from '../services/privacyService';

const router = Router();

router.get('/export/:deviceId', authenticateToken, async (req: AuthRequest, res: Response) => {
  const { deviceId } = req.params;

  try {
    const data = await exportDeviceData(deviceId);
    if (!data) return res.status(404).json({ error: 'Device not found' });

    // Ensure the requester owns the device
    if (data.parentId !== req.user!.id) {
      return res.status(403).json({ error: 'Unauthorized export' });
    }

    res.json(data);
  } catch (error) {
    res.status(500).json({ error: 'Export failed' });
  }
});

export default router;
