package com.mysterybox.controller;

import com.mysterybox.dto.CaseDtos.EvidenceDto;
import com.mysterybox.dto.CaseDtos.SuspectDto;
import com.mysterybox.dto.GameDtos.*;
import com.mysterybox.security.UserPrincipal;
import com.mysterybox.service.InvestigationService;
import com.mysterybox.service.PuzzleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Everything a logged-in player does while investigating. */
@RestController
@RequestMapping("/api")
public class GameController {
    private final InvestigationService investigation;
    private final PuzzleService puzzles;

    public GameController(InvestigationService investigation, PuzzleService puzzles) {
        this.investigation = investigation;
        this.puzzles = puzzles;
    }

    // ----- progress -----
    @PostMapping("/cases/{caseId}/start")
    public ResponseEntity<ProgressDto> start(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        return ResponseEntity.status(HttpStatus.CREATED).body(investigation.start(me.getId(), caseId));
    }

    @GetMapping("/progress/my-cases")
    public List<ProgressDto> myCases(@AuthenticationPrincipal UserPrincipal me) {
        return investigation.myCases(me.getId());
    }

    @GetMapping("/progress/{caseId}")
    public ProgressDto progress(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        return investigation.get(me.getId(), caseId);
    }

    @PostMapping("/cases/{caseId}/accuse")
    public AccuseResult accuse(@PathVariable Long caseId, @Valid @RequestBody AccuseRequest req,
                               @AuthenticationPrincipal UserPrincipal me) {
        return investigation.accuse(me.getId(), caseId, req);
    }

    @GetMapping("/progress/{caseId}/result")
    public AccuseResult result(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        return investigation.result(me.getId(), caseId);
    }

    // ----- room content -----
    @GetMapping("/cases/{caseId}/suspects")
    public List<SuspectDto> suspects(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        return investigation.suspects(me.getId(), caseId);
    }

    @GetMapping("/suspects/{id}")
    public SuspectDto suspect(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        return investigation.suspect(me.getId(), id);
    }

    @GetMapping("/cases/{caseId}/evidence")
    public List<EvidenceDto> evidence(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        return investigation.evidence(me.getId(), caseId);
    }

    @GetMapping("/evidence/{id}")
    public EvidenceDto evidenceById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        return investigation.evidenceById(me.getId(), id);
    }

    @GetMapping("/cases/{caseId}/puzzles")
    public List<PuzzleDto> puzzles(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        return investigation.puzzles(me.getId(), caseId);
    }

    // ----- puzzles -----
    @PostMapping("/puzzles/{puzzleId}/submit")
    public SubmitResult submit(@PathVariable Long puzzleId, @Valid @RequestBody SubmitRequest req,
                               @AuthenticationPrincipal UserPrincipal me) {
        return puzzles.submit(me.getId(), puzzleId, req.answer());
    }

    @PostMapping("/puzzles/{puzzleId}/hint")
    public HintResult hint(@PathVariable Long puzzleId, @AuthenticationPrincipal UserPrincipal me) {
        return puzzles.hint(me.getId(), puzzleId);
    }
}
