package com.crypto.trader.controller;

import com.crypto.trader.entity.Achievement;
import com.crypto.trader.service.GamificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gamification")
@CrossOrigin(origins = "*")
public class GamificationController {

    @Autowired
    private GamificationService gamificationService;

    @GetMapping("/achievements/{userId}")
    public ResponseEntity<List<Achievement>> getUserAchievements(@PathVariable Long userId) {
        List<Achievement> achievements = gamificationService.getUserAchievements(userId);
        return ResponseEntity.ok(achievements);
    }

    @PostMapping("/achievements/check/{userId}")
    public ResponseEntity<?> checkAchievements(@PathVariable Long userId) {
        gamificationService.checkAndAwardAchievements(userId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Achievements checked"));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<Map<String, Object>>> getLeaderboard() {
        List<Map<String, Object>> leaderboard = gamificationService.getLeaderboard();
        return ResponseEntity.ok(leaderboard);
    }

    @GetMapping("/stats/{userId}")
    public ResponseEntity<Map<String, Object>> getGamificationStats(@PathVariable Long userId) {
        Map<String, Object> stats = gamificationService.getGamificationStats(userId);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/points/{userId}")
    public ResponseEntity<Integer> getUserTotalPoints(@PathVariable Long userId) {
        int points = gamificationService.getUserTotalPoints(userId);
        return ResponseEntity.ok(points);
    }
}