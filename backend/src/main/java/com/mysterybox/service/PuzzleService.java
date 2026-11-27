package com.mysterybox.service;

import com.mysterybox.dto.CaseDtos.EvidenceSummary;
import com.mysterybox.dto.GameDtos.*;
import com.mysterybox.entity.*;
import com.mysterybox.entity.Enums.ProgressStatus;
import com.mysterybox.exception.ApiException;
import com.mysterybox.repository.*;
import java.text.Normalizer;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Puzzle answers and hints. All validation and scoring happens here, on the server. */
@Service
@Transactional
public class PuzzleService {
    private final PuzzleRepository puzzles;
    private final HintRepository hints;
    private final HintUsageRepository hintUsages;
    private final CaseProgressRepository progresses;
    private final PuzzleAttemptRepository attempts;
    private final UnlockedEvidenceRepository unlocked;
    private final ScoringService scoring;

    public PuzzleService(PuzzleRepository puzzles, HintRepository hints, HintUsageRepository hintUsages,
                         CaseProgressRepository progresses, PuzzleAttemptRepository attempts,
                         UnlockedEvidenceRepository unlocked, ScoringService scoring) {
        this.puzzles = puzzles;
        this.hints = hints;
        this.hintUsages = hintUsages;
        this.progresses = progresses;
        this.attempts = attempts;
        this.unlocked = unlocked;
        this.scoring = scoring;
    }

    public SubmitResult submit(Long userId, Long puzzleId, String answer) {
        Puzzle puzzle = puzzles.findById(puzzleId).orElseThrow(() -> ApiException.notFound("Puzzle not found"));
        CaseProgress p = playableProgress(userId, puzzle);
        Set<Long> solved = new HashSet<>(attempts.findSolvedPuzzleIds(p.getId()));
        checkPlayable(puzzle, solved);

        int attemptNumber = (int) attempts.countByCaseProgressIdAndPuzzleId(p.getId(), puzzleId) + 1;
        boolean correct = matches(answer, puzzle.getCorrectAnswer());

        PuzzleAttempt attempt = new PuzzleAttempt();
        attempt.setUser(p.getUser());
        attempt.setPuzzle(puzzle);
        attempt.setCaseProgress(p);
        attempt.setSubmittedAnswer(answer);
        attempt.setCorrect(correct);
        attempt.setAttemptNumber(attemptNumber);
        attempts.save(attempt);

        if (!correct) {
            int change = scoring.apply(p, -scoring.props().getWrongAttemptPenalty());
            return new SubmitResult(false, "That is not it. Look at the evidence again, detective.",
                    attemptNumber, change, p.getScore(), null, false);
        }

        int points = puzzle.getPoints() + (attemptNumber == 1 ? scoring.props().getFirstAttemptBonus() : 0);
        scoring.apply(p, points);

        EvidenceSummary unlockedSummary = null;
        Evidence ev = puzzle.getUnlockedEvidence();
        if (ev != null && !unlocked.existsByCaseProgressIdAndEvidenceId(p.getId(), ev.getId())) {
            UnlockedEvidence u = new UnlockedEvidence();
            u.setUser(p.getUser());
            u.setEvidence(ev);
            u.setCaseProgress(p);
            unlocked.save(u);
            unlockedSummary = new EvidenceSummary(ev.getId(), ev.getTitle(), ev.getType());
        }

        solved.add(puzzleId);
        boolean allSolved = solved.size() >= puzzles.countByMysteryCaseId(puzzle.getMysteryCase().getId());
        String msg = unlockedSummary != null ? "Correct! New evidence added to your archive."
                : allSolved ? "Correct! You can now make your final accusation." : "Correct!";
        return new SubmitResult(true, msg, attemptNumber, points, p.getScore(), unlockedSummary, allSolved);
    }

    /** Buys the next hint of the puzzle (levels are given in order, each one only once). */
    public HintResult hint(Long userId, Long puzzleId) {
        Puzzle puzzle = puzzles.findById(puzzleId).orElseThrow(() -> ApiException.notFound("Puzzle not found"));
        CaseProgress p = playableProgress(userId, puzzle);
        checkPlayable(puzzle, new HashSet<>(attempts.findSolvedPuzzleIds(p.getId())));

        List<Hint> all = hints.findByPuzzleIdOrderByHintLevel(puzzleId);
        Hint next = all.stream().filter(h -> !hintUsages.existsByCaseProgressIdAndHintId(p.getId(), h.getId()))
                .findFirst().orElseThrow(() -> ApiException.badRequest("No more hints for this puzzle"));

        HintUsage usage = new HintUsage();
        usage.setCaseProgress(p);
        usage.setHint(next);
        hintUsages.save(usage);

        scoring.apply(p, -next.getPointsCost());
        p.setHintsUsed(p.getHintsUsed() + 1);
        progresses.save(p);

        int remaining = (int) all.stream().filter(h -> h.getHintLevel() > next.getHintLevel()).count();
        return new HintResult(next.getHintLevel(), next.getHintContent(), next.getPointsCost(), remaining, p.getScore());
    }

    // ---------------------------------------------------------------- helpers

    private CaseProgress playableProgress(Long userId, Puzzle puzzle) {
        CaseProgress p = progresses.findByUserIdAndMysteryCaseId(userId, puzzle.getMysteryCase().getId())
                .orElseThrow(() -> ApiException.forbidden("Start the investigation first"));
        if (p.getStatus() == ProgressStatus.COMPLETED) throw ApiException.badRequest("This case is already closed");
        return p;
    }

    private void checkPlayable(Puzzle puzzle, Set<Long> solved) {
        if (solved.contains(puzzle.getId())) throw ApiException.conflict("You already solved this puzzle");
        boolean available = puzzles.findByMysteryCaseIdOrderByOrderNumber(puzzle.getMysteryCase().getId()).stream()
                .filter(q -> q.getOrderNumber() < puzzle.getOrderNumber())
                .allMatch(q -> solved.contains(q.getId()));
        if (!available) throw ApiException.forbidden("Solve the previous puzzles first");
    }

    /** Several accepted answers can be written in the DB separated by "|". Case, spaces, accents and punctuation are ignored. */
    public static boolean matches(String submitted, String accepted) {
        if (submitted == null || accepted == null) return false;
        for (String option : accepted.split("\\|")) {
            boolean keepCommas = option.contains(",");
            String expected = normalize(option, keepCommas);
            if (!expected.isEmpty() && expected.equals(normalize(submitted, keepCommas))) return true;
        }
        return false;
    }

    static String normalize(String s, boolean keepCommas) {
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return n.replaceAll(keepCommas ? "[^a-z0-9,]" : "[^a-z0-9]", "");
    }
}
