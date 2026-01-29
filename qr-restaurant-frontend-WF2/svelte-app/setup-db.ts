import Database from 'better-sqlite3';
import { drizzle } from 'drizzle-orm/better-sqlite3';
import * as schema from './src/lib/server/db/schema.ts';
import { existsSync } from 'fs';

const DB_PATH = 'local.db';

console.log('🔧 Setting up database...');

// Create database if it doesn't exist
const dbExists = existsSync(DB_PATH);
const db = new Database(DB_PATH);
const drizzleDb = drizzle(db, { schema });

if (!dbExists) {
	console.log('✓ Created new database file');
}

// Check if tables exist
try {
	const tables = db
		.prepare("SELECT name FROM sqlite_master WHERE type='table' ORDER BY name")
		.all();

	const tableNames = tables.map((t) => t.name);
	const hasUserTable = tableNames.includes('user');
	const hasSessionTable = tableNames.includes('session');

	if (hasUserTable && hasSessionTable) {
		console.log('✓ Database tables already exist');
		console.log('  - user');
		console.log('  - session');
	} else {
		console.log('⚠ Missing tables detected. Please run: npm run db:push');
		console.log('  This will create the required database schema.');
	}
} catch (error) {
	const message = error instanceof Error ? error.message : String(error);
	console.error('❌ Error checking database:', message);
	process.exit(1);
}

db.close();
console.log('✅ Database setup complete!\n');
