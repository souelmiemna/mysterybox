import { useState } from 'react';
import { errorMessage, fieldErrors } from '../../services/api';
import { useToast } from '../../context/ToastContext';

/** Converts an existing item into form values (null -> empty text, so inputs stay controlled). */
function toValues(fields, initial) {
  const v = {};
  fields.forEach((f) => {
    const raw = initial?.[f.name];
    v[f.name] = f.type === 'checkbox' ? !!raw : raw ?? f.defaultValue ?? '';
  });
  return v;
}

/**
 * Generic form driven by a list of field definitions.
 * fields: [{ name, label, type: text|textarea|number|select|checkbox, options, required, rows, numeric, suggestions, help }]
 * onSubmit(payload) must return a promise; backend validation errors are shown under each field.
 */
export default function FieldForm({ fields, initial, onSubmit, onCancel, submitLabel = 'Save' }) {
  const toast = useToast();
  const [values, setValues] = useState(() => toValues(fields, initial));
  const [errors, setErrors] = useState({});
  const [busy, setBusy] = useState(false);

  const set = (name, value) => setValues((v) => ({ ...v, [name]: value }));

  const buildPayload = () => {
    const payload = {};
    fields.forEach((f) => {
      const v = values[f.name];
      if (f.type === 'checkbox') payload[f.name] = !!v;
      else if (f.type === 'number') payload[f.name] = v === '' ? (f.required ? 0 : null) : Number(v);
      else if (f.type === 'select' && f.numeric) payload[f.name] = v === '' ? null : Number(v);
      else payload[f.name] = v === '' ? null : v;
    });
    return payload;
  };

  const submit = async (e) => {
    e.preventDefault();
    const local = {};
    fields.forEach((f) => {
      if (f.required && f.type !== 'checkbox' && String(values[f.name]).trim() === '') local[f.name] = 'This field is required';
    });
    setErrors(local);
    if (Object.keys(local).length) return;

    setBusy(true);
    try {
      await onSubmit(buildPayload());
    } catch (err) {
      setErrors(fieldErrors(err));
      toast.error(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="admin-form" onSubmit={submit} noValidate>
      <div className="form-grid">
        {fields.map((f) => (
          <div className={`field ${f.type === 'textarea' ? 'wide' : ''} ${f.type === 'checkbox' ? 'check' : ''}`} key={f.name}>
            {f.type === 'checkbox' ? (
              <label>
                <input type="checkbox" checked={values[f.name]} onChange={(e) => set(f.name, e.target.checked)} /> {f.label}
              </label>
            ) : (
              <>
                <label htmlFor={`f-${f.name}`}>{f.label}{f.required && ' *'}</label>
                {f.type === 'textarea' && (
                  <textarea id={`f-${f.name}`} rows={f.rows || 4} value={values[f.name]} onChange={(e) => set(f.name, e.target.value)} />
                )}
                {f.type === 'select' && (
                  <select id={`f-${f.name}`} value={values[f.name]} onChange={(e) => set(f.name, e.target.value)}>
                    {!f.required && <option value="">- none -</option>}
                    {f.options.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
                  </select>
                )}
                {(f.type === 'text' || f.type === 'number' || !f.type) && (
                  <input
                    id={`f-${f.name}`}
                    type={f.type === 'number' ? 'number' : 'text'}
                    list={f.suggestions ? `dl-${f.name}` : undefined}
                    value={values[f.name]}
                    onChange={(e) => set(f.name, e.target.value)}
                  />
                )}
                {f.suggestions && (
                  <datalist id={`dl-${f.name}`}>{f.suggestions.map((s) => <option key={s} value={s} />)}</datalist>
                )}
                {f.help && <small className="muted small">{f.help}</small>}
              </>
            )}
            {errors[f.name] && <small className="field-error">{errors[f.name]}</small>}
          </div>
        ))}
      </div>
      <div className="row">
        <button className="btn btn-primary btn-sm" disabled={busy}>{busy ? 'Saving...' : submitLabel}</button>
        {onCancel && <button type="button" className="btn btn-ghost btn-sm" onClick={onCancel}>Cancel</button>}
      </div>
    </form>
  );
}
