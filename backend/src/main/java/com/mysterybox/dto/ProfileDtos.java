package com.mysterybox.dto;

import java.time.LocalDateTime;
import java.util.List;

public final class ProfileDtos {
    private ProfileDtos() {}

    public record AchievementDto(String code, String title, String description, boolean unlocked) {}

    public record HistoryItem(Long caseId, String caseTitle, String coverImage, String status, int score,
                              Boolean correct, LocalDateTime startedAt, LocalDateTime completedAt) {}

    public record ProfileDto(Long id, String username, String email, String role, LocalDateTime memberSince,
                             int totalScore, String badge, long casesCompleted, long casesInProgress,
                             long casesSolved, long puzzlesSolved, long favorites,
                             List<AchievementDto> achievements, List<HistoryItem> history) {}
}
