import { useContext } from 'react';
import { UnreadContext } from '../components/unread/UnreadContext.ts';

export function useUnread() {
    const context = useContext(UnreadContext);

    if (!context) {
        throw new Error('useUnread는 UnreadProvider 내부에서 사용해야 합니다.');
    }

    return context;
}
