package me.splleat.relay.core.domain.channel

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ChannelMemberTest {

    @Test
    fun `처음 읽음 처리하면 lastReadMessageId가 messageId가 된다`() {
        // given
        val member = ChannelMember.create(1L, 1L)

        // when
        member.updateLastReadMessage(10L)

        // then
        assertThat(member.lastReadMessageId)
            .isEqualTo(10L)
    }

    @Test
    fun `더 큰 messageId로 읽음 처리하면 lastReadMessageId가 갱신된다`() {
        // given
        val member = ChannelMember.create(1L, 1L)
        member.updateLastReadMessage(10L)

        // when
        member.updateLastReadMessage(20L)

        // then
        assertThat(member.lastReadMessageId)
            .isEqualTo(20L)
    }

    @Test
    fun `더 작은 messageId로 읽음 처리해도 lastReadMessageId가 뒤로 가지 않는다`() {
        // given
        val member = ChannelMember.create(1L, 1L)
        member.updateLastReadMessage(20L)

        // when
        member.updateLastReadMessage(10L)

        // then
        assertThat(member.lastReadMessageId)
            .isEqualTo(20L)
    }

    @Test
    fun `읽음 위치가 앞으로 가면 true를 반환한다`() {
        // given
        val member = ChannelMember.create(1L, 1L)

        // when
        val firstRead = member.updateLastReadMessage(10L)
        val nextRead = member.updateLastReadMessage(20L)

        // then
        assertThat(firstRead).isTrue()
        assertThat(nextRead).isTrue()
    }

    @Test
    fun `이미 읽은 messageId로 다시 읽음 처리하면 false를 반환한다`() {
        // given
        val member = ChannelMember.create(1L, 1L)
        member.updateLastReadMessage(20L)

        // when
        val changed = member.updateLastReadMessage(20L)

        // then
        assertThat(changed).isFalse()
    }

    @Test
    fun `더 작은 messageId로 읽음 처리하면 false를 반환한다`() {
        // given
        val member = ChannelMember.create(1L, 1L)
        member.updateLastReadMessage(20L)

        // when
        val changed = member.updateLastReadMessage(10L)

        // then
        assertThat(changed).isFalse()
    }
}
