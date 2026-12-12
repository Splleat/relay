import {
    getSpace,
    getSpaceMembers,
    type SpaceMemberResponse,
    type SpaceResponse,
} from '../api/space.ts';
import { useCallback, useEffect, useState } from 'react';
import { SpaceChannelSidebar } from '../components/space/SpaceChannelSidebar.tsx';
import { SpaceMemberPanel } from '../components/space/SpaceMemberPanel.tsx';
import { SpaceRightRail } from '../components/space/SpaceRightRail.tsx';
import { useRequiredParam } from '../hooks/useRequiredParam.ts';
import { useCurrentUser } from '../hooks/useCurrentUser.ts';
import { useSocket } from '../hooks/useSocket.ts';
import { useUserEvent } from '../hooks/useUserEvent.ts';
import { useOutlet } from 'react-router';

export function SpacePage() {
    const [space, setSpace] = useState<SpaceResponse | null>(null);
    const [members, setMembers] = useState<SpaceMemberResponse[]>([]);
    const spaceId = useRequiredParam('spaceId');
    const currentUser = useCurrentUser();
    const [isMemberPanelOpen, setIsMemberPanelOpen] = useState(true);
    const outlet = useOutlet();
    const { connectionCount } = useSocket();

    const loadSpace = useCallback(() => {
        getSpace(spaceId).then(setSpace);
    }, [spaceId]);

    const loadMembers = useCallback(() => {
        getSpaceMembers(spaceId).then((response) =>
            setMembers(response.members),
        );
    }, [spaceId]);

    useEffect(() => {
        loadSpace();
    }, [loadSpace, connectionCount]);

    useUserEvent((event) => {
        const hasUnread = event.type === 'MESSAGE_ARRIVED';

        setSpace(
            (current) =>
                current && {
                    ...current,
                    channels: current.channels.map((channel) =>
                        channel.id === event.channelId
                            ? { ...channel, hasUnread }
                            : channel,
                    ),
                },
        );
    });

    useEffect(() => {
        loadMembers();
    }, [loadMembers]);

    if (!space) {
        return null;
    }

    const isOwner = members.some(
        (member) =>
            member.userId === currentUser.id && member.spaceRole === 'OWNER',
    );
    const isShared = space.type === 'SHARED';

    return (
        <div className="flex min-w-0 flex-1">
            <aside className="flex w-60 shrink-0 flex-col border-r border-border bg-sidebar">
                <header className="flex h-14 shrink-0 items-center border-b border-border px-4">
                    <h2 className="truncate font-semibold">{space.name}</h2>
                </header>
                <SpaceChannelSidebar
                    channels={space.channels}
                    spaceId={spaceId}
                    canCreateChannel={isOwner}
                    onSuccess={loadSpace}
                />
            </aside>
            <section className="flex min-w-0 flex-1 flex-col">
                {outlet ?? (
                    <div className="flex flex-1 items-center justify-center text-sm text-muted">
                        채널을 선택하세요.
                    </div>
                )}
            </section>
            {isShared && isMemberPanelOpen && (
                <SpaceMemberPanel
                    spaceId={spaceId}
                    members={members}
                    canInvite={isOwner}
                    onInvite={loadMembers}
                />
            )}
            {isShared && (
                <SpaceRightRail
                    isMemberPanelOpen={isMemberPanelOpen}
                    onToggleMemberPanel={() =>
                        setIsMemberPanelOpen((open) => !open)
                    }
                />
            )}
        </div>
    );
}
