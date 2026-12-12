import { useCallback, useEffect, useState } from 'react';
import { NavLink, useOutlet } from 'react-router';
import { type DirectChannelResponse, getDirectChannels } from '../api/dm.ts';
import { Avatar } from '../ui/Avatar.tsx';
import { UnreadDot } from '../ui/UnreadDot.tsx';
import { useSocket } from '../hooks/useSocket.ts';
import { useUserEvent } from '../hooks/useUserEvent.ts';

export function DmPage() {
    const [directChannels, setDirectChannels] = useState<
        DirectChannelResponse[]
    >([]);
    const outlet = useOutlet();
    const { connectionCount } = useSocket();

    const loadDirectChannels = useCallback(() => {
        getDirectChannels().then((response) =>
            setDirectChannels(response.directChannels),
        );
    }, []);

    useEffect(() => {
        loadDirectChannels();
    }, [loadDirectChannels, connectionCount]);

    useUserEvent((event) => {
        const hasUnread = event.type === 'MESSAGE_ARRIVED';
        const isListed = directChannels.some(
            (dm) => dm.channelId === event.channelId,
        );

        // 상대가 새로 연 DM은 목록에 없으므로 다시 조회
        if (hasUnread && event.spaceId === null && !isListed) {
            loadDirectChannels();
            return;
        }

        setDirectChannels((current) =>
            current.map((dm) =>
                dm.channelId === event.channelId ? { ...dm, hasUnread } : dm,
            ),
        );
    });

    return (
        <div className="flex min-w-0 flex-1">
            <aside className="flex w-60 shrink-0 flex-col border-r border-border bg-sidebar">
                <header className="flex h-14 shrink-0 items-center border-b border-border px-4">
                    <h2 className="truncate font-semibold">다이렉트 메시지</h2>
                </header>
                <nav className="flex min-h-0 flex-1 flex-col gap-0.5 overflow-y-auto px-2 py-3">
                    {directChannels.length === 0 && (
                        <p className="px-2 text-sm text-muted">
                            아직 대화가 없습니다.
                        </p>
                    )}
                    {directChannels.map((dm) => (
                        <NavLink
                            to={`/dms/${dm.channelId}`}
                            key={dm.channelId}
                            className={({ isActive }) =>
                                `flex items-center gap-2 rounded-md px-2 py-1.5 text-sm transition-colors ${
                                    isActive
                                        ? 'bg-accent-soft font-medium text-accent'
                                        : 'text-fg/80 hover:bg-hover hover:text-fg'
                                }`
                            }
                        >
                            <Avatar name={dm.name} imageUrl={dm.imageUrl} />
                            <span className="truncate">{dm.name}</span>
                            {dm.hasUnread && (
                                <UnreadDot className="ml-auto size-2 bg-accent" />
                            )}
                        </NavLink>
                    ))}
                </nav>
            </aside>
            <section className="flex min-w-0 flex-1 flex-col">
                {outlet ?? (
                    <div className="flex flex-1 items-center justify-center text-sm text-muted">
                        대화를 선택하세요.
                    </div>
                )}
            </section>
        </div>
    );
}
