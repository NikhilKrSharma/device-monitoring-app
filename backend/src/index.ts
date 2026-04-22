import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import authRoutes from './routes/authRoutes';
import deviceRoutes from './routes/deviceRoutes';
import telemetryRoutes from './routes/telemetryRoutes';
import alertRoutes from './routes/alertRoutes';
import privacyRoutes from './routes/privacyRoutes';
import { cleanupOldTelemetry } from './services/privacyService';
import prisma from './utils/prisma';

dotenv.config();

const app = express();
const port = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// Routes
app.use('/api/auth', authRoutes);
app.use('/api/devices', deviceRoutes);
app.use('/api/telemetry', telemetryRoutes);
app.use('/api/alerts', alertRoutes);
app.use('/api/privacy', privacyRoutes);

// Daily Cleanup Job (runs every 24 hours)
setInterval(() => {
  cleanupOldTelemetry(30).catch(err => console.error('Cleanup job failed:', err));
}, 24 * 60 * 60 * 1000);

app.get('/', (req, res) => {
  res.send('Parental Control API is running');
});

app.listen(port, () => {
  console.log(`Server is running on port ${port}`);
});

export { prisma };
