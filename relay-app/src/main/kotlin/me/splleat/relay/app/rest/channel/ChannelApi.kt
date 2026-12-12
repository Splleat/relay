package me.splleat.relay.app.rest.channel

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import me.splleat.relay.app.rest.channel.dto.ChannelResponse
import me.splleat.relay.app.rest.channel.dto.CreateSpaceChannelRequest
import me.splleat.relay.app.rest.channel.dto.DirectChannelListResponse
import me.splleat.relay.app.rest.channel.dto.OpenDirectChannelRequest
import me.splleat.relay.app.rest.channel.dto.UpdateLastReadMessageRequest
import org.springframework.http.ResponseEntity

@Tag(name = "Channel", description = "채널, DM")
interface ChannelApi {

    @Operation(summary = "DM 열기", description = "상대와의 DM 채널이 있으면 그 채널을, 없으면 새로 만들어 반환")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "DM 채널 ID"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음, 상대와 함께 속한 공유 스페이스가 없음"),
    )
    fun openDirectChannel(
        request: OpenDirectChannelRequest,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<Long>

    @Operation(summary = "내 DM 목록 조회")
    @ApiResponse(responseCode = "200", description = "DM 채널과 상대 프로필 목록")
    fun getMyDirectChannels(
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<DirectChannelListResponse>

    @Operation(summary = "스페이스 채널 생성", description = "스페이스 소유자만 가능, 스페이스 멤버 전원이 채널에 참여")
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "생성 성공, 생성된 채널 주소를 Location 헤더로 반환"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음"),
        ApiResponse(responseCode = "403", description = "스페이스 소유자가 아님"),
        ApiResponse(responseCode = "404", description = "스페이스 멤버가 아님"),
    )
    fun createSpaceChannel(
        spaceId: Long,
        request: CreateSpaceChannelRequest,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<Unit>

    @Operation(summary = "채널 조회")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "채널 정보와 멤버 프로필"),
        ApiResponse(responseCode = "404", description = "존재하지 않거나 멤버가 아닌 채널"),
    )
    fun getChannel(
        channelId: Long,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<ChannelResponse>

    @Operation(summary = "읽음 처리", description = "채널을 어디까지 읽었는지 기록, 이전 위치보다 앞의 메시지면 무시")
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "처리 성공"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음"),
        ApiResponse(responseCode = "404", description = "존재하지 않거나 멤버가 아닌 채널, 채널에 없는 메시지"),
    )
    fun updateLastReadMessage(
        channelId: Long,
        request: UpdateLastReadMessageRequest,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<Unit>
}
