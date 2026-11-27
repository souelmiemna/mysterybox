package com.mysterybox.service;

import com.mysterybox.dto.CaseDtos.CaseSummary;
import com.mysterybox.entity.Favorite;
import com.mysterybox.entity.MysteryCase;
import com.mysterybox.repository.FavoriteRepository;
import com.mysterybox.repository.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FavoriteService {
    private final FavoriteRepository favorites;
    private final UserRepository users;
    private final CaseService caseService;

    public FavoriteService(FavoriteRepository favorites, UserRepository users, CaseService caseService) {
        this.favorites = favorites;
        this.users = users;
        this.caseService = caseService;
    }

    public void add(Long userId, Long caseId) {
        MysteryCase c = caseService.requirePublished(caseId);
        if (favorites.existsByUserIdAndMysteryCaseId(userId, caseId)) return;   // idempotent
        Favorite f = new Favorite();
        f.setUser(users.getReferenceById(userId));
        f.setMysteryCase(c);
        favorites.save(f);
    }

    public void remove(Long userId, Long caseId) {
        favorites.findByUserIdAndMysteryCaseId(userId, caseId).ifPresent(favorites::delete);
    }

    @Transactional(readOnly = true)
    public List<CaseSummary> list(Long userId) {
        Map<Long, String> progress = caseService.progressMap(userId);
        Set<Long> favs = caseService.favoriteIds(userId);
        return favorites.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(f -> caseService.summary(f.getMysteryCase(), progress, favs, true)).toList();
    }
}
