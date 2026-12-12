import { useEffect, useRef } from 'react';
import { updateLastReadMessage } from '../api/channel.ts';
import { usePageVisible } from './usePageVisible.ts';
import { useUnread } from './useUnread.ts';

/** 열려 있는 채널을 마지막 메시지까지 읽음 처리. 탭이 가려져 있으면 다시 보일 때 처리 */
export function useMarkAsRead(channelId: string, lastMessageId?: string) {
    const { notifyRead } = useUnread();
    const isPageVisible = usePageVisible();
    const notifiedChannelId = useRef<string | null>(null);

    useEffect(() => {
        if (!isPageVisible || !lastMessageId) return;

        updateLastReadMessage(channelId, { messageId: lastMessageId })
            .then(() => {
                // 보고 있는 채널에 온 메시지마다 목록을 다시 조회하지 않도록 채널을 열었을 때만 알림
                if (notifiedChannelId.current === channelId) return;

                notifiedChannelId.current = channelId;
                notifyRead();
            })
            .catch((error) => console.error('읽음 처리 실패', error));
    }, [channelId, lastMessageId, isPageVisible, notifyRead]);
}
