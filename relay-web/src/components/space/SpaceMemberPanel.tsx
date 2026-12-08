import type { SpaceMemberResponse } from '../../api/space.ts';
import { useCurrentUser } from '../../hooks/useCurrentUser.ts';
import { InviteSpaceMemberButton } from './InviteSpaceMemberButton.tsx';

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
                    <li
                        key={member.userId}
                        className="flex items-center gap-2 rounded-md px-2 py-1.5 text-sm"
                    >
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
                    </li>
                ))}
            </ul>
        </aside>
    );
}
