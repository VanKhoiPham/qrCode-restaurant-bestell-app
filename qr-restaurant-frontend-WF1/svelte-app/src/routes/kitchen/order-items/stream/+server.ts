import type { RequestHandler } from './$types';

export const GET: RequestHandler = async ({ request }) => {
	const mockData = [
		{
			id: 1024,
			tableId: 5,
			tableName: "Table 5",
			guestSessionId: 123,
			guestAlias: "John D.",
			menuItemId: 1,
			menuItemName: "Spaghetti Carbonara",
			quantity: 2,
			note: "",
			status: "NEW",
			createdAt: new Date(Date.now() - 2 * 60 * 1000).toISOString(), // 2 mins ago
			eventType: "ORDER_ITEM_CREATED"
		},
		{
			id: 1025,
			tableId: -1, // Takeaway
			tableName: "",
			guestSessionId: 124,
			guestAlias: "Sarah K.",
			menuItemId: 2,
			menuItemName: "Chicken Burger",
			quantity: 1,
			note: "",
			status: "NEW",
			createdAt: new Date(Date.now() - 5 * 60 * 1000).toISOString(), // 5 mins ago
			eventType: "ORDER_ITEM_CREATED"
		},
		{
			id: 1026,
			tableId: -1,
			tableName: "",
			guestSessionId: 124,
			guestAlias: "Sarah K.",
			menuItemId: 3,
			menuItemName: "Onion Rings",
			quantity: 1,
			note: "",
			status: "NEW",
			createdAt: new Date(Date.now() - 5 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_CREATED"
		},
		{
			id: 1027,
			tableId: -1,
			tableName: "",
			guestSessionId: 124,
			guestAlias: "Sarah K.",
			menuItemId: 4,
			menuItemName: "Milkshake",
			quantity: 1,
			note: "",
			status: "NEW",
			createdAt: new Date(Date.now() - 5 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_CREATED"
		},
		{
			id: 1023,
			tableId: 2,
			tableName: "Table 2",
			guestSessionId: 125,
			guestAlias: "Jane S.",
			menuItemId: 5,
			menuItemName: "Margherita Pizza",
			quantity: 1,
			note: "",
			status: "PREPARING",
			createdAt: new Date(Date.now() - 8 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_STATUS_CHANGED"
		},
		{
			id: 1028,
			tableId: 2,
			tableName: "Table 2",
			guestSessionId: 125,
			guestAlias: "Jane S.",
			menuItemId: 6,
			menuItemName: "Caesar Salad",
			quantity: 1,
			note: "No croutons",
			status: "PREPARING",
			createdAt: new Date(Date.now() - 8 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_STATUS_CHANGED"
		},
		{
			id: 1029,
			tableId: 2,
			tableName: "Table 2",
			guestSessionId: 125,
			guestAlias: "Jane S.",
			menuItemId: 7,
			menuItemName: "Coke",
			quantity: 2,
			note: "",
			status: "PREPARING",
			createdAt: new Date(Date.now() - 8 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_STATUS_CHANGED"
		},
		{
			id: 1022,
			tableId: -1,
			tableName: "",
			guestSessionId: 126,
			guestAlias: "Alex",
			menuItemId: 8,
			menuItemName: "Cheeseburger",
			quantity: 1,
			note: "",
			status: "READY",
			createdAt: new Date(Date.now() - 15 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_STATUS_CHANGED"
		},
		{
			id: 1030,
			tableId: -1,
			tableName: "",
			guestSessionId: 126,
			guestAlias: "Alex",
			menuItemId: 9,
			menuItemName: "Fries",
			quantity: 1,
			note: "",
			status: "READY",
			createdAt: new Date(Date.now() - 15 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_STATUS_CHANGED"
		},
		{
			id: 1021,
			tableId: 8,
			tableName: "Table 8",
			guestSessionId: 127,
			guestAlias: "Mike P.",
			menuItemId: 10,
			menuItemName: "Steak Frites",
			quantity: 2,
			note: "",
			status: "DONE",
			createdAt: new Date(Date.now() - 25 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_STATUS_CHANGED"
		},
		{
			id: 1031,
			tableId: 8,
			tableName: "Table 8",
			guestSessionId: 127,
			guestAlias: "Mike P.",
			menuItemId: 11,
			menuItemName: "Red Wine",
			quantity: 2,
			note: "",
			status: "DONE",
			createdAt: new Date(Date.now() - 25 * 60 * 1000).toISOString(),
			eventType: "ORDER_ITEM_STATUS_CHANGED"
		}
	];

	// Return mock data in SSE format for EventSource compatibility
	return new Response(`data: ${JSON.stringify(mockData)}\n\n`, {
		headers: {
			'Content-Type': 'text/event-stream',
			'Cache-Control': 'no-cache',
			'Connection': 'keep-alive',
		},
	});
};
