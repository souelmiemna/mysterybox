package com.mysterybox.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** The secret solution of a case. Kept in its own table so it can never leak with the case data. */
@Entity
@Table(name = "case_solutions",
        uniqueConstraints = @UniqueConstraint(name = "uk_solution_case", columnNames = "case_id"))
public class CaseSolution {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MysteryCase mysteryCase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "culprit_suspect_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Suspect culprit;

    @Column(name = "true_motive", columnDefinition = "TEXT")
    private String trueMotive;

    @Column(name = "full_explanation", columnDefinition = "TEXT")
    private String fullExplanation;

    public Long getId() { return id; }
    public MysteryCase getMysteryCase() { return mysteryCase; }
    public void setMysteryCase(MysteryCase c) { this.mysteryCase = c; }
    public Suspect getCulprit() { return culprit; }
    public void setCulprit(Suspect culprit) { this.culprit = culprit; }
    public String getTrueMotive() { return trueMotive; }
    public void setTrueMotive(String trueMotive) { this.trueMotive = trueMotive; }
    public String getFullExplanation() { return fullExplanation; }
    public void setFullExplanation(String fullExplanation) { this.fullExplanation = fullExplanation; }
}
