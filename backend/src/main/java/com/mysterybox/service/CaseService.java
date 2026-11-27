package com.mysterybox.service;

import com.mysterybox.dto.CaseDtos.*;
import com.mysterybox.entity.*;
import com.mysterybox.entity.Enums.*;
import com.mysterybox.exception.ApiException;
import com.mysterybox.repository.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CaseService {
    private final MysteryCaseRepository cases;
    private final SuspectRepository suspects;
    private final EvidenceRepository evidence;
    private final PuzzleRepository puzzles;
    private final CaseProgressRepository progresses;
    private final FavoriteRepository favorites;
    private final UserRepository users;

    public CaseService(MysteryCaseRepository cases, SuspectRepository suspects, EvidenceRepository evidence,
                       PuzzleRepository puzzles, CaseProgressRepository progresses, FavoriteRepository favorites,
                       UserRepository users) {
        this.cases = cases;
        this.suspects = suspects;
        this.evidence = evidence;
        this.puzzles = puzzles;
        this.progresses = progresses;
        this.favorites = favorites;
        this.users = users;
    }

    /** Published cases, with optional filters and sorting. userId may be null (anonymous visitor). */
    @Transactional(readOnly = true)
    public List<CaseSummary> list(String search, Category category, Difficulty difficulty, String sort, Long userId) {
        String q = search == null ? "" : search.trim().toLowerCase();
        Map<Long, String> progress = progressMap(userId);
        Set<Long> favs = favoriteIds(userId);

        Comparator<MysteryCase> order = switch (sort == null ? "newest" : sort) {
            case "title" -> Comparator.comparing(c -> c.getTitle().toLowerCase());
            case "difficulty" -> Comparator.comparing(MysteryCase::getDifficulty);
            case "duration" -> Comparator.comparingInt(MysteryCase::getEstimatedDuration);
            default -> Comparator.comparing(MysteryCase::getCreatedAt).reversed();
        };

        return cases.findByStatusOrderByCreatedAtDesc(CaseStatus.PUBLISHED).stream()
                .filter(c -> category == null || c.getCategory() == category)
                .filter(c -> difficulty == null || c.getDifficulty() == difficulty)
                .filter(c -> q.isEmpty() || c.getTitle().toLowerCase().contains(q)
                        || c.getDescription().toLowerCase().contains(q))
                .sorted(order)
                .map(c -> summary(c, progress, favs, userId != null))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CaseSummary> featured(Long userId) {
        return list(null, null, null, "newest", userId).stream().limit(3).toList();
    }

    @Transactional(readOnly = true)
    public CaseDetail detail(Long id, Long userId) {
        MysteryCase c = requirePublished(id);
        return toDetail(c, userId);
    }

    public CaseDetail toDetail(MysteryCase c, Long userId) {
        List<SuspectSummary> sus = suspects.findByMysteryCaseIdOrderById(c.getId()).stream()
                .map(s -> new SuspectSummary(s.getId(), s.getName(), s.getAge(), s.getOccupation(), s.getImageUrl()))
                .toList();
        List<EvidenceSummary> init = evidence.findByMysteryCaseIdAndInitialTrueOrderById(c.getId()).stream()
                .map(e -> new EvidenceSummary(e.getId(), e.getTitle(), e.getType())).toList();
        String status = userId == null ? null : progressMap(userId).getOrDefault(c.getId(), "NOT_STARTED");
        boolean fav = userId != null && favorites.existsByUserIdAndMysteryCaseId(userId, c.getId());
        return new CaseDetail(c.getId(), c.getTitle(), c.getDescription(), c.getStory(), c.getBackground(),
                c.getObjectives(), c.getCategory(), c.getDifficulty(), c.getEstimatedDuration(), c.getLocation(),
                c.getIncidentDate(), c.getCoverImage(), c.getStatus(), sus, init,
                (int) puzzles.countByMysteryCaseId(c.getId()), fav, status);
    }

    public MysteryCase requirePublished(Long id) {
        MysteryCase c = cases.findById(id).orElseThrow(() -> ApiException.notFound("Case not found"));
        if (c.getStatus() != CaseStatus.PUBLISHED) throw ApiException.notFound("Case not found");
        return c;
    }

    // ---------- administration (called from controllers protected with ROLE_ADMIN) ----------

    public CaseDetail create(CaseRequest r, Long creatorId) {
        MysteryCase c = new MysteryCase();
        c.setCreator(users.getReferenceById(creatorId));
        apply(c, r);
        return toDetail(cases.save(c), null);
    }

    public CaseDetail update(Long id, CaseRequest r) {
        MysteryCase c = cases.findById(id).orElseThrow(() -> ApiException.notFound("Case not found"));
        apply(c, r);
        return toDetail(cases.save(c), null);
    }

    public void delete(Long id) {
        if (!cases.existsById(id)) throw ApiException.notFound("Case not found");
        cases.deleteById(id);   // the database cascades to suspects, evidence, puzzles, progress...
    }

    private void apply(MysteryCase c, CaseRequest r) {
        c.setTitle(r.title().trim());
        c.setDescription(r.description().trim());
        c.setStory(r.story());
        c.setBackground(r.background());
        c.setObjectives(r.objectives());
        c.setCategory(r.category());
        c.setDifficulty(r.difficulty());
        c.setEstimatedDuration(r.estimatedDuration());
        c.setLocation(r.location());
        c.setIncidentDate(r.incidentDate());
        c.setCoverImage(r.coverImage());
        // The status is NOT changed here: a case is created as DRAFT and published through
        // PATCH /api/admin/cases/{id}/status, which checks that the case can really be played.
    }

    // ---------- helpers ----------

    public CaseSummary summary(MysteryCase c, Map<Long, String> progress, Set<Long> favs, boolean loggedIn) {
        String ps = loggedIn ? progress.getOrDefault(c.getId(), "NOT_STARTED") : null;
        return new CaseSummary(c.getId(), c.getTitle(), c.getDescription(), c.getCategory(), c.getDifficulty(),
                c.getEstimatedDuration(), c.getLocation(), c.getCoverImage(), c.getStatus(), ps,
                favs.contains(c.getId()), (int) puzzles.countByMysteryCaseId(c.getId()),
                (int) suspects.countByMysteryCaseId(c.getId()));
    }

    public Map<Long, String> progressMap(Long userId) {
        if (userId == null) return Map.of();
        Map<Long, String> m = new HashMap<>();
        for (CaseProgress p : progresses.findByUserIdOrderByStartedAtDesc(userId))
            m.put(p.getMysteryCase().getId(), p.getStatus().name());
        return m;
    }

    public Set<Long> favoriteIds(Long userId) {
        if (userId == null) return Set.of();
        return favorites.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(f -> f.getMysteryCase().getId()).collect(Collectors.toSet());
    }
}
