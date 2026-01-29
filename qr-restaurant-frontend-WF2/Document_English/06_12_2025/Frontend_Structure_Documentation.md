# Frontend Structure Documentation - QR Restaurant Application

**Updated:** 06/12/2025  
**Version:** 2.0  
**Framework:** SvelteKit 2 + TypeScript + TailwindCSS 4

---

## 1. Project Overview

### 1.1 Description
QR code food ordering application for restaurants, built with SvelteKit. The application allows:
- Customers to scan QR codes to view the menu and order.
- Staff (Kitchen/Bar/Waiter) to receive and process orders.
- Managers to manage the menu, tables, and statistics.

### 1.2 Core Technology
- **Frontend:** SvelteKit (App Router)
- **Language:** TypeScript
- **Styling:** TailwindCSS 4 (Utility-first)
- **Icons:** Material Symbols Outlined, Lucide Svelte (Manager)
- **State Management:** Svelte 5 Runes (`$state`, `$derived`), LocalStorage
- **Real-time:** Server Sent Events (SSE)

---

## 2. Directory Structure (`src/`)

### 2.1 Top Level
```
src/
├── lib/            # Shared Library (Components, Stores, Utils)
├── routes/         # Application Routes (Pages)
├── app.html        # HTML Template
└── app.css         # Global Styles (Tailwind imports)
```

### 2.2 Shared Library (`src/lib/`)
```
src/lib/
├── components/     # Reusable UI Components
│   ├── ui/         # Generic UI (Button, Input, Modal)
│   ├── app/        # Components for Customer App (ProductCard, CartItem)
│   ├── kitchen/    # Components for Kitchen (OrderCard, KanbanColumn)
│   └── manager/    # Components for Manager (Sidebar, StatsCard)
│
├── stores/         # Global State (if using Svelte Stores)
│   └── cart.ts     # Shopping Cart Store
│
├── utils/          # Helper Functions
│   ├── format.ts   # Currency/Date formatting
│   └── api.ts      # API Fetch wrappers
│
└── types/          # TypeScript Interfaces
    └── index.ts    # Shared types (Order, Product, Table)
```

### 2.3 Routes Structure (`src/routes/`)

Based on **Route Groups** to separate layouts.

#### A. Customer Application - `(app)` group
Path: `src/routes/(app)/`
- `+layout.svelte`: Mobile layout, Bottom Navigation.

| Route | URL | Description |
|-------|-----|-------------|
| `start/[tableId]` | `/start/T1` | **Entry Point**. Validate table code, save session. |
| `menu` | `/menu` | Menu listing. Categories and Products. |
| `product/[id]` | `/product/123`| Product details, add to cart. |
| `cart` | `/cart` | Shopping cart review. |
| `order` | `/order` | Order history/status tracking. |
| `me` | `/me` | User profile, settings. |

#### B. Staff Application - `(staff)` group
Path: `src/routes/(staff)/`
- `+layout.svelte`: Desktop layout, Sidebar Navigation, Auth Guard.

| Route | URL | Description |
|-------|-----|-------------|
| `kitchen` | `/staff/kitchen`| **Kitchen Display System (KDS)**. Kanban board. |
| `bar` | `/staff/bar` | Bar interface (similar to Kitchen). |
| `waiter` | `/staff/waiter` | Waiter interface for serving/payment. |

#### C. Manager Application - `manager` (Standalone)
Path: `src/routes/manager/`
- `+layout.svelte`: Admin Dashboard Layout.

| Route | URL | Description |
|-------|-----|-------------|
| `dashboard` | `/manager/dashboard` | Overview statistics. |
| `menu` | `/manager/menu` | CRUD Products, Categories. |
| `tables` | `/manager/tables` | QR Code generation, Table management. |

---

## 3. Key Components

### 3.1 Layouts
- **App Layout:** Optimized for mobile. Contains `BottomNav.svelte`.
- **Staff Layout:** Optimized for tablet/desktop. Contains `Sidebar.svelte`.
- **Root Layout:** (`/routes/+layout.svelte`) Handles Toast notifications (`Toaster.svelte`), Theme provider.

### 3.2 State Management
- **Cart:** Managed via `cart.svelte.ts` (Svelte 5 Runes) synced with `localStorage`.
- **Session:** `guestSession` in `localStorage` stores Table ID, Nickname.
- **Kitchen Orders:** Fetched via API, kept live via SSE (`EventSource`).

### 3.3 API Integration
- **`src/lib/api.ts`**: Contains wrappers for `fetch`.
- **Endpoint Pattern:** `${API_BASE_URL}/api/...`
- **Error Handling:** Centralized try/catch in specific load functions or components.

---

## 4. Design System

### 4.1 Colors (Tailwind)
Defined in `app.css` (CSS Variables).
- **Primary:** Orange/Amber (`--color-primary`) - Brand color.
- **Surface:** Dark Gray (`--color-surface-dark`) - Backgrounds.
- **Text:** White/Light Gray - Readability on dark mode.

### 4.2 Typography
- **Font:** `Inter` or System Sans-serif.
- **Headings:** Bold, high contrast.

---

## 5. Development Guidelines

### 5.1 Adding a New Page
1. Determine the audience (Customer vs Staff vs Manager).
2. Create folder in appropriate Route Group.
3. Create `+page.svelte`.
4. Use layout-specific components (e.g. `BackHeader` for App).

### 5.2 Naming Conventions
- **Folders:** kebab-case (e.g., `order-history`).
- **Components:** PascalCase (e.g., `OrderCard.svelte`).
- **Variables:** camelCase (`isLoading`).

### 5.3 Best Practices
- Use **Svelte 5 Runes** (`$state`, `$derived`, `$props`) instead of `export let`.
- Use **Typed Props** (`interface Props`).
- Keep components small and focused.
