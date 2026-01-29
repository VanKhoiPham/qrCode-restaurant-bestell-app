import Database from 'better-sqlite3';

const db = new Database('local.db');
const users = db.prepare("SELECT * FROM user").all();
console.log('Users in DB:', JSON.stringify(users, null, 2));
