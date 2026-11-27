export default function ErrorBox({ message, onRetry }) {
  return (
    <div className="error-box" role="alert">
      <strong>Case file unavailable.</strong>
      <p>{message}</p>
      {onRetry && (
        <button className="btn btn-gold btn-sm" onClick={onRetry}>
          Try again
        </button>
      )}
    </div>
  );
}
