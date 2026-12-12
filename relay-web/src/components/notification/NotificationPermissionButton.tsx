import { useState } from 'react';

/** 아직 알림 권한을 정하지 않았을 때만 표시 */
export function NotificationPermissionButton() {
    const [permission, setPermission] = useState(() =>
        'Notification' in window ? Notification.permission : 'denied',
    );

    if (permission !== 'default') return null;

    return (
        <button
            type="button"
            onClick={() => Notification.requestPermission().then(setPermission)}
            title="알림 켜기"
            aria-label="알림 켜기"
            className="flex size-11 shrink-0 cursor-pointer items-center justify-center rounded-2xl text-rail-fg transition-all hover:bg-rail-item hover:text-white"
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
                <path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9" />
                <path d="M13.7 21a2 2 0 0 1-3.4 0" />
            </svg>
        </button>
    );
}
