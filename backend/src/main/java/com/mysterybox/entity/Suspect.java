package com.mysterybox.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "suspects", indexes = @Index(name = "idx_suspects_case", columnList = "case_id"))
public class Suspect {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MysteryCase mysteryCase;

    @Column(nullable = false, length = 120)
    private String name;

    private Integer age;

    @Column(length = 120)
    private String occupation;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String motive;

    @Column(columnDefinition = "TEXT")
    private String alibi;

    /** Relationship with the victim. */
    @Column(length = 255)
    private String relationship;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    public Long getId() { return id; }
    public MysteryCase getMysteryCase() { return mysteryCase; }
    public void setMysteryCase(MysteryCase c) { this.mysteryCase = c; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getMotive() { return motive; }
    public void setMotive(String motive) { this.motive = motive; }
    public String getAlibi() { return alibi; }
    public void setAlibi(String alibi) { this.alibi = alibi; }
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
