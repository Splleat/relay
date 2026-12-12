package me.splleat.relay.core.domain.channel

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import me.splleat.relay.core.domain.message.MessageRepository
import me.splleat.relay.core.domain.space.SpaceMemberRepository
import me.splleat.relay.core.domain.space.SpaceRepository
import me.splleat.relay.core.domain.user.UserRepository
import me.splleat.relay.core.fixture.*
import me.splleat.relay.core.support.RepositoryTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

@RepositoryTest
class ChannelMemberRepositoryTest {

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var spaceRepository: SpaceRepository

    @Autowired
    private lateinit var spaceMemberRepository: SpaceMemberRepository

    @Autowired
    private lateinit var channelRepository: ChannelRepository

    @Autowired
    private lateinit var channelMemberRepository: ChannelMemberRepository

    @Autowired
    private lateinit var messageRepository: MessageRepository
    
    @Test
    fun `한 번도 읽지 않은 채널에 메시지가 있으면 포함된다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (spaceId, channelId) = saveSpaceChannel()
        joinChannel(user, channelId)
        sendMessage(other, channelId)

        // when
        val result = channelMemberRepository.findUnreadSpaceIds(user)

        // then
        result shouldContainExactly listOf(spaceId)
    }

    @Test
    fun `읽은 뒤에 다른 사용자가 보낸 메시지가 있으면 포함된다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (spaceId, channelId) = saveSpaceChannel()
        val readMessageId = sendMessage(other, channelId)
        joinChannel(user, channelId, lastReadMessageId = readMessageId)
        sendMessage(other, channelId)

        // when
        val result = channelMemberRepository.findUnreadSpaceIds(user)

        // then
        result shouldContainExactly listOf(spaceId)
    }

    @Test
    fun `마지막 메시지까지 읽었으면 포함되지 않는다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (_, channelId) = saveSpaceChannel()
        sendMessage(other, channelId)
        val lastMessageId = sendMessage(other, channelId)
        joinChannel(user, channelId, lastReadMessageId = lastMessageId)

        // when
        val result = channelMemberRepository.findUnreadSpaceIds(user)

        // then
        result.shouldBeEmpty()
    }

    @Test
    fun `읽은 뒤의 메시지가 내가 보낸 메시지뿐이면 포함되지 않는다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (_, channelId) = saveSpaceChannel()
        val readMessageId = sendMessage(other, channelId)
        joinChannel(user, channelId, lastReadMessageId = readMessageId)
        sendMessage(user, channelId)

        // when
        val result = channelMemberRepository.findUnreadSpaceIds(user)

        // then
        result.shouldBeEmpty()
    }

    @Test
    fun `내가 속하지 않은 다른 채널에만 새 메시지가 있으면 포함되지 않는다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (_, myChannelId) = saveSpaceChannel()
        val (_, otherChannelId) = saveSpaceChannel()
        val readMessageId = sendMessage(other, myChannelId)
        joinChannel(user, myChannelId, lastReadMessageId = readMessageId)
        sendMessage(other, otherChannelId)

        // when
        val result = channelMemberRepository.findUnreadSpaceIds(user)

        // then
        result.shouldBeEmpty()
    }

    @Test
    fun `DM 채널에 안 읽은 메시지가 있어도 포함되지 않는다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val dmChannelId = channelRepository.saveDirectChannel().requireId()
        joinChannel(user, dmChannelId)
        sendMessage(other, dmChannelId)

        // when
        val result = channelMemberRepository.findUnreadSpaceIds(user)

        // then
        result.shouldBeEmpty()
    }

    @Test
    fun `같은 스페이스의 여러 채널에 안 읽은 메시지가 있어도 스페이스는 한 번만 포함된다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val spaceId = spaceRepository.saveSharedSpace().requireId()
        val firstChannelId = channelRepository.saveSpaceChannel(spaceId, "채널1").requireId()
        val secondChannelId = channelRepository.saveSpaceChannel(spaceId, "채널2").requireId()
        joinChannel(user, firstChannelId)
        joinChannel(user, secondChannelId)
        sendMessage(other, firstChannelId)
        sendMessage(other, secondChannelId)

        // when
        val result = channelMemberRepository.findUnreadSpaceIds(user)

        // then
        result shouldContainExactly listOf(spaceId)
    }

    @Test
    fun `여러 스페이스 중 안 읽은 메시지가 있는 스페이스만 포함된다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (unreadSpaceId, unreadChannelId) = saveSpaceChannel()
        val (_, readChannelId) = saveSpaceChannel()
        joinChannel(user, unreadChannelId)
        sendMessage(other, unreadChannelId)
        val lastMessageId = sendMessage(other, readChannelId)
        joinChannel(user, readChannelId, lastReadMessageId = lastMessageId)

        // when
        val result = channelMemberRepository.findUnreadSpaceIds(user)

        // then
        result shouldContainExactly listOf(unreadSpaceId)
    }

    @Test
    fun `스페이스 채널과 DM 중 안 읽은 메시지가 있는 채널만 조회한다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (_, unreadChannelId) = saveSpaceChannel()
        val (_, readChannelId) = saveSpaceChannel()
        val unreadDmChannelId = channelRepository.saveDirectChannel().requireId()
        joinChannel(user, unreadChannelId)
        joinChannel(user, unreadDmChannelId)
        sendMessage(other, unreadChannelId)
        sendMessage(other, unreadDmChannelId)
        val lastMessageId = sendMessage(other, readChannelId)
        joinChannel(user, readChannelId, lastReadMessageId = lastMessageId)

        // when
        val result = channelMemberRepository.findUnreadChannelIds(
            user,
            listOf(unreadChannelId, readChannelId, unreadDmChannelId),
        )

        // then
        result shouldContainExactlyInAnyOrder listOf(unreadChannelId, unreadDmChannelId)
    }

    @Test
    fun `조회 대상에 없는 채널은 안 읽은 메시지가 있어도 조회되지 않는다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (_, targetChannelId) = saveSpaceChannel()
        val (_, excludedChannelId) = saveSpaceChannel()
        joinChannel(user, targetChannelId)
        joinChannel(user, excludedChannelId)
        sendMessage(other, targetChannelId)
        sendMessage(other, excludedChannelId)

        // when
        val result = channelMemberRepository.findUnreadChannelIds(user, listOf(targetChannelId))

        // then
        result shouldContainExactly listOf(targetChannelId)
    }

    @Test
    fun `조회 대상 채널이 없으면 빈 목록을 반환한다`() {
        // given
        val user = userRepository.saveUser().requireId()
        val other = userRepository.saveUser().requireId()
        val (_, channelId) = saveSpaceChannel()
        joinChannel(user, channelId)
        sendMessage(other, channelId)

        // when
        val result = channelMemberRepository.findUnreadChannelIds(user, emptyList())

        // then
        result.shouldBeEmpty()
    }

    private fun saveSpaceChannel(): Pair<Long, Long> {
        val spaceId = spaceRepository.saveSharedSpace().requireId()
        val channelId = channelRepository.saveSpaceChannel(spaceId).requireId()
        return spaceId to channelId
    }

    private fun joinChannel(userId: Long, channelId: Long, lastReadMessageId: Long? = null) {
        val member = ChannelMember.create(userId, channelId)
        lastReadMessageId?.let(member::updateLastReadMessage)
        channelMemberRepository.save(member)
    }

    private fun sendMessage(userId: Long, channelId: Long): Long =
        messageRepository.saveMessage(userId, channelId).requireId()
}
