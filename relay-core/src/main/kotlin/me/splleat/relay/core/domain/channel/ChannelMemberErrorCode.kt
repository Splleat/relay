package me.splleat.relay.core.domain.channel

import me.splleat.relay.core.common.ErrorCode
import me.splleat.relay.core.common.ErrorType

enum class ChannelMemberErrorCode(
    override val type: ErrorType,
    override val message: String,
) : ErrorCode {
    ALREADY_JOINED(ErrorType.CONFLICT, "이미 채널에 소속되어 있습니다.")
    ;

    override val code: String
        get() = "CHANNEL_MEMBER_$name"
}
