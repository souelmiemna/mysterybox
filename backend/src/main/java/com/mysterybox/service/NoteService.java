package com.mysterybox.service;

import com.mysterybox.dto.GameDtos.NoteDto;
import com.mysterybox.entity.CaseProgress;
import com.mysterybox.entity.InvestigationNote;
import com.mysterybox.exception.ApiException;
import com.mysterybox.repository.InvestigationNoteRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Private notes: every query is filtered by the logged-in user's id. */
@Service
@Transactional
public class NoteService {
    private final InvestigationNoteRepository notes;
    private final InvestigationService investigation;

    public NoteService(InvestigationNoteRepository notes, InvestigationService investigation) {
        this.notes = notes;
        this.investigation = investigation;
    }

    @Transactional(readOnly = true)
    public List<NoteDto> list(Long userId, Long caseId) {
        investigation.requireProgress(userId, caseId);
        return notes.findByUserIdAndMysteryCaseIdOrderByUpdatedAtDesc(userId, caseId).stream().map(this::toDto).toList();
    }

    public NoteDto create(Long userId, Long caseId, String content) {
        CaseProgress p = investigation.requireProgress(userId, caseId);
        InvestigationNote n = new InvestigationNote();
        n.setUser(p.getUser());
        n.setMysteryCase(p.getMysteryCase());
        n.setNoteContent(content.trim());
        return toDto(notes.save(n));
    }

    public NoteDto update(Long userId, Long noteId, String content) {
        InvestigationNote n = owned(userId, noteId);
        n.setNoteContent(content.trim());
        n.setUpdatedAt(LocalDateTime.now());
        return toDto(notes.save(n));
    }

    public void delete(Long userId, Long noteId) {
        notes.delete(owned(userId, noteId));
    }

    private InvestigationNote owned(Long userId, Long noteId) {
        InvestigationNote n = notes.findById(noteId).orElseThrow(() -> ApiException.notFound("Note not found"));
        if (!n.getUser().getId().equals(userId)) throw ApiException.notFound("Note not found");  // do not reveal it exists
        return n;
    }

    private NoteDto toDto(InvestigationNote n) {
        return new NoteDto(n.getId(), n.getMysteryCase().getId(), n.getNoteContent(), n.getCreatedAt(), n.getUpdatedAt());
    }
}
