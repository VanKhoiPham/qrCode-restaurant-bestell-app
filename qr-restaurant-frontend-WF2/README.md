# QR Restaurant Project
 
A modern, full-stack solution for restaurant management and contactless ordering.
 
## 📖 Overview
 
This project implements a comprehensive restaurant system that bridges the gap between customers and restaurant staff. It features a QR-code based ordering flow for guests and a robust administration dashboard for managers and kitchen staff.
 
## ✨ Key Features
 
### 🍽️ For Customers
*   **Digital Menu**: Scan QR codes to instantly access the full menu.
*   **Smart Ordering**: Add items to cart, customize with notes, and place orders directly from the table.
*   **Order Tracking**: View order history and status updates.
*   **Payments**: Review bills and handle payments online.
 
### 👨‍🍳 For Staff & Managers
*   **Kitchen Interface**: Real-time dashboard for kitchen staff to receive and mark orders as complete.
*   **Menu Management**: Full control to create, update, and organize menu items and categories.
*   **Financial Reports**: View revenue analytics, sales trends, and export functionality.
*   **Bill Management**: Split bills, handle table payments, and manage invoices.
 
## 🛠️ Technology Stack
 
*   **Frontend**: SvelteKit, TypeScript, Tailwind CSS
*   **Styling**: Modern UI with Lucide Icons
*   **Backend Integration**: RESTful API communication
 
## 📂 Project Structure
 
*   **/svelte-app**: The main web application containing both the customer and staff interfaces.
*   **/Document**: Project documentation and design resources.
 
## 🚀 Getting Started
 
All development happens in the `svelte-app` directory.
 
### Prerequisites (Windows)
If you are on Windows, you might need to enable script execution in PowerShell to run npm scripts:
```powershell
Set-ExecutionPolicy RemoteSigned -Scope CurrentUser
```
 
### Setup Steps
 
```bash
# 1. Navigate to the application directory
cd svelte-app
 
# 2. Install dependencies
npm install
 
# 3. Set up environment variables
# Copy the example file or create a new .env file
# For Windows PowerShell:
cp .env.example .env
# OR manually create .env and add: DATABASE_URL=local.db
 
# 4. Start development server
# This will automatically attempt to set up the database
npm run dev
```
 
### Database Setup & Troubleshooting
 
The database (`local.db`) is automatically initialized when you run `npm run dev` inside `svelte-app`.
 
**Common Issues:**
 
1. **"Missing tables" or "unknown command 'push'"**:
   - Ensure you have the latest dependencies: `npm install`
   - Run the setup script manually:
     ```bash
     npm run db:setup
     ```
 
2. **"DATABASE_URL is not set"**:
   - Make sure you have a `.env` file in `svelte-app/.env`.
   - Content should be: `DATABASE_URL=local.db`
 
Manual database commands (run inside `svelte-app`):
```bash
# Check database status and tables
npm run db:setup
 
# Push schema changes (if tables are missing)
npm run db:push
 
# Open Drizzle Studio (database GUI)
npm run db:studio
``