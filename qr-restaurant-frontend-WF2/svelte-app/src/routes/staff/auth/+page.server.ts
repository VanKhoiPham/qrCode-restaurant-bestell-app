import { fail, redirect } from '@sveltejs/kit';
import type { Actions, PageServerLoad } from './$types';
import { createSession, generateSessionToken, setSessionTokenCookie, syncUser, type ApiUser } from '$lib/server/auth';

export const load: PageServerLoad = async ({ locals }) => {
    if (locals.user) {
        if (locals.user.role === 'MANAGER') return redirect(302, '/staff/manager');
        if (locals.user.role === 'KITCHEN') return redirect(302, '/staff/kitchen');
        return redirect(302, '/staff/manager'); // Fallback
    }
    return {};
};

export const actions: Actions = {
    login: async ({ request, cookies }) => {
        const formData = await request.formData();
        const username = formData.get('username') as string;
        const password = formData.get('password') as string;

        if (!username || !password) {
            return fail(400, { message: 'Bitte Benutzernamen und Passwort eingeben' });
        }

        try {
            const response = await fetch('http://localhost:8080/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            if (!response.ok) {
                if (response.status === 401) {
                    return fail(401, { message: 'Ungültige Anmeldedaten' });
                }
                return fail(response.status, { message: 'Login fehlgeschlagen' });
            }

            const apiUser: ApiUser = await response.json();

            // Sync user to local DB
            const userId = await syncUser(apiUser);

            // Create session
            const token = generateSessionToken();
            const session = await createSession(token, userId);
            setSessionTokenCookie({ cookies } as any, token, session.expiresAt);

            const staffInfo = {
                id: apiUser.id,
                name: apiUser.displayName || apiUser.username,
                role: apiUser.role,
                token: apiUser.token
            };
            cookies.set('staff-info', JSON.stringify(staffInfo), {
                path: '/',
                sameSite: 'lax',
                httpOnly: false,
                expires: session.expiresAt
            });

        } catch (error) {
            console.error('CRITICAL LOGIN ERROR:', error);
            if (error instanceof Error) {
                console.error('Error stack:', error.stack);
            }
            return fail(500, { message: 'Ein Serverfehler ist aufgetreten: ' + (error instanceof Error ? error.message : String(error)) });
        }

        redirect(302, '/staff/manager'); // Redirect to a default, specific redirect handled by load or role
    },
    logout: async ({ event, cookies }) => {
        const { deleteSessionTokenCookie, invalidateSession, sessionCookieName } = await import('$lib/server/auth');
        const sessionToken = cookies.get(sessionCookieName);
        if (sessionToken) {
            await invalidateSession(sessionToken);
        }
        deleteSessionTokenCookie({ cookies } as any); // Fix type mismatch if generic RequestEvent is expected
        cookies.delete('staff-info', { path: '/' });
        redirect(302, '/staff/auth');
    }
};
