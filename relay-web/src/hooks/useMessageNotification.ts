import { useEffect } from 'react';
import type { MessageArrivedUserEvent } from '../api/userEvent.ts';
import { answerFocusQuery, isAppFocused } from '../utils/appFocus.ts';
import { playNotificationSound } from '../utils/notificationSound.ts';
import { useUserEvent } from './useUserEvent.ts';

/** 새 메시지를 이 탭이 화면에 보이면 토스트로, Relay를 쓰고 있지 않으면 브라우저 알림으로 표시 */
export function useMessageNotification({
    onToast,
    onOpen,
}: {
    onToast: (event: MessageArrivedUserEvent) => void;
    onOpen: (event: MessageArrivedUserEvent) => void;
}) {
    useEffect(() => answerFocusQuery(), []);

    useUserEvent(async (event) => {
        if (event.type !== 'MESSAGE_ARRIVED') return;

        if (document.visibilityState === 'visible') onToast(event);

        if (document.hasFocus()) {
            playNotificationSound();
            return;
        }

        if (await isAppFocused()) return;

        // 브라우저 알림은 OS 알림음이 나므로 소리를 따로 재생하지 않음
        if (canShowNotification()) {
            showNotification(event, () => onOpen(event));
        } else {
            playNotificationSound();
        }
    });
}

function canShowNotification() {
    return 'Notification' in window && Notification.permission === 'granted';
}

function showNotification(event: MessageArrivedUserEvent, onOpen: () => void) {
    try {
        const notification = new Notification(getNotificationTitle(event), {
            // 화면 공유 등에서 노출되지 않도록 본문은 토스트에서만 표시
            body: '새 메시지가 도착했습니다',
            icon: event.senderImageUrl ?? undefined,
            // 탭이 여러 개여도 같은 메시지의 알림은 하나로 합쳐짐
            tag: event.messageId,
        });

        notification.onclick = () => {
            window.focus();
            notification.close();
            onOpen();
        };
    } catch (error) {
        // 모바일 Chrome은 서비스 워커 없이 알림을 만들 수 없음
        console.error('알림 표시 실패', error);
    }
}

export function getNotificationTitle({
    senderName,
    channelName,
}: MessageArrivedUserEvent) {
    return channelName ? `${senderName} (#${channelName})` : senderName;
}
