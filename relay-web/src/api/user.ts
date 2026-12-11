import { fetchApi } from './client.ts';
import type { PresignResponse } from './storage.ts';

export interface UserResponse {
    id: string;
    name: string;
    email: string;
    imageUrl: string | null;
    statusMessage: string | null;
}

export interface PresignProfileImageRequest {
    name: string;
    contentType: string;
    size: number;
}

export interface UpdateProfileImageRequest {
    key: string;
}

export async function getMe(): Promise<UserResponse> {
    return await fetchApi<UserResponse>('/users/me');
}

export async function presignProfileImage(
    request: PresignProfileImageRequest,
): Promise<PresignResponse> {
    return await fetchApi<PresignResponse>(
        '/users/me/profile-image/upload-url',
        'POST',
        request,
    );
}

export async function updateProfileImage(
    request: UpdateProfileImageRequest,
): Promise<void> {
    await fetchApi<void>('/users/me/profile-image', 'PATCH', request);
}
