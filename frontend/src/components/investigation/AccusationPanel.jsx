import { useState } from 'react';
import Mugshot from '../common/Mugshot';
import ResultPanel from './ResultPanel';
import { progressService } from '../../services/progressService';
import { errorMessage } from '../../services/api';
import { useToast } from '../../context/ToastContext';

export default function AccusationPanel({ caseId, suspects, progress, result, onAccused }) {
  const toast = useToast();
  const [suspectId, setSuspectId] = useState(null);
  const [motive, setMotive] = useState('');
  const [explanation, setExplanation] = useState('');
  const [confirming, setConfirming] = useState(false);
  const [busy, setBusy] = useState(false);

  if (result) return <ResultPanel result={result} />;

  if (!progress.canAccuse) {
    return (
      <div className="paper doc center">
        <div className="seal">🔒</div>
        <h2>The accusation is sealed</h2>
        <p>Solve all the puzzles before you name the culprit. {progress.totalPuzzles - progress.solvedPuzzles} puzzle(s) remaining.</p>
      </div>
    );
  }

  const submit = async () => {
    setBusy(true);
    try {
      const res = await progressService.accuse(caseId, { suspectId, motive, explanation });
      onAccused(res);
    } catch (e) {
      toast.error(errorMessage(e));
      setBusy(false);
      setConfirming(false);
    }
  };

  return (
    <div className="paper doc">
      <div className="stamp stamp-red doc-stamp">FINAL ACCUSATION</div>
      <h2>Who is guilty?</h2>
      <p>You have only one accusation. Choose carefully, detective.</p>

      <div className="accuse-grid">
        {suspects.map((s) => (
          <button
            type="button"
            key={s.id}
            className={`accuse-card ${suspectId === s.id ? 'selected' : ''}`}
            onClick={() => setSuspectId(s.id)}
            aria-pressed={suspectId === s.id}
          >
            <Mugshot name={s.name} imageUrl={s.imageUrl} />
            <strong>{s.name}</strong>
            <span className="small muted-dark">{s.occupation}</span>
          </button>
        ))}
      </div>

      <div className="field">
        <label htmlFor="motive">Motive (optional)</label>
        <input id="motive" value={motive} onChange={(e) => setMotive(e.target.value)} maxLength={1000} />
      </div>
      <div className="field">
        <label htmlFor="expl">Your explanation (optional)</label>
        <textarea id="expl" rows={5} value={explanation} onChange={(e) => setExplanation(e.target.value)} maxLength={4000} />
      </div>

      {!confirming ? (
        <button className="btn btn-primary" disabled={!suspectId} onClick={() => setConfirming(true)}>
          Make the accusation
        </button>
      ) : (
        <div className="confirm-bar">
          <span>Are you sure? This cannot be undone.</span>
          <button className="btn btn-primary btn-sm" onClick={submit} disabled={busy}>{busy ? 'Sending...' : 'Yes, accuse'}</button>
          <button className="btn btn-ghost btn-sm dark-btn" onClick={() => setConfirming(false)} disabled={busy}>Cancel</button>
        </div>
      )}
    </div>
  );
}
