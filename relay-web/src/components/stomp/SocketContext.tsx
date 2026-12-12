import type { MessageResponse } from '../../api/message.ts';
import type { UserEvent } from '../../api/userEvent.ts';
import { createContext } from 'react';

interface SocketContextValue {
    subscribeChannel: (
        channelId: string,
        onMessage: (message: MessageResponse) => void,
    ) => void;
    addUserEventListener: (listener: (event: UserEvent) => void) => () => void;
    /** 열려 있는 채널로 등록. 보고 있는 동안 이 채널의 MESSAGE_ARRIVED는 전달하지 않음 */
    registerOpenChannel: (channelId: string) => () => void;
    isConnected: boolean;
    /** 연결될 때마다 증가. 끊긴 동안 놓친 이벤트를 메우려면 이 값이 바뀔 때 다시 조회 */
    connectionCount: number;
}

export const SocketContext = createContext<SocketContextValue | null>(null);
