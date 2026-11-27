package com.mysterybox.repository;

import com.mysterybox.entity.CaseProgress;
import com.mysterybox.entity.Enums.ProgressStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseProgressRepository extends JpaRepository<CaseProgress, Long> {
    Optional<CaseProgress> findByUserIdAndMysteryCaseId(Long userId, Long caseId);
    List<CaseProgress> findByUserIdOrderByStartedAtDesc(Long userId);
    long countByUserIdAndStatus(Long userId, ProgressStatus status);
    long countByStatus(ProgressStatus status);
}
