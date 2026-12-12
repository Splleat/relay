import { createContext } from 'react';

interface UnreadContextValue {
    /** 읽음 처리가 반영될 때마다 증가. 안 읽음 표시가 있는 목록은 이 값이 바뀌면 다시 조회 */
    readVersion: number;
    notifyRead: () => void;
}

export const UnreadContext = createContext<UnreadContextValue | null>(null);
