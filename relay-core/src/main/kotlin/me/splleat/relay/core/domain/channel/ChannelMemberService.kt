package me.splleat.relay.core.domain.channel

import me.splleat.relay.core.common.BusinessException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ChannelMemberService(
    private val repository: ChannelMemberRepository
) {

    @Transactional
    fun register(channelMember: ChannelMember): ChannelMember {
        if (repository.existsByUserIdAndChannelId(channelMember.userId, channelMember.channelId)) {
            throw BusinessException(ChannelMemberErrorCode.ALREADY_JOINED)
        }

        return repository.save(channelMember)
    }

    @Transactional
    fun registerMembers(channelMembers: List<ChannelMember>) {
        repository.saveAll(channelMembers)
    }

    @Transactional(readOnly = true)
    fun validateChannelMember(userId: Long, channelId: Long) {
        if (!repository.existsByUserIdAndChannelId(userId, channelId)) {
            throw BusinessException(ChannelErrorCode.NOT_FOUND)
        }
    }

    @Transactional(readOnly = true)
    fun getChannelMemberUserIds(channelId: Long): List<Long> {
        return repository.findUserIdsByChannelId(channelId)
    }

    @Transactional(readOnly = true)
    fun isChannelMember(userId: Long, channelId: Long): Boolean {
        return repository.existsByUserIdAndChannelId(userId, channelId)
    }

    @Transactional(readOnly = true)
    fun getChannelMember(userId: Long, channelId: Long): ChannelMember {
        return repository.findByUserIdAndChannelId(userId, channelId)
            ?: throw BusinessException(ChannelErrorCode.NOT_FOUND)
    }

    @Transactional(readOnly = true)
    fun getUnreadSpaceIds(userId: Long): List<Long> {
        return repository.findUnreadSpaceIds(userId)
    }

    @Transactional(readOnly = true)
    fun getUnreadChannelIds(userId: Long, channelIds: List<Long>) =
        repository.findUnreadChannelIds(userId, channelIds)
}
