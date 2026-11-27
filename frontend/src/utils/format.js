export const CATEGORIES = ['MURDER', 'THEFT', 'DISAPPEARANCE', 'FRAUD', 'HISTORICAL', 'PSYCHOLOGICAL'];
export const DIFFICULTIES = ['EASY', 'MEDIUM', 'HARD', 'EXPERT'];
export const EVIDENCE_TYPES = ['DOCUMENT', 'PHOTO', 'MESSAGE', 'AUDIO_TRANSCRIPT', 'OBJECT', 'REPORT', 'WITNESS_STATEMENT'];
export const PUZZLE_TYPES = ['CIPHER', 'LOGIC', 'QUESTION', 'CODE', 'TIMELINE', 'COMBINATION'];
export const CASE_STATUSES = ['DRAFT', 'PENDING', 'PUBLISHED', 'ARCHIVED'];

/** MURDER -> Murder, WITNESS_STATEMENT -> Witness statement */
export function label(value) {
  if (!value) return '';
  const s = String(value).toLowerCase().replace(/_/g, ' ');
  return s.charAt(0).toUpperCase() + s.slice(1);
}

export function formatDuration(minutes) {
  if (!minutes) return '-';
  if (minutes < 60) return `${minutes} min`;
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return m ? `${h} h ${m} min` : `${h} h`;
}

export function formatDate(iso) {
  if (!iso) return '-';
  return new Date(iso).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' });
}

export const EVIDENCE_ICONS = {
  DOCUMENT: '📄',
  PHOTO: '📷',
  MESSAGE: '✉️',
  AUDIO_TRANSCRIPT: '🎙️',
  OBJECT: '🔍',
  REPORT: '📋',
  WITNESS_STATEMENT: '🗣️',
};

export const PROGRESS_LABELS = {
  NOT_STARTED: 'Unopened',
  IN_PROGRESS: 'Under investigation',
  COMPLETED: 'Closed',
};

/** Parses the public puzzle JSON safely. */
export function parsePuzzleData(raw) {
  if (!raw) return {};
  try {
    return JSON.parse(raw);
  } catch {
    return {};
  }
}

export function initials(name = '') {
  return name
    .replace(/^(Dr\.|Lady|Lord|Mr\.|Mrs\.)\s+/i, '')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0].toUpperCase())
    .join('');
}
