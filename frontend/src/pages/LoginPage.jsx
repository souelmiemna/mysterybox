import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { errorMessage } from '../services/api';

export default function LoginPage() {
  const { login } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const expired = new URLSearchParams(location.search).get('expired');

  const [form, setForm] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    if (!form.username.trim() || !form.password) {
      setError('Enter your username and password.');
      return;
    }
    setBusy(true);
    setError('');
    try {
      await login(form.username.trim(), form.password);
      toast.success('Welcome back, detective.');
      navigate(location.state?.from || '/cases', { replace: true });
    } catch (err) {
      setError(errorMessage(err, 'Login failed.'));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="auth-page">
      <form className="auth-card paper" onSubmit={submit} noValidate>
        <div className="seal">M</div>
        <h1>Access the Archive</h1>
        <p className="muted">Show your credentials, investigator.</p>
        {expired && <div className="notice">Your session expired. Please log in again.</div>}
        {error && <div className="form-error" role="alert">{error}</div>}

        <div className="field">
          <label htmlFor="username">Username or email</label>
          <input id="username" name="username" value={form.username} onChange={change} autoComplete="username" autoFocus />
        </div>
        <div className="field">
          <label htmlFor="password">Password</label>
          <input id="password" name="password" type="password" value={form.password} onChange={change} autoComplete="current-password" />
        </div>
        <button className="btn btn-primary btn-block" disabled={busy}>{busy ? 'Checking...' : 'Log in'}</button>
        <p className="auth-alt">New here? <Link to="/register">Create an account</Link></p>
      </form>
    </div>
  );
}
