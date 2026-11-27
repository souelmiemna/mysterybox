import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { errorMessage, fieldErrors } from '../services/api';

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function RegisterPage() {
  const { register } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState({ username: '', email: '', password: '', confirmPassword: '' });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  // Same rules as the backend (the backend always checks again).
  const validate = () => {
    const e = {};
    if (form.username.trim().length < 3) e.username = 'Username must be at least 3 characters';
    else if (!/^[A-Za-z0-9_.-]+$/.test(form.username)) e.username = 'Only letters, digits, _ . - are allowed';
    if (!EMAIL_RE.test(form.email)) e.email = 'Enter a valid email address';
    if (form.password.length < 6) e.password = 'Password must be at least 6 characters';
    if (form.confirmPassword !== form.password) e.confirmPassword = 'Passwords do not match';
    return e;
  };

  const submit = async (ev) => {
    ev.preventDefault();
    const v = validate();
    setErrors(v);
    setError('');
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      await register({ ...form, username: form.username.trim(), email: form.email.trim() });
      toast.success('Your badge is ready. Welcome to the archive!');
      navigate('/cases', { replace: true });
    } catch (err) {
      setErrors(fieldErrors(err));
      setError(errorMessage(err, 'Registration failed.'));
    } finally {
      setBusy(false);
    }
  };

  const Field = ({ name, label, type = 'text', autoComplete }) => (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      <input id={name} name={name} type={type} value={form[name]} onChange={change} autoComplete={autoComplete} />
      {errors[name] && <small className="field-error">{errors[name]}</small>}
    </div>
  );

  return (
    <div className="auth-page">
      <form className="auth-card paper" onSubmit={submit} noValidate>
        <div className="seal">M</div>
        <h1>Join the Archive</h1>
        <p className="muted">Create your investigator account.</p>
        {error && <div className="form-error" role="alert">{error}</div>}
        {Field({ name: 'username', label: 'Username', autoComplete: 'username' })}
        {Field({ name: 'email', label: 'Email', type: 'email', autoComplete: 'email' })}
        {Field({ name: 'password', label: 'Password', type: 'password', autoComplete: 'new-password' })}
        {Field({ name: 'confirmPassword', label: 'Confirm password', type: 'password', autoComplete: 'new-password' })}
        <button className="btn btn-primary btn-block" disabled={busy}>{busy ? 'Creating...' : 'Create account'}</button>
        <p className="auth-alt">Already an investigator? <Link to="/login">Log in</Link></p>
      </form>
    </div>
  );
}
