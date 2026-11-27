package com.mysterybox.service;

import com.mysterybox.config.ScoringProperties;
import com.mysterybox.entity.CaseProgress;
import com.mysterybox.entity.User;
import com.mysterybox.repository.CaseProgressRepository;
import com.mysterybox.repository.UserRepository;
import org.springframework.stereotype.Service;

/** The ONLY place where scores change. Everything is computed on the server. */
@Service
public class ScoringService {
    private final ScoringProperties props;
    private final CaseProgressRepository progresses;
    private final UserRepository users;

    public ScoringService(ScoringProperties props, CaseProgressRepository progresses, UserRepository users) {
        this.props = props;
        this.progresses = progresses;
        this.users = users;
    }

    public ScoringProperties props() { return props; }

    /**
     * Adds (or removes) points to the case score and to the user's total score.
     * The case score never goes below zero. Returns the real change applied.
     */
    public int apply(CaseProgress progress, int delta) {
        int old = progress.getScore();
        int updated = Math.max(0, old + delta);
        progress.setScore(updated);
        progresses.save(progress);

        User user = progress.getUser();
        user.setTotalScore(Math.max(0, user.getTotalScore() + (updated - old)));
        users.save(user);
        return updated - old;
    }
}
