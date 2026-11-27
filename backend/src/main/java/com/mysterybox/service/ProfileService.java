package com.mysterybox.service;

import com.mysterybox.dto.GameDtos.LeaderboardEntry;
import com.mysterybox.dto.GameDtos.PublicStats;
import com.mysterybox.dto.ProfileDtos.*;
import com.mysterybox.entity.CaseProgress;
import com.mysterybox.entity.Enums.CaseStatus;
import com.mysterybox.entity.Enums.ProgressStatus;
import com.mysterybox.entity.Enums.Role;
import com.mysterybox.entity.User;
import com.mysterybox.exception.ApiException;
import com.mysterybox.repository.*;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Profile, achievements/badges (computed from the user's activity), leaderboard and public statistics. */
@Service
@Transactional(readOnly = true)
public class ProfileService {
    private final UserRepository users;
    private final CaseProgressRepository progresses;
    private final PuzzleAttemptRepository attempts;
    private final FavoriteRepository favorites;
    private final AccusationRepository accusations;
    private final MysteryCaseRepository cases;

    public ProfileService(UserRepository users, CaseProgressRepository progresses, PuzzleAttemptRepository attempts,
                          FavoriteRepository favorites, AccusationRepository accusations, MysteryCaseRepository cases) {
        this.users = users;
        this.progresses = progresses;
        this.attempts = attempts;
        this.favorites = favorites;
        this.accusations = accusations;
        this.cases = cases;
    }

    public ProfileDto profile(Long userId) {
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        List<CaseProgress> list = progresses.findByUserIdOrderByStartedAtDesc(userId);
        long completed = list.stream().filter(p -> p.getStatus() == ProgressStatus.COMPLETED).count();
        long inProgress = list.size() - completed;

        List<HistoryItem> history = new ArrayList<>();
        for (CaseProgress p : list) {
            Boolean correct = accusations.findByCaseProgressId(p.getId()).map(a -> a.isCorrect()).orElse(null);
            history.add(new HistoryItem(p.getMysteryCase().getId(), p.getMysteryCase().getTitle(),
                    p.getMysteryCase().getCoverImage(), p.getStatus().name(), p.getScore(), correct,
                    p.getStartedAt(), p.getCompletedAt()));
        }
        return new ProfileDto(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name(), u.getCreatedAt(),
                u.getTotalScore(), badge(u.getTotalScore()), completed, inProgress,
                accusations.countByCaseProgressUserIdAndCorrectTrue(userId),
                attempts.countSolvedPuzzlesByUser(userId), favorites.countByUserId(userId),
                achievements(u, list), history);
    }

    public List<LeaderboardEntry> leaderboard() {
        List<User> top = users.findByRoleOrderByTotalScoreDesc(Role.USER, PageRequest.of(0, 50));
        List<LeaderboardEntry> result = new ArrayList<>();
        int rank = 1;
        for (User u : top) {
            List<CaseProgress> list = progresses.findByUserIdOrderByStartedAtDesc(u.getId());
            long unlocked = achievements(u, list).stream().filter(AchievementDto::unlocked).count();
            result.add(new LeaderboardEntry(rank++, u.getUsername(), u.getTotalScore(),
                    accusations.countByCaseProgressUserIdAndCorrectTrue(u.getId()), (int) unlocked));
        }
        return result;
    }

    public PublicStats publicStats() {
        return new PublicStats(cases.countByStatus(CaseStatus.PUBLISHED), users.countByRole(Role.USER),
                progresses.countByStatus(ProgressStatus.COMPLETED));
    }

    static String badge(int score) {
        if (score >= 1200) return "Chief Inspector";
        if (score >= 600) return "Inspector";
        if (score >= 200) return "Detective";
        return "Rookie";
    }

    private List<AchievementDto> achievements(User u, List<CaseProgress> list) {
        long completed = list.stream().filter(p -> p.getStatus() == ProgressStatus.COMPLETED).count();
        boolean noHints = list.stream().anyMatch(p -> p.getStatus() == ProgressStatus.COMPLETED && p.getHintsUsed() == 0);
        long solvedCases = accusations.countByCaseProgressUserIdAndCorrectTrue(u.getId());
        long puzzlesSolved = attempts.countSolvedPuzzlesByUser(u.getId());
        long favs = favorites.countByUserId(u.getId());

        List<AchievementDto> a = new ArrayList<>();
        a.add(new AchievementDto("FIRST_STEPS", "First Steps", "Open your first case file.", !list.isEmpty()));
        a.add(new AchievementDto("CASE_CLOSED", "Case Closed", "Complete a case.", completed >= 1));
        a.add(new AchievementDto("SHARP_MIND", "Sharp Mind", "Name the right culprit.", solvedCases >= 1));
        a.add(new AchievementDto("NO_HINTS", "Unaided", "Complete a case without using any hint.", noHints));
        a.add(new AchievementDto("PUZZLE_SOLVER", "Puzzle Solver", "Solve 10 puzzles.", puzzlesSolved >= 10));
        a.add(new AchievementDto("ARCHIVIST", "Archivist", "Save 3 cases to your favorites.", favs >= 3));
        a.add(new AchievementDto("VETERAN", "Veteran", "Complete 3 cases.", completed >= 3));
        a.add(new AchievementDto("RISING_STAR", "Rising Star", "Reach 500 points.", u.getTotalScore() >= 500));
        a.add(new AchievementDto("MASTER", "Master Detective", "Reach 1500 points.", u.getTotalScore() >= 1500));
        return a;
    }
}
