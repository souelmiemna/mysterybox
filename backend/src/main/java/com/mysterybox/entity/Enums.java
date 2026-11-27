package com.mysterybox.entity;

/** All enumerations used by the entities (stored as text in MySQL). */
public final class Enums {
    private Enums() {}

    public enum Role { USER, ADMIN }
    public enum CaseStatus { DRAFT, PENDING, PUBLISHED, ARCHIVED }
    public enum Difficulty { EASY, MEDIUM, HARD, EXPERT }
    public enum Category { MURDER, THEFT, DISAPPEARANCE, FRAUD, HISTORICAL, PSYCHOLOGICAL }
    public enum EvidenceType { DOCUMENT, PHOTO, MESSAGE, AUDIO_TRANSCRIPT, OBJECT, REPORT, WITNESS_STATEMENT }
    public enum PuzzleType { CIPHER, LOGIC, QUESTION, CODE, TIMELINE, COMBINATION }
    public enum ProgressStatus { IN_PROGRESS, COMPLETED }
}
