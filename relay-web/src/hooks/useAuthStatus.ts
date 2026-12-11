import { useCallback, useEffect, useState } from 'react';
import { getMe, type UserResponse } from '../api/user.ts';
import { ApiError } from '../api/errors.ts';

export type AuthStatus =
    | { status: 'loading' }
    | { status: 'authenticated'; me: UserResponse }
    | { status: 'unauthenticated' }
    | { status: 'error' };

async function fetchAuthStatus(): Promise<AuthStatus> {
    try {
        const me = await getMe();

        return { status: 'authenticated', me };
    } catch (error) {
        if (error instanceof ApiError && error.status === 401) {
            return { status: 'unauthenticated' };
        }

        console.error(error);

        return { status: 'error' };
    }
}

export function useAuthStatus(): {
    authStatus: AuthStatus;
    reload: () => Promise<void>;
} {
    const [authStatus, setAuthStatus] = useState<AuthStatus>({
        status: 'loading',
    });

    useEffect(() => {
        void fetchAuthStatus().then(setAuthStatus);
    }, []);

    const reload = useCallback(async () => {
        setAuthStatus(await fetchAuthStatus());
    }, []);

    return { authStatus, reload };
}
