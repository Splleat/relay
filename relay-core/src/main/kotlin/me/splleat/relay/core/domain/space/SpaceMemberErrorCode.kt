package me.splleat.relay.core.domain.space

import me.splleat.relay.core.common.ErrorCode
import me.splleat.relay.core.common.ErrorType

enum class SpaceMemberErrorCode(
    override val type: ErrorType,
    override val message: String,
) : ErrorCode {

    NOT_SHARED_MEMBER(ErrorType.BAD_REQUEST, "같은 스페이스에 속하지 않은 사용자입니다."),
    FORBIDDEN(ErrorType.FORBIDDEN, "접근 권한이 없습니다."),
    NOT_FOUND(ErrorType.NOT_FOUND, "해당 스페이스 사용자가 아닙니다."),
    ALREADY_JOINED(ErrorType.CONFLICT, "이미 스페이스에 참여 중인 사용자입니다.");

    override val code: String
        get() = "SPACE_MEMBER_$name"
}
