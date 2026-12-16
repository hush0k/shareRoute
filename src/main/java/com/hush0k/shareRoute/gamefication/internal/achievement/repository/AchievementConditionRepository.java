package com.hush0k.shareRoute.gamefication.internal.achievement.repository;

import com.hush0k.shareRoute.gamefication.internal.achievement.domain.AchievementCondition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AchievementConditionRepository extends JpaRepository<AchievementCondition, UUID> {
    @org.springframework.data.jpa.repository.Query("select c from AchievementCondition c join fetch c.achievement where c.conditionType = :type")
    java.util.List<AchievementCondition> findAllByType(@org.springframework.data.repository.query.Param("type") com.hush0k.shareRoute.gamefication.internal.achievement.enums.ConditionType type);

    Optional<AchievementCondition> findByAchievementId(UUID achievementId);
}
