import { fetchApi } from './client.ts';
import type { PresignResponse } from './storage.ts';

export interface SendAttachmentRequest {
    name: string;
    fileKey: string;
    contentType: string;
    size: number;
}

export interface SendMessageRequest {
    content: string;
    idempotencyKey: string;
    attachments: SendAttachmentRequest[];
}

export interface SendMessageResponse {
    isCreated: boolean;
    message: MessageResponse;
}

export interface AttachmentResponse {
    id: string;
    name: string;
    url: string;
    contentType: string;
    size: number;
}

export interface MessageResponse {
    messageId: string;
    channelId: string;
    senderId: string;
    content: string;
    attachments: AttachmentResponse[];
    createdAt: string;
}

export interface ChannelMessageResponse {
    messages: MessageResponse[];
    hasPrev: boolean;
    hasNext: boolean;
}

export interface PresignAttachmentRequest {
    name: string;
    contentType: string;
    size: number;
}

export async function sendMessage(
    channelId: string,
    request: SendMessageRequest,
): Promise<SendMessageResponse> {
    return await fetchApi<SendMessageResponse>(
        `/channels/${channelId}/messages`,
        'POST',
        request,
    );
}

export async function presignAttachment(
    channelId: string,
    request: PresignAttachmentRequest,
): Promise<PresignResponse> {
    return await fetchApi<PresignResponse>(
        `/channels/${channelId}/attachments/upload-url`,
        'POST',
        request,
    );
}

export async function getChannelMessages(
    channelId: string,
    before?: string,
    after?: string,
    limit?: string,
) {
    const params = new URLSearchParams();

    if (before) params.append('before', before);

    if (after) params.append('after', after);

    if (limit) params.append('limit', limit);

    return await fetchApi<ChannelMessageResponse>(
        `/channels/${channelId}/messages?${params.toString()}`,
    );
}
