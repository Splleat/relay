import { type ReactNode, useCallback, useMemo, useState } from 'react';
import { UnreadContext } from './UnreadContext.ts';

export function UnreadProvider({ children }: { children: ReactNode }) {
    const [readVersion, setReadVersion] = useState(0);

    const notifyRead = useCallback(() => {
        setReadVersion((version) => version + 1);
    }, []);

    const value = useMemo(
        () => ({ readVersion, notifyRead }),
        [readVersion, notifyRead],
    );

    return <UnreadContext value={value}>{children}</UnreadContext>;
}
