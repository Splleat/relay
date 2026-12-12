import { fetchApi } from './client.ts';

type ChannelType = 'SPACE' | 'DM' | 'GROUP_DM';

export interface ChannelResponse {
    id: string;
    channelType: ChannelType;
    name: string | null;
    channelMemberList: ChannelMemberResponse[];
}

export interface ChannelMemberResponse {
    userId: string;
    name: string;
    imageUrl: string | null;
}

export interface UpdateLastReadMessageRequest {
    messageId: string;
}

export async function getChannel(channelId: string): Promise<ChannelResponse> {
    return await fetchApi<ChannelResponse>(`/channels/${channelId}`);
}

export async function updateLastReadMessage(
    channelId: string,
    request: UpdateLastReadMessageRequest,
) {
    await fetchApi<void>(`/channels/${channelId}/read`, 'PATCH', request);
}
