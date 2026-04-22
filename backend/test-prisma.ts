import { PrismaClient } from '@prisma/client';

const prisma = new PrismaClient();

async function main() {
  try {
    const parents = await prisma.parent.findMany();
    console.log('Parents found:', parents.length);
  } catch (e) {
    console.error('Prisma test failed:', e);
  } finally {
    await prisma.$disconnect();
  }
}

main();
