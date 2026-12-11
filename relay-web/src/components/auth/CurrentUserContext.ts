import { createContext } from 'react';
import type { UserResponse } from '../../api/user.ts';

export const CurrentUserContext = createContext<UserResponse | null>(null);

export const ReloadCurrentUserContext = createContext<
    (() => Promise<void>) | null
>(null);
