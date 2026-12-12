import { useEffect, useState } from 'react';
import { getJoinedSpaces, type JoinedSpacesResponse } from '../../api/space.ts';
import { NavLink } from 'react-router';
import { CreateSpaceButton } from './CreateSpaceButton.tsx';
import { useSocket } from '../../hooks/useSocket.ts';
import { useUserEvent } from '../../hooks/useUserEvent.ts';
import { UnreadDot } from '../../ui/UnreadDot.tsx';

export function SpaceSidebar() {
    const [spaces, setSpaces] = useState<JoinedSpacesResponse | null>(null);
    const { connectionCount } = useSocket();

    const loadJoinedSpaces = () => {
        getJoinedSpaces().then(setSpaces);
    };

    useEffect(() => {
        loadJoinedSpaces();
    }, [connectionCount]);

    useUserEvent((event) => {
        if (event.type === 'MESSAGE_ARRIVED') {
            setSpaces(
                (current) =>
                    current && {
                        spaces: current.spaces.map((space) =>
                            space.id === event.spaceId
                                ? { ...space, hasUnread: true }
                                : space,
                        ),
                    },
            );
        }

        // 같은 스페이스의 다른 채널에 안 읽은 메시지가 남아 있을 수 있어 다시 조회
        if (
            event.type === 'CHANNEL_READ' &&
            (!spaces || spaces.spaces.some((space) => space.hasUnread))
        ) {
            loadJoinedSpaces();
        }
    });

    return (
        <nav className="flex min-h-0 flex-1 flex-col items-center gap-2 overflow-y-auto">
            {spaces?.spaces &&
                spaces.spaces.map((space) => (
                    <NavLink
                        to={`/spaces/${space.id}`}
                        key={space.id}
                        title={space.name}
                        className={({ isActive }) =>
                            `relative flex size-11 shrink-0 items-center justify-center font-semibold transition-all ${
                                isActive
                                    ? 'rounded-xl bg-accent text-accent-fg'
                                    : 'rounded-2xl bg-rail-item text-rail-fg hover:rounded-xl hover:text-white'
                            }`
                        }
                    >
                        {space.name.at(0)}
                        {space.hasUnread && (
                            <UnreadDot className="absolute top-0 right-0 size-3 bg-white ring-2 ring-rail" />
                        )}
                    </NavLink>
                ))}
            <CreateSpaceButton onSuccess={loadJoinedSpaces} />
        </nav>
    );
}
