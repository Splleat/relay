import { fetchApi } from './client.ts';

export interface JoinedSpacesResponse {
    spaces: SpaceSummaryResponse[];
}

export interface SpaceSummaryResponse {
    id: string;
    name: string;
    type: SpaceType;
    hasUnread: boolean;
}

export interface SpaceResponse {
    id: string;
    name: string;
    type: SpaceType;
    channels: SpaceChannelSummaryResponse[];
}

export interface SpaceChannelSummaryResponse {
    id: string;
    name: string;
    hasUnread: boolean;
}

export interface CreateSpaceRequest {
    name: string;
}

export interface CreateSpaceChannelRequest {
    name: string;
}

export interface SpaceMemberListResponse {
    members: SpaceMemberResponse[];
}

export interface SpaceMemberResponse {
    userId: string;
    name: string;
    imageUrl: string | null;
    spaceRole: SpaceRole;
}

export type SpaceRole = 'OWNER' | 'MEMBER';

export interface InviteSpaceMemberRequest {
    inviteeEmail: string;
}

export type SpaceType = 'PERSONAL' | 'SHARED';

export async function getJoinedSpaces(): Promise<JoinedSpacesResponse> {
    return await fetchApi<JoinedSpacesResponse>('/spaces');
}

export async function getSpace(spaceId: string): Promise<SpaceResponse> {
    return await fetchApi<SpaceResponse>(`/spaces/${spaceId}`);
}

export async function createSpace(request: CreateSpaceRequest) {
    await fetchApi<void>('/spaces', 'POST', request);
}

export async function createSpaceChannel(
    spaceId: string,
    request: CreateSpaceChannelRequest,
) {
    await fetchApi<void>(`/spaces/${spaceId}/channels`, 'POST', request);
}

export async function getSpaceMembers(
    spaceId: string,
): Promise<SpaceMemberListResponse> {
    return await fetchApi<SpaceMemberListResponse>(
        `/spaces/${spaceId}/members`,
    );
}

export async function inviteSpaceMember(
    spaceId: string,
    request: InviteSpaceMemberRequest,
) {
    await fetchApi<void>(`/spaces/${spaceId}/members`, 'POST', request);
}
