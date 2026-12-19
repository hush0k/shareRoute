package com.hush0k.shareRoute.notification.internal.repository;

import com.hush0k.shareRoute.common.event.UserNotificationEvent.Type;
import com.hush0k.shareRoute.notification.internal.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findAllByRecipientId(UUID recipientId, Pageable pageable);

    Page<Notification> findAllByRecipientIdAndReadFalse(UUID recipientId, Pageable pageable);

    Page<Notification> findAllByRecipientIdAndTypeIn(UUID recipientId, Collection<Type> types, Pageable pageable);

    Page<Notification> findAllByRecipientIdAndTypeInAndReadFalse(UUID recipientId, Collection<Type> types, Pageable pageable);

    /** Rows of {type, total, unread}. */
    @Query("select n.type, count(n), sum(case when n.read = false then 1 else 0 end) from Notification n " +
            "where n.recipientId = :recipientId group by n.type")
    List<Object[]> countsByType(@Param("recipientId") UUID recipientId);

    long countByRecipientIdAndReadFalse(UUID recipientId);

    Optional<Notification> findByIdAndRecipientId(UUID id, UUID recipientId);

    /** Used to not notify twice about the same like after like/unlike/like. */
    @Query("select count(n) > 0 from Notification n where n.recipientId = :recipientId and n.actorId = :actorId " +
            "and n.type = :type and n.targetId = :targetId and n.refId = :refId")
    boolean existsLike(@Param("recipientId") UUID recipientId, @Param("actorId") UUID actorId,
                       @Param("type") Type type, @Param("targetId") UUID targetId, @Param("refId") UUID refId);

    @Query("select count(n) > 0 from Notification n where n.recipientId = :recipientId and n.actorId = :actorId " +
            "and n.type = :type and n.targetId = :targetId and n.refId is null")
    boolean existsLikeWithoutRef(@Param("recipientId") UUID recipientId, @Param("actorId") UUID actorId,
                                 @Param("type") Type type, @Param("targetId") UUID targetId);

    @Modifying
    @Query("update Notification n set n.read = true where n.recipientId = :recipientId and n.read = false")
    int markAllRead(@Param("recipientId") UUID recipientId);

    @Modifying
    @Query("update Notification n set n.read = true where n.recipientId = :recipientId and n.read = false and n.id in :ids")
    int markRead(@Param("recipientId") UUID recipientId, @Param("ids") Collection<UUID> ids);
}
