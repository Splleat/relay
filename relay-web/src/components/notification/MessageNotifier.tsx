import { useState } from 'react';
import { useNavigate } from 'react-router';
import type { MessageArrivedUserEvent } from '../../api/userEvent.ts';
import { useMessageNotification } from '../../hooks/useMessageNotification.ts';
import { useUserEvent } from '../../hooks/useUserEvent.ts';
import { MessageToast } from './MessageToast.tsx';

const MAX_TOASTS = 3;

export function MessageNotifier() {
    const navigate = useNavigate();
    const [toasts, setToasts] = useState<MessageArrivedUserEvent[]>([]);

    function dismiss(messageId: string) {
        setToasts((current) =>
            current.filter((toast) => toast.messageId !== messageId),
        );
    }

    function openChannel({ spaceId, channelId }: MessageArrivedUserEvent) {
        navigate(
            spaceId
                ? `/spaces/${spaceId}/channels/${channelId}`
                : `/dms/${channelId}`,
        );
    }

    useMessageNotification({
        onToast: (event) =>
            setToasts((current) => [...current, event].slice(-MAX_TOASTS)),
        onOpen: openChannel,
    });

    useUserEvent((event) => {
        if (event.type !== 'CHANNEL_READ') return;

        setToasts((current) =>
            current.filter((toast) => toast.channelId !== event.channelId),
        );
    });

    return (
        <div
            role="status"
            className="pointer-events-none fixed right-4 bottom-20 z-50 flex w-80 flex-col gap-2"
        >
            {toasts.map((toast) => (
                <MessageToast
                    key={toast.messageId}
                    toast={toast}
                    onOpen={() => {
                        dismiss(toast.messageId);
                        openChannel(toast);
                    }}
                    onDismiss={() => dismiss(toast.messageId)}
                />
            ))}
        </div>
    );
}
