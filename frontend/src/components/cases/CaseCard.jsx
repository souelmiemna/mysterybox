import { Link } from 'react-router-dom';
import Cover from '../common/Cover';
import { CategoryTag, DifficultyBadge, StatusStamp } from '../common/Badges';
import { formatDuration } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';

/** One case file in the explorer. */
export default function CaseCard({ item, onToggleFavorite }) {
  const { user } = useAuth();
  const status = item.progressStatus;
  const cta = status === 'COMPLETED' ? 'Review case' : status === 'IN_PROGRESS' ? 'Continue investigation' : 'Start investigation';

  return (
    <article className="case-card">
      <div className="case-cover-wrap">
        <Cover name={item.coverImage} alt={item.title} />
        <div className="case-cover-overlay" />
        <span className="case-number">FILE No. {String(item.id).padStart(3, '0')}</span>
        {user && (
          <button
            className={`fav-btn ${item.favorite ? 'on' : ''}`}
            title={item.favorite ? 'Remove from favorites' : 'Add to favorites'}
            aria-label="Toggle favorite"
            onClick={() => onToggleFavorite?.(item)}
          >
            {item.favorite ? '♥' : '♡'}
          </button>
        )}
        <div className="case-stamp"><StatusStamp status={status} /></div>
      </div>

      <div className="case-body">
        <div className="case-tags">
          <CategoryTag value={item.category} />
          <DifficultyBadge value={item.difficulty} />
        </div>
        <h3><Link to={`/cases/${item.id}`}>{item.title}</Link></h3>
        <p className="case-desc">{item.description}</p>
        <div className="case-meta">
          <span>⏱ {formatDuration(item.estimatedDuration)}</span>
          <span>🧩 {item.puzzleCount} puzzles</span>
          <span>👤 {item.suspectCount} suspects</span>
        </div>
        <div className="case-actions">
          <Link to={`/investigate/${item.id}`} className="btn btn-primary btn-sm">{cta}</Link>
          <Link to={`/cases/${item.id}`} className="btn btn-ghost btn-sm">Case file</Link>
        </div>
      </div>
    </article>
  );
}
