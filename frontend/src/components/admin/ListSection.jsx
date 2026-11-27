import { useState } from 'react';
import FieldForm from './FieldForm';
import { errorMessage } from '../../services/api';
import { useToast } from '../../context/ToastContext';

/**
 * A list of items with "add", "edit" and "delete" (used for suspects, evidence, puzzles and hints).
 * onAdd(payload) / onUpdate(id, payload) must return a promise; onDelete(id) too.
 */
export default function ListSection({ title, items, fields, renderItem, onAdd, onUpdate, onDelete, addLabel, nested, extra }) {
  const toast = useToast();
  const [mode, setMode] = useState(null); // null | 'new' | item id

  const remove = async (item) => {
    if (!window.confirm('Delete this item? This cannot be undone.')) return;
    try {
      await onDelete(item.id);
      toast.success('Deleted');
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  return (
    <section className={nested ? 'list-section nested' : 'list-section admin-card'}>
      <div className="row between">
        {nested ? <h4>{title}</h4> : <h3>{title} <small>({items.length})</small></h3>}
        {mode !== 'new' && (
          <button className="btn btn-gold btn-sm" onClick={() => setMode('new')}>+ {addLabel || 'Add'}</button>
        )}
      </div>

      {items.length === 0 && mode !== 'new' && <p className="muted small">Nothing here yet.</p>}

      {items.map((item) => (
        <div className="admin-item" key={item.id}>
          {mode === item.id ? (
            <FieldForm
              fields={fields}
              initial={item}
              submitLabel="Save changes"
              onCancel={() => setMode(null)}
              onSubmit={async (payload) => {
                await onUpdate(item.id, payload);
                toast.success('Saved');
                setMode(null);
              }}
            />
          ) : (
            <>
              <div className="admin-item-main">{renderItem(item)}</div>
              <div className="row">
                <button className="btn btn-ghost btn-sm" onClick={() => setMode(item.id)}>Edit</button>
                <button className="btn btn-danger btn-sm" onClick={() => remove(item)}>Delete</button>
              </div>
              {extra && extra(item)}
            </>
          )}
        </div>
      ))}

      {mode === 'new' && (
        <div className="admin-item">
          <FieldForm
            fields={fields}
            submitLabel={addLabel || 'Add'}
            onCancel={() => setMode(null)}
            onSubmit={async (payload) => {
              await onAdd(payload);
              toast.success('Added');
              setMode(null);
            }}
          />
        </div>
      )}
    </section>
  );
}
