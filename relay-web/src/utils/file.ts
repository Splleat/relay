export function formatFileSize(bytes: number): string {
    if (bytes < 1_000) return `${bytes}B`;
    if (bytes < 1_000_000) return `${(bytes / 1_000).toFixed(1)}KB`;

    return `${(bytes / 1_000_000).toFixed(1)}MB`;
}

export function isImage(contentType: string): boolean {
    return contentType.startsWith('image/');
}
