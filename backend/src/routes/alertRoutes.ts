import { Router, Response } from 'express';
import { authenticateToken, AuthRequest } from '../middleware/auth';
import prisma from '../utils/prisma';

const router = Router();

router.get('/rules', authenticateToken, async (req: AuthRequest, res: Response) => {
  const rules = await prisma.alertRule.findMany({
    where: { parentId: req.user!.id },
    include: { device: true },
  });
  res.json(rules);
});

router.post('/rules', authenticateToken, async (req: AuthRequest, res: Response) => {
  const { deviceId, type, value } = req.body;
  try {
    const rule = await prisma.alertRule.create({
      data: {
        parentId: req.user!.id,
        deviceId,
        type,
        value,
      },
    });
    res.status(201).json(rule);
  } catch (error) {
    res.status(400).json({ error: 'Could not create alert rule' });
  }
});

router.get('/events', authenticateToken, async (req: AuthRequest, res: Response) => {
  const events = await prisma.alertEvent.findMany({
    where: {
      rule: {
        parentId: req.user!.id,
      },
    },
    orderBy: { timestamp: 'desc' },
    include: { rule: true, device: true },
  });
  res.json(events);
});

export default router;
