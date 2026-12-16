package com.hush0k.shareRoute.gamefication.internal.achievement.repository;

import com.hush0k.shareRoute.gamefication.internal.achievement.domain.UserAchievement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, UUID> {
    Optional<UserAchievement> findByUserIdAndAchievementId(UUID userId, UUID achievementId);
    java.util.List<UserAchievement> findAllByUserIdAndAchievementIdIn(UUID userId, java.util.Collection<UUID> achievementIds);

    @org.springframework.data.jpa.repository.Query("select u from UserAchievement u join fetch u.achievement where u.userId = :userId and u.isAchieved = true and u.seen = false order by u.achievedAt")
    java.util.List<UserAchievement> findUnseen(@org.springframework.data.repository.query.Param("userId") UUID userId);

    Page<UserAchievement> findAllByUserId(UUID userId, Pageable pageable);
}
