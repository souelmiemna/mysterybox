package com.mysterybox.entity;

import com.mysterybox.entity.Enums.EvidenceType;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "evidence", indexes = @Index(name = "idx_evidence_case", columnList = "case_id"))
public class Evidence {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MysteryCase mysteryCase;

    /** Suspect this evidence relates to (optional). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suspect_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Suspect suspect;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EvidenceType type = EvidenceType.DOCUMENT;

    @Column(name = "file_path", length = 255)
    private String filePath;

    /** Initial evidence is available as soon as the investigation starts. */
    @Column(name = "is_initial", nullable = false)
    private boolean initial = false;

    public Long getId() { return id; }
    public MysteryCase getMysteryCase() { return mysteryCase; }
    public void setMysteryCase(MysteryCase c) { this.mysteryCase = c; }
    public Suspect getSuspect() { return suspect; }
    public void setSuspect(Suspect suspect) { this.suspect = suspect; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public EvidenceType getType() { return type; }
    public void setType(EvidenceType type) { this.type = type; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public boolean isInitial() { return initial; }
    public void setInitial(boolean initial) { this.initial = initial; }
}
