import api from './api';

export const socialService = {
  favorites: () => api.get('/favorites').then((r) => r.data),
  addFavorite: (caseId) => api.post(`/favorites/${caseId}`),
  removeFavorite: (caseId) => api.delete(`/favorites/${caseId}`),

  notes: (caseId) => api.get(`/notes/${caseId}`).then((r) => r.data),
  addNote: (caseId, content) => api.post(`/notes/${caseId}`, { content }).then((r) => r.data),
  updateNote: (noteId, content) => api.put(`/notes/${noteId}`, { content }).then((r) => r.data),
  deleteNote: (noteId) => api.delete(`/notes/${noteId}`),

  leaderboard: () => api.get('/leaderboard').then((r) => r.data),
  profile: () => api.get('/profile').then((r) => r.data),
};
