import type { ChannelResponse } from '../../api/channel.ts';
import { useCurrentUser } from '../../hooks/useCurrentUser.ts';
import { Avatar } from '../../ui/Avatar.tsx';

export function ChannelHeader({ channel }: { channel: ChannelResponse }) {
    const currentUser = useCurrentUser();

    if (channel.channelType === 'DM') {
        const partner =
            channel.channelMemberList.find(
                (member) => member.userId !== currentUser.id,
            ) ?? channel.channelMemberList[0];

        return (
            <header className="flex h-14 shrink-0 items-center border-b border-border px-5">
                <h1 className="flex min-w-0 items-center gap-2 font-semibold">
                    {partner && (
                        <Avatar
                            name={partner.name}
                            imageUrl={partner.imageUrl}
                        />
                    )}
                    <span className="truncate">
                        {partner ? partner.name : 'DM'}
                    </span>
                </h1>
            </header>
        );
    }

    return (
        <header className="flex h-14 shrink-0 items-center border-b border-border px-5">
            <h1 className="flex min-w-0 items-center gap-1.5 font-semibold">
                <span className="text-muted">#</span>
                <span className="truncate">{channel.name}</span>
            </h1>
        </header>
    );
}
