package me.splleat.relay.core.domain.channel

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface ChannelMemberRepository : JpaRepository<ChannelMember, Long> {
    fun existsByUserIdAndChannelId(
        userId: Long,
        channelId: Long,
    ): Boolean

    @Query("""
        SELECT cm.userId
        FROM ChannelMember cm
        WHERE cm.channelId = :channelId
    """)
    fun findUserIdsByChannelId(channelId: Long): List<Long>

    fun findByUserIdAndChannelId(
        userId: Long,
        channelId: Long,
    ): ChannelMember?

    @Query("""
        SELECT DISTINCT c.spaceId
        FROM ChannelMember cm
        JOIN Channel c ON c.id = cm.channelId
        WHERE cm.userId = :userId
            AND c.spaceId IS NOT NULL
            AND EXISTS (
                SELECT 1
                FROM Message m
                WHERE m.channelId = cm.channelId
                    AND m.id > COALESCE(cm.lastReadMessageId, 0)
                    AND m.userId <> :userId
            )
    """)
    fun findUnreadSpaceIds(userId: Long): List<Long>

    @Query("""
        SELECT cm.channelId
        FROM ChannelMember cm
        WHERE cm.userId = :userId
            AND cm.channelId IN :channelIds
            AND EXISTS (
                SELECT 1
                FROM Message m
                WHERE m.channelId = cm.channelId
                    AND m.id > COALESCE(cm.lastReadMessageId, 0) 
                    AND m.userId <> :userId
            )
    """)
    fun findUnreadChannelIds(userId: Long, channelIds: List<Long>): List<Long>
}
