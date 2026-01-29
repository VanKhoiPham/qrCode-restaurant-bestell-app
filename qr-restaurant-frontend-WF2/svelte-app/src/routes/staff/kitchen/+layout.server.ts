import { redirect } from '@sveltejs/kit';
import type { LayoutServerLoad } from './$types';

export const load: LayoutServerLoad = async ({ locals }) => {
    if (!locals.user) {
        redirect(302, '/staff/auth');
    }

    // Manager can access kitchen (optional, but good for flexibility)
    // Kitchen staff can access kitchen
    if (locals.user.role !== 'KITCHEN' && locals.user.role !== 'MANAGER') {
        redirect(302, '/staff/auth');
    }

    return {
        user: locals.user
    };
};
