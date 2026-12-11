package me.splleat.relay.core.domain.space

import io.mockk.bdd.given
import io.mockk.mockk
import me.splleat.relay.core.common.BusinessException
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.data.repository.findByIdOrNull

class SpaceServiceTest {
    private val repository = mockk<SpaceRepository>()
    private val service = SpaceService(repository)

    @Test
    fun `존재하지 않는 스페이스를 조회하면 예외가 발생한다`() {
        // given
        val id = 1L

        given { repository.findByIdOrNull(id) } returns null

        // when
        val exception = assertThrows<BusinessException> { service.getSpace(id) }

        // then
        assertThat(exception.errorCode)
            .isEqualTo(SpaceErrorCode.NOT_FOUND)
    }
}
