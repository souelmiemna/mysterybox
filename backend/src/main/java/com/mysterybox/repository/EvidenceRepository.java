package com.mysterybox.repository;

import com.mysterybox.entity.Evidence;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvidenceRepository extends JpaRepository<Evidence, Long> {
    List<Evidence> findByMysteryCaseIdOrderById(Long caseId);
    List<Evidence> findByMysteryCaseIdAndInitialTrueOrderById(Long caseId);
}
