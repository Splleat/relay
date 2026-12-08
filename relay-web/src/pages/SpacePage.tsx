import {
    getSpace,
    getSpaceMembers,
    type SpaceMemberResponse,
    type SpaceResponse,
} from '../api/space.ts';
import { useCallback, useEffect, useState } from 'react';
import { SpaceChannelSidebar } from '../components/space/SpaceChannelSidebar.tsx';
import { InviteSpaceMemberButton } from '../components/space/InviteSpaceMemberButton.tsx';
import { useRequiredParam } from '../hooks/useRequiredParam.ts';
import { useCurrentUser } from '../hooks/useCurrentUser.ts';
import { useOutlet } from 'react-router';

export function SpacePage() {
    const [space, setSpace] = useState<SpaceResponse | null>(null);
    const [members, setMembers] = useState<SpaceMemberResponse[]>([]);
    const spaceId = useRequiredParam('spaceId');
    const currentUser = useCurrentUser();
    const outlet = useOutlet();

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
        loadMembers();
    }, [loadSpace, loadMembers]);

    if (!space) {
        return null;
    }

    const isOwner = members.some(
        (member) =>
            member.userId === currentUser.id && member.spaceRole === 'OWNER',
    );

    return (
        <div className="flex min-w-0 flex-1">
            <aside className="flex w-60 shrink-0 flex-col border-r border-border bg-sidebar">
                <header className="flex h-14 shrink-0 items-center justify-between gap-2 border-b border-border px-4">
                    <h2 className="truncate font-semibold">{space.name}</h2>
                    {space.type === 'SHARED' && isOwner && (
                        <InviteSpaceMemberButton
                            spaceId={spaceId}
                            onSuccess={loadMembers}
                        />
                    )}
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
        </div>
    );
}
