package com.mysterybox.dto;

import com.mysterybox.entity.Enums.*;
import jakarta.validation.constraints.*;
import java.util.List;

public final class CaseDtos {
    private CaseDtos() {}

    public record CaseSummary(Long id, String title, String description, Category category, Difficulty difficulty,
                              int estimatedDuration, String location, String coverImage, CaseStatus status,
                              String progressStatus, boolean favorite, int puzzleCount, int suspectCount) {}

    public record SuspectSummary(Long id, String name, Integer age, String occupation, String imageUrl) {}

    public record EvidenceSummary(Long id, String title, EvidenceType type) {}

    public record CaseDetail(Long id, String title, String description, String story, String background,
                             String objectives, Category category, Difficulty difficulty, int estimatedDuration,
                             String location, String incidentDate, String coverImage, CaseStatus status,
                             List<SuspectSummary> suspects, List<EvidenceSummary> initialEvidence,
                             int puzzleCount, boolean favorite, String progressStatus) {}

    /** Used by administrators to create / update a case. */
    public record CaseRequest(
            @NotBlank(message = "Title is required") @Size(max = 150) String title,
            @NotBlank(message = "Description is required") @Size(max = 600) String description,
            String story, String background, String objectives,
            @NotNull(message = "Category is required") Category category,
            @NotNull(message = "Difficulty is required") Difficulty difficulty,
            @Min(value = 1, message = "Duration must be at least 1 minute") int estimatedDuration,
            String location, String incidentDate, String coverImage, CaseStatus status) {}

    // ----- Investigation room (only for users who started the case) -----

    public record SuspectDto(Long id, String name, Integer age, String occupation, String description,
                             String motive, String alibi, String relationship, String imageUrl) {}

    /** content is null while the evidence is locked. */
    public record EvidenceDto(Long id, String title, EvidenceType type, String content, String filePath,
                              Long suspectId, boolean locked) {}
}
