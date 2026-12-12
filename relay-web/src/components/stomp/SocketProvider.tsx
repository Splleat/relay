import {
    type ReactNode,
    useCallback,
    useEffect,
    useMemo,
    useRef,
    useState,
} from 'react';
import { Client, type IMessage } from '@stomp/stompjs';
import { getCsrfToken } from '../../api/client.ts';
import type { MessageResponse } from '../../api/message.ts';
import type { UserEvent } from '../../api/userEvent.ts';
import { SocketContext } from './SocketContext.tsx';

export function SocketProvider({ children }: { children: ReactNode }) {
    const clientRef = useRef<Client | null>(null);
    const userEventListenersRef = useRef(new Set<(event: UserEvent) => void>());
    const openChannelIdRef = useRef<string | null>(null);
    const [isConnected, setIsConnected] = useState(false);
    const [connectionCount, setConnectionCount] = useState(0);

    const subscribeChannel = useCallback(
        (channelId: string, onMessage: (message: MessageResponse) => void) => {
            const client = clientRef.current;

            if (!client?.connected) return () => {};

            console.log(`채널 구독: ${channelId}`);

            const subscribe = client.subscribe(
                `/sub/channels/${channelId}`,
                (message: IMessage) => {
                    const body: MessageResponse = JSON.parse(message.body);

                    onMessage(body);
                },
            );

            return () => {
                if (client?.connected) subscribe.unsubscribe();
            };
        },
        [],
    );

    const addUserEventListener = useCallback(
        (listener: (event: UserEvent) => void) => {
            const listeners = userEventListenersRef.current;

            listeners.add(listener);

            return () => {
                listeners.delete(listener);
            };
        },
        [],
    );

    const registerOpenChannel = useCallback((channelId: string) => {
        openChannelIdRef.current = channelId;

        return () => {
            if (openChannelIdRef.current === channelId) {
                openChannelIdRef.current = null;
            }
        };
    }, []);

    useEffect(() => {
        function dispatchUserEvent(event: UserEvent) {
            const isViewing =
                event.channelId === openChannelIdRef.current &&
                document.visibilityState === 'visible';

            if (event.type === 'MESSAGE_ARRIVED' && isViewing) return;

            userEventListenersRef.current.forEach((listener) =>
                listener(event),
            );
        }

        const client = new Client({
            brokerURL: '/ws',
            beforeConnect: async (client) => {
                const csrf = await getCsrfToken();

                client.connectHeaders = {
                    'X-CSRF-TOKEN': csrf,
                };
            },
            onConnect: () => {
                console.log(`소켓 연결`);
                client.subscribe('/user/queue/events', (message: IMessage) =>
                    dispatchUserEvent(JSON.parse(message.body)),
                );
                setIsConnected(true);
                setConnectionCount((count) => count + 1);
            },
            onWebSocketClose: () => {
                setIsConnected(false);
            },
        });

        client.activate();
        clientRef.current = client;

        return () => {
            clientRef.current?.deactivate();
        };
    }, []);

    const value = useMemo(
        () => ({
            isConnected,
            connectionCount,
            subscribeChannel,
            addUserEventListener,
            registerOpenChannel,
        }),
        [
            isConnected,
            connectionCount,
            subscribeChannel,
            addUserEventListener,
            registerOpenChannel,
        ],
    );

    return <SocketContext value={value}>{children}</SocketContext>;
}
