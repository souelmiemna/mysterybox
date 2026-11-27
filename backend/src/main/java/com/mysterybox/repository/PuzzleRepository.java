package com.mysterybox.repository;

import com.mysterybox.entity.Puzzle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PuzzleRepository extends JpaRepository<Puzzle, Long> {
    List<Puzzle> findByMysteryCaseIdOrderByOrderNumber(Long caseId);
    long countByMysteryCaseId(Long caseId);
}
