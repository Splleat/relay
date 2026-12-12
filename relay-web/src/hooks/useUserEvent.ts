import { useEffect, useEffectEvent } from 'react';
import type { UserEvent } from '../api/userEvent.ts';
import { useSocket } from './useSocket.ts';

export function useUserEvent(onEvent: (event: UserEvent) => void) {
    const { addUserEventListener } = useSocket();
    const handleEvent = useEffectEvent(onEvent);

    useEffect(
        () => addUserEventListener((event) => handleEvent(event)),
        [addUserEventListener],
    );
}
