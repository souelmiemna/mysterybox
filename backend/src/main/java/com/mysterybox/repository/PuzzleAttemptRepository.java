package com.mysterybox.repository;

import com.mysterybox.entity.PuzzleAttempt;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PuzzleAttemptRepository extends JpaRepository<PuzzleAttempt, Long> {
    long countByCaseProgressIdAndPuzzleId(Long progressId, Long puzzleId);
    long countByCaseProgressIdAndCorrectFalse(Long progressId);
    long countByCaseProgressId(Long progressId);
    boolean existsByCaseProgressIdAndPuzzleIdAndCorrectTrue(Long progressId, Long puzzleId);

    /** IDs of the puzzles this progress has already solved. */
    @Query("select distinct a.puzzle.id from PuzzleAttempt a where a.caseProgress.id = :pid and a.correct = true")
    List<Long> findSolvedPuzzleIds(@Param("pid") Long progressId);

    @Query("select count(distinct a.puzzle.id) from PuzzleAttempt a where a.user.id = :uid and a.correct = true")
    long countSolvedPuzzlesByUser(@Param("uid") Long userId);
}
