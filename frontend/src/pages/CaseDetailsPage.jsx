import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { caseService } from '../services/caseService';
import { progressService } from '../services/progressService';
import { socialService } from '../services/socialService';
import { errorMessage } from '../services/api';
import useFetch from '../hooks/useFetch';
import Loader from '../components/common/Loader';
import ErrorBox from '../components/common/ErrorBox';
import Cover from '../components/common/Cover';
import Mugshot from '../components/common/Mugshot';
import { CategoryTag, DifficultyBadge, StatusStamp } from '../components/common/Badges';
import { EVIDENCE_ICONS, formatDuration, label } from '../utils/format';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function CaseDetailsPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const { data: c, setData, loading, error, reload } = useFetch(() => caseService.get(id), [id, user?.id]);
  const [busy, setBusy] = useState(false);

  if (loading) return <Loader />;
  if (error) return <div className="container page"><ErrorBox message={error.message} onRetry={reload} /></div>;

  const status = c.progressStatus;
  const cta = status === 'COMPLETED' ? 'Review the case' : status === 'IN_PROGRESS' ? 'Continue investigation' : 'Start investigation';

  const start = async () => {
    if (!user) {
      navigate('/login', { state: { from: `/cases/${id}` } });
      return;
    }
    setBusy(true);
    try {
      await progressService.start(id);
      navigate(`/investigate/${id}`);
    } catch (e) {
      toast.error(errorMessage(e));
      setBusy(false);
    }
  };

  const toggleFav = async () => {
    try {
      if (c.favorite) await socialService.removeFavorite(c.id);
      else await socialService.addFavorite(c.id);
      setData({ ...c, favorite: !c.favorite });
      toast.success(c.favorite ? 'Removed from favorites' : 'Saved to favorites');
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  const objectives = (c.objectives || '').split('\n').filter(Boolean);

  return (
    <div className="container page">
      <Link to="/cases" className="back-link">← Back to cases</Link>

      <header className="detail-hero">
        <Cover name={c.coverImage} alt={c.title} className="detail-cover" />
        <div className="detail-head">
          <div className="case-tags">
            <CategoryTag value={c.category} />
            <DifficultyBadge value={c.difficulty} />
            <StatusStamp status={status} />
          </div>
          <h1 className="page-title">{c.title}</h1>
          <p className="lead">{c.description}</p>
          <dl className="facts">
            <div><dt>Location</dt><dd>{c.location || '-'}</dd></div>
            <div><dt>Date of incident</dt><dd>{c.incidentDate || '-'}</dd></div>
            <div><dt>Duration</dt><dd>{formatDuration(c.estimatedDuration)}</dd></div>
            <div><dt>Puzzles</dt><dd>{c.puzzleCount}</dd></div>
          </dl>
          <div className="row">
            <button className="btn btn-primary btn-lg" onClick={start} disabled={busy}>{busy ? 'Opening...' : cta}</button>
            {user && (
              <button className="btn btn-gold" onClick={toggleFav}>{c.favorite ? '♥ In favorites' : '♡ Add to favorites'}</button>
            )}
          </div>
          {!user && <p className="muted small">You need an account to start an investigation.</p>}
        </div>
      </header>

      <section className="two-col">
        <div className="paper doc">
          <div className="stamp stamp-red doc-stamp">CASE FILE</div>
          <h2>The story</h2>
          {(c.story || '').split('\n\n').map((p, i) => <p key={i}>{p}</p>)}
        </div>
        <div className="paper doc">
          <h2>Background</h2>
          <p className="pre">{c.background}</p>
        </div>
      </section>

      <section className="section-tight">
        <h2 className="section-title">Investigation objectives</h2>
        <ul className="objectives">
          {objectives.map((o, i) => <li key={i}>{o}</li>)}
        </ul>
      </section>

      <section className="section-tight">
        <h2 className="section-title">Suspects</h2>
        <div className="suspect-strip">
          {c.suspects.map((s) => (
            <div className="suspect-mini" key={s.id}>
              <Mugshot name={s.name} imageUrl={s.imageUrl} />
              <strong>{s.name}</strong>
              <span className="muted small">{s.occupation}{s.age ? `, ${s.age}` : ''}</span>
            </div>
          ))}
        </div>
      </section>

      <section className="section-tight">
        <h2 className="section-title">Initial evidence</h2>
        <div className="grid grid-3">
          {c.initialEvidence.map((e) => (
            <div className="evidence-mini paper" key={e.id}>
              <span className="pin" />
              <span className="ev-icon">{EVIDENCE_ICONS[e.type]}</span>
              <div><strong>{e.title}</strong><div className="muted small">{label(e.type)}</div></div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
