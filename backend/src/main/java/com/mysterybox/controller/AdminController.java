package com.mysterybox.controller;

import com.mysterybox.dto.AdminDtos.*;
import com.mysterybox.dto.CaseDtos.SuspectDto;
import com.mysterybox.entity.Enums.CaseStatus;
import com.mysterybox.security.UserPrincipal;
import com.mysterybox.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** All endpoints here require ROLE_ADMIN (checked in SecurityConfig AND with @PreAuthorize). */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService admin;

    public AdminController(AdminService admin) { this.admin = admin; }

    @GetMapping("/stats")
    public AdminStats stats() { return admin.stats(); }

    // ----- users -----
    @GetMapping("/users")
    public List<AdminUser> users() { return admin.users(); }

    @PutMapping("/users/{id}/role")
    public AdminUser role(@PathVariable Long id, @Valid @RequestBody RoleRequest req, @AuthenticationPrincipal UserPrincipal me) {
        return admin.changeRole(id, me.getId(), req.role());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        admin.deleteUser(id, me.getId());
        return ResponseEntity.noContent().build();
    }

    // ----- cases -----
    @GetMapping("/cases")
    public List<AdminCaseRow> cases() { return admin.allCases(); }

    @GetMapping("/cases/{id}")
    public AdminCaseDetail caseDetail(@PathVariable Long id) { return admin.caseDetail(id); }

    @PatchMapping("/cases/{id}/status")
    public ResponseEntity<Void> status(@PathVariable Long id, @RequestParam CaseStatus status) {
        admin.setStatus(id, status);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/cases/{id}/solution")
    public AdminSolution solution(@PathVariable Long id, @Valid @RequestBody SolutionRequest req) {
        return admin.setSolution(id, req);
    }

    // ----- suspects -----
    @PostMapping("/cases/{caseId}/suspects")
    public ResponseEntity<SuspectDto> addSuspect(@PathVariable Long caseId, @Valid @RequestBody SuspectRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(admin.addSuspect(caseId, req));
    }

    @PutMapping("/suspects/{id}")
    public SuspectDto updateSuspect(@PathVariable Long id, @Valid @RequestBody SuspectRequest req) {
        return admin.updateSuspect(id, req);
    }

    @DeleteMapping("/suspects/{id}")
    public ResponseEntity<Void> deleteSuspect(@PathVariable Long id) {
        admin.deleteSuspect(id);
        return ResponseEntity.noContent().build();
    }

    // ----- evidence -----
    @PostMapping("/cases/{caseId}/evidence")
    public ResponseEntity<AdminEvidence> addEvidence(@PathVariable Long caseId, @Valid @RequestBody EvidenceRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(admin.addEvidence(caseId, req));
    }

    @PutMapping("/evidence/{id}")
    public AdminEvidence updateEvidence(@PathVariable Long id, @Valid @RequestBody EvidenceRequest req) {
        return admin.updateEvidence(id, req);
    }

    @DeleteMapping("/evidence/{id}")
    public ResponseEntity<Void> deleteEvidence(@PathVariable Long id) {
        admin.deleteEvidence(id);
        return ResponseEntity.noContent().build();
    }

    // ----- puzzles & hints -----
    @PostMapping("/cases/{caseId}/puzzles")
    public ResponseEntity<AdminPuzzle> addPuzzle(@PathVariable Long caseId, @Valid @RequestBody PuzzleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(admin.addPuzzle(caseId, req));
    }

    @PutMapping("/puzzles/{id}")
    public AdminPuzzle updatePuzzle(@PathVariable Long id, @Valid @RequestBody PuzzleRequest req) {
        return admin.updatePuzzle(id, req);
    }

    @DeleteMapping("/puzzles/{id}")
    public ResponseEntity<Void> deletePuzzle(@PathVariable Long id) {
        admin.deletePuzzle(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/puzzles/{puzzleId}/hints")
    public ResponseEntity<AdminHint> addHint(@PathVariable Long puzzleId, @Valid @RequestBody HintRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(admin.addHint(puzzleId, req));
    }

    @PutMapping("/hints/{id}")
    public AdminHint updateHint(@PathVariable Long id, @Valid @RequestBody HintRequest req) {
        return admin.updateHint(id, req);
    }

    @DeleteMapping("/hints/{id}")
    public ResponseEntity<Void> deleteHint(@PathVariable Long id) {
        admin.deleteHint(id);
        return ResponseEntity.noContent().build();
    }
}
