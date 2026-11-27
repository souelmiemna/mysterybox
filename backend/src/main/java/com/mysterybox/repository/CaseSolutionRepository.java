package com.mysterybox.repository;

import com.mysterybox.entity.CaseSolution;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseSolutionRepository extends JpaRepository<CaseSolution, Long> {
    Optional<CaseSolution> findByMysteryCaseId(Long caseId);
}
