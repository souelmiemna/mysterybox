package com.mysterybox.repository;

import com.mysterybox.entity.Enums.CaseStatus;
import com.mysterybox.entity.MysteryCase;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MysteryCaseRepository extends JpaRepository<MysteryCase, Long> {
    List<MysteryCase> findByStatusOrderByCreatedAtDesc(CaseStatus status);
    long countByStatus(CaseStatus status);
}
