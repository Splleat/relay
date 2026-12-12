import { Navigate, Outlet } from 'react-router';
import { useAuthStatus } from '../../hooks/useAuthStatus.ts';
import { StatusScreen } from '../../ui/StatusScreen.tsx';
import { SocketProvider } from '../stomp/SocketProvider.tsx';
import { UnreadProvider } from '../unread/UnreadProvider.tsx';
import {
    CurrentUserContext,
    ReloadCurrentUserContext,
} from './CurrentUserContext.ts';

export function RequireAuth() {
    const { authStatus, reload } = useAuthStatus();

    switch (authStatus.status) {
        case 'loading':
            return <StatusScreen>확인 중...</StatusScreen>;
        case 'unauthenticated':
            return <Navigate to="/login" replace />;
        case 'error':
            return <StatusScreen>서버에 연결할 수 없습니다.</StatusScreen>;
        case 'authenticated':
            return (
                <CurrentUserContext value={authStatus.me}>
                    <ReloadCurrentUserContext value={reload}>
                        <SocketProvider>
                            <UnreadProvider>
                                <Outlet />
                            </UnreadProvider>
                        </SocketProvider>
                    </ReloadCurrentUserContext>
                </CurrentUserContext>
            );
    }
}
