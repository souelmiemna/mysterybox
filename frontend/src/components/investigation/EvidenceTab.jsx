import { useState } from 'react';
import { EVIDENCE_ICONS, label } from '../../utils/format';

/** Evidence archive: unlocked items can be opened, locked items show only their title. */
export default function EvidenceTab({ evidence, suspects, newIds }) {
  const [openId, setOpenId] = useState(null);
  const [filter, setFilter] = useState('');
  const suspectName = (id) => suspects.find((s) => s.id === id)?.name;
  const unlockedCount = evidence.filter((e) => !e.locked).length;

  const types = [...new Set(evidence.map((e) => e.type))];
  const list = evidence.filter((e) => !filter || e.type === filter);

  return (
    <div>
      <div className="row between">
        <p className="muted">{unlockedCount} of {evidence.length} pieces of evidence collected.</p>
        <select value={filter} onChange={(e) => setFilter(e.target.value)} aria-label="Filter by type">
          <option value="">All types</option>
          {types.map((t) => <option key={t} value={t}>{label(t)}</option>)}
        </select>
      </div>

      <div className="grid grid-2">
        {list.map((e) => {
          if (e.locked) {
            return (
              <article className="evidence-card locked" key={e.id}>
                <span className="pin" />
                <div className="seal seal-sm">🔒</div>
                <div>
                  <h3>{e.title}</h3>
                  <p className="muted small">{label(e.type)} · locked. Solve a puzzle to unlock it.</p>
                </div>
              </article>
            );
          }
          const open = openId === e.id;
          return (
            <article
              className={`evidence-card paper ${newIds.includes(e.id) ? 'is-new' : ''} ${open ? 'open' : ''}`}
              key={e.id}
            >
              <span className="pin" />
              <button className="evidence-head" onClick={() => setOpenId(open ? null : e.id)} aria-expanded={open}>
                <span className="ev-icon">{EVIDENCE_ICONS[e.type]}</span>
                <span>
                  <strong>{e.title}</strong>
                  <span className="muted-dark small block">
                    {label(e.type)}{e.suspectId ? ` · ${suspectName(e.suspectId) || ''}` : ''}
                    {newIds.includes(e.id) && <b className="new-tag"> NEW</b>}
                  </span>
                </span>
                <span className="chev">{open ? '−' : '+'}</span>
              </button>
              {open && <div className="evidence-body pre typed">{e.content}</div>}
            </article>
          );
        })}
      </div>
    </div>
  );
}
