package me.splleat.relay.core.application.channel

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.channel.dto.DirectChannelListResult
import me.splleat.relay.core.application.support.UserProfileReader
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.channel.ChannelService
import org.springframework.transaction.annotation.Transactional

@UseCase
class GetDirectChannelListUseCase(
    private val channelService: ChannelService,
    private val channelMemberService: ChannelMemberService,
    private val userProfileReader: UserProfileReader
) {
    @Transactional(readOnly = true)
    fun execute(userId: Long): DirectChannelListResult {
        val directChannels = channelService.getDmChannels(userId)

        val dmMap = directChannels.associateBy { it.otherUserId(userId) }
        val targetProfiles = userProfileReader.getProfiles(dmMap.keys.toList())
        val unreadChannelIds = channelMemberService.getUnreadChannelIds(userId, directChannels.map { it.channelId }).toSet()

        return DirectChannelListResult.from(targetProfiles, dmMap, unreadChannelIds)
    }
}
