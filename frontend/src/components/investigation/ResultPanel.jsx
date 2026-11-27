export default function ResultPanel({ result }) {
  return (
    <div className="result-panel paper">
      <div className={`stamp ${result.correct ? 'stamp-green' : 'stamp-red'} big-stamp`}>
        {result.correct ? 'CASE SOLVED' : 'WRONG CULPRIT'}
      </div>
      <h2>{result.correct ? `You were right: it was ${result.culpritName}.` : `You accused ${result.accusedName}, but the culprit was ${result.culpritName}.`}</h2>
      <p className="rating">Rating: <b>{result.rating}</b></p>

      <div className="stats-row small-stats light">
        <div className="stat"><b>{result.finalScore}</b><span>Final score</span></div>
        <div className="stat"><b>{result.puzzlesSolved}/{result.totalPuzzles}</b><span>Puzzles solved</span></div>
        <div className="stat"><b>{result.hintsUsed}</b><span>Hints used</span></div>
        <div className="stat"><b>{result.wrongAttempts}</b><span>Wrong answers</span></div>
        <div className="stat"><b>{result.minutes} min</b><span>Time spent</span></div>
      </div>
      <p className="muted-dark small">
        Bonuses: +{result.completionBonus} for closing the case{result.correct ? `, +${result.accusationBonus} for the correct accusation` : ''}.
      </p>

      <div className="solution">
        <h3>The complete solution</h3>
        <p><b>Motive:</b> {result.trueMotive}</p>
        {(result.fullExplanation || '').split('\n\n').map((p, i) => <p key={i}>{p}</p>)}
      </div>
    </div>
  );
}
