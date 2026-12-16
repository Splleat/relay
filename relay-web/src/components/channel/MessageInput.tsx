import {
    type ChangeEvent,
    type KeyboardEvent,
    useActionState,
    useId,
    useState,
} from 'react';
import type { FormState } from '../../types/common.ts';
import {
    type MessageResponse,
    presignAttachment,
    type SendAttachmentRequest,
    sendMessage,
    type SendMessageRequest,
    type SendMessageResponse,
} from '../../api/message.ts';
import { uploadToStorage } from '../../api/storage.ts';
import { ApiError, getErrorMessage } from '../../api/errors.ts';
import { formatFileSize } from '../../utils/file.ts';

const MAX_ATTACHMENT_SIZE = 10_000_000;
const MAX_ATTACHMENT_COUNT = 10;
const MAX_SEND_RETRIES = 2;

async function uploadAttachment(
    channelId: string,
    file: File,
): Promise<SendAttachmentRequest> {
    const contentType = file.type || 'application/octet-stream';

    const { key, url } = await presignAttachment(channelId, {
        name: file.name,
        contentType,
        size: file.size,
    });

    await uploadToStorage(url, file, contentType);

    return { name: file.name, fileKey: key, contentType, size: file.size };
}

// 같은 멱등성 키로 다시 보내므로, 이미 저장된 메시지라면 중복 없이 그 메시지를 받는다.
async function sendWithRetry(
    channelId: string,
    request: SendMessageRequest,
    retries = MAX_SEND_RETRIES,
): Promise<SendMessageResponse> {
    try {
        return await sendMessage(channelId, request);
    } catch (error) {
        const isRejected =
            error instanceof ApiError &&
            error.status < 500 &&
            error.status !== 409;

        if (isRejected || retries === 0) throw error;

        return sendWithRetry(channelId, request, retries - 1);
    }
}

export function MessageInput({
    channelId,
    onSent,
}: {
    channelId: string;
    onSent: (message: MessageResponse) => void;
}) {
    const [content, setContent] = useState('');
    const [files, setFiles] = useState<File[]>([]);
    const [fileError, setFileError] = useState<string | null>(null);

    const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
        const selected = Array.from(e.target.files ?? []);

        e.target.value = '';

        setFileError(null);

        const tooLarge = selected.find((f) => f.size > MAX_ATTACHMENT_SIZE);

        if (tooLarge) {
            setFileError(
                `${tooLarge.name}: 10MB 이하의 파일만 올릴 수 있습니다.`,
            );
            return;
        }

        if (files.length + selected.length > MAX_ATTACHMENT_COUNT) {
            setFileError(
                `파일은 최대 ${MAX_ATTACHMENT_COUNT}개까지 첨부할 수 있습니다.`,
            );
            return;
        }

        setFiles((prev) => [...prev, ...selected]);
    };

    const removeFile = (index: number) => {
        setFiles((prev) => prev.filter((_, i) => i !== index));
    };

    const [state, action, isPending] = useActionState(
        async (
            _prevState: FormState,
            formData: FormData,
        ): Promise<FormState> => {
            const content = formData.get('content') as string;

            if (!content.trim() && files.length === 0) {
                return { error: '메시지를 입력하거나 파일을 첨부해주세요.' };
            }

            const idempotencyKey = crypto.randomUUID();

            try {
                const attachments = await Promise.all(
                    files.map((file) => uploadAttachment(channelId, file)),
                );

                const response = await sendWithRetry(channelId, {
                    content,
                    idempotencyKey,
                    attachments,
                });

                setFiles([]);
                onSent(response.message);

                return { error: null };
            } catch (error) {
                // 전송 중에 입력한 내용이 있으면 그 앞에 되돌린다.
                setContent((current) =>
                    current ? `${content}\n${current}` : content,
                );

                if (error instanceof ApiError) {
                    return { error: getErrorMessage(error) };
                }

                console.error(error);

                return { error: '메시지 전송에 실패했습니다.' };
            }
        },
        { error: null },
    );

    const handleKeyDown = (e: KeyboardEvent<HTMLTextAreaElement>) => {
        // 한글 조합 중의 Enter는 글자를 확정하는 입력이므로 전송하지 않는다.
        if (e.key !== 'Enter' || e.shiftKey || e.nativeEvent.isComposing) {
            return;
        }

        e.preventDefault();

        if (!isPending) e.currentTarget.form?.requestSubmit();
    };

    const fileInputId = useId();

    return (
        <div className="shrink-0 px-5 pb-5">
            {fileError && <p className="form-error mb-2">{fileError}</p>}
            {state.error && <p className="form-error mb-2">{state.error}</p>}
            <form
                action={action}
                onSubmit={() => setContent('')}
                className="flex flex-col gap-2 rounded-xl border border-border bg-surface p-2 transition-colors focus-within:border-accent"
            >
                {files.length > 0 && (
                    <ul className="flex flex-wrap gap-2 px-1 pt-1">
                        {files.map((file, index) => (
                            <li
                                key={`${file.name}-${file.lastModified}-${index}`}
                                className="flex max-w-60 items-center gap-2 rounded-lg border border-border bg-hover/60 px-2 py-1 text-xs"
                            >
                                <span className="truncate" title={file.name}>
                                    {file.name}
                                </span>
                                <span className="shrink-0 text-muted">
                                    {formatFileSize(file.size)}
                                </span>
                                <button
                                    type="button"
                                    onClick={() => removeFile(index)}
                                    disabled={isPending}
                                    aria-label={`${file.name} 첨부 취소`}
                                    className="shrink-0 cursor-pointer text-muted hover:text-fg"
                                >
                                    ✕
                                </button>
                            </li>
                        ))}
                    </ul>
                )}
                <div className="flex items-end gap-2">
                    <label
                        htmlFor={fileInputId}
                        title="파일 첨부"
                        aria-label="파일 첨부"
                        className="flex size-9 shrink-0 cursor-pointer items-center justify-center rounded-lg text-muted transition-colors hover:bg-hover hover:text-fg"
                    >
                        <svg
                            viewBox="0 0 24 24"
                            className="size-5"
                            fill="none"
                            stroke="currentColor"
                            strokeWidth="2"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                            aria-hidden="true"
                        >
                            <path d="m21.44 11.05-9.19 9.19a6 6 0 0 1-8.49-8.49l8.57-8.57A4 4 0 1 1 18 8.84l-8.59 8.57a2 2 0 0 1-2.83-2.83l8.49-8.48" />
                        </svg>
                    </label>
                    <input
                        id={fileInputId}
                        type="file"
                        multiple
                        onChange={handleFileChange}
                        disabled={isPending}
                        className="sr-only"
                    />
                    <textarea
                        id="content"
                        name="content"
                        value={content}
                        onChange={(e) => setContent(e.target.value)}
                        onKeyDown={handleKeyDown}
                        placeholder="메시지 전송"
                        rows={1}
                        className="max-h-40 min-h-9 flex-1 resize-none bg-transparent px-2 py-1.5 text-[15px] outline-none field-sizing-content placeholder:text-muted"
                    />
                    <button
                        type="submit"
                        disabled={isPending}
                        className="btn-primary h-9 shrink-0 px-4"
                    >
                        {isPending ? '전송 중...' : '전송'}
                    </button>
                </div>
            </form>
        </div>
    );
}
