import { useEffect } from 'react';
import { updateLastReadMessage } from '../api/channel.ts';
import { usePageVisible } from './usePageVisible.ts';

/** 열려 있는 채널을 마지막 메시지까지 읽음 처리. 탭이 가려져 있으면 다시 보일 때 처리 */
export function useMarkAsRead(channelId: string, lastMessageId?: string) {
    const isPageVisible = usePageVisible();

    useEffect(() => {
        if (!isPageVisible || !lastMessageId) return;

        updateLastReadMessage(channelId, { messageId: lastMessageId }).catch(
            (error) => console.error('읽음 처리 실패', error),
        );
    }, [channelId, lastMessageId, isPageVisible]);
}
