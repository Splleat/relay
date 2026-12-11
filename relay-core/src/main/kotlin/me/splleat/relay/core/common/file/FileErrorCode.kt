package me.splleat.relay.core.common.file

import me.splleat.relay.core.common.ErrorCode
import me.splleat.relay.core.common.ErrorType

enum class FileErrorCode(
    override val type: ErrorType,
    override val message: String,
) : ErrorCode {

    INVALID_SIZE(ErrorType.BAD_REQUEST, "파일 크기가 음수거나 너무 큽니다."),
    UNSUPPORTED_TYPE(ErrorType.BAD_REQUEST, "지원하지 않는 파일 형식입니다."),
    MISMATCH_KEY(ErrorType.BAD_REQUEST, "키가 일치하지 않습니다."),
    MISMATCH_SIZE(ErrorType.BAD_REQUEST, "파일 크기가 일치하지 않습니다."),
    NOT_FOUND(ErrorType.NOT_FOUND, "존재하지 않는 파일입니다.");

    override val code: String
        get() = "FILE_$name"
}
