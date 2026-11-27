package com.mysterybox.repository;

import com.mysterybox.entity.Favorite;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Favorite> findByUserIdAndMysteryCaseId(Long userId, Long caseId);
    boolean existsByUserIdAndMysteryCaseId(Long userId, Long caseId);
    long countByUserId(Long userId);
}
