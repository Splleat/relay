/** 서버가 사용자 개인 큐로 보내는 이벤트 */
export type UserEvent = MessageArrivedUserEvent | ChannelReadUserEvent;

export interface MessageArrivedUserEvent {
    type: 'MESSAGE_ARRIVED';
    /** DM이면 null */
    spaceId: string | null;
    channelId: string;
}

export interface ChannelReadUserEvent {
    type: 'CHANNEL_READ';
    channelId: string;
}
