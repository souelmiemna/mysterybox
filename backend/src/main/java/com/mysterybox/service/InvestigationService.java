package com.mysterybox.service;

import com.mysterybox.dto.CaseDtos.*;
import com.mysterybox.dto.GameDtos.*;
import com.mysterybox.entity.*;
import com.mysterybox.entity.Enums.*;
import com.mysterybox.exception.ApiException;
import com.mysterybox.repository.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Everything a player does inside a case: start, read suspects/evidence/puzzles, accuse. */
@Service
@Transactional
public class InvestigationService {
    private final CaseService caseService;
    private final ScoringService scoring;
    private final MysteryCaseRepository cases;
    private final UserRepository users;
    private final SuspectRepository suspects;
    private final EvidenceRepository evidence;
    private final PuzzleRepository puzzles;
    private final HintRepository hints;
    private final HintUsageRepository hintUsages;
    private final CaseProgressRepository progresses;
    private final PuzzleAttemptRepository attempts;
    private final UnlockedEvidenceRepository unlocked;
    private final CaseSolutionRepository solutions;
    private final AccusationRepository accusations;

    public InvestigationService(CaseService caseService, ScoringService scoring, MysteryCaseRepository cases,
                                UserRepository users, SuspectRepository suspects, EvidenceRepository evidence,
                                PuzzleRepository puzzles, HintRepository hints, HintUsageRepository hintUsages,
                                CaseProgressRepository progresses, PuzzleAttemptRepository attempts,
                                UnlockedEvidenceRepository unlocked, CaseSolutionRepository solutions,
                                AccusationRepository accusations) {
        this.caseService = caseService;
        this.scoring = scoring;
        this.cases = cases;
        this.users = users;
        this.suspects = suspects;
        this.evidence = evidence;
        this.puzzles = puzzles;
        this.hints = hints;
        this.hintUsages = hintUsages;
        this.progresses = progresses;
        this.attempts = attempts;
        this.unlocked = unlocked;
        this.solutions = solutions;
        this.accusations = accusations;
    }

    // ---------------------------------------------------------------- start / progress

    public ProgressDto start(Long userId, Long caseId) {
        MysteryCase c = caseService.requirePublished(caseId);
        CaseProgress existing = progresses.findByUserIdAndMysteryCaseId(userId, caseId).orElse(null);
        if (existing != null) return toDto(existing);

        CaseProgress p = new CaseProgress();
        p.setUser(users.getReferenceById(userId));
        p.setMysteryCase(c);
        progresses.save(p);

        // initial evidence is available immediately
        for (Evidence e : evidence.findByMysteryCaseIdAndInitialTrueOrderById(caseId)) {
            UnlockedEvidence u = new UnlockedEvidence();
            u.setUser(p.getUser());
            u.setEvidence(e);
            u.setCaseProgress(p);
            unlocked.save(u);
        }
        return toDto(p);
    }

    @Transactional(readOnly = true)
    public ProgressDto get(Long userId, Long caseId) {
        return toDto(requireProgress(userId, caseId));
    }

    @Transactional(readOnly = true)
    public List<ProgressDto> myCases(Long userId) {
        return progresses.findByUserIdOrderByStartedAtDesc(userId).stream().map(this::toDto).toList();
    }

    public CaseProgress requireProgress(Long userId, Long caseId) {
        // The progress is looked up by the logged-in user's id: nobody can read someone else's progress.
        return progresses.findByUserIdAndMysteryCaseId(userId, caseId)
                .orElseThrow(() -> ApiException.forbidden("Start the investigation first"));
    }

    public ProgressDto toDto(CaseProgress p) {
        Long caseId = p.getMysteryCase().getId();
        int total = (int) puzzles.countByMysteryCaseId(caseId);
        int solved = attempts.findSolvedPuzzleIds(p.getId()).size();
        boolean canAccuse = p.getStatus() == ProgressStatus.IN_PROGRESS && total > 0 && solved >= total;
        return new ProgressDto(p.getId(), caseId, p.getMysteryCase().getTitle(), p.getMysteryCase().getCoverImage(),
                p.getStatus(), p.getScore(), p.getHintsUsed(), p.getStartedAt(), p.getCompletedAt(),
                solved, total, canAccuse);
    }

    // ---------------------------------------------------------------- room content

    @Transactional(readOnly = true)
    public List<SuspectDto> suspects(Long userId, Long caseId) {
        requireProgress(userId, caseId);
        return suspects.findByMysteryCaseIdOrderById(caseId).stream()
                .map(s -> new SuspectDto(s.getId(), s.getName(), s.getAge(), s.getOccupation(), s.getDescription(),
                        s.getMotive(), s.getAlibi(), s.getRelationship(), s.getImageUrl()))
                .toList();
    }

    /** Locked evidence is returned WITHOUT its content. */
    @Transactional(readOnly = true)
    public List<EvidenceDto> evidence(Long userId, Long caseId) {
        CaseProgress p = requireProgress(userId, caseId);
        Set<Long> open = new HashSet<>(unlocked.findEvidenceIdsByProgress(p.getId()));
        return evidence.findByMysteryCaseIdOrderById(caseId).stream().map(e -> {
            boolean isOpen = open.contains(e.getId());
            return new EvidenceDto(e.getId(), e.getTitle(), e.getType(), isOpen ? e.getContent() : null,
                    isOpen ? e.getFilePath() : null, e.getSuspect() == null ? null : e.getSuspect().getId(), !isOpen);
        }).toList();
    }

    @Transactional(readOnly = true)
    public SuspectDto suspect(Long userId, Long suspectId) {
        Suspect s = suspects.findById(suspectId).orElseThrow(() -> ApiException.notFound("Suspect not found"));
        requireProgress(userId, s.getMysteryCase().getId());
        return new SuspectDto(s.getId(), s.getName(), s.getAge(), s.getOccupation(), s.getDescription(),
                s.getMotive(), s.getAlibi(), s.getRelationship(), s.getImageUrl());
    }

    @Transactional(readOnly = true)
    public EvidenceDto evidenceById(Long userId, Long evidenceId) {
        Evidence e = evidence.findById(evidenceId).orElseThrow(() -> ApiException.notFound("Evidence not found"));
        CaseProgress p = requireProgress(userId, e.getMysteryCase().getId());
        boolean open = unlocked.existsByCaseProgressIdAndEvidenceId(p.getId(), e.getId());
        return new EvidenceDto(e.getId(), e.getTitle(), e.getType(), open ? e.getContent() : null,
                open ? e.getFilePath() : null, e.getSuspect() == null ? null : e.getSuspect().getId(), !open);
    }

    @Transactional(readOnly = true)
    public List<PuzzleDto> puzzles(Long userId, Long caseId) {
        CaseProgress p = requireProgress(userId, caseId);
        Set<Long> solved = new HashSet<>(attempts.findSolvedPuzzleIds(p.getId()));
        Set<Long> usedHintIds = new HashSet<>();
        hintUsages.findByCaseProgressId(p.getId()).forEach(u -> usedHintIds.add(u.getHint().getId()));

        List<Puzzle> all = puzzles.findByMysteryCaseIdOrderByOrderNumber(caseId);
        List<PuzzleDto> result = new ArrayList<>();
        boolean previousSolved = true;
        for (Puzzle pz : all) {
            List<Hint> hs = hints.findByPuzzleIdOrderByHintLevel(pz.getId());
            List<HintDto> used = hs.stream().filter(h -> usedHintIds.contains(h.getId()))
                    .map(h -> new HintDto(h.getHintLevel(), h.getHintContent(), h.getPointsCost())).toList();
            boolean isSolved = solved.contains(pz.getId());
            Integer nextCost = hs.stream().filter(h -> !usedHintIds.contains(h.getId()))
                    .map(Hint::getPointsCost).findFirst().orElse(null);
            result.add(new PuzzleDto(pz.getId(), pz.getTitle(), pz.getDescription(), pz.getInstructions(),
                    pz.getPuzzleType(), pz.getPuzzleData(), pz.getPoints(), pz.getOrderNumber(), pz.isFinalPuzzle(),
                    isSolved, previousSolved,
                    (int) attempts.countByCaseProgressIdAndPuzzleId(p.getId(), pz.getId()), hs.size(), used, nextCost));
            previousSolved = previousSolved && isSolved;
        }
        return result;
    }

    // ---------------------------------------------------------------- final accusation

    public AccuseResult accuse(Long userId, Long caseId, AccuseRequest req) {
        CaseProgress p = requireProgress(userId, caseId);
        if (p.getStatus() == ProgressStatus.COMPLETED) throw ApiException.conflict("This case is already closed");
        ProgressDto state = toDto(p);
        if (!state.canAccuse()) throw ApiException.badRequest("Solve all the puzzles before making your accusation");

        Suspect accused = suspects.findById(req.suspectId()).filter(s -> s.getMysteryCase().getId().equals(caseId))
                .orElseThrow(() -> ApiException.badRequest("This suspect does not belong to the case"));
        CaseSolution solution = solutions.findByMysteryCaseId(caseId)
                .orElseThrow(() -> ApiException.badRequest("This case has no solution configured"));

        boolean correct = solution.getCulprit() != null && solution.getCulprit().getId().equals(accused.getId());

        Accusation a = new Accusation();
        a.setCaseProgress(p);
        a.setAccusedSuspect(accused);
        a.setMotive(req.motive());
        a.setExplanation(req.explanation());
        a.setCorrect(correct);
        accusations.save(a);

        scoring.apply(p, scoring.props().getCompletionBonus());
        if (correct) scoring.apply(p, scoring.props().getCorrectAccusationBonus());
        p.setStatus(ProgressStatus.COMPLETED);
        p.setCompletedAt(LocalDateTime.now());
        progresses.save(p);
        return buildResult(p, a, solution);
    }

    /** The solution is only available once the case is completed. */
    @Transactional(readOnly = true)
    public AccuseResult result(Long userId, Long caseId) {
        CaseProgress p = requireProgress(userId, caseId);
        if (p.getStatus() != ProgressStatus.COMPLETED) throw ApiException.forbidden("The solution is revealed after your accusation");
        Accusation a = accusations.findByCaseProgressId(p.getId()).orElseThrow(() -> ApiException.notFound("No accusation"));
        CaseSolution s = solutions.findByMysteryCaseId(caseId).orElseThrow(() -> ApiException.notFound("No solution"));
        return buildResult(p, a, s);
    }

    private AccuseResult buildResult(CaseProgress p, Accusation a, CaseSolution s) {
        long wrong = attempts.countByCaseProgressIdAndCorrectFalse(p.getId());
        int solved = attempts.findSolvedPuzzleIds(p.getId()).size();
        long total = puzzles.countByMysteryCaseId(p.getMysteryCase().getId());
        LocalDateTime end = p.getCompletedAt() == null ? LocalDateTime.now() : p.getCompletedAt();
        long minutes = Math.max(1, Duration.between(p.getStartedAt(), end).toMinutes());

        String rating;
        if (!a.isCorrect()) rating = "Cold Case";
        else if (p.getHintsUsed() == 0 && wrong <= 1) rating = "Master Detective";
        else if (p.getHintsUsed() <= 2) rating = "Sharp Investigator";
        else rating = "Persistent Detective";

        String culprit = s.getCulprit() == null ? "Unknown" : s.getCulprit().getName();
        String accused = a.getAccusedSuspect() == null ? "Unknown" : a.getAccusedSuspect().getName();
        return new AccuseResult(a.isCorrect(), accused, culprit, s.getTrueMotive(), s.getFullExplanation(),
                a.isCorrect() ? scoring.props().getCorrectAccusationBonus() : 0,
                scoring.props().getCompletionBonus(), p.getScore(), solved, (int) total, p.getHintsUsed(),
                (int) wrong, minutes, rating);
    }
}
