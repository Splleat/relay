package me.splleat.relay.app.rest.message

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import me.splleat.relay.app.rest.message.dto.ChannelMessagesResponse
import me.splleat.relay.app.rest.message.dto.MessageCursorCondition
import me.splleat.relay.app.rest.message.dto.PresignAttachmentRequest
import me.splleat.relay.app.rest.message.dto.SendMessageRequest
import me.splleat.relay.app.rest.message.dto.SendMessageResponse
import me.splleat.relay.app.rest.support.PresignResponse
import org.springdoc.core.annotations.ParameterObject
import org.springframework.http.ResponseEntity

@Tag(name = "Message", description = "메시지, 첨부파일")
interface MessageApi {

    @Operation(
        summary = "메시지 전송",
        description = "같은 멱등성 키로 다시 보내면 새로 저장하지 않고 기존 메시지를 반환. " +
            "첨부파일은 업로드 URL 발급 후 스토리지에 올린 파일의 키를 전달",
    )
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "새 메시지 저장, 채널 구독자에게 전달"),
        ApiResponse(responseCode = "200", description = "이미 처리된 요청, 기존 메시지 반환"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음, 본문과 첨부파일이 모두 없음, 첨부파일 10개 초과, 첨부파일 키나 크기가 일치하지 않음"),
        ApiResponse(responseCode = "404", description = "존재하지 않거나 멤버가 아닌 채널, 스토리지에 없는 첨부파일"),
    )
    fun sendMessage(
        channelId: Long,
        request: SendMessageRequest,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<SendMessageResponse>

    @Operation(summary = "채널 메시지 조회", description = "커서가 없으면 최신 메시지부터, before/after 커서로 이전, 이후 메시지 조회")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "메시지 목록과 이전, 이후 메시지 존재 여부, 첨부파일은 24시간 유효한 조회 URL 포함"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음"),
        ApiResponse(responseCode = "404", description = "존재하지 않거나 멤버가 아닌 채널"),
    )
    fun getChannelMessages(
        channelId: Long,
        @ParameterObject condition: MessageCursorCondition,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<ChannelMessagesResponse>

    @Operation(summary = "첨부파일 업로드 URL 발급", description = "반환된 URL로 파일을 PUT, Content-Type은 요청한 값과 같아야 함")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "5분 동안 유효한 업로드 URL과 파일 키"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음, 10MB 초과"),
        ApiResponse(responseCode = "404", description = "존재하지 않거나 멤버가 아닌 채널"),
    )
    fun presignAttachment(
        channelId: Long,
        request: PresignAttachmentRequest,
        @Parameter(hidden = true) userId: Long,
    ): ResponseEntity<PresignResponse>
}
