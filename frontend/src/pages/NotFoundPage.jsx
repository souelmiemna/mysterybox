import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="container page center">
      <div className="stamp stamp-red big-stamp">FILE NOT FOUND</div>
      <h1 className="page-title">404</h1>
      <p className="muted">This page was removed from the archive.</p>
      <Link to="/" className="btn btn-primary">Back to the entrance</Link>
    </div>
  );
}
