import { useState } from 'react';
import OrderingInput from './OrderingInput';
import { label, parsePuzzleData } from '../../utils/format';

/** One puzzle: instructions, answer interface (depends on the puzzle type), feedback and hints. */
export default function PuzzleCard({ puzzle, onSubmit, onHint }) {
  const data = parsePuzzleData(puzzle.puzzleData);
  const events = data.events || null;
  const options = data.options || null;

  const [answer, setAnswer] = useState('');
  const [order, setOrder] = useState(events ? events.map((_, i) => i) : []);
  const [feedback, setFeedback] = useState(null);
  const [busy, setBusy] = useState(false);
  const [shake, setShake] = useState(0);

  // ----- locked (previous puzzle not solved yet) -----
  if (!puzzle.available) {
    return (
      <article className="puzzle-card locked">
        <div className="seal seal-sm">🔒</div>
        <div>
          <h3>Puzzle {puzzle.orderNumber}: {puzzle.title}</h3>
          <p className="muted">Sealed. Solve the previous puzzle to break the seal.</p>
        </div>
      </article>
    );
  }

  // ----- solved -----
  if (puzzle.solved) {
    return (
      <article className="puzzle-card solved">
        <div>
          <h3>Puzzle {puzzle.orderNumber}: {puzzle.title}</h3>
          <p className="muted small">{label(puzzle.puzzleType)} · solved in {puzzle.attempts} attempt{puzzle.attempts > 1 ? 's' : ''}</p>
        </div>
        <span className="stamp stamp-green">SOLVED</span>
      </article>
    );
  }

  const currentAnswer = events ? order.map((i) => i + 1).join(',') : answer;

  const submit = async (e) => {
    e.preventDefault();
    if (!currentAnswer.trim()) {
      setFeedback({ correct: false, message: 'Write an answer first.' });
      return;
    }
    setBusy(true);
    try {
      const result = await onSubmit(puzzle, currentAnswer);
      setFeedback(result);
      if (!result.correct) setShake((s) => s + 1);
    } catch {
      /* the parent already showed an error toast */
    } finally {
      setBusy(false);
    }
  };

  const hintsLeft = puzzle.hintsTotal - puzzle.usedHints.length;

  return (
    <article className="puzzle-card active">
      <header className="puzzle-head">
        <div>
          <span className="puzzle-type">{label(puzzle.puzzleType)} puzzle</span>
          <h3>Puzzle {puzzle.orderNumber}: {puzzle.title}</h3>
        </div>
        <span className="points-tag">{puzzle.points} pts{puzzle.finalPuzzle ? ' · final' : ''}</span>
      </header>

      <p className="pre">{puzzle.description}</p>
      {data.ciphertext && <div className="cipher-box">{data.ciphertext}</div>}
      <p className="instructions"><b>Instructions:</b> {puzzle.instructions}</p>

      <form key={shake} className={`puzzle-form ${feedback && !feedback.correct ? 'shake' : ''}`} onSubmit={submit}>
        {events && <OrderingInput events={events} order={order} setOrder={setOrder} disabled={busy} />}
        {options && (
          <div className="options">
            {options.map((o) => (
              <label key={o} className={`option ${answer === o ? 'selected' : ''}`}>
                <input type="radio" name={`p${puzzle.id}`} value={o} checked={answer === o} onChange={() => setAnswer(o)} />
                {o}
              </label>
            ))}
          </div>
        )}
        {!events && !options && (
          <input
            className={`answer-input ${puzzle.puzzleType === 'CODE' ? 'code' : ''}`}
            value={answer}
            onChange={(e) => setAnswer(e.target.value)}
            placeholder={puzzle.puzzleType === 'CODE' ? '- - - -' : 'Type your answer...'}
            maxLength={200}
            disabled={busy}
            aria-label="Answer"
          />
        )}
        <div className="puzzle-actions">
          <button className="btn btn-primary" disabled={busy}>{busy ? 'Checking...' : 'Submit answer'}</button>
          <span className="muted small">Attempts: {puzzle.attempts}</span>
        </div>
      </form>

      {feedback && (
        <div className={`feedback ${feedback.correct ? 'ok' : 'ko'}`} role="status">
          {feedback.message}
          {!feedback.correct && feedback.pointsAwarded < 0 && <b> ({feedback.pointsAwarded} pts)</b>}
        </div>
      )}

      {puzzle.usedHints.length > 0 && (
        <div className="hint-list">
          {puzzle.usedHints.map((h) => (
            <div className="hint-box" key={h.level}>
              <b>Hint {h.level}</b> <span className="muted small">(-{h.cost} pts)</span>
              <p>{h.content}</p>
            </div>
          ))}
        </div>
      )}

      {hintsLeft > 0 ? (
        <button type="button" className="btn btn-ghost btn-sm" onClick={() => onHint(puzzle)}>
          💡 Hint {puzzle.usedHints.length + 1} of {puzzle.hintsTotal}
          {puzzle.nextHintCost != null && ` (-${puzzle.nextHintCost} pts)`}
        </button>
      ) : (
        puzzle.hintsTotal > 0 && <p className="muted small">No more hints for this puzzle.</p>
      )}
    </article>
  );
}
