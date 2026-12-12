package me.splleat.relay.app.websocket

import io.kotest.matchers.shouldBe
import me.splleat.relay.core.application.message.dto.MessageResult
import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.channel.Channel
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.Instant

class MessageArrivedUserEventTest {

    private val channel = Channel.createSpaceChannel(10L, "일반")
    private val sender = UserProfile(
        id = 2L,
        name = "보낸 사람",
        email = "sender@test.com",
        imageUrl = null,
        statusMessage = null,
    )

    @Test
    fun `본문이 있으면 본문을 그대로 담는다`() {
        val event = MessageArrivedUserEvent.from(channel, sender, createMessage("안녕하세요"))

        event.content shouldBe "안녕하세요"
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "  ", "\n"])
    fun `첨부파일만 있어 본문이 비어 있으면 안내 문구를 담는다`(content: String) {
        val event = MessageArrivedUserEvent.from(channel, sender, createMessage(content))

        event.content shouldBe "파일을 전송했습니다"
    }

    private fun createMessage(content: String) =
        MessageResult(
            messageId = 1L,
            channelId = 100L,
            senderId = sender.id,
            content = content,
            attachments = emptyList(),
            createdAt = Instant.parse("2026-12-12T00:00:00Z"),
        )
}
