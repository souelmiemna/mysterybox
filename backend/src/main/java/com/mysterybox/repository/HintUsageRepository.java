package com.mysterybox.repository;

import com.mysterybox.entity.HintUsage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HintUsageRepository extends JpaRepository<HintUsage, Long> {
    List<HintUsage> findByCaseProgressId(Long progressId);
    boolean existsByCaseProgressIdAndHintId(Long progressId, Long hintId);
}
