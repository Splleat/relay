package me.splleat.relay.app.rest.user

import jakarta.validation.Valid
import me.splleat.relay.app.rest.createLocation
import me.splleat.relay.app.rest.user.dto.SignUpRequest
import me.splleat.relay.app.rest.user.dto.PresignProfileImageRequest
import me.splleat.relay.app.rest.user.dto.PresignProfileImageResponse
import me.splleat.relay.app.rest.user.dto.UpdateProfileImageRequest
import me.splleat.relay.app.rest.user.dto.UserResponse
import me.splleat.relay.core.application.user.GetMyProfileUseCase
import me.splleat.relay.core.application.user.SignUpUseCase
import me.splleat.relay.core.application.user.PresignProfileImageUseCase
import me.splleat.relay.core.application.user.UpdateProfileImageUseCase
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class UserController(
    private val signUpUseCase: SignUpUseCase,
    private val getMyProfileUseCase: GetMyProfileUseCase,
    private val presignProfileImageUseCase: PresignProfileImageUseCase,
    private val updateProfileImageUseCase: UpdateProfileImageUseCase
) {

    @PostMapping("/users")
    fun signUp(@Valid @RequestBody request: SignUpRequest): ResponseEntity<Unit> {
        val userId = signUpUseCase.execute(request.toCommand())
        val location = createLocation(userId)

        return ResponseEntity.created(location)
            .build()
    }

    @PostMapping("/users/me/profile-image/upload-url")
    fun presignProfileImage(
        @Valid @RequestBody request: PresignProfileImageRequest,
        @AuthenticationPrincipal userId: Long,
    ): ResponseEntity<PresignProfileImageResponse> {
        val result = presignProfileImageUseCase.execute(request.toCommand(userId))

        return ResponseEntity.ok(PresignProfileImageResponse.from(result))
    }

    @PatchMapping("/users/me/profile-image")
    fun updateProfileImage(
        @Valid @RequestBody request: UpdateProfileImageRequest,
        @AuthenticationPrincipal userId: Long
    ): ResponseEntity<Void> {
        updateProfileImageUseCase.execute(request.toCommand(userId))

        return ResponseEntity.noContent().build()
    }

    @GetMapping("/users/me")
    fun getMyProfile(@AuthenticationPrincipal userId: Long): ResponseEntity<UserResponse> {
        val user = getMyProfileUseCase.execute(userId)

        return ResponseEntity.ok(UserResponse.from(user))
    }
}
