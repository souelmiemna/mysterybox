package com.mysterybox.repository;

import com.mysterybox.entity.Suspect;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SuspectRepository extends JpaRepository<Suspect, Long> {
    List<Suspect> findByMysteryCaseIdOrderById(Long caseId);
    long countByMysteryCaseId(Long caseId);
}
