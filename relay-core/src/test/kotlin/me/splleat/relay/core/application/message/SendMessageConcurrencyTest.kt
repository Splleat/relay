package me.splleat.relay.core.application.message

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import me.splleat.relay.core.application.message.dto.SendMessageCommand
import me.splleat.relay.core.domain.channel.ChannelMemberRepository
import me.splleat.relay.core.domain.channel.ChannelRepository
import me.splleat.relay.core.domain.message.MessageRepository
import me.splleat.relay.core.domain.user.UserRepository
import me.splleat.relay.core.fixture.saveChannelMember
import me.splleat.relay.core.fixture.saveDirectChannel
import me.splleat.relay.core.fixture.saveUser
import me.splleat.relay.core.support.IntegrationTest
import org.junit.jupiter.api.RepeatedTest
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors

@IntegrationTest
class SendMessageConcurrencyTest {

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var channelRepository: ChannelRepository

    @Autowired
    private lateinit var channelMemberRepository: ChannelMemberRepository

    @Autowired
    private lateinit var messageRepository: MessageRepository

    @Autowired
    private lateinit var useCase: SendMessageUseCase

    @RepeatedTest(20)
    fun `같은 키로 동시에 보내면 하나만 저장되고, 모든 요청이 같은 메시지를 받는다`() {
        // given
        val user = userRepository.saveUser()
        val channel = channelRepository.saveDirectChannel()
        channelMemberRepository.saveChannelMember(user.requireId(), channel.requireId())

        val command = SendMessageCommand(
            user.requireId(),
            channel.requireId(),
            "테스트 메시지",
            UUID.randomUUID(),
            emptyList()
        )

        // when
        val results = executeConcurrently(THREAD_COUNT) { useCase.execute(command) }

        // then
        messageRepository.count() shouldBe 1

        results.count { it.isCreated } shouldBe 1
        results.distinctBy { it.message.messageId } shouldHaveSize 1
    }

    private fun <T> executeConcurrently(count: Int, action: () -> T): List<T> {
        val barrier = CyclicBarrier(count)

        return Executors.newFixedThreadPool(count).use { executor ->
            val tasks = List(count) {
                Callable {
                    barrier.await()
                    action()
                }
            }

            executor.invokeAll(tasks).map { it.get() }
        }
    }

    companion object {
        private const val THREAD_COUNT = 16
    }
}
