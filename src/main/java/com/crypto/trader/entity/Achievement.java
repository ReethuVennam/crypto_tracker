package com.crypto.trader.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "achievements")
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "achievement_type", nullable = false)
    private String achievementType; // "FIRST_TRADE", "BIG_WINNER", "CONSISTENT_TRADER", etc.

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "badge_icon")
    private String badgeIcon; // Emoji or icon identifier

    @Column(name = "unlocked_at")
    private LocalDateTime unlockedAt;

    @Column(name = "points")
    private Integer points = 0;

    // Constructors
    public Achievement() {}

    public Achievement(Long userId, String achievementType, String title, String description, String badgeIcon) {
        this.userId = userId;
        this.achievementType = achievementType;
        this.title = title;
        this.description = description;
        this.badgeIcon = badgeIcon;
        this.unlockedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getAchievementType() {
        return achievementType;
    }

    public void setAchievementType(String achievementType) {
        this.achievementType = achievementType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBadgeIcon() {
        return badgeIcon;
    }

    public void setBadgeIcon(String badgeIcon) {
        this.badgeIcon = badgeIcon;
    }

    public LocalDateTime getUnlockedAt() {
        return unlockedAt;
    }

    public void setUnlockedAt(LocalDateTime unlockedAt) {
        this.unlockedAt = unlockedAt;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return "Achievement{" +
                "id=" + id +
                ", userId=" + userId +
                ", achievementType='" + achievementType + '\'' +
                ", title='" + title + '\'' +
                ", badgeIcon='" + badgeIcon + '\'' +
                ", unlockedAt=" + unlockedAt +
                ", points=" + points +
                '}';
    }
}