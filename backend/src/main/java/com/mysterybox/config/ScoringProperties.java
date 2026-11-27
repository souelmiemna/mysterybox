package com.mysterybox.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Scoring values, configurable in application.properties (prefix "scoring"). */
@ConfigurationProperties(prefix = "scoring")
public class ScoringProperties {
    private int firstAttemptBonus = 25;
    private int wrongAttemptPenalty = 5;
    private int correctAccusationBonus = 300;
    private int completionBonus = 100;

    public int getFirstAttemptBonus() { return firstAttemptBonus; }
    public void setFirstAttemptBonus(int v) { this.firstAttemptBonus = v; }
    public int getWrongAttemptPenalty() { return wrongAttemptPenalty; }
    public void setWrongAttemptPenalty(int v) { this.wrongAttemptPenalty = v; }
    public int getCorrectAccusationBonus() { return correctAccusationBonus; }
    public void setCorrectAccusationBonus(int v) { this.correctAccusationBonus = v; }
    public int getCompletionBonus() { return completionBonus; }
    public void setCompletionBonus(int v) { this.completionBonus = v; }
}
