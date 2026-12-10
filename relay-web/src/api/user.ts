import { fetchApi } from './client.ts';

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

export interface PresignProfileImageResponse {
    key: string;
    url: string;
}

export interface UpdateProfileImageRequest {
    key: string;
}

export async function getMe(): Promise<UserResponse> {
    return await fetchApi<UserResponse>('/users/me');
}

export async function presignProfileImage(
    request: PresignProfileImageRequest,
): Promise<PresignProfileImageResponse> {
    return await fetchApi<PresignProfileImageResponse>(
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
