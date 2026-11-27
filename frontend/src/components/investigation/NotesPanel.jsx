import { useState } from 'react';
import { socialService } from '../../services/socialService';
import { errorMessage } from '../../services/api';
import { useToast } from '../../context/ToastContext';

/** Private notes, saved in the database for this user and this case. */
export default function NotesPanel({ caseId, notes, setNotes }) {
  const toast = useToast();
  const [text, setText] = useState('');
  const [editing, setEditing] = useState(null); // { id, text }
  const [busy, setBusy] = useState(false);

  const add = async (e) => {
    e.preventDefault();
    if (!text.trim()) return toast.error('Write something first.');
    setBusy(true);
    try {
      const note = await socialService.addNote(caseId, text);
      setNotes([note, ...notes]);
      setText('');
      toast.success('Note saved');
    } catch (err) {
      toast.error(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const saveEdit = async () => {
    if (!editing.text.trim()) return toast.error('A note cannot be empty.');
    try {
      const updated = await socialService.updateNote(editing.id, editing.text);
      setNotes(notes.map((n) => (n.id === updated.id ? updated : n)));
      setEditing(null);
      toast.success('Note updated');
    } catch (err) {
      toast.error(errorMessage(err));
    }
  };

  const remove = async (id) => {
    try {
      await socialService.deleteNote(id);
      setNotes(notes.filter((n) => n.id !== id));
    } catch (err) {
      toast.error(errorMessage(err));
    }
  };

  return (
    <div>
      <form className="note-form paper" onSubmit={add}>
        <label htmlFor="note">New note <span className="muted-dark small">(only you can see it)</span></label>
        <textarea id="note" rows={4} value={text} onChange={(e) => setText(e.target.value)} maxLength={5000} placeholder="Jot down your theories..." />
        <button className="btn btn-primary btn-sm" disabled={busy}>Pin note</button>
      </form>

      {notes.length === 0 && <p className="muted center">No notes yet. Good detectives write everything down.</p>}
      <div className="notes-grid">
        {notes.map((n) => (
          <div className="sticky" key={n.id}>
            {editing?.id === n.id ? (
              <>
                <textarea rows={5} value={editing.text} onChange={(e) => setEditing({ ...editing, text: e.target.value })} />
                <div className="row">
                  <button className="btn btn-primary btn-sm" onClick={saveEdit}>Save</button>
                  <button className="btn btn-ghost btn-sm dark-btn" onClick={() => setEditing(null)}>Cancel</button>
                </div>
              </>
            ) : (
              <>
                <p className="handwritten">{n.content}</p>
                <div className="row">
                  <button className="link-btn" onClick={() => setEditing({ id: n.id, text: n.content })}>Edit</button>
                  <button className="link-btn danger" onClick={() => remove(n.id)}>Delete</button>
                </div>
              </>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
