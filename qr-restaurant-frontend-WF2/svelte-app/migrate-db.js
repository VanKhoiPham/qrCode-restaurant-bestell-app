import Database from 'better-sqlite3';

const db = new Database('local.db');

try {
    const tableInfo = db.prepare("PRAGMA table_info(user)").all();
    const hasDisplayName = tableInfo.some(col => col.name === 'display_name');

    if (!hasDisplayName) {
        console.log('Adding display_name column to user table...');
        db.prepare("ALTER TABLE user ADD COLUMN display_name TEXT").run();
        console.log('Migration successful.');
    } else {
        console.log('display_name column already exists.');
    }
} catch (e) {
    console.error('Migration failed:', e.message);
}
