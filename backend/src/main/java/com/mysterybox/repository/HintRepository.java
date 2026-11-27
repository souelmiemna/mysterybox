package com.mysterybox.repository;

import com.mysterybox.entity.Hint;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HintRepository extends JpaRepository<Hint, Long> {
    List<Hint> findByPuzzleIdOrderByHintLevel(Long puzzleId);
}
