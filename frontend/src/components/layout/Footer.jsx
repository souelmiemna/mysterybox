import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container footer-inner">
        <div>
          <div className="brand">
            <span className="brand-seal">M</span>
            <span className="brand-text">Mystery<b>Box</b></span>
          </div>
          <p className="muted">An interactive detective archive. Every case hides a truth.</p>
        </div>
        <div className="footer-links">
          <Link to="/cases">Cases</Link>
          <Link to="/leaderboard">Leaderboard</Link>
          <Link to="/register">Join the archive</Link>
        </div>
        <p className="muted small">University Software Engineering mini-project · React · Spring Boot · MySQL</p>
      </div>
    </footer>
  );
}
