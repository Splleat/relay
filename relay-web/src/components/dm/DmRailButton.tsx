import { useEffect, useState } from 'react';
import { NavLink } from 'react-router';
import { getDirectChannels } from '../../api/dm.ts';
import { useSocket } from '../../hooks/useSocket.ts';
import { useUserEvent } from '../../hooks/useUserEvent.ts';
import { UnreadDot } from '../../ui/UnreadDot.tsx';

export function DmRailButton() {
    const [unreadDmIds, setUnreadDmIds] = useState<string[]>([]);
    const { connectionCount } = useSocket();

    useEffect(() => {
        getDirectChannels().then((response) =>
            setUnreadDmIds(
                response.directChannels
                    .filter((dm) => dm.hasUnread)
                    .map((dm) => dm.channelId),
            ),
        );
    }, [connectionCount]);

    useUserEvent((event) => {
        if (event.type === 'MESSAGE_ARRIVED' && event.spaceId !== null) return;

        setUnreadDmIds((current) => {
            const others = current.filter((id) => id !== event.channelId);

            return event.type === 'MESSAGE_ARRIVED'
                ? [...others, event.channelId]
                : others;
        });
    });

    return (
        <NavLink
            to="/dms"
            title="다이렉트 메시지"
            aria-label="다이렉트 메시지"
            className={({ isActive }) =>
                `relative flex size-11 shrink-0 items-center justify-center transition-all ${
                    isActive
                        ? 'rounded-xl bg-accent text-accent-fg'
                        : 'rounded-2xl bg-rail-item text-rail-fg hover:rounded-xl hover:text-white'
                }`
            }
        >
            <svg
                viewBox="0 0 24 24"
                className="size-5"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
            >
                <path d="M21 12a8 8 0 0 1-11.8 7L3 21l2-6.2A8 8 0 1 1 21 12z" />
            </svg>
            {unreadDmIds.length > 0 && (
                <UnreadDot className="absolute top-0 right-0 size-3 bg-white ring-2 ring-rail" />
            )}
        </NavLink>
    );
}
