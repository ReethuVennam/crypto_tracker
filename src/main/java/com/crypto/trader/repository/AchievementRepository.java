package com.crypto.trader.repository;

import com.crypto.trader.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {

    List<Achievement> findByUserId(Long userId);

    boolean existsByUserIdAndAchievementType(Long userId, String achievementType);

    List<Achievement> findAllByOrderByPointsDesc();
}