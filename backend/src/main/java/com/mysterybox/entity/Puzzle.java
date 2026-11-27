package com.mysterybox.entity;

import com.mysterybox.entity.Enums.PuzzleType;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "puzzles",
        uniqueConstraints = @UniqueConstraint(name = "uk_puzzle_order", columnNames = {"case_id", "order_number"}))
public class Puzzle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MysteryCase mysteryCase;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(name = "puzzle_type", nullable = false, length = 30)
    private PuzzleType puzzleType;

    /** Public JSON used by the interface (options, events to order...). Never contains the answer. */
    @Column(name = "puzzle_data", columnDefinition = "TEXT")
    private String puzzleData;

    /** PRIVATE. Several accepted answers can be separated with "|". Never sent to the frontend. */
    @Column(name = "correct_answer", nullable = false)
    private String correctAnswer;

    @Column(nullable = false)
    private int points = 100;

    @Column(name = "order_number", nullable = false)
    private int orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unlocked_evidence_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Evidence unlockedEvidence;

    @Column(name = "is_final", nullable = false)
    private boolean finalPuzzle = false;

    public Long getId() { return id; }
    public MysteryCase getMysteryCase() { return mysteryCase; }
    public void setMysteryCase(MysteryCase c) { this.mysteryCase = c; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public PuzzleType getPuzzleType() { return puzzleType; }
    public void setPuzzleType(PuzzleType puzzleType) { this.puzzleType = puzzleType; }
    public String getPuzzleData() { return puzzleData; }
    public void setPuzzleData(String puzzleData) { this.puzzleData = puzzleData; }
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public int getOrderNumber() { return orderNumber; }
    public void setOrderNumber(int orderNumber) { this.orderNumber = orderNumber; }
    public Evidence getUnlockedEvidence() { return unlockedEvidence; }
    public void setUnlockedEvidence(Evidence e) { this.unlockedEvidence = e; }
    public boolean isFinalPuzzle() { return finalPuzzle; }
    public void setFinalPuzzle(boolean finalPuzzle) { this.finalPuzzle = finalPuzzle; }
}
