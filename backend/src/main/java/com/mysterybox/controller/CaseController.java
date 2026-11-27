package com.mysterybox.controller;

import com.mysterybox.dto.CaseDtos.*;
import com.mysterybox.entity.Enums.Category;
import com.mysterybox.entity.Enums.Difficulty;
import com.mysterybox.security.UserPrincipal;
import com.mysterybox.service.CaseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cases")
public class CaseController {
    private final CaseService cases;

    public CaseController(CaseService cases) { this.cases = cases; }

    private static Long uid(UserPrincipal me) { return me == null ? null : me.getId(); }

    @GetMapping
    public List<CaseSummary> list(@RequestParam(required = false) String search,
                                  @RequestParam(required = false) Category category,
                                  @RequestParam(required = false) Difficulty difficulty,
                                  @RequestParam(required = false, defaultValue = "newest") String sort,
                                  @AuthenticationPrincipal UserPrincipal me) {
        return cases.list(search, category, difficulty, sort, uid(me));
    }

    @GetMapping("/featured")
    public List<CaseSummary> featured(@AuthenticationPrincipal UserPrincipal me) {
        return cases.featured(uid(me));
    }

    @GetMapping("/{id}")
    public CaseDetail detail(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal me) {
        return cases.detail(id, uid(me));
    }

    // ----- administrators only -----

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CaseDetail> create(@Valid @RequestBody CaseRequest req, @AuthenticationPrincipal UserPrincipal me) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cases.create(req, me.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CaseDetail update(@PathVariable Long id, @Valid @RequestBody CaseRequest req) {
        return cases.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cases.delete(id);
        return ResponseEntity.noContent().build();
    }
}
