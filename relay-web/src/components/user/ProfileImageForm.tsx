import {
    type ChangeEvent,
    useActionState,
    useEffect,
    useId,
    useState,
} from 'react';
import { presignProfileImage, updateProfileImage } from '../../api/user.ts';
import { uploadToStorage } from '../../api/storage.ts';
import { ApiError, getErrorMessage } from '../../api/errors.ts';
import { Avatar } from '../../ui/Avatar.tsx';
import {
    useCurrentUser,
    useReloadCurrentUser,
} from '../../hooks/useCurrentUser.ts';
import type { FormState } from '../../types/common.ts';

const MAX_PROFILE_IMAGE_SIZE = 1_000_000;

export function ProfileImageForm({ onSuccess }: { onSuccess: () => void }) {
    const me = useCurrentUser();
    const reloadCurrentUser = useReloadCurrentUser();

    const [file, setFile] = useState<File | null>(null);
    const [previewUrl, setPreviewUrl] = useState<string | null>(null);
    const [fileError, setFileError] = useState<string | null>(null);

    useEffect(() => {
        return () => {
            if (previewUrl) URL.revokeObjectURL(previewUrl);
        };
    }, [previewUrl]);

    const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
        const selected = e.target.files?.[0] ?? null;

        setFile(null);
        setPreviewUrl(null);
        setFileError(null);

        if (!selected) return;

        if (!selected.type.startsWith('image/')) {
            setFileError('이미지 파일만 올릴 수 있습니다.');
            return;
        }

        if (selected.size > MAX_PROFILE_IMAGE_SIZE) {
            setFileError('1MB 이하의 이미지만 올릴 수 있습니다.');
            return;
        }

        setFile(selected);
        setPreviewUrl(URL.createObjectURL(selected));
    };

    const [state, action, isPending] = useActionState(
        async (): Promise<FormState> => {
            if (!file) {
                return { error: '이미지를 선택하세요.' };
            }

            try {
                const { key, url } = await presignProfileImage({
                    name: file.name,
                    contentType: file.type,
                    size: file.size,
                });

                await uploadToStorage(url, file);
                await updateProfileImage({ key });
                await reloadCurrentUser();

                onSuccess();

                return { error: null };
            } catch (error) {
                if (error instanceof ApiError) {
                    return { error: getErrorMessage(error) };
                }

                console.error(error);

                return { error: '이미지 업로드에 실패했습니다.' };
            }
        },
        { error: null },
    );

    const id = useId();

    return (
        <div>
            <h2 className="text-lg font-semibold">내 프로필</h2>
            <form action={action} className="mt-4 flex flex-col gap-4">
                <div className="flex flex-col items-center gap-3">
                    <label
                        htmlFor={id}
                        title="프로필 이미지 변경"
                        className="group relative cursor-pointer rounded-2xl"
                    >
                        <Avatar
                            name={me.name}
                            imageUrl={previewUrl ?? me.imageUrl}
                            className="size-24 rounded-2xl text-3xl"
                        />
                        <span className="absolute inset-0 flex items-center justify-center rounded-2xl bg-black/50 text-xs font-medium text-white opacity-0 transition-opacity group-hover:opacity-100">
                            이미지 변경
                        </span>
                    </label>
                    <input
                        id={id}
                        type="file"
                        accept="image/*"
                        onChange={handleFileChange}
                        className="sr-only"
                    />
                    <div className="text-center">
                        <p className="font-semibold">{me.name}</p>
                        <p
                            className={`mt-1 text-sm ${me.statusMessage ? '' : 'text-muted'}`}
                        >
                            {me.statusMessage ?? '상태 메시지가 없습니다.'}
                        </p>
                    </div>
                </div>
                {fileError && <p className="form-error">{fileError}</p>}
                {state.error && <p className="form-error">{state.error}</p>}
                {file && (
                    <button
                        type="submit"
                        disabled={isPending}
                        className="btn-primary self-end"
                    >
                        {isPending ? '업로드 중...' : '저장'}
                    </button>
                )}
            </form>
        </div>
    );
}
