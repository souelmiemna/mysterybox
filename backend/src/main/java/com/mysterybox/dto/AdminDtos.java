package com.mysterybox.dto;

import com.mysterybox.entity.Enums.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public final class AdminDtos {
    private AdminDtos() {}

    public record AdminStats(long users, long cases, long publishedCases, long puzzles, long investigationsStarted,
                             long investigationsCompleted) {}

    public record AdminUser(Long id, String username, String email, String role, int totalScore,
                            LocalDateTime createdAt) {}

    public record RoleRequest(@NotNull Role role) {}

    public record AdminCaseRow(Long id, String title, Category category, Difficulty difficulty, CaseStatus status,
                               int suspects, int evidence, int puzzles, LocalDateTime createdAt) {}

    // ---- requests ----
    public record SuspectRequest(@NotBlank(message = "Name is required") @Size(max = 120) String name,
                                 Integer age, @Size(max = 120) String occupation, String description,
                                 String motive, String alibi, @Size(max = 255) String relationship,
                                 @Size(max = 255) String imageUrl) {}

    public record EvidenceRequest(@NotBlank(message = "Title is required") @Size(max = 150) String title,
                                  String content, @NotNull(message = "Type is required") EvidenceType type,
                                  @Size(max = 255) String filePath, boolean initial, Long suspectId) {}

    public record PuzzleRequest(@NotBlank(message = "Title is required") @Size(max = 150) String title,
                                String description, String instructions,
                                @NotNull(message = "Type is required") PuzzleType puzzleType, String puzzleData,
                                @NotBlank(message = "Correct answer is required") @Size(max = 255) String correctAnswer,
                                @Min(value = 0, message = "Points cannot be negative") int points,
                                @Min(value = 1, message = "Order must be at least 1") int orderNumber,
                                Long unlockedEvidenceId, boolean finalPuzzle) {}

    public record HintRequest(@Min(value = 1, message = "Level must be 1-3") @Max(value = 3, message = "Level must be 1-3") int hintLevel,
                              @NotBlank(message = "Hint text is required") String hintContent,
                              @Min(value = 0) int pointsCost) {}

    public record SolutionRequest(@NotNull(message = "Choose the culprit") Long culpritSuspectId,
                                  String trueMotive, String fullExplanation) {}

    // ---- full views (admin sees the private fields) ----
    public record AdminHint(Long id, int hintLevel, String hintContent, int pointsCost) {}

    public record AdminPuzzle(Long id, String title, String description, String instructions, PuzzleType puzzleType,
                              String puzzleData, String correctAnswer, int points, int orderNumber,
                              Long unlockedEvidenceId, boolean finalPuzzle, List<AdminHint> hints) {}

    public record AdminEvidence(Long id, String title, String content, EvidenceType type, String filePath,
                                boolean initial, Long suspectId) {}

    public record AdminSolution(Long culpritSuspectId, String trueMotive, String fullExplanation) {}

    public record AdminCaseDetail(CaseDtos.CaseDetail info, List<CaseDtos.SuspectDto> suspects,
                                  List<AdminEvidence> evidence, List<AdminPuzzle> puzzles, AdminSolution solution) {}
}
