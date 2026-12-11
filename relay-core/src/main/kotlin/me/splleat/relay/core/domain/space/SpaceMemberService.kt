package me.splleat.relay.core.domain.space

import me.splleat.relay.core.common.BusinessException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SpaceMemberService(
    private val repository: SpaceMemberRepository
) {

    @Transactional
    fun register(spaceMember: SpaceMember): SpaceMember {
        if (repository.existsByUserIdAndSpaceId(spaceMember.userId, spaceMember.spaceId)) {
            throw BusinessException(SpaceMemberErrorCode.ALREADY_JOINED)
        }

        return repository.save(spaceMember)
    }

    @Transactional(readOnly = true)
    fun getAllSpaceIdByUser(userId: Long): List<Long> {
        return repository.findAllSpaceIdByUserId(userId)
    }

    @Transactional(readOnly = true)
    fun getSpaceMember(userId: Long, spaceId: Long): SpaceMember {
        return repository.findByUserIdAndSpaceId(userId, spaceId)
            ?: throw BusinessException(SpaceMemberErrorCode.NOT_FOUND)
    }

    @Transactional(readOnly = true)
    fun getAllUserIds(spaceId: Long): List<Long> {
        return repository.findAllUserIdsBySpaceId(spaceId)
    }

    @Transactional(readOnly = true)
    fun getAllMembers(spaceId: Long): List<SpaceMember> {
        return repository.findAllBySpaceId(spaceId)
    }

    @Transactional(readOnly = true)
    fun validateSharedSpace(userId: Long, targetId: Long) {
        if (!repository.existsSharedSpace(userId, targetId)) {
            throw BusinessException(SpaceMemberErrorCode.NOT_SHARED_MEMBER)
        }
    }

    @Transactional(readOnly = true)
    fun validateSpaceMember(userId: Long, spaceId: Long) {
        if (!repository.existsByUserIdAndSpaceId(userId, spaceId)) {
            throw BusinessException(SpaceMemberErrorCode.NOT_FOUND)
        }
    }
}
