package com.mysterybox.repository;

import com.mysterybox.entity.Accusation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccusationRepository extends JpaRepository<Accusation, Long> {
    Optional<Accusation> findByCaseProgressId(Long progressId);
    long countByCaseProgressUserIdAndCorrectTrue(Long userId);
}
