// presigned URL로 스토리지에 직접 업로드
export async function uploadToStorage(url: string, file: File): Promise<void> {
    const res = await fetch(url, {
        method: 'PUT',
        headers: { 'Content-Type': file.type },
        body: file,
    });

    if (!res.ok) {
        throw new Error(`파일 업로드 실패: ${res.status}`);
    }
}
