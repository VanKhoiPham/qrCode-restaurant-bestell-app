# API Endpoints Quick Reference

## Table API (`/api/tables`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tables/{code}` | Get table by code |
| GET | `/api/tables` | Get all active tables |
| POST | `/api/tables/{code}/guest-sessions` | Create guest session |

## Guest Session API (`/api/guest-sessions`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/guest-sessions/table/{code}` | Get active sessions by table |
| POST | `/api/guest-sessions/{id}/close` | Close guest session |

## Menu API (`/api/menu`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/menu` | Get active menu items |

## Order API (`/api/orders`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order with multiple items |
| GET | `/api/orders/session/{guestSessionId}` | Get orders by session |
| GET | `/api/orders/kitchen?status=NEW` | Get orders for kitchen |
| PATCH | `/api/orders/{id}/status` | Update order status |

## Bill API (`/bills`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/bills` | Create bill |
| GET | `/bills/{id}` | Get bill by ID |
| GET | `/bills?tableId=1&status=OPEN` | List bills with filters |
| POST | `/bills/{id}/items` | Add item to bill |
| POST | `/bills/{id}/close` | Close bill |

## Payment API (`/payments`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/payments` | Register payment |
| GET | `/payments/{id}` | Get payment by ID |
| GET | `/payments?billId=1` | List payments |

## Kitchen SSE API (`/kitchen/order-items`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/kitchen/order-items/stream` | SSE stream for real-time updates |

---

## Common Query Parameters

### Order API
- `status`: Filter by order status (NEW, IN_PROGRESS, DONE, PAID, CANCELED)

### Bill API
- `tableId`: Filter by table ID
- `guestSessionId`: Filter by guest session ID
- `status`: Filter by bill status (OPEN, CLOSED, CANCELED)

### Payment API
- `billId`: Filter by bill ID

---

## Common Status Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 400 | Bad Request - Validation error |
| 404 | Not Found - Resource not found |
| 500 | Internal Server Error |
