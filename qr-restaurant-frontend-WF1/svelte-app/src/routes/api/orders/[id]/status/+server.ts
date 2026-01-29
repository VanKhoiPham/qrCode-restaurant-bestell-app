import type { RequestHandler } from './$types';

export const PUT: RequestHandler = async ({ params, request }) => {
	const orderId = Number(params.id);
	const { status } = await request.json();

	// Mock update - in real implementation, update database
	console.log(`Updating order ${orderId} to status ${status}`);

	// Simulate success
	return new Response(null, {
		status: 200,
		headers: {
			'Content-Type': 'application/json',
		},
	});
};
