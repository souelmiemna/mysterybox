import { useEffect } from 'react';
import { EVIDENCE_ICONS, label } from '../../utils/format';

/** Animated notification shown when a solved puzzle unlocks a new piece of evidence. */
export default function UnlockOverlay({ evidence, onClose, onExamine }) {
  useEffect(() => {
    const t = setTimeout(onClose, 6000);
    return () => clearTimeout(t);
  }, [onClose]);

  return (
    <div className="unlock-overlay" onClick={onClose} role="dialog" aria-label="New evidence unlocked">
      <div className="unlock-card" onClick={(e) => e.stopPropagation()}>
        <div className="stamp stamp-green unlock-stamp">EVIDENCE UNLOCKED</div>
        <div className="unlock-icon">{EVIDENCE_ICONS[evidence.type] || '📄'}</div>
        <h3>{evidence.title}</h3>
        <p className="muted-dark">{label(evidence.type)} added to your archive</p>
        <div className="row center-row">
          <button className="btn btn-primary btn-sm" onClick={onExamine}>Examine it</button>
          <button className="btn btn-ghost btn-sm dark-btn" onClick={onClose}>Later</button>
        </div>
      </div>
    </div>
  );
}
