import { socialService } from '../services/socialService';
import useFetch from '../hooks/useFetch';
import Loader from '../components/common/Loader';
import ErrorBox from '../components/common/ErrorBox';
import EmptyState from '../components/common/EmptyState';
import { useAuth } from '../context/AuthContext';

const MEDALS = ['🥇', '🥈', '🥉'];

export default function LeaderboardPage() {
  const { user } = useAuth();
  const { data, loading, error, reload } = useFetch(() => socialService.leaderboard(), []);

  return (
    <div className="container page">
      <p className="eyebrow">Hall of fame</p>
      <h1 className="page-title">Top investigators</h1>
      {loading && <Loader />}
      {error && <ErrorBox message={error.message} onRetry={reload} />}
      {data && data.length === 0 && <EmptyState title="No investigators yet">Be the first to close a case.</EmptyState>}
      {data && data.length > 0 && (
        <div className="paper table-wrap">
          <table className="table">
            <thead>
              <tr><th>Rank</th><th>Investigator</th><th>Points</th><th>Cases solved</th><th>Achievements</th></tr>
            </thead>
            <tbody>
              {data.map((r) => (
                <tr key={r.username} className={user?.username === r.username ? 'me' : ''}>
                  <td className="rank">{MEDALS[r.rank - 1] || `#${r.rank}`}</td>
                  <td><strong>{r.username}</strong></td>
                  <td>{r.totalScore}</td>
                  <td>{r.casesSolved}</td>
                  <td>🏅 {r.achievements}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
