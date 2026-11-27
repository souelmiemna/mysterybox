import { useState } from 'react';
import { adminService } from '../services/adminService';
import { errorMessage } from '../services/api';
import useFetch from '../hooks/useFetch';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Loader from '../components/common/Loader';
import ErrorBox from '../components/common/ErrorBox';
import CaseEditor from '../components/admin/CaseEditor';
import { CASE_STATUSES, formatDate, label } from '../utils/format';

function Dashboard() {
  const { data, loading, error, reload } = useFetch(() => adminService.stats(), []);
  if (loading) return <Loader />;
  if (error) return <ErrorBox message={error.message} onRetry={reload} />;
  const items = [
    ['Users', data.users],
    ['Cases', data.cases],
    ['Published cases', data.publishedCases],
    ['Puzzles', data.puzzles],
    ['Investigations started', data.investigationsStarted],
    ['Investigations completed', data.investigationsCompleted],
  ];
  return (
    <div className="stats-row admin-stats">
      {items.map(([name, value]) => <div className="stat" key={name}><b>{value}</b><span>{name}</span></div>)}
    </div>
  );
}

function Users() {
  const { user: me } = useAuth();
  const toast = useToast();
  const { data, setData, loading, error, reload } = useFetch(() => adminService.users(), []);

  const changeRole = async (u, role) => {
    try {
      const updated = await adminService.changeRole(u.id, role);
      setData((list) => list.map((x) => (x.id === u.id ? updated : x)));
      toast.success(`${u.username} is now ${role}`);
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  const remove = async (u) => {
    if (!window.confirm(`Delete the user "${u.username}" and all their progress?`)) return;
    try {
      await adminService.deleteUser(u.id);
      setData((list) => list.filter((x) => x.id !== u.id));
      toast.success('User deleted');
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  if (loading) return <Loader />;
  if (error) return <ErrorBox message={error.message} onRetry={reload} />;
  return (
    <div className="paper table-wrap">
      <table className="table">
        <thead><tr><th>User</th><th>Email</th><th>Role</th><th>Score</th><th>Joined</th><th /></tr></thead>
        <tbody>
          {data.map((u) => (
            <tr key={u.id}>
              <td><strong>{u.username}</strong></td>
              <td>{u.email}</td>
              <td>
                <select value={u.role} disabled={u.id === me.id} onChange={(e) => changeRole(u, e.target.value)}>
                  <option value="USER">User</option>
                  <option value="ADMIN">Admin</option>
                </select>
              </td>
              <td>{u.totalScore}</td>
              <td>{formatDate(u.createdAt)}</td>
              <td>{u.id !== me.id && <button className="btn btn-danger btn-sm" onClick={() => remove(u)}>Delete</button>}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function Cases({ onEdit }) {
  const toast = useToast();
  const { data, setData, loading, error, reload } = useFetch(() => adminService.cases(), []);

  const setStatus = async (c, status) => {
    try {
      await adminService.setStatus(c.id, status);
      setData((list) => list.map((x) => (x.id === c.id ? { ...x, status } : x)));
      toast.success(`"${c.title}" is now ${label(status)}`);
    } catch (e) {
      toast.error(errorMessage(e));
      reload();
    }
  };

  const remove = async (c) => {
    if (!window.confirm(`Delete "${c.title}" with all its suspects, evidence, puzzles and players' progress?`)) return;
    try {
      await adminService.deleteCase(c.id);
      setData((list) => list.filter((x) => x.id !== c.id));
      toast.success('Case deleted');
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  if (loading) return <Loader />;
  if (error) return <ErrorBox message={error.message} onRetry={reload} />;
  return (
    <>
      <div className="row between">
        <p className="muted">{data.length} case(s)</p>
        <button className="btn btn-primary btn-sm" onClick={() => onEdit(null)}>+ New case</button>
      </div>
      <div className="paper table-wrap">
        <table className="table">
          <thead><tr><th>Title</th><th>Category</th><th>Difficulty</th><th>Content</th><th>Status</th><th /></tr></thead>
          <tbody>
            {data.map((c) => (
              <tr key={c.id}>
                <td><strong>{c.title}</strong></td>
                <td>{label(c.category)}</td>
                <td>{label(c.difficulty)}</td>
                <td className="small">{c.suspects} suspects · {c.evidence} evidence · {c.puzzles} puzzles</td>
                <td>
                  <select value={c.status} onChange={(e) => setStatus(c, e.target.value)}>
                    {CASE_STATUSES.map((s) => <option key={s} value={s}>{label(s)}</option>)}
                  </select>
                </td>
                <td className="nowrap">
                  <button className="btn btn-ghost btn-sm dark-btn" onClick={() => onEdit(c.id)}>Edit</button>{' '}
                  <button className="btn btn-danger btn-sm" onClick={() => remove(c)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}

export default function AdminPage() {
  const [tab, setTab] = useState('dashboard');
  const [editing, setEditing] = useState(undefined); // undefined = list, null = new case, number = case id

  const openEditor = (id) => {
    setTab('cases');
    setEditing(id);
  };

  return (
    <div className="container page">
      <p className="eyebrow">Restricted area</p>
      <h1 className="page-title">Administration</h1>

      <div className="tabs">
        {[['dashboard', 'Dashboard'], ['cases', 'Cases'], ['users', 'Users']].map(([id, name]) => (
          <button key={id} className={`tab ${tab === id ? 'active' : ''}`} onClick={() => { setTab(id); setEditing(undefined); }}>
            {name}
          </button>
        ))}
      </div>

      <div className="tab-panel">
        {tab === 'dashboard' && <Dashboard />}
        {tab === 'users' && <Users />}
        {tab === 'cases' && (editing === undefined
          ? <Cases onEdit={openEditor} />
          : <CaseEditor key={editing ?? 'new'} caseId={editing} onBack={() => setEditing(undefined)} onOpen={openEditor} />)}
      </div>
    </div>
  );
}
