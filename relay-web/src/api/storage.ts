export interface PresignResponse {
    key: string;
    url: string;
}

// presigned URL로 스토리지에 직접 업로드
// Content-Type은 서명에 포함되어 있어서 presign 요청 때와 같은 값을 보내야 함
export async function uploadToStorage(
    url: string,
    file: File,
    contentType: string = file.type,
): Promise<void> {
    const res = await fetch(url, {
        method: 'PUT',
        headers: { 'Content-Type': contentType },
        body: file,
    });

    if (!res.ok) {
        throw new Error(`파일 업로드 실패: ${res.status}`);
    }
}
