# QR Restaurant Frontend

A modern, responsive restaurant ordering application built with SvelteKit.

## Features

- Browse menu items from backend API
- Add items to cart with quantity and notes
- Real-time cart total calculation
- Place orders directly to the backend
- View order history
- Mobile-first responsive design

## Development

```bash
# Install dependencies
npm install

# Set up environment variables
cp .env.example .env

# Start development server (automatically sets up database)
npm run dev

# Build for production
npm run build
```

### Database Setup

The database is automatically initialized when you run `npm run dev`. For manual database management:

```bash
# Check database and run migrations
npm run db:setup

# Force push schema changes
npm run db:init

# Open Drizzle Studio (database GUI)
npm run db:studio
```

## Environment Variables

- `DATABASE_URL` - Path to SQLite database (default: `local.db`)
- `PUBLIC_API_URL` - Backend API URL (default: `http://localhost:8080`)

## Cart System

The cart functionality allows users to:
- Add menu items with customizable quantities
- Add notes/special requests for each item
- View real-time cart totals
- Place orders that are sent to the backend API

For development, the app uses Table ID `1` by default. In production, table IDs come from QR code scans.

## Tech Stack

- SvelteKit 2
- TypeScript
- Tailwind CSS 4
- Drizzle ORM
- Better SQLite3
