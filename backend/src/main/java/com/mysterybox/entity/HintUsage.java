package com.mysterybox.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Records which hints a user has already bought, so a hint is never charged twice. */
@Entity
@Table(name = "hint_usages",
        uniqueConstraints = @UniqueConstraint(name = "uk_hint_usage", columnNames = {"case_progress_id", "hint_id"}))
public class HintUsage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_progress_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private CaseProgress caseProgress;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hint_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Hint hint;

    @Column(name = "used_at", nullable = false)
    private LocalDateTime usedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setCaseProgress(CaseProgress p) { this.caseProgress = p; }
    public Hint getHint() { return hint; }
    public void setHint(Hint hint) { this.hint = hint; }
}
