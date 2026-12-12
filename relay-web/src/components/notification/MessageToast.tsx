import { useEffect, useEffectEvent, useState } from 'react';
import type { MessageArrivedUserEvent } from '../../api/userEvent.ts';
import { getNotificationTitle } from '../../hooks/useMessageNotification.ts';
import { Avatar } from '../../ui/Avatar.tsx';

const DURATION_MS = 5000;

export function MessageToast({
    toast,
    onOpen,
    onDismiss,
}: {
    toast: MessageArrivedUserEvent;
    onOpen: () => void;
    onDismiss: () => void;
}) {
    const [isHovered, setIsHovered] = useState(false);
    const dismiss = useEffectEvent(onDismiss);

    // 마우스를 올려 두면 사라지지 않음
    useEffect(() => {
        if (isHovered) return;

        const timerId = setTimeout(() => dismiss(), DURATION_MS);

        return () => clearTimeout(timerId);
    }, [isHovered]);

    return (
        <div
            onMouseEnter={() => setIsHovered(true)}
            onMouseLeave={() => setIsHovered(false)}
            className="pointer-events-auto flex items-start rounded-xl border border-border bg-surface shadow-lg"
        >
            <button
                type="button"
                onClick={onOpen}
                className="flex min-w-0 flex-1 cursor-pointer items-start gap-3 p-3 text-left"
            >
                <Avatar
                    name={toast.senderName}
                    imageUrl={toast.senderImageUrl}
                />
                <span className="min-w-0 flex-1 text-sm">
                    <span className="block truncate font-semibold">
                        {getNotificationTitle(toast)}
                    </span>
                    <span className="line-clamp-2 break-words text-muted">
                        {toast.content}
                    </span>
                </span>
            </button>
            <button
                type="button"
                onClick={onDismiss}
                aria-label="알림 닫기"
                className="shrink-0 cursor-pointer p-3 text-sm leading-none text-muted hover:text-fg"
            >
                ✕
            </button>
        </div>
    );
}
