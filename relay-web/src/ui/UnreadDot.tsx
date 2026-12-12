export function UnreadDot({ className = '' }: { className?: string }) {
    return (
        <span
            role="img"
            aria-label="안 읽은 메시지 있음"
            className={`shrink-0 rounded-full ${className}`}
        />
    );
}
