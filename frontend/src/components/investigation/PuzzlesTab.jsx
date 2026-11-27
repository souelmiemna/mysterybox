import PuzzleCard from '../puzzles/PuzzleCard';

export default function PuzzlesTab({ puzzles, onSubmit, onHint }) {
  const solved = puzzles.filter((p) => p.solved).length;
  return (
    <div>
      <p className="muted">
        {solved} of {puzzles.length} puzzles solved. Puzzles must be solved in order. A wrong answer or a hint costs points.
      </p>
      <div className="puzzle-list">
        {puzzles.map((p) => (
          <PuzzleCard key={p.id} puzzle={p} onSubmit={onSubmit} onHint={onHint} />
        ))}
      </div>
    </div>
  );
}
