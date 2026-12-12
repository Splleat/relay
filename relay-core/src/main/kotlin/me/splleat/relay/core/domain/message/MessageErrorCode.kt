package me.splleat.relay.core.domain.message

import me.splleat.relay.core.common.ErrorCode
import me.splleat.relay.core.common.ErrorType

enum class MessageErrorCode(
    override val type: ErrorType,
    override val message: String,
) : ErrorCode {

    TOO_MANY_ATTACHMENTS(ErrorType.BAD_REQUEST, "첨부파일이 너무 많습니다."),
    EMPTY_MESSAGE(ErrorType.BAD_REQUEST, "본문과 첨부파일이 모두 존재하지 않습니다."),
    NOT_FOUND(ErrorType.NOT_FOUND, "존재하지 않는 메시지입니다.");

    override val code: String
        get() = "MESSAGE_$name"
}
