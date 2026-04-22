import prisma from '../utils/prisma';

/**
 * Deletes telemetry data older than the specified number of days.
 */
export const cleanupOldTelemetry = async (daysRetained: number = 30) => {
  const cutoff = new Date();
  cutoff.setDate(cutoff.getDate() - daysRetained);

  console.log(`Cleaning up telemetry data older than ${cutoff.toISOString()}...`);

  const results = await prisma.$transaction([
    prisma.telemetryKeystroke.deleteMany({ where: { timestamp: { lt: cutoff } } }),
    prisma.telemetryLocation.deleteMany({ where: { timestamp: { lt: cutoff } } }),
    prisma.telemetryUsage.deleteMany({ where: { timestamp: { lt: cutoff } } }),
  ]);

  console.log('Cleanup complete:', {
    keystrokesDeleted: results[0].count,
    locationsDeleted: results[1].count,
    usageDeleted: results[2].count,
  });

  return results;
};

/**
 * Fetches all telemetry data for a specific device for export.
 */
export const exportDeviceData = async (deviceId: String) => {
  const device = await prisma.childDevice.findUnique({
    where: { id: deviceId as string },
    include: {
      keystrokes: true,
      locations: true,
      usageStats: true,
    }
  });

  return device;
};
