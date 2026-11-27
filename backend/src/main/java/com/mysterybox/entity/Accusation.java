package com.mysterybox.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "accusations",
        uniqueConstraints = @UniqueConstraint(name = "uk_accusation_progress", columnNames = "case_progress_id"))
public class Accusation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_progress_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private CaseProgress caseProgress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accused_suspect_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Suspect accusedSuspect;

    @Column(columnDefinition = "TEXT")
    private String motive;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public CaseProgress getCaseProgress() { return caseProgress; }
    public void setCaseProgress(CaseProgress p) { this.caseProgress = p; }
    public Suspect getAccusedSuspect() { return accusedSuspect; }
    public void setAccusedSuspect(Suspect s) { this.accusedSuspect = s; }
    public String getMotive() { return motive; }
    public void setMotive(String motive) { this.motive = motive; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}
