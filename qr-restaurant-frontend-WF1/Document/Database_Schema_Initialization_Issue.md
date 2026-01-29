# Database Schema Initialization Issue

**Date:** January 26, 2026  
**Component:** SQLite Database / Drizzle ORM  
**Severity:** High (Application Crash)

---

## Problem Description

### Error Message
```
[500] GET /manager/staff
SqliteError: no such table: session
    at Database.prepare (better-sqlite3)
    at BetterSQLiteSession.prepareQuery (drizzle-orm)
    at BetterSQLiteSession.prepareOneTimeQuery (drizzle-orm)
    at SQLiteSelectBase._prepare (drizzle-orm)
```

### Symptoms
- Application crashes when accessing `/manager/staff` route
- Error occurs after fresh git clone or when `local.db` file is missing/deleted
- Database file exists but contains no tables

### Root Cause Analysis

1. **Database Schema Definition**: The schema was properly defined in [`src/lib/server/db/schema.ts`](file:///C:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant/qr-code-res/svelte-app/src/lib/server/db/schema.ts) with `user` and `session` tables
2. **Missing Migration**: The schema was never pushed to the actual SQLite database file
3. **Gitignore Configuration**: `*.db` files are excluded from version control (line 26 of `.gitignore`)
4. **Silent Failure**: When Better-SQLite3 doesn't find a database file, it creates an empty one without tables

### Why It Worked Previously

The error didn't occur before because:
- The `local.db` file existed on the local machine with tables already created
- Git doesn't track `.db` files, so the database persisted between commits
- When working on the same machine, the database remained intact

### Why It Failed Now

The error appeared because:
- Database file was deleted or project was cloned to a new location
- New empty `local.db` file was created without schema migration
- Application tried to query non-existent tables

---

## Solution Implementation

### 1. Created Automated Setup Script

Created [`setup-db.js`](file:///C:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant/qr-code-res/svelte-app/setup-db.js) to check and initialize database:

```javascript
import Database from 'better-sqlite3';
import { drizzle } from 'drizzle-orm/better-sqlite3';
import * as schema from './src/lib/server/db/schema.js';
import { existsSync } from 'fs';

const DB_PATH = 'local.db';

// Check if database exists and has required tables
// If missing, prompt user to run migration
```

**Features:**
- Checks if database file exists
- Verifies presence of required tables (`user`, `session`)
- Provides clear feedback and next steps
- Non-destructive (doesn't modify existing data)

### 2. Updated Package.json Scripts

Modified [`package.json`](file:///C:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant/qr-code-res/svelte-app/package.json) to automate database setup:

```json
{
  "scripts": {
    "dev": "npm run db:setup && vite dev",
    "db:setup": "node setup-db.js && npm run db:push",
    "db:init": "npm run db:push",
    "db:push": "drizzle-kit push"
  }
}
```

**Changes:**
- `dev`: Now runs `db:setup` before starting development server
- `db:setup`: Checks database and runs migrations
- `db:init`: Manual command to force schema push

### 3. Updated Documentation

Updated [`README.md`](file:///C:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant/qr-code-res/svelte-app/README.md) with database setup instructions:

- Automatic setup when running `npm run dev`
- Manual migration commands
- Troubleshooting guide

---

## How to Use

### For New Project Setup

```bash
# 1. Clone repository
git clone <repository-url>

# 2. Install dependencies
npm install

# 3. Start development server (automatic database setup)
npm run dev
```

The `dev` command will automatically:
1. Check if database exists
2. Verify required tables are present
3. Run migrations if needed
4. Start the development server

### Manual Database Management

```bash
# Check database status and initialize
npm run db:setup

# Force push schema to database
npm run db:init

# Open Drizzle Studio (database GUI)
npm run db:studio
```

---

## Prevention Strategy

### Implemented Solutions

1. **Automatic Initialization**: Database setup runs automatically with `npm run dev`
2. **Clear Documentation**: README includes database setup instructions
3. **Setup Script**: Provides helpful feedback about database state
4. **Multiple Entry Points**: Both automatic and manual setup options

### Best Practices

- ✅ Always run `npm run dev` instead of `vite dev` directly
- ✅ Check database status with `npm run db:setup` after cloning
- ✅ Use `npm run db:studio` to inspect database visually
- ✅ Never commit `*.db` files to version control
- ✅ Document database schema changes in migration files

---

## Technical Details

### Database Stack
- **ORM:** Drizzle ORM v0.44.6
- **Database:** Better-SQLite3 v12.4.1
- **Migration Tool:** Drizzle Kit v0.31.5
- **Database File:** `local.db` (SQLite)

### Schema Tables
- `user`: User authentication and profile data
- `session`: Session management for Lucia auth

### Files Modified
1. `svelte-app/setup-db.js` (new)
2. `svelte-app/package.json` (modified)
3. `svelte-app/README.md` (modified)

---

## Verification

After implementing the solution:

1. ✅ Database automatically initializes on `npm run dev`
2. ✅ Clear error messages if tables are missing
3. ✅ Manual migration commands available
4. ✅ Documentation updated for new developers
5. ✅ Works on fresh clone/new machines

---

## Related Issues

- Same solution applied to `qr-restaurant-frontend-antigravity` project
- Both projects now have identical database setup workflow
- Prevents onboarding friction for new developers

---

## Lessons Learned

1. **Automate Critical Steps**: Database initialization should be automatic, not manual
2. **Clear Error Messages**: Setup scripts should guide users to solutions
3. **Documentation is Key**: README should include setup steps prominently
4. **Test Fresh Installs**: Always test on a clean clone to catch setup issues
5. **Version Control Awareness**: Understand what files are/aren't tracked by Git
