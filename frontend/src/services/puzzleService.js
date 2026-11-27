import api from './api';

export const puzzleService = {
  list: (caseId) => api.get(`/cases/${caseId}/puzzles`).then((r) => r.data),
  submit: (puzzleId, answer) => api.post(`/puzzles/${puzzleId}/submit`, { answer }).then((r) => r.data),
  hint: (puzzleId) => api.post(`/puzzles/${puzzleId}/hint`).then((r) => r.data),
};
