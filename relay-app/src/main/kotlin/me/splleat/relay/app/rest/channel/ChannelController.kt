package me.splleat.relay.app.rest.channel

import jakarta.validation.Valid
import me.splleat.relay.app.rest.channel.dto.ChannelResponse
import me.splleat.relay.app.rest.channel.dto.OpenDirectChannelRequest
import me.splleat.relay.app.rest.channel.dto.CreateSpaceChannelRequest
import me.splleat.relay.app.rest.channel.dto.DirectChannelListResponse
import me.splleat.relay.app.rest.channel.dto.UpdateLastReadMessageRequest
import me.splleat.relay.app.rest.createLocation
import me.splleat.relay.core.application.channel.GetChannelUseCase
import me.splleat.relay.core.application.channel.OpenDirectChannelUseCase
import me.splleat.relay.core.application.channel.CreateSpaceChannelUseCase
import me.splleat.relay.core.application.channel.GetDirectChannelListUseCase
import me.splleat.relay.core.application.channel.UpdateLastReadMessageUseCase
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
class ChannelController(
    private val openDirectChannelUseCase: OpenDirectChannelUseCase,
    private val createSpaceChannelUseCase: CreateSpaceChannelUseCase,
    private val getChannelUseCase: GetChannelUseCase,
    private val getDirectChannelListUseCase: GetDirectChannelListUseCase,
    private val updateLastReadMessageUseCase: UpdateLastReadMessageUseCase,
) : ChannelApi {

    @PostMapping("/dms")
    override fun openDirectChannel(
        @RequestBody @Valid request: OpenDirectChannelRequest,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<Long> {
        val channelId = openDirectChannelUseCase.execute(request.toCommand(userId))

        return ResponseEntity.ok(channelId)
    }

    @GetMapping("/dms")
    override fun getMyDirectChannels(
        @AuthenticationPrincipal userId: Long
    ): ResponseEntity<DirectChannelListResponse> {
        val result = getDirectChannelListUseCase.execute(userId)

        return ResponseEntity.ok(DirectChannelListResponse.from(result))
    }

    @PostMapping("/spaces/{spaceId}/channels")
    override fun createSpaceChannel(
        @PathVariable spaceId: Long,
        @RequestBody @Valid request: CreateSpaceChannelRequest,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<Unit> {
        val channelId = createSpaceChannelUseCase.execute(request.toCommand(userId, spaceId))
        val location = createLocation("/api/v1/channels/{id}", channelId)

        return ResponseEntity.created(location).build()
    }

    @GetMapping("/channels/{channelId}")
    override fun getChannel(
        @PathVariable channelId: Long,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<ChannelResponse> {
        val result = getChannelUseCase.execute(userId, channelId)

        return ResponseEntity.ok(ChannelResponse.from(result))
    }

    @PatchMapping("/channels/{channelId}/read")
    override fun updateLastReadMessage(
        @PathVariable channelId: Long,
        @Valid @RequestBody request: UpdateLastReadMessageRequest,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<Unit> {
        updateLastReadMessageUseCase.execute(request.toCommand(userId, channelId))

        return ResponseEntity.noContent().build()
    }
}
