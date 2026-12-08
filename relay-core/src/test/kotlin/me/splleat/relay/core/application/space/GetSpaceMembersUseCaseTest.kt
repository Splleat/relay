package me.splleat.relay.core.application.space

import me.splleat.relay.core.application.space.dto.SpaceMemberResult
import me.splleat.relay.core.common.BusinessException
import me.splleat.relay.core.domain.space.SpaceMember
import me.splleat.relay.core.domain.space.SpaceMemberErrorCode
import me.splleat.relay.core.domain.space.SpaceMemberRepository
import me.splleat.relay.core.domain.space.SpaceRepository
import me.splleat.relay.core.domain.space.SpaceRole
import me.splleat.relay.core.domain.user.UserRepository
import me.splleat.relay.core.fixture.saveSharedSpace
import me.splleat.relay.core.fixture.saveUser
import me.splleat.relay.core.support.IntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired

@IntegrationTest
class GetSpaceMembersUseCaseTest {

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var spaceRepository: SpaceRepository

    @Autowired
    private lateinit var spaceMemberRepository: SpaceMemberRepository

    @Autowired
    private lateinit var useCase: GetSpaceMembersUseCase

    @Test
    fun `스페이스에 참여하지 않은 사용자가 멤버 목록을 조회하면 예외가 발생한다`() {
        // given
        val owner = userRepository.saveUser()
        val outsider = userRepository.saveUser()
        val space = spaceRepository.saveSharedSpace()

        spaceMemberRepository.save(SpaceMember.createOwner(owner.requireId(), space.requireId()))

        // when
        val exception = assertThrows<BusinessException> {
            useCase.execute(outsider.requireId(), space.requireId())
        }

        // then
        assertThat(exception.errorCode)
            .isEqualTo(SpaceMemberErrorCode.NOT_FOUND)
    }

    @Test
    fun `스페이스 멤버 목록을 조회하면 해당 스페이스 멤버의 이름과 역할을 반환한다`() {
        // given
        val owner = userRepository.saveUser(name = "소유자")
        val member = userRepository.saveUser(name = "멤버")
        val otherSpaceMember = userRepository.saveUser(name = "다른 스페이스 멤버")
        val space = spaceRepository.saveSharedSpace()
        val otherSpace = spaceRepository.saveSharedSpace()

        spaceMemberRepository.save(SpaceMember.createOwner(owner.requireId(), space.requireId()))
        spaceMemberRepository.save(SpaceMember.createMember(member.requireId(), space.requireId()))
        spaceMemberRepository.save(SpaceMember.createOwner(otherSpaceMember.requireId(), otherSpace.requireId()))

        // when
        val result = useCase.execute(member.requireId(), space.requireId())

        // then
        assertThat(result.members)
            .containsExactlyInAnyOrder(
                SpaceMemberResult(owner.requireId(), "소유자", null, SpaceRole.OWNER),
                SpaceMemberResult(member.requireId(), "멤버", null, SpaceRole.MEMBER),
            )
    }
}
