package com.mysterybox.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "unlocked_evidence",
        uniqueConstraints = @UniqueConstraint(name = "uk_unlocked", columnNames = {"user_id", "evidence_id"}))
public class UnlockedEvidence {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evidence_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Evidence evidence;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_progress_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private CaseProgress caseProgress;

    @Column(name = "unlocked_at", nullable = false)
    private LocalDateTime unlockedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setUser(User user) { this.user = user; }
    public Evidence getEvidence() { return evidence; }
    public void setEvidence(Evidence evidence) { this.evidence = evidence; }
    public void setCaseProgress(CaseProgress p) { this.caseProgress = p; }
}
