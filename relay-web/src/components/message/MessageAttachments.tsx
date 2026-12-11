import type { AttachmentResponse } from '../../api/message.ts';
import { formatFileSize, isImage } from '../../utils/file.ts';

export function MessageAttachments({
    attachments,
}: {
    attachments: AttachmentResponse[];
}) {
    if (attachments.length === 0) return null;

    const images = attachments.filter((a) => isImage(a.contentType));
    const files = attachments.filter((a) => !isImage(a.contentType));

    return (
        <div className="mt-1 flex flex-col gap-2">
            {images.length > 0 && (
                <div className="flex flex-wrap gap-2">
                    {images.map((image) => (
                        <a
                            key={image.id}
                            href={image.url}
                            target="_blank"
                            rel="noopener noreferrer"
                            title={image.name}
                            className="block overflow-hidden rounded-lg border border-border"
                        >
                            <img
                                src={image.url}
                                alt={image.name}
                                loading="lazy"
                                className="max-h-60 max-w-80 object-contain"
                            />
                        </a>
                    ))}
                </div>
            )}
            {files.map((file) => (
                <a
                    key={file.id}
                    href={file.url}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="flex w-fit max-w-80 items-center gap-3 rounded-lg border border-border bg-surface px-3 py-2 transition-colors hover:bg-hover"
                >
                    <svg
                        viewBox="0 0 24 24"
                        className="size-6 shrink-0 text-muted"
                        fill="none"
                        stroke="currentColor"
                        strokeWidth="2"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        aria-hidden="true"
                    >
                        <path d="M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z" />
                        <path d="M14 2v4a2 2 0 0 0 2 2h4" />
                    </svg>
                    <div className="min-w-0">
                        <p className="truncate text-sm font-medium">
                            {file.name}
                        </p>
                        <p className="text-xs text-muted">
                            {formatFileSize(Number(file.size))}
                        </p>
                    </div>
                </a>
            ))}
        </div>
    );
}
