# Fixing "Network Error" on Mobile Access

**Date:** 2026-01-22  
**Issue:** "Netzwerkfehler beim Kontakt mit dem Server" when accessing app from mobile phones or external devices.  
**Severity:** Critical - Prevents customers from using the app on their phones.

---

## Problem Description

### Symptoms
1. **PC (Localhost):** App works perfectly for "Zum Menu" button.
2. **Mobile (Network IP):**
   - Can access `http://10.94.56.1:5173/start/T1` (Frontend pages load).
   - Enter name and click "Zum Menu" → ❌ Error: "Netzwerkfehler beim Kontakt mit dem Server".
   - Browser Console shows connection refused to `localhost`.

---

## Root Cause Analysis

### 1. Hardcoded Localhost URLs (Frontend)
The frontend code explicitly pointed to `http://localhost:8080`.
- **Why this fails:** "Localhost" on a phone refers to the phone itself, not the PC running the server.
- **Affected Files:**
  - `src/lib/api.ts`
  - `src/lib/managerApi.ts`
  - `src/routes/start/[code]/+page.svelte`

### 2. Backend Listening Interface
Quarkus runs on `localhost` (127.0.0.1) by default.
- **Why this fails:** It refuses connections coming from external network interfaces (like Wi-Fi IP `10.94.56.1`).

### 3. Missing CORS Configuration
Browsers block requests from `http://10.94.56.1:5173` to `http://10.94.56.1:8080` unless the backend explicitly allows it (Cross-Origin Resource Sharing).

### 4. Windows Firewall
Windows Defender Firewall blocks incoming connections to ports 8080 (Backend) and 5173 (Frontend) by default on Public/Private networks.

---

## Solutions Implemented

### 1. Dynamic API URL (Frontend)

**File:** `src/lib/api.ts`
Changed fixed string to dynamic hostname resolution:

```typescript
// Dynamically determine API URL based on current hostname
const getApiBaseUrl = () => {
    if (typeof window !== 'undefined') {
        // Automatically uses 10.94.56.1 when accessed via IP
        return `http://${window.location.hostname}:8080`;
    }
    return 'http://localhost:8080';
};

export const API_BASE_URL = getApiBaseUrl();
```

**File:** `src/routes/start/[code]/+page.svelte`
Updated to verify `API_BASE_URL` import instead of hardcoded string:

```typescript
import { API_BASE_URL } from '$lib/api';

// ...
const response = await fetch(`${API_BASE_URL}/api/tables/${tableCode}/guest-sessions`, ...);
```

### 2. Backend Network Configuration

**File:** `application.properties`

```properties
# Listen on ALL network interfaces (0.0.0.0)
quarkus.http.host=0.0.0.0
quarkus.http.port=8080
```

### 3. CORS Configuration

**File:** `application.properties`

```properties
# Allow requests from any origin (for development)
quarkus.http.cors=true
quarkus.http.cors.origins=*
quarkus.http.cors.methods=GET,POST,PUT,DELETE,PATCH,OPTIONS
quarkus.http.cors.headers=accept,authorization,content-type,x-requested-with
```

### 4. Firewall Rules (Manual Action Required)

Since scripts cannot easily modify firewall rules without Admin rights, a manual rule is required:
- **Port:** 8080 (TCP)
- **Action:** Allow connection
- **Profile:** Private, Public

---

## Verification

1. **Start Backend:** `./mvnw quarkus:dev` (Listeners on `0.0.0.0:8080`)
2. **Start Frontend:** `npm run dev -- --host 0.0.0.0`
3. **On Phone:**
   - Go to `http://YOUR_PC_IP:5173/start/T1`
   - Enter Name → Click "Zum Menu"
   - ✅ Success (Redirects to Menu)

---

## Prevention Checklist
- [x] Never hardcode `localhost` in frontend fetch calls.
- [x] Use `window.location.hostname` for dynamic API targeting.
- [x] Configure backend to allow CORS in dev mode.
- [x] Ensure Firewall ports are open for mobile testing.
