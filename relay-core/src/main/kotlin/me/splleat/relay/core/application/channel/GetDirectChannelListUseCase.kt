package me.splleat.relay.core.application.channel

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.channel.dto.DirectChannelListResult
import me.splleat.relay.core.domain.channel.ChannelService
import me.splleat.relay.core.domain.user.UserService
import org.springframework.transaction.annotation.Transactional

@UseCase
class GetDirectChannelListUseCase(
    private val userService: UserService,
    private val channelService: ChannelService,
) {
    @Transactional(readOnly = true)
    fun execute(userId: Long): DirectChannelListResult {
        val directChannels = channelService.getDmChannels(userId)

        val dmMap = directChannels.associateBy { it.otherUserId(userId) }
        val targetList = userService.getUsers(dmMap.keys.toList())

        return DirectChannelListResult.from(targetList, dmMap)
    }
}
