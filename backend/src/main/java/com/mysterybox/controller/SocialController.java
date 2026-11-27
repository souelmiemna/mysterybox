package com.mysterybox.controller;

import com.mysterybox.dto.CaseDtos.CaseSummary;
import com.mysterybox.dto.GameDtos.*;
import com.mysterybox.dto.ProfileDtos.ProfileDto;
import com.mysterybox.security.UserPrincipal;
import com.mysterybox.service.FavoriteService;
import com.mysterybox.service.NoteService;
import com.mysterybox.service.ProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Favorites, notes, profile, leaderboard and public statistics. */
@RestController
@RequestMapping("/api")
public class SocialController {
    private final FavoriteService favorites;
    private final NoteService notes;
    private final ProfileService profiles;

    public SocialController(FavoriteService favorites, NoteService notes, ProfileService profiles) {
        this.favorites = favorites;
        this.notes = notes;
        this.profiles = profiles;
    }

    // ----- favorites -----
    @PostMapping("/favorites/{caseId}")
    public ResponseEntity<Void> addFavorite(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        favorites.add(me.getId(), caseId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/favorites/{caseId}")
    public ResponseEntity<Void> removeFavorite(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        favorites.remove(me.getId(), caseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/favorites")
    public List<CaseSummary> favorites(@AuthenticationPrincipal UserPrincipal me) {
        return favorites.list(me.getId());
    }

    // ----- notes -----
    @GetMapping("/notes/{caseId}")
    public List<NoteDto> notes(@PathVariable Long caseId, @AuthenticationPrincipal UserPrincipal me) {
        return notes.list(me.getId(), caseId);
    }

    @PostMapping("/notes/{caseId}")
    public ResponseEntity<NoteDto> createNote(@PathVariable Long caseId, @Valid @RequestBody NoteRequest req,
                                              @AuthenticationPrincipal UserPrincipal me) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notes.create(me.getId(), caseId, req.content()));
    }

    @PutMapping("/notes/{noteId}")
    public NoteDto updateNote(@PathVariable Long noteId, @Valid @RequestBody NoteRequest req,
                              @AuthenticationPrincipal UserPrincipal me) {
        return notes.update(me.getId(), noteId, req.content());
    }

    @DeleteMapping("/notes/{noteId}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long noteId, @AuthenticationPrincipal UserPrincipal me) {
        notes.delete(me.getId(), noteId);
        return ResponseEntity.noContent().build();
    }

    // ----- profile, leaderboard, stats -----
    @GetMapping("/profile")
    public ProfileDto profile(@AuthenticationPrincipal UserPrincipal me) {
        return profiles.profile(me.getId());
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> leaderboard() {
        return profiles.leaderboard();
    }

    @GetMapping("/stats")
    public PublicStats stats() {
        return profiles.publicStats();
    }
}
