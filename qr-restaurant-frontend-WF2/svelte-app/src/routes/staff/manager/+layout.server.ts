import { redirect } from '@sveltejs/kit';
import type { LayoutServerLoad } from './$types';

export const load: LayoutServerLoad = async ({ locals }) => {
    if (!locals.user) {
        redirect(302, '/staff/auth');
    }

    if (locals.user.role !== 'MANAGER') {
        // If authenticated but not manager, redirect to appropriate kitchen or auth
        if (locals.user.role === 'KITCHEN') {
            redirect(302, '/staff/kitchen');
        }
        redirect(302, '/staff/auth');
    }

    return {
        user: locals.user
    };
};
