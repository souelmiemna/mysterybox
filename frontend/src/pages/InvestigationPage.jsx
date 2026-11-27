import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { caseService } from '../services/caseService';
import { progressService } from '../services/progressService';
import { puzzleService } from '../services/puzzleService';
import { socialService } from '../services/socialService';
import { errorMessage } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Loader from '../components/common/Loader';
import ErrorBox from '../components/common/ErrorBox';
import CaseFileTab from '../components/investigation/CaseFileTab';
import SuspectsTab from '../components/investigation/SuspectsTab';
import EvidenceTab from '../components/investigation/EvidenceTab';
import PuzzlesTab from '../components/investigation/PuzzlesTab';
import NotesPanel from '../components/investigation/NotesPanel';
import AccusationPanel from '../components/investigation/AccusationPanel';
import UnlockOverlay from '../components/investigation/UnlockOverlay';

/** The investigation room: everything about one case, in tabs. */
export default function InvestigationPage() {
  const { caseId } = useParams();
  const { refreshUser } = useAuth();
  const toast = useToast();

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [info, setInfo] = useState(null);
  const [progress, setProgress] = useState(null);
  const [suspects, setSuspects] = useState([]);
  const [evidence, setEvidence] = useState([]);
  const [puzzles, setPuzzles] = useState([]);
  const [notes, setNotes] = useState([]);
  const [result, setResult] = useState(null);
  const [tab, setTab] = useState('file');
  const [newEvidenceIds, setNewEvidenceIds] = useState([]);
  const [unlock, setUnlock] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      // start() is idempotent: it opens the case the first time and returns the existing progress afterwards.
      const prog = await progressService.start(caseId);
      const [detail, sus, ev, pz, nt] = await Promise.all([
        caseService.get(caseId),
        caseService.suspects(caseId),
        caseService.evidence(caseId),
        puzzleService.list(caseId),
        socialService.notes(caseId),
      ]);
      setInfo(detail);
      setProgress(prog);
      setSuspects(sus);
      setEvidence(ev);
      setPuzzles(pz);
      setNotes(nt);
      setResult(prog.status === 'COMPLETED' ? await progressService.result(caseId) : null);
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setLoading(false);
    }
  }, [caseId]);

  useEffect(() => {
    load();
  }, [load]);

  // Refreshes progress, puzzles and (when needed) evidence after something changed on the server.
  const refreshGame = async (withEvidence) => {
    const [prog, pz, ev] = await Promise.all([
      progressService.get(caseId),
      puzzleService.list(caseId),
      withEvidence ? caseService.evidence(caseId) : Promise.resolve(null),
    ]);
    setProgress(prog);
    setPuzzles(pz);
    if (ev) setEvidence(ev);
    refreshUser();
  };

  const submitAnswer = async (puzzle, answer) => {
    try {
      const res = await puzzleService.submit(puzzle.id, answer);
      if (res.correct) {
        await refreshGame(!!res.unlocked);
        toast.success(`+${res.pointsAwarded} points`);
        if (res.unlocked) {
          setNewEvidenceIds((ids) => [...ids, res.unlocked.id]);
          setUnlock(res.unlocked);
        } else if (res.allSolved) {
          toast.info('All puzzles solved. The accusation tab is now open!');
        }
      } else {
        // attempts counter and score changed
        refreshGame(false).catch(() => {});
      }
      return res;
    } catch (e) {
      toast.error(errorMessage(e));
      throw e;
    }
  };

  const requestHint = async (puzzle) => {
    try {
      const res = await puzzleService.hint(puzzle.id);
      toast.info(`Hint ${res.level} revealed (-${res.cost} points)`);
      await refreshGame(false);
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  const onAccused = async (res) => {
    setResult(res);
    await refreshGame(false);
    toast.success(res.correct ? 'Case solved!' : 'Case closed.');
  };

  if (loading) return <Loader text="Opening the case file..." />;
  if (error) {
    return (
      <div className="container page">
        <ErrorBox message={error} onRetry={load} />
        <Link to="/cases" className="back-link">← Back to cases</Link>
      </div>
    );
  }

  const unlockedCount = evidence.filter((e) => !e.locked).length;
  const percent = progress.totalPuzzles ? Math.round((progress.solvedPuzzles / progress.totalPuzzles) * 100) : 0;

  const tabs = [
    { id: 'file', label: 'Case file' },
    { id: 'suspects', label: `Suspects (${suspects.length})` },
    { id: 'evidence', label: `Evidence (${unlockedCount}/${evidence.length})` },
    { id: 'puzzles', label: `Puzzles (${progress.solvedPuzzles}/${progress.totalPuzzles})` },
    { id: 'notes', label: `Notes (${notes.length})` },
    { id: 'accuse', label: progress.status === 'COMPLETED' ? 'Verdict' : 'Accusation' },
  ];

  return (
    <div className="container page room">
      <Link to={`/cases/${caseId}`} className="back-link">← Case overview</Link>

      <header className="room-header">
        <div>
          <p className="eyebrow">Investigation room</p>
          <h1 className="page-title">{info.title}</h1>
        </div>
        <div className="room-score">
          <b>{progress.score}</b><span>case score</span>
        </div>
      </header>

      <div className="progress-wrap" aria-label={`Progress ${percent}%`}>
        <div className="progress-bar"><div className="progress-fill" style={{ width: `${percent}%` }} /></div>
        <span className="muted small">{progress.solvedPuzzles}/{progress.totalPuzzles} puzzles · {progress.hintsUsed} hint(s) used</span>
      </div>

      <div className="tabs" role="tablist">
        {tabs.map((t) => (
          <button
            key={t.id}
            role="tab"
            aria-selected={tab === t.id}
            className={`tab ${tab === t.id ? 'active' : ''} ${t.id === 'evidence' && newEvidenceIds.length ? 'has-new' : ''}`}
            onClick={() => {
              setTab(t.id);
              if (t.id === 'evidence') setTimeout(() => setNewEvidenceIds([]), 4000);
            }}
          >
            {t.label}
          </button>
        ))}
      </div>

      <div className="tab-panel" role="tabpanel">
        {tab === 'file' && <CaseFileTab info={info} />}
        {tab === 'suspects' && <SuspectsTab suspects={suspects} />}
        {tab === 'evidence' && <EvidenceTab evidence={evidence} suspects={suspects} newIds={newEvidenceIds} />}
        {tab === 'puzzles' && (
          progress.status === 'COMPLETED'
            ? <p className="muted">This case is closed. You can still read the evidence and your notes.</p>
            : <PuzzlesTab puzzles={puzzles} onSubmit={submitAnswer} onHint={requestHint} />
        )}
        {tab === 'notes' && <NotesPanel caseId={caseId} notes={notes} setNotes={setNotes} />}
        {tab === 'accuse' && (
          <AccusationPanel caseId={caseId} suspects={suspects} progress={progress} result={result} onAccused={onAccused} />
        )}
      </div>

      {unlock && (
        <UnlockOverlay
          evidence={unlock}
          onClose={() => setUnlock(null)}
          onExamine={() => {
            setUnlock(null);
            setTab('evidence');
          }}
        />
      )}
    </div>
  );
}
