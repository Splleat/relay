package me.splleat.relay.app.rest.message

import jakarta.validation.Valid
import me.splleat.relay.app.rest.message.dto.*
import me.splleat.relay.app.rest.support.PresignResponse
import me.splleat.relay.core.application.message.GetChannelMessagesUseCase
import me.splleat.relay.core.application.message.PresignAttachmentUseCase
import me.splleat.relay.core.application.message.SendMessageUseCase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
class MessageController(
    private val sendMessageUseCase: SendMessageUseCase,
    private val getChannelMessagesUseCase: GetChannelMessagesUseCase,
    private val presignAttachmentUseCase: PresignAttachmentUseCase
) : MessageApi {

    @PostMapping("/channels/{channelId}/messages")
    override fun sendMessage(
        @PathVariable channelId: Long,
        @RequestBody @Valid request: SendMessageRequest,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<SendMessageResponse> {
        val result = sendMessageUseCase.execute(request.toCommand(userId, channelId))

        if (result.isCreated)
            return ResponseEntity.status(HttpStatus.CREATED).body(SendMessageResponse.from(result))

        return ResponseEntity.ok(SendMessageResponse.from(result))
    }

    @GetMapping("/channels/{channelId}/messages")
    override fun getChannelMessages(
        @PathVariable channelId: Long,
        @ModelAttribute @Valid condition: MessageCursorCondition,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<ChannelMessagesResponse> {
        val result = getChannelMessagesUseCase.execute(condition.toCommand(userId, channelId))

        return ResponseEntity.ok(ChannelMessagesResponse.from(result))
    }

    @PostMapping("/channels/{channelId}/attachments/upload-url")
    override fun presignAttachment(
        @PathVariable channelId: Long,
        @Valid @RequestBody request: PresignAttachmentRequest,
        @AuthenticationPrincipal userId: Long
    ): ResponseEntity<PresignResponse> {
        val result = presignAttachmentUseCase.execute(request.toCommand(userId, channelId))

        return ResponseEntity.ok(PresignResponse.from(result))
    }
}
