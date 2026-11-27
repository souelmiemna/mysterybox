package com.mysterybox.repository;

import com.mysterybox.entity.InvestigationNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestigationNoteRepository extends JpaRepository<InvestigationNote, Long> {
    List<InvestigationNote> findByUserIdAndMysteryCaseIdOrderByUpdatedAtDesc(Long userId, Long caseId);
}
