import { useEffect, useState } from 'react';
import { getMe, type UserResponse } from '../api/user.ts';
import { ApiError } from '../api/errors.ts';

export type AuthStatus =
    | { status: 'loading' }
    | { status: 'authenticated'; me: UserResponse }
    | { status: 'unauthenticated' }
    | { status: 'error' };

export function useAuthStatus(): AuthStatus {
    const [authStatus, setAuthStatus] = useState<AuthStatus>({
        status: 'loading',
    });

    useEffect(() => {
        const fetchProfile = async () => {
            try {
                const me = await getMe();

                setAuthStatus({ status: 'authenticated', me });
            } catch (error) {
                if (error instanceof ApiError && error.status === 401) {
                    setAuthStatus({ status: 'unauthenticated' });
                } else {
                    console.error(error);

                    setAuthStatus({ status: 'error' });
                }
            }
        };

        void fetchProfile();
    }, []);

    return authStatus;
}
