import api from './api';

const get = (url) => api.get(url).then((r) => r.data);
const post = (url, body) => api.post(url, body).then((r) => r.data);
const put = (url, body) => api.put(url, body).then((r) => r.data);

export const adminService = {
  stats: () => get('/admin/stats'),

  users: () => get('/admin/users'),
  changeRole: (id, role) => put(`/admin/users/${id}/role`, { role }),
  deleteUser: (id) => api.delete(`/admin/users/${id}`),

  cases: () => get('/admin/cases'),
  caseDetail: (id) => get(`/admin/cases/${id}`),
  createCase: (body) => post('/cases', body),
  updateCase: (id, body) => put(`/cases/${id}`, body),
  deleteCase: (id) => api.delete(`/cases/${id}`),
  setStatus: (id, status) => api.patch(`/admin/cases/${id}/status`, null, { params: { status } }),
  setSolution: (caseId, body) => put(`/admin/cases/${caseId}/solution`, body),

  addSuspect: (caseId, body) => post(`/admin/cases/${caseId}/suspects`, body),
  updateSuspect: (id, body) => put(`/admin/suspects/${id}`, body),
  deleteSuspect: (id) => api.delete(`/admin/suspects/${id}`),

  addEvidence: (caseId, body) => post(`/admin/cases/${caseId}/evidence`, body),
  updateEvidence: (id, body) => put(`/admin/evidence/${id}`, body),
  deleteEvidence: (id) => api.delete(`/admin/evidence/${id}`),

  addPuzzle: (caseId, body) => post(`/admin/cases/${caseId}/puzzles`, body),
  updatePuzzle: (id, body) => put(`/admin/puzzles/${id}`, body),
  deletePuzzle: (id) => api.delete(`/admin/puzzles/${id}`),

  addHint: (puzzleId, body) => post(`/admin/puzzles/${puzzleId}/hints`, body),
  updateHint: (id, body) => put(`/admin/hints/${id}`, body),
  deleteHint: (id) => api.delete(`/admin/hints/${id}`),
};
