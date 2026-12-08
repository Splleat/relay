import { useContext } from 'react';
import { CurrentUserContext } from '../components/auth/CurrentUserContext.ts';

export function useCurrentUser() {
    const currentUser = useContext(CurrentUserContext);

    if (!currentUser) {
        throw new Error(
            'useCurrentUser는 RequireAuth 내부에서 사용해야 합니다.',
        );
    }

    return currentUser;
}
