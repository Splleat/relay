package me.splleat.relay.app.rest.user

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import me.splleat.relay.app.rest.support.PresignResponse
import me.splleat.relay.app.rest.user.dto.PresignProfileImageRequest
import me.splleat.relay.app.rest.user.dto.SignUpRequest
import me.splleat.relay.app.rest.user.dto.UpdateProfileImageRequest
import me.splleat.relay.app.rest.user.dto.UserResponse
import org.springframework.http.ResponseEntity

@Tag(name = "User", description = "사용자, 프로필")
interface UserApi {

    @Operation(summary = "회원가입", description = "가입과 함께 개인 스페이스 생성")
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "가입 성공, 생성된 사용자 주소를 Location 헤더로 반환"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음"),
        ApiResponse(responseCode = "409", description = "이미 사용 중인 이메일"),
    )
    fun signUp(request: SignUpRequest): ResponseEntity<Unit>

    @Operation(summary = "프로필 이미지 업로드 URL 발급", description = "반환된 URL로 파일을 PUT, Content-Type은 요청한 값과 같아야 함")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "5분 동안 유효한 업로드 URL과 파일 키"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음, 1MB 초과, 이미지가 아닌 파일"),
    )
    fun presignProfileImage(
        request: PresignProfileImageRequest,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<PresignResponse>

    @Operation(summary = "프로필 이미지 변경", description = "업로드 URL로 올린 파일의 키를 전달, 스토리지의 실제 크기와 타입을 확인한 뒤 반영")
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "변경 성공"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음, 내 프로필 경로가 아닌 키, 1MB 초과, 이미지가 아닌 파일"),
        ApiResponse(responseCode = "404", description = "스토리지에 없는 파일"),
    )
    fun updateProfileImage(
        request: UpdateProfileImageRequest,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<Void>

    @Operation(summary = "내 프로필 조회")
    @ApiResponse(responseCode = "200", description = "내 프로필, 이미지는 공개 URL로 반환")
    fun getMyProfile(
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<UserResponse>
}
