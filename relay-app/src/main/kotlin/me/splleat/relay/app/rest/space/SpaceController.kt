package me.splleat.relay.app.rest.space

import jakarta.validation.Valid
import me.splleat.relay.app.rest.createLocation
import me.splleat.relay.app.rest.space.dto.CreateSpaceRequest
import me.splleat.relay.app.rest.space.dto.InviteSpaceRequest
import me.splleat.relay.app.rest.space.dto.JoinedSpacesResponse
import me.splleat.relay.app.rest.space.dto.SpaceMemberListResponse
import me.splleat.relay.app.rest.space.dto.SpaceResponse
import me.splleat.relay.core.application.space.CreateSpaceUseCase
import me.splleat.relay.core.application.space.GetJoinedSpacesUseCase
import me.splleat.relay.core.application.space.GetSpaceMembersUseCase
import me.splleat.relay.core.application.space.GetSpaceUseCase
import me.splleat.relay.core.application.space.InviteSpaceUseCase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
class SpaceController(
    private val createSpaceUseCase: CreateSpaceUseCase,
    private val getJoinedSpacesUseCase: GetJoinedSpacesUseCase,
    private val getSpaceUseCase: GetSpaceUseCase,
    private val inviteSpaceUseCase: InviteSpaceUseCase,
    private val getSpaceMembersUseCase: GetSpaceMembersUseCase,
) : SpaceApi {

    @PostMapping("/spaces")
    override fun createSpace(
        @RequestBody @Valid request: CreateSpaceRequest,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<Unit> {
        val spaceId = createSpaceUseCase.execute(request.toCommand(userId))
        val location = createLocation(spaceId)

        return ResponseEntity.created(location).build()
    }

    @GetMapping("/spaces")
    override fun getJoinedSpaces(@AuthenticationPrincipal userId: Long): ResponseEntity<JoinedSpacesResponse> {
        val result = getJoinedSpacesUseCase.execute(userId)

        return ResponseEntity.ok(JoinedSpacesResponse.from(result))
    }

    @GetMapping("/spaces/{spaceId}")
    override fun getSpace(
        @PathVariable spaceId: Long,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<SpaceResponse> {
        val result = getSpaceUseCase.execute(userId, spaceId)

        return ResponseEntity.ok(SpaceResponse.from(result))
    }

    @GetMapping("/spaces/{spaceId}/members")
    override fun getSpaceMembers(
        @PathVariable spaceId: Long,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<SpaceMemberListResponse> {
        val result = getSpaceMembersUseCase.execute(userId, spaceId)

        return ResponseEntity.ok(SpaceMemberListResponse.from(result))
    }

    @PostMapping("/spaces/{spaceId}/members")
    override fun inviteUser(
        @PathVariable spaceId: Long,
        @AuthenticationPrincipal userId: Long,
        @Valid @RequestBody inviteSpaceRequest: InviteSpaceRequest,
    ): ResponseEntity<Void> {
        inviteSpaceUseCase.execute(inviteSpaceRequest.toCommand(userId, spaceId))

        return ResponseEntity.status(HttpStatus.CREATED).build()
    }
}
