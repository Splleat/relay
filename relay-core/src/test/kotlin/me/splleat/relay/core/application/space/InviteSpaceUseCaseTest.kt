package me.splleat.relay.core.application.space

import me.splleat.relay.core.application.space.dto.InviteSpaceCommand
import me.splleat.relay.core.common.BusinessException
import me.splleat.relay.core.domain.channel.ChannelMemberRepository
import me.splleat.relay.core.domain.channel.ChannelRepository
import me.splleat.relay.core.domain.space.Space
import me.splleat.relay.core.domain.space.SpaceErrorCode
import me.splleat.relay.core.domain.space.SpaceMember
import me.splleat.relay.core.domain.space.SpaceMemberErrorCode
import me.splleat.relay.core.domain.space.SpaceMemberRepository
import me.splleat.relay.core.domain.space.SpaceRepository
import me.splleat.relay.core.domain.space.SpaceRole
import me.splleat.relay.core.domain.user.UserRepository
import me.splleat.relay.core.fixture.saveChannelMember
import me.splleat.relay.core.fixture.saveSharedSpace
import me.splleat.relay.core.fixture.saveSpaceChannel
import me.splleat.relay.core.fixture.saveUser
import me.splleat.relay.core.support.IntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired

@IntegrationTest
class InviteSpaceUseCaseTest {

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
    private lateinit var useCase: InviteSpaceUseCase

    @Test
    fun `개인 스페이스에 초대하면 예외가 발생하고 멤버가 추가되지 않는다`() {
        // given
        val owner = userRepository.saveUser()
        val invitee = userRepository.saveUser()
        val personalSpace = spaceRepository.save(Space.createPersonal())

        spaceMemberRepository.save(SpaceMember.createOwner(owner.requireId(), personalSpace.requireId()))

        val command = InviteSpaceCommand(
            inviterId = owner.requireId(),
            spaceId = personalSpace.requireId(),
            inviteeEmail = invitee.email,
        )

        // when
        val exception = assertThrows<BusinessException> { useCase.execute(command) }

        // then
        assertThat(exception.errorCode)
            .isEqualTo(SpaceErrorCode.NOT_SHARED)
        assertThat(spaceMemberRepository.existsByUserIdAndSpaceId(invitee.requireId(), personalSpace.requireId()))
            .isFalse()
    }

    @Test
    fun `이미 스페이스에 참여 중인 사용자를 초대하면 예외가 발생한다`() {
        // given
        val owner = userRepository.saveUser()
        val member = userRepository.saveUser()
        val space = spaceRepository.saveSharedSpace()

        spaceMemberRepository.save(SpaceMember.createOwner(owner.requireId(), space.requireId()))
        spaceMemberRepository.save(SpaceMember.createMember(member.requireId(), space.requireId()))

        val command = InviteSpaceCommand(
            inviterId = owner.requireId(),
            spaceId = space.requireId(),
            inviteeEmail = member.email,
        )

        // when
        val exception = assertThrows<BusinessException> { useCase.execute(command) }

        // then
        assertThat(exception.errorCode)
            .isEqualTo(SpaceMemberErrorCode.ALREADY_JOINED)
        assertThat(spaceMemberRepository.count())
            .isEqualTo(2)
    }

    @Test
    fun `스페이스 소유자가 아닌 멤버가 초대하면 예외가 발생하고 멤버가 추가되지 않는다`() {
        // given
        val member = userRepository.saveUser()
        val invitee = userRepository.saveUser()
        val space = spaceRepository.saveSharedSpace()

        spaceMemberRepository.save(SpaceMember.createMember(member.requireId(), space.requireId()))

        val command = InviteSpaceCommand(
            inviterId = member.requireId(),
            spaceId = space.requireId(),
            inviteeEmail = invitee.email,
        )

        // when
        val exception = assertThrows<BusinessException> { useCase.execute(command) }

        // then
        assertThat(exception.errorCode)
            .isEqualTo(SpaceMemberErrorCode.FORBIDDEN)
        assertThat(spaceMemberRepository.existsByUserIdAndSpaceId(invitee.requireId(), space.requireId()))
            .isFalse()
    }

    @Test
    fun `초대된 사용자는 스페이스 멤버가 되고 스페이스의 모든 채널에 참여한다`() {
        // given
        val owner = userRepository.saveUser()
        val invitee = userRepository.saveUser()
        val space = spaceRepository.saveSharedSpace()
        val otherSpace = spaceRepository.saveSharedSpace()

        spaceMemberRepository.save(SpaceMember.createOwner(owner.requireId(), space.requireId()))

        val channel1 = channelRepository.saveSpaceChannel(space.requireId(), "채널1")
        val channel2 = channelRepository.saveSpaceChannel(space.requireId(), "채널2")
        val otherChannel = channelRepository.saveSpaceChannel(otherSpace.requireId(), "다른 스페이스 채널")

        channelMemberRepository.saveChannelMember(owner.requireId(), channel1.requireId())
        channelMemberRepository.saveChannelMember(owner.requireId(), channel2.requireId())

        val command = InviteSpaceCommand(
            inviterId = owner.requireId(),
            spaceId = space.requireId(),
            inviteeEmail = invitee.email,
        )

        // when
        useCase.execute(command)

        // then
        val inviteeSpaceMember = spaceMemberRepository.findByUserIdAndSpaceId(invitee.requireId(), space.requireId())
        assertThat(inviteeSpaceMember?.spaceRole)
            .isEqualTo(SpaceRole.MEMBER)

        assertThat(channelMemberRepository.existsByUserIdAndChannelId(invitee.requireId(), channel1.requireId()))
            .isTrue()
        assertThat(channelMemberRepository.existsByUserIdAndChannelId(invitee.requireId(), channel2.requireId()))
            .isTrue()
        assertThat(channelMemberRepository.existsByUserIdAndChannelId(invitee.requireId(), otherChannel.requireId()))
            .isFalse()
    }
}
