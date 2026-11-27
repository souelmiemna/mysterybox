export default function Loader({ text = 'Opening the archive...' }) {
  return (
    <div className="loader-wrap" role="status">
      <div className="loader" />
      <p className="muted typewriter">{text}</p>
    </div>
  );
}
