const CHANNEL_NAME = 'relay-focus';
const REPLY_TIMEOUT_MS = 200;

/** 다른 탭이 물어보면, 지금 보고 있는 탭이 응답 */
export function answerFocusQuery() {
    const channel = new BroadcastChannel(CHANNEL_NAME);

    channel.onmessage = ({ data }) => {
        if (data === 'query' && document.hasFocus()) {
            channel.postMessage('focused');
        }
    };

    return () => channel.close();
}

/** 여러 탭 중 하나라도 사용자가 보고 있는지 확인 */
export function isAppFocused(): Promise<boolean> {
    if (document.hasFocus()) return Promise.resolve(true);

    return new Promise((resolve) => {
        const channel = new BroadcastChannel(CHANNEL_NAME);

        function finish(isFocused: boolean) {
            clearTimeout(timerId);
            channel.close();
            resolve(isFocused);
        }

        const timerId = setTimeout(() => finish(false), REPLY_TIMEOUT_MS);

        channel.onmessage = ({ data }) => {
            if (data === 'focused') finish(true);
        };
        channel.postMessage('query');
    });
}
