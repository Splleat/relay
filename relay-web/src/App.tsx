import { LogoutButton } from './components/auth/LogoutButton.tsx';
import { SpaceSidebar } from './components/space/SpaceSidebar.tsx';
import { useOutlet } from 'react-router';
import { DmRailButton } from './components/dm/DmRailButton.tsx';
import { ProfileButton } from './components/user/ProfileButton.tsx';
import { NotificationPermissionButton } from './components/notification/NotificationPermissionButton.tsx';
import { MessageNotifier } from './components/notification/MessageNotifier.tsx';

function App() {
    const outlet = useOutlet();

    return (
        <div className="flex h-dvh overflow-hidden">
            <aside className="flex w-[72px] shrink-0 flex-col items-center gap-3 bg-rail py-3">
                <DmRailButton />
                <div className="h-0.5 w-8 shrink-0 rounded-full bg-rail-item" />
                <SpaceSidebar />
                <NotificationPermissionButton />
                <ProfileButton />
                <LogoutButton />
            </aside>
            <main className="flex min-w-0 flex-1">
                {outlet ?? (
                    <div className="flex flex-1 items-center justify-center text-sm text-muted">
                        왼쪽에서 스페이스를 선택하세요.
                    </div>
                )}
            </main>
            <MessageNotifier />
        </div>
    );
}

export default App;
