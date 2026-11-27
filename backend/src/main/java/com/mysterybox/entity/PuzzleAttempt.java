package com.mysterybox.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "puzzle_attempts", indexes = @Index(name = "idx_attempt_progress_puzzle", columnList = "case_progress_id, puzzle_id"))
public class PuzzleAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "puzzle_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Puzzle puzzle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_progress_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private CaseProgress caseProgress;

    @Column(name = "submitted_answer", length = 500)
    private String submittedAnswer;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Column(name = "attempted_at", nullable = false)
    private LocalDateTime attemptedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setUser(User user) { this.user = user; }
    public void setPuzzle(Puzzle puzzle) { this.puzzle = puzzle; }
    public void setCaseProgress(CaseProgress p) { this.caseProgress = p; }
    public String getSubmittedAnswer() { return submittedAnswer; }
    public void setSubmittedAnswer(String a) { this.submittedAnswer = a; }
    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }
    public int getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(int attemptNumber) { this.attemptNumber = attemptNumber; }
}
