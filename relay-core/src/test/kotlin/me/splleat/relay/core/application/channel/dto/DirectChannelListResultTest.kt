package me.splleat.relay.core.application.channel.dto

import io.kotest.matchers.collections.shouldContainExactly
import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.channel.DirectChannel
import org.junit.jupiter.api.Test

class DirectChannelListResultTest {

    @Test
    fun `안 읽은 채널 ID에 해당하는 DM만 hasUnread가 true이다`() {
        // given
        val userId = 1L
        val profiles = listOf(createProfile(2L), createProfile(3L))
        val dmMap = mapOf(
            2L to DirectChannel.create(channelId = 100L, userId = userId, targetId = 2L),
            3L to DirectChannel.create(channelId = 101L, userId = userId, targetId = 3L),
        )

        // when
        val result = DirectChannelListResult.from(profiles, dmMap, unreadChannelIds = setOf(100L))

        // then
        result.directChannelResults.map { it.channelId to it.hasUnread } shouldContainExactly
            listOf(100L to true, 101L to false)
    }

    private fun createProfile(id: Long) =
        UserProfile(id = id, name = "상대$id", email = "user$id@test.com", imageUrl = null, statusMessage = null)
}
