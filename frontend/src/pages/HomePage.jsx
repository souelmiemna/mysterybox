import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { caseService } from '../services/caseService';
import useFetch from '../hooks/useFetch';
import CaseCard from '../components/cases/CaseCard';
import Loader from '../components/common/Loader';
import ErrorBox from '../components/common/ErrorBox';
import { useAuth } from '../context/AuthContext';

/** Counts up from 0 to the target number. */
function Counter({ value }) {
  const [n, setN] = useState(0);
  useEffect(() => {
    let frame;
    const start = performance.now();
    const tick = (now) => {
      const p = Math.min(1, (now - start) / 1200);
      setN(Math.round(value * p));
      if (p < 1) frame = requestAnimationFrame(tick);
    };
    frame = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(frame);
  }, [value]);
  return <>{n}</>;
}

const STEPS = [
  { icon: '📂', title: 'Open the file', text: 'Read the story, study the scene and meet the suspects. Every detail may matter.' },
  { icon: '🧩', title: 'Solve the puzzles', text: 'Break ciphers, crack codes, order the timeline and deduce who could have done it.' },
  { icon: '🔓', title: 'Unlock evidence', text: 'Each solved puzzle opens a new piece of evidence in your archive. Hints cost points.' },
  { icon: '⚖️', title: 'Accuse the culprit', text: 'When the file is complete, name the guilty one. The truth is revealed and you earn your rank.' },
];

export default function HomePage() {
  const { user } = useAuth();
  const featured = useFetch(() => caseService.featured(), [user?.id]);
  const stats = useFetch(() => caseService.stats(), []);

  return (
    <>
      <section className="hero">
        <div className="hero-glow" />
        <div className="container hero-inner">
          <div className="stamp stamp-red hero-stamp">CLASSIFIED</div>
          <p className="eyebrow">The Mystery Archive</p>
          <h1 className="hero-title">Every Case<br />Hides a <em>Truth.</em></h1>
          <p className="hero-sub">
            Step into the archive of unsolved files. Study the suspects, break the codes, unlock the evidence
            and name the culprit before the trail goes cold.
          </p>
          <div className="hero-cta">
            <Link to={user ? '/cases' : '/register'} className="btn btn-primary btn-lg">Begin Investigation</Link>
            <Link to="/cases" className="btn btn-gold btn-lg">Explore Cases</Link>
          </div>
        </div>
      </section>

      <section className="container section">
        <p className="eyebrow">Open files</p>
        <h2 className="section-title">Featured mysteries</h2>
        {featured.loading && <Loader />}
        {featured.error && <ErrorBox message={featured.error.message} onRetry={featured.reload} />}
        {featured.data && (
          <div className="grid grid-3">
            {featured.data.map((c) => <CaseCard key={c.id} item={c} />)}
          </div>
        )}
      </section>

      <section className="section section-dark">
        <div className="container">
          <p className="eyebrow">Method</p>
          <h2 className="section-title">How the investigation works</h2>
          <div className="grid grid-4">
            {STEPS.map((s, i) => (
              <div className="step paper" key={s.title}>
                <span className="step-no">{i + 1}</span>
                <div className="step-icon">{s.icon}</div>
                <h3>{s.title}</h3>
                <p>{s.text}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="container section">
        <div className="stats-row">
          <div className="stat"><b><Counter value={stats.data?.cases ?? 0} /></b><span>Mysteries available</span></div>
          <div className="stat"><b><Counter value={stats.data?.investigators ?? 0} /></b><span>Investigators</span></div>
          <div className="stat"><b><Counter value={stats.data?.casesSolved ?? 0} /></b><span>Cases closed</span></div>
        </div>
      </section>
    </>
  );
}
