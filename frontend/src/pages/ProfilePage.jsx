import { Link } from 'react-router-dom';
import { socialService } from '../services/socialService';
import useFetch from '../hooks/useFetch';
import Loader from '../components/common/Loader';
import ErrorBox from '../components/common/ErrorBox';
import EmptyState from '../components/common/EmptyState';
import { formatDate, label } from '../utils/format';

export default function ProfilePage() {
  const { data: p, loading, error, reload } = useFetch(() => socialService.profile(), []);
  const favorites = useFetch(() => socialService.favorites(), []);

  if (loading) return <Loader />;
  if (error) return <div className="container page"><ErrorBox message={error.message} onRetry={reload} /></div>;

  const unlocked = p.achievements.filter((a) => a.unlocked);

  return (
    <div className="container page">
      <header className="profile-head paper">
        <div className="seal seal-lg">{p.username.charAt(0).toUpperCase()}</div>
        <div>
          <p className="eyebrow dark">Investigator file</p>
          <h1>{p.username}</h1>
          <p className="muted-dark">{p.email} · member since {formatDate(p.memberSince)}</p>
          <span className="stamp stamp-red">{p.badge}</span>
          {p.role === 'ADMIN' && <span className="stamp stamp-gold">Administrator</span>}
        </div>
        <div className="profile-score"><b>{p.totalScore}</b><span>points</span></div>
      </header>

      <div className="stats-row small-stats">
        <div className="stat"><b>{p.casesCompleted}</b><span>Cases completed</span></div>
        <div className="stat"><b>{p.casesInProgress}</b><span>In progress</span></div>
        <div className="stat"><b>{p.casesSolved}</b><span>Culprits found</span></div>
        <div className="stat"><b>{p.puzzlesSolved}</b><span>Puzzles solved</span></div>
        <div className="stat"><b>{p.favorites}</b><span>Favorites</span></div>
      </div>

      <section className="section-tight">
        <h2 className="section-title">Achievements <small>({unlocked.length}/{p.achievements.length})</small></h2>
        <div className="grid grid-3">
          {p.achievements.map((a) => (
            <div key={a.code} className={`achievement ${a.unlocked ? 'on' : 'off'}`}>
              <div className="medal">{a.unlocked ? '🏅' : '🔒'}</div>
              <div><strong>{a.title}</strong><p>{a.description}</p></div>
            </div>
          ))}
        </div>
      </section>

      <section className="section-tight">
        <h2 className="section-title">Investigation history</h2>
        {p.history.length === 0 ? (
          <EmptyState title="No investigation yet" action={<Link to="/cases" className="btn btn-primary btn-sm">Open a case</Link>}>
            Your closed and open files will appear here.
          </EmptyState>
        ) : (
          <div className="paper table-wrap">
            <table className="table">
              <thead><tr><th>Case</th><th>Status</th><th>Verdict</th><th>Score</th><th>Started</th><th /></tr></thead>
              <tbody>
                {p.history.map((h) => (
                  <tr key={h.caseId}>
                    <td><strong>{h.caseTitle}</strong></td>
                    <td>{h.status === 'COMPLETED' ? 'Closed' : 'In progress'}</td>
                    <td>{h.correct == null ? '-' : h.correct ? '✔ Culprit found' : '✘ Wrong culprit'}</td>
                    <td>{h.score}</td>
                    <td>{formatDate(h.startedAt)}</td>
                    <td><Link to={`/investigate/${h.caseId}`} className="btn btn-ghost btn-sm dark-btn">{label(h.status === 'COMPLETED' ? 'review' : 'continue')}</Link></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="section-tight">
        <h2 className="section-title">Favorite cases</h2>
        {favorites.data && favorites.data.length === 0 && <p className="muted">No favorites yet.</p>}
        {favorites.data && favorites.data.length > 0 && (
          <ul className="fav-list">
            {favorites.data.map((c) => (
              <li key={c.id}><Link to={`/cases/${c.id}`}>♥ {c.title}</Link></li>
            ))}
          </ul>
        )}
      </section>
    </div>
  );
}
