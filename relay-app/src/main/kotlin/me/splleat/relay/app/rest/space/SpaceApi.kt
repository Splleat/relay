package me.splleat.relay.app.rest.space

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import me.splleat.relay.app.rest.space.dto.CreateSpaceRequest
import me.splleat.relay.app.rest.space.dto.InviteSpaceRequest
import me.splleat.relay.app.rest.space.dto.JoinedSpacesResponse
import me.splleat.relay.app.rest.space.dto.SpaceMemberListResponse
import me.splleat.relay.app.rest.space.dto.SpaceResponse
import org.springframework.http.ResponseEntity

@Tag(name = "Space", description = "스페이스")
interface SpaceApi {

    @Operation(summary = "공유 스페이스 생성", description = "생성한 사용자가 소유자가 됨")
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "생성 성공, 생성된 스페이스 주소를 Location 헤더로 반환"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음"),
    )
    fun createSpace(
        request: CreateSpaceRequest,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<Unit>

    @Operation(summary = "참여 중인 스페이스 목록 조회", description = "개인 스페이스 포함")
    @ApiResponse(responseCode = "200", description = "스페이스 목록, 다른 사용자가 보낸 안 읽은 메시지가 있으면 hasUnread가 true")
    fun getJoinedSpaces(
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<JoinedSpacesResponse>

    @Operation(summary = "스페이스 조회")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "스페이스 정보와 채널 목록"),
        ApiResponse(responseCode = "404", description = "존재하지 않거나 멤버가 아닌 스페이스"),
    )
    fun getSpace(
        spaceId: Long,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<SpaceResponse>

    @Operation(summary = "스페이스 멤버 목록 조회")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "멤버 프로필 목록"),
        ApiResponse(responseCode = "404", description = "멤버가 아닌 스페이스"),
    )
    fun getSpaceMembers(
        spaceId: Long,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<SpaceMemberListResponse>

    @Operation(summary = "스페이스 초대", description = "소유자만 가능, 초대된 사용자는 스페이스의 모든 채널에 참여")
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "초대 성공"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음, 개인 스페이스"),
        ApiResponse(responseCode = "403", description = "스페이스 소유자가 아님"),
        ApiResponse(responseCode = "404", description = "존재하지 않는 스페이스, 스페이스 멤버가 아님, 해당 이메일의 사용자가 없음"),
        ApiResponse(responseCode = "409", description = "이미 참여 중인 사용자"),
    )
    fun inviteUser(
        spaceId: Long,
        @Parameter(hidden = true) userId: Long,
        inviteSpaceRequest: InviteSpaceRequest,
    ): ResponseEntity<Void>
}
