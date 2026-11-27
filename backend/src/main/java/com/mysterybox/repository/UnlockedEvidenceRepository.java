package com.mysterybox.repository;

import com.mysterybox.entity.UnlockedEvidence;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UnlockedEvidenceRepository extends JpaRepository<UnlockedEvidence, Long> {
    boolean existsByCaseProgressIdAndEvidenceId(Long progressId, Long evidenceId);

    @Query("select u.evidence.id from UnlockedEvidence u where u.caseProgress.id = :pid")
    List<Long> findEvidenceIdsByProgress(@Param("pid") Long progressId);
}
