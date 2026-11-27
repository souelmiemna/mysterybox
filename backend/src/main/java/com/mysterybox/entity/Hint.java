package com.mysterybox.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "hints",
        uniqueConstraints = @UniqueConstraint(name = "uk_hint_level", columnNames = {"puzzle_id", "hint_level"}))
public class Hint {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "puzzle_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Puzzle puzzle;

    @Column(name = "hint_level", nullable = false)
    private int hintLevel;

    @Column(name = "hint_content", nullable = false, columnDefinition = "TEXT")
    private String hintContent;

    @Column(name = "points_cost", nullable = false)
    private int pointsCost;

    public Long getId() { return id; }
    public Puzzle getPuzzle() { return puzzle; }
    public void setPuzzle(Puzzle puzzle) { this.puzzle = puzzle; }
    public int getHintLevel() { return hintLevel; }
    public void setHintLevel(int hintLevel) { this.hintLevel = hintLevel; }
    public String getHintContent() { return hintContent; }
    public void setHintContent(String hintContent) { this.hintContent = hintContent; }
    public int getPointsCost() { return pointsCost; }
    public void setPointsCost(int pointsCost) { this.pointsCost = pointsCost; }
}
