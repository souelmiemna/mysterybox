package com.mysterybox.service;

import com.mysterybox.dto.AdminDtos.*;
import com.mysterybox.dto.CaseDtos.SuspectDto;
import com.mysterybox.entity.*;
import com.mysterybox.entity.Enums.*;
import com.mysterybox.exception.ApiException;
import com.mysterybox.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Administration: users, cases and all their content. Controllers guarantee ROLE_ADMIN. */
@Service
@Transactional
public class AdminService {
    private final UserRepository users;
    private final MysteryCaseRepository cases;
    private final SuspectRepository suspects;
    private final EvidenceRepository evidence;
    private final PuzzleRepository puzzles;
    private final HintRepository hints;
    private final CaseSolutionRepository solutions;
    private final CaseProgressRepository progresses;
    private final CaseService caseService;

    public AdminService(UserRepository users, MysteryCaseRepository cases, SuspectRepository suspects,
                        EvidenceRepository evidence, PuzzleRepository puzzles, HintRepository hints,
                        CaseSolutionRepository solutions, CaseProgressRepository progresses, CaseService caseService) {
        this.users = users;
        this.cases = cases;
        this.suspects = suspects;
        this.evidence = evidence;
        this.puzzles = puzzles;
        this.hints = hints;
        this.solutions = solutions;
        this.progresses = progresses;
        this.caseService = caseService;
    }

    // ------------------------------------------------------------ dashboard & users

    @Transactional(readOnly = true)
    public AdminStats stats() {
        return new AdminStats(users.count(), cases.count(), cases.countByStatus(CaseStatus.PUBLISHED), puzzles.count(),
                progresses.count(), progresses.countByStatus(ProgressStatus.COMPLETED));
    }

    @Transactional(readOnly = true)
    public List<AdminUser> users() {
        return users.findAll().stream()
                .map(u -> new AdminUser(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name(), u.getTotalScore(), u.getCreatedAt()))
                .toList();
    }

    public AdminUser changeRole(Long userId, Long adminId, Role role) {
        if (userId.equals(adminId)) throw ApiException.badRequest("You cannot change your own role");
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        u.setRole(role);
        users.save(u);
        return new AdminUser(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name(), u.getTotalScore(), u.getCreatedAt());
    }

    public void deleteUser(Long userId, Long adminId) {
        if (userId.equals(adminId)) throw ApiException.badRequest("You cannot delete your own account");
        if (!users.existsById(userId)) throw ApiException.notFound("User not found");
        users.deleteById(userId);
    }

    // ------------------------------------------------------------ cases

    @Transactional(readOnly = true)
    public List<AdminCaseRow> allCases() {
        return cases.findAll().stream().map(c -> new AdminCaseRow(c.getId(), c.getTitle(), c.getCategory(),
                c.getDifficulty(), c.getStatus(), (int) suspects.countByMysteryCaseId(c.getId()),
                evidence.findByMysteryCaseIdOrderById(c.getId()).size(), (int) puzzles.countByMysteryCaseId(c.getId()),
                c.getCreatedAt())).toList();
    }

    @Transactional(readOnly = true)
    public AdminCaseDetail caseDetail(Long caseId) {
        MysteryCase c = findCase(caseId);
        List<SuspectDto> sus = suspects.findByMysteryCaseIdOrderById(caseId).stream()
                .map(s -> new SuspectDto(s.getId(), s.getName(), s.getAge(), s.getOccupation(), s.getDescription(),
                        s.getMotive(), s.getAlibi(), s.getRelationship(), s.getImageUrl())).toList();
        List<AdminEvidence> ev = evidence.findByMysteryCaseIdOrderById(caseId).stream()
                .map(e -> new AdminEvidence(e.getId(), e.getTitle(), e.getContent(), e.getType(), e.getFilePath(),
                        e.isInitial(), e.getSuspect() == null ? null : e.getSuspect().getId())).toList();
        List<AdminPuzzle> pz = puzzles.findByMysteryCaseIdOrderByOrderNumber(caseId).stream().map(p -> new AdminPuzzle(
                p.getId(), p.getTitle(), p.getDescription(), p.getInstructions(), p.getPuzzleType(), p.getPuzzleData(),
                p.getCorrectAnswer(), p.getPoints(), p.getOrderNumber(),
                p.getUnlockedEvidence() == null ? null : p.getUnlockedEvidence().getId(), p.isFinalPuzzle(),
                hints.findByPuzzleIdOrderByHintLevel(p.getId()).stream()
                        .map(h -> new AdminHint(h.getId(), h.getHintLevel(), h.getHintContent(), h.getPointsCost())).toList()))
                .toList();
        AdminSolution sol = solutions.findByMysteryCaseId(caseId)
                .map(s -> new AdminSolution(s.getCulprit() == null ? null : s.getCulprit().getId(), s.getTrueMotive(), s.getFullExplanation()))
                .orElse(null);
        return new AdminCaseDetail(caseService.toDetail(c, null), sus, ev, pz, sol);
    }

    public void setStatus(Long caseId, CaseStatus status) {
        MysteryCase c = findCase(caseId);
        if (status == CaseStatus.PUBLISHED) validatePublishable(c);
        c.setStatus(status);
        cases.save(c);
    }

    /** A case can only be published when a player can actually finish it. */
    private void validatePublishable(MysteryCase c) {
        Long id = c.getId();
        if (suspects.countByMysteryCaseId(id) < 2) throw ApiException.badRequest("Add at least 2 suspects before publishing");
        if (puzzles.countByMysteryCaseId(id) < 1) throw ApiException.badRequest("Add at least 1 puzzle before publishing");
        CaseSolution s = solutions.findByMysteryCaseId(id).orElse(null);
        if (s == null || s.getCulprit() == null) throw ApiException.badRequest("Set the solution (culprit) before publishing");
    }

    // ------------------------------------------------------------ suspects

    public SuspectDto addSuspect(Long caseId, SuspectRequest r) {
        Suspect s = new Suspect();
        s.setMysteryCase(findCase(caseId));
        applySuspect(s, r);
        return toDto(suspects.save(s));
    }

    public SuspectDto updateSuspect(Long id, SuspectRequest r) {
        Suspect s = suspects.findById(id).orElseThrow(() -> ApiException.notFound("Suspect not found"));
        applySuspect(s, r);
        return toDto(suspects.save(s));
    }

    public void deleteSuspect(Long id) {
        if (!suspects.existsById(id)) throw ApiException.notFound("Suspect not found");
        suspects.deleteById(id);
    }

    private void applySuspect(Suspect s, SuspectRequest r) {
        s.setName(r.name().trim());
        s.setAge(r.age());
        s.setOccupation(r.occupation());
        s.setDescription(r.description());
        s.setMotive(r.motive());
        s.setAlibi(r.alibi());
        s.setRelationship(r.relationship());
        s.setImageUrl(r.imageUrl());
    }

    private SuspectDto toDto(Suspect s) {
        return new SuspectDto(s.getId(), s.getName(), s.getAge(), s.getOccupation(), s.getDescription(), s.getMotive(),
                s.getAlibi(), s.getRelationship(), s.getImageUrl());
    }

    // ------------------------------------------------------------ evidence

    public AdminEvidence addEvidence(Long caseId, EvidenceRequest r) {
        Evidence e = new Evidence();
        e.setMysteryCase(findCase(caseId));
        applyEvidence(e, r, caseId);
        return toDto(evidence.save(e));
    }

    public AdminEvidence updateEvidence(Long id, EvidenceRequest r) {
        Evidence e = evidence.findById(id).orElseThrow(() -> ApiException.notFound("Evidence not found"));
        applyEvidence(e, r, e.getMysteryCase().getId());
        return toDto(evidence.save(e));
    }

    public void deleteEvidence(Long id) {
        if (!evidence.existsById(id)) throw ApiException.notFound("Evidence not found");
        evidence.deleteById(id);
    }

    private void applyEvidence(Evidence e, EvidenceRequest r, Long caseId) {
        e.setTitle(r.title().trim());
        e.setContent(r.content());
        e.setType(r.type());
        e.setFilePath(r.filePath());
        e.setInitial(r.initial());
        if (r.suspectId() == null) e.setSuspect(null);
        else e.setSuspect(suspects.findById(r.suspectId()).filter(s -> s.getMysteryCase().getId().equals(caseId))
                .orElseThrow(() -> ApiException.badRequest("This suspect does not belong to the case")));
    }

    private AdminEvidence toDto(Evidence e) {
        return new AdminEvidence(e.getId(), e.getTitle(), e.getContent(), e.getType(), e.getFilePath(), e.isInitial(),
                e.getSuspect() == null ? null : e.getSuspect().getId());
    }

    // ------------------------------------------------------------ puzzles & hints

    public AdminPuzzle addPuzzle(Long caseId, PuzzleRequest r) {
        Puzzle p = new Puzzle();
        p.setMysteryCase(findCase(caseId));
        applyPuzzle(p, r, caseId);
        return toDto(puzzles.save(p));
    }

    public AdminPuzzle updatePuzzle(Long id, PuzzleRequest r) {
        Puzzle p = puzzles.findById(id).orElseThrow(() -> ApiException.notFound("Puzzle not found"));
        applyPuzzle(p, r, p.getMysteryCase().getId());
        return toDto(puzzles.save(p));
    }

    public void deletePuzzle(Long id) {
        if (!puzzles.existsById(id)) throw ApiException.notFound("Puzzle not found");
        puzzles.deleteById(id);
    }

    private void applyPuzzle(Puzzle p, PuzzleRequest r, Long caseId) {
        p.setTitle(r.title().trim());
        p.setDescription(r.description());
        p.setInstructions(r.instructions());
        p.setPuzzleType(r.puzzleType());
        p.setPuzzleData(r.puzzleData() == null || r.puzzleData().isBlank() ? null : r.puzzleData());
        p.setCorrectAnswer(r.correctAnswer().trim());
        p.setPoints(r.points());
        p.setOrderNumber(r.orderNumber());
        p.setFinalPuzzle(r.finalPuzzle());
        if (r.unlockedEvidenceId() == null) p.setUnlockedEvidence(null);
        else p.setUnlockedEvidence(evidence.findById(r.unlockedEvidenceId())
                .filter(e -> e.getMysteryCase().getId().equals(caseId))
                .orElseThrow(() -> ApiException.badRequest("This evidence does not belong to the case")));
    }

    private AdminPuzzle toDto(Puzzle p) {
        return new AdminPuzzle(p.getId(), p.getTitle(), p.getDescription(), p.getInstructions(), p.getPuzzleType(),
                p.getPuzzleData(), p.getCorrectAnswer(), p.getPoints(), p.getOrderNumber(),
                p.getUnlockedEvidence() == null ? null : p.getUnlockedEvidence().getId(), p.isFinalPuzzle(),
                hints.findByPuzzleIdOrderByHintLevel(p.getId()).stream()
                        .map(h -> new AdminHint(h.getId(), h.getHintLevel(), h.getHintContent(), h.getPointsCost())).toList());
    }

    public AdminHint addHint(Long puzzleId, HintRequest r) {
        Puzzle p = puzzles.findById(puzzleId).orElseThrow(() -> ApiException.notFound("Puzzle not found"));
        Hint h = new Hint();
        h.setPuzzle(p);
        applyHint(h, r);
        return toDto(hints.save(h));
    }

    public AdminHint updateHint(Long id, HintRequest r) {
        Hint h = hints.findById(id).orElseThrow(() -> ApiException.notFound("Hint not found"));
        applyHint(h, r);
        return toDto(hints.save(h));
    }

    public void deleteHint(Long id) {
        if (!hints.existsById(id)) throw ApiException.notFound("Hint not found");
        hints.deleteById(id);
    }

    private void applyHint(Hint h, HintRequest r) {
        h.setHintLevel(r.hintLevel());
        h.setHintContent(r.hintContent());
        h.setPointsCost(r.pointsCost());
    }

    private AdminHint toDto(Hint h) {
        return new AdminHint(h.getId(), h.getHintLevel(), h.getHintContent(), h.getPointsCost());
    }

    // ------------------------------------------------------------ solution

    public AdminSolution setSolution(Long caseId, SolutionRequest r) {
        MysteryCase c = findCase(caseId);
        Suspect culprit = suspects.findById(r.culpritSuspectId()).filter(s -> s.getMysteryCase().getId().equals(caseId))
                .orElseThrow(() -> ApiException.badRequest("This suspect does not belong to the case"));
        CaseSolution s = solutions.findByMysteryCaseId(caseId).orElseGet(CaseSolution::new);
        s.setMysteryCase(c);
        s.setCulprit(culprit);
        s.setTrueMotive(r.trueMotive());
        s.setFullExplanation(r.fullExplanation());
        solutions.save(s);
        return new AdminSolution(culprit.getId(), s.getTrueMotive(), s.getFullExplanation());
    }

    private MysteryCase findCase(Long id) {
        return cases.findById(id).orElseThrow(() -> ApiException.notFound("Case not found"));
    }
}
