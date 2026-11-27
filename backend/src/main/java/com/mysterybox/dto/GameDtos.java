package com.mysterybox.dto;

import com.mysterybox.dto.CaseDtos.EvidenceSummary;
import com.mysterybox.entity.Enums.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public final class GameDtos {
    private GameDtos() {}

    public record HintDto(int level, String content, int cost) {}

    /** NOTE: there is intentionally NO "correctAnswer" field here. */
    public record PuzzleDto(Long id, String title, String description, String instructions, PuzzleType puzzleType,
                            String puzzleData, int points, int orderNumber, boolean finalPuzzle, boolean solved,
                            boolean available, int attempts, int hintsTotal, List<HintDto> usedHints,
                            Integer nextHintCost) {}

    public record SubmitRequest(@NotBlank(message = "Answer is required") @Size(max = 500) String answer) {}

    public record SubmitResult(boolean correct, String message, int attemptNumber, int pointsAwarded, int score,
                               EvidenceSummary unlocked, boolean allSolved) {}

    public record HintResult(int level, String content, int cost, int hintsRemaining, int score) {}

    public record ProgressDto(Long id, Long caseId, String caseTitle, String coverImage, ProgressStatus status,
                              int score, int hintsUsed, LocalDateTime startedAt, LocalDateTime completedAt,
                              int solvedPuzzles, int totalPuzzles, boolean canAccuse) {}

    public record AccuseRequest(@NotNull(message = "Choose a suspect") Long suspectId,
                                @Size(max = 1000) String motive,
                                @Size(max = 4000) String explanation) {}

    public record AccuseResult(boolean correct, String accusedName, String culpritName, String trueMotive,
                               String fullExplanation, int accusationBonus, int completionBonus, int finalScore,
                               int puzzlesSolved, int totalPuzzles, int hintsUsed, int wrongAttempts, long minutes,
                               String rating) {}

    public record NoteRequest(@NotBlank(message = "Note cannot be empty") @Size(max = 5000) String content) {}

    public record NoteDto(Long id, Long caseId, String content, LocalDateTime createdAt, LocalDateTime updatedAt) {}

    public record LeaderboardEntry(int rank, String username, int totalScore, long casesSolved, int achievements) {}

    public record PublicStats(long cases, long investigators, long casesSolved) {}
}
