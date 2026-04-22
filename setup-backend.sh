#!/bin/bash

# Setup Script for Parental Control System
# This script sets up the backend environment

echo "=== Setting up Parental Control Backend ==="
echo ""

cd backend

# Check if node_modules exists
if [ ! -d "node_modules" ]; then
  echo "Installing dependencies..."
  npm install
else
  echo "Dependencies already installed."
fi

# Check if .env exists
if [ ! -f ".env" ]; then
  echo "Creating .env file..."
  cat > .env << EOF
PORT=3000
JWT_SECRET=$(openssl rand -hex 32)
DATABASE_URL="file:./dev.db"
FIREBASE_SERVICE_ACCOUNT_PATH=
EOF
  echo ".env file created with random JWT_SECRET"
else
  echo ".env file already exists."
fi

# Generate Prisma Client
echo "Generating Prisma Client..."
npx prisma generate

# Run migrations
echo "Running database migrations..."
npx prisma migrate dev --name init

echo ""
echo "=== Setup Complete ==="
echo ""
echo "To start the server, run:"
echo "  cd backend && npm run dev"
echo ""
echo "To test the API, run:"
echo "  ./test-backend.sh"
