/** 서버가 사용자 개인 큐로 보내는 이벤트 */
export type UserEvent = MessageArrivedUserEvent | ChannelReadUserEvent;

export interface MessageArrivedUserEvent {
    type: 'MESSAGE_ARRIVED';
    messageId: string;
    /** DM이면 null */
    spaceId: string | null;
    channelId: string;
    /** DM이면 null */
    channelName: string | null;
    senderName: string;
    senderImageUrl: string | null;
    content: string;
}

export interface ChannelReadUserEvent {
    type: 'CHANNEL_READ';
    channelId: string;
}
