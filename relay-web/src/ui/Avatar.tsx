export function Avatar({
    name,
    imageUrl,
    className = 'size-6 rounded-md text-xs',
}: {
    name: string;
    imageUrl: string | null;
    className?: string;
}) {
    if (imageUrl) {
        return (
            <img
                src={imageUrl}
                alt={`${name} 프로필 이미지`}
                className={`shrink-0 object-cover ${className}`}
            />
        );
    }

    return (
        <div
            aria-hidden="true"
            className={`flex shrink-0 items-center justify-center bg-accent-soft font-semibold text-accent ${className}`}
        >
            {name.at(0)}
        </div>
    );
}
