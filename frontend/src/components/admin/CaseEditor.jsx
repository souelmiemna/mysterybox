import { useCallback, useEffect, useState } from 'react';
import { adminService } from '../../services/adminService';
import { errorMessage } from '../../services/api';
import { useToast } from '../../context/ToastContext';
import Loader from '../common/Loader';
import ErrorBox from '../common/ErrorBox';
import FieldForm from './FieldForm';
import ListSection from './ListSection';
import { CATEGORIES, DIFFICULTIES, EVIDENCE_TYPES, PUZZLE_TYPES, label } from '../../utils/format';

const opts = (list) => list.map((v) => ({ value: v, label: label(v) }));

const CASE_FIELDS = [
  { name: 'title', label: 'Title', required: true },
  { name: 'category', label: 'Category', type: 'select', required: true, options: opts(CATEGORIES), defaultValue: 'MURDER' },
  { name: 'difficulty', label: 'Difficulty', type: 'select', required: true, options: opts(DIFFICULTIES), defaultValue: 'EASY' },
  { name: 'estimatedDuration', label: 'Estimated duration (minutes)', type: 'number', required: true, defaultValue: 45 },
  { name: 'location', label: 'Location' },
  { name: 'incidentDate', label: 'Date of the incident' },
  { name: 'coverImage', label: 'Cover image name', suggestions: ['midnight-room', 'missing-painting', 'last-message', 'default'], help: 'File name (without .svg) in frontend/public/covers' },
  { name: 'description', label: 'Short description (max 600 characters)', type: 'textarea', rows: 3, required: true },
  { name: 'story', label: 'Story (separate paragraphs with a blank line)', type: 'textarea', rows: 8 },
  { name: 'background', label: 'Background and victim information', type: 'textarea', rows: 6 },
  { name: 'objectives', label: 'Objectives (one per line)', type: 'textarea', rows: 4 },
];

const SUSPECT_FIELDS = [
  { name: 'name', label: 'Name', required: true },
  { name: 'age', label: 'Age', type: 'number' },
  { name: 'occupation', label: 'Occupation' },
  { name: 'relationship', label: 'Relationship with the victim' },
  { name: 'imageUrl', label: 'Image URL (optional)' },
  { name: 'description', label: 'Description', type: 'textarea', rows: 3 },
  { name: 'motive', label: 'Motive', type: 'textarea', rows: 2 },
  { name: 'alibi', label: 'Alibi', type: 'textarea', rows: 2 },
];

const HINT_FIELDS = [
  { name: 'hintLevel', label: 'Level (1, 2 or 3)', type: 'number', required: true, defaultValue: 1 },
  { name: 'pointsCost', label: 'Points cost', type: 'number', required: true, defaultValue: 10 },
  { name: 'hintContent', label: 'Hint text', type: 'textarea', rows: 2, required: true },
];

export default function CaseEditor({ caseId, onBack, onOpen }) {
  const toast = useToast();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(!!caseId);
  const [error, setError] = useState(null);

  const load = useCallback(async () => {
    if (!caseId) return;
    setLoading(true);
    setError(null);
    try {
      setData(await adminService.caseDetail(caseId));
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setLoading(false);
    }
  }, [caseId]);

  useEffect(() => {
    load();
  }, [load]);

  // run an admin action, then reload the case
  const act = (fn) => async (...args) => {
    await fn(...args);
    await load();
  };

  const saveCase = async (payload) => {
    if (caseId) {
      await adminService.updateCase(caseId, payload);
      toast.success('Case saved');
      await load();
    } else {
      const created = await adminService.createCase(payload);
      toast.success('Case created. Now add suspects, evidence and puzzles.');
      onOpen(created.id);
    }
  };

  if (loading) return <Loader />;
  if (error) return <ErrorBox message={error} onRetry={load} />;

  const suspectOptions = (data?.suspects || []).map((s) => ({ value: s.id, label: s.name }));
  const evidenceOptions = (data?.evidence || []).map((e) => ({ value: e.id, label: e.title }));

  const EVIDENCE_FIELDS = [
    { name: 'title', label: 'Title', required: true },
    { name: 'type', label: 'Type', type: 'select', required: true, options: opts(EVIDENCE_TYPES), defaultValue: 'DOCUMENT' },
    { name: 'suspectId', label: 'Related suspect', type: 'select', numeric: true, options: suspectOptions },
    { name: 'filePath', label: 'File path / image (optional)' },
    { name: 'initial', label: 'Initial evidence (visible when the investigation starts)', type: 'checkbox' },
    { name: 'content', label: 'Content', type: 'textarea', rows: 6 },
  ];

  const PUZZLE_FIELDS = [
    { name: 'title', label: 'Title', required: true },
    { name: 'puzzleType', label: 'Type', type: 'select', required: true, options: opts(PUZZLE_TYPES), defaultValue: 'QUESTION' },
    { name: 'orderNumber', label: 'Order (1, 2, 3...)', type: 'number', required: true, defaultValue: (data?.puzzles.length || 0) + 1 },
    { name: 'points', label: 'Points', type: 'number', required: true, defaultValue: 100 },
    { name: 'correctAnswer', label: 'Correct answer', required: true, help: 'Several accepted answers: separate with |. Timeline: event numbers like 3,1,2' },
    { name: 'unlockedEvidenceId', label: 'Evidence unlocked when solved', type: 'select', numeric: true, options: evidenceOptions },
    { name: 'finalPuzzle', label: 'Final puzzle', type: 'checkbox' },
    { name: 'description', label: 'Description', type: 'textarea', rows: 3 },
    { name: 'instructions', label: 'Instructions', type: 'textarea', rows: 2 },
    { name: 'puzzleData', label: 'Public data (JSON)', type: 'textarea', rows: 3, help: 'Examples: {"ciphertext":"WKH"}  {"options":["A","B"]}  {"events":["first","second"]}' },
  ];

  const SOLUTION_FIELDS = [
    { name: 'culpritSuspectId', label: 'Culprit', type: 'select', numeric: true, required: true, options: suspectOptions },
    { name: 'trueMotive', label: 'True motive', type: 'textarea', rows: 2 },
    { name: 'fullExplanation', label: 'Full explanation (revealed after the accusation)', type: 'textarea', rows: 6 },
  ];

  return (
    <div className="case-editor">
      <button className="back-link link-btn" onClick={onBack}>← All cases</button>
      <h2>{caseId ? `Edit: ${data.info.title}` : 'New case'}</h2>

      <section className="admin-card">
        <h3>Case information</h3>
        <FieldForm
          key={caseId || 'new'}
          fields={CASE_FIELDS}
          initial={caseId ? data.info : null}
          submitLabel={caseId ? 'Save case' : 'Create case'}
          onSubmit={saveCase}
        />
        {caseId && <p className="muted small">To publish, use the status selector in the cases list (a case needs 2 suspects, 1 puzzle and a solution).</p>}
      </section>

      {caseId && (
        <>
          <ListSection
            title="Suspects"
            addLabel="Add suspect"
            items={data.suspects}
            fields={SUSPECT_FIELDS}
            onAdd={act((p) => adminService.addSuspect(caseId, p))}
            onUpdate={act((id, p) => adminService.updateSuspect(id, p))}
            onDelete={act((id) => adminService.deleteSuspect(id))}
            renderItem={(s) => <><strong>{s.name}</strong> <span className="muted small">{s.occupation}</span></>}
          />

          <ListSection
            title="Evidence"
            addLabel="Add evidence"
            items={data.evidence}
            fields={EVIDENCE_FIELDS}
            onAdd={act((p) => adminService.addEvidence(caseId, p))}
            onUpdate={act((id, p) => adminService.updateEvidence(id, p))}
            onDelete={act((id) => adminService.deleteEvidence(id))}
            renderItem={(e) => (
              <>
                <strong>{e.title}</strong> <span className="muted small">{label(e.type)}</span>
                {e.initial && <span className="tag">initial</span>}
              </>
            )}
          />

          <ListSection
            title="Puzzles and hints"
            addLabel="Add puzzle"
            items={data.puzzles}
            fields={PUZZLE_FIELDS}
            onAdd={act((p) => adminService.addPuzzle(caseId, p))}
            onUpdate={act((id, p) => adminService.updatePuzzle(id, p))}
            onDelete={act((id) => adminService.deletePuzzle(id))}
            renderItem={(p) => (
              <>
                <strong>{p.orderNumber}. {p.title}</strong> <span className="muted small">{label(p.puzzleType)} · {p.points} pts</span>
                {p.finalPuzzle && <span className="tag">final</span>}
                <div className="muted small">Answer: <code>{p.correctAnswer}</code></div>
              </>
            )}
            extra={(p) => (
              <ListSection
                nested
                title="Hints"
                addLabel="Add hint"
                items={p.hints}
                fields={HINT_FIELDS}
                onAdd={act((h) => adminService.addHint(p.id, h))}
                onUpdate={act((id, h) => adminService.updateHint(id, h))}
                onDelete={act((id) => adminService.deleteHint(id))}
                renderItem={(h) => <><b>Level {h.hintLevel}</b> (-{h.pointsCost}) {h.hintContent}</>}
              />
            )}
          />

          <section className="admin-card">
            <h3>Solution</h3>
            <FieldForm
              key={`sol-${data.solution?.culpritSuspectId ?? 'none'}`}
              fields={SOLUTION_FIELDS}
              initial={data.solution}
              submitLabel="Save solution"
              onSubmit={async (p) => {
                await adminService.setSolution(caseId, p);
                toast.success('Solution saved');
                await load();
              }}
            />
          </section>
        </>
      )}
    </div>
  );
}
