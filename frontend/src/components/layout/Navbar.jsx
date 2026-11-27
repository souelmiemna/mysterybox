import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);

  const handleLogout = () => {
    logout();
    setOpen(false);
    toast.info('You have left the archive. See you soon, detective.');
    navigate('/');
  };

  const close = () => setOpen(false);

  return (
    <header className="nav">
      <div className="nav-inner">
        <Link to="/" className="brand" onClick={close}>
          <span className="brand-seal">M</span>
          <span className="brand-text">Mystery<b>Box</b></span>
        </Link>

        <button className="nav-toggle" aria-label="Menu" onClick={() => setOpen((o) => !o)}>
          {open ? '✕' : '☰'}
        </button>

        <nav className={`nav-links ${open ? 'open' : ''}`}>
          <NavLink to="/cases" onClick={close}>Cases</NavLink>
          <NavLink to="/leaderboard" onClick={close}>Leaderboard</NavLink>
          {user && <NavLink to="/favorites" onClick={close}>Favorites</NavLink>}
          {user && <NavLink to="/profile" onClick={close}>Profile</NavLink>}
          {isAdmin && <NavLink to="/admin" onClick={close}>Admin</NavLink>}

          {user ? (
            <div className="nav-user">
              <span className="nav-score" title="Total score">★ {user.totalScore}</span>
              <span className="nav-name">{user.username}</span>
              <button className="btn btn-ghost btn-sm" onClick={handleLogout}>Logout</button>
            </div>
          ) : (
            <div className="nav-user">
              <Link to="/login" className="btn btn-ghost btn-sm" onClick={close}>Log in</Link>
              <Link to="/register" className="btn btn-primary btn-sm" onClick={close}>Join</Link>
            </div>
          )}
        </nav>
      </div>
    </header>
  );
}
