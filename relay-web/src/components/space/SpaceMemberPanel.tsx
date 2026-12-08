import type { SpaceMemberResponse } from '../../api/space.ts';
import { openDirectChannel } from '../../api/dm.ts';
import { getErrorMessage } from '../../api/errors.ts';
import { useCurrentUser } from '../../hooks/useCurrentUser.ts';
import { Avatar } from '../../ui/Avatar.tsx';
import { InviteSpaceMemberButton } from './InviteSpaceMemberButton.tsx';
import { useNavigate } from 'react-router';

export function SpaceMemberPanel({
    spaceId,
    members,
    canInvite,
    onInvite,
}: {
    spaceId: string;
    members: SpaceMemberResponse[];
    canInvite: boolean;
    onInvite: () => void;
}) {
    const currentUser = useCurrentUser();
    const navigate = useNavigate();

    async function openDm(targetId: string) {
        try {
            const channelId = await openDirectChannel({ targetId });

            navigate(`/dms/${channelId}`);
        } catch (error) {
            alert(getErrorMessage(error));
        }
    }

    return (
        <aside className="flex w-60 shrink-0 flex-col border-l border-border bg-sidebar">
            <header className="flex h-14 shrink-0 items-center justify-between gap-2 border-b border-border px-4">
                <h2 className="text-sm font-semibold">
                    멤버
                    <span className="ml-1.5 font-normal text-muted">
                        {members.length}
                    </span>
                </h2>
                {canInvite && (
                    <InviteSpaceMemberButton
                        spaceId={spaceId}
                        onSuccess={onInvite}
                    />
                )}
            </header>
            <ul className="flex flex-col gap-0.5 overflow-y-auto px-2 py-3">
                {members.map((member) => (
                    <li key={member.userId}>
                        <button
                            type="button"
                            onClick={() => openDm(member.userId)}
                            title={`${member.name}에게 메시지 보내기`}
                            className="flex w-full cursor-pointer items-center gap-2 rounded-md px-2 py-1.5 text-left text-sm transition-colors hover:bg-hover"
                        >
                            <Avatar
                                name={member.name}
                                imageUrl={member.imageUrl}
                            />
                            <span className="truncate">{member.name}</span>
                            {member.userId === currentUser.id && (
                                <span className="shrink-0 text-xs text-muted">
                                    (나)
                                </span>
                            )}
                            {member.spaceRole === 'OWNER' && (
                                <span className="ml-auto shrink-0 rounded bg-accent-soft px-1.5 py-0.5 text-[10px] font-medium text-accent">
                                    소유자
                                </span>
                            )}
                        </button>
                    </li>
                ))}
            </ul>
        </aside>
    );
}
