import { fetchApi } from './client.ts';

export interface DirectChannelListResponse {
    directChannels: DirectChannelResponse[];
}

export interface DirectChannelResponse {
    userId: string;
    channelId: string;
    name: string;
    imageUrl: string | null;
    hasUnread: boolean;
}

export interface OpenDirectChannelRequest {
    targetId: string;
}

export async function getDirectChannels(): Promise<DirectChannelListResponse> {
    return await fetchApi<DirectChannelListResponse>('/dms');
}

export async function openDirectChannel(
    request: OpenDirectChannelRequest,
): Promise<string> {
    return await fetchApi<string>('/dms', 'POST', request);
}
