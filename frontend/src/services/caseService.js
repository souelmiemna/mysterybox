import api from './api';

export const caseService = {
  list: (params) => api.get('/cases', { params }).then((r) => r.data),
  featured: () => api.get('/cases/featured').then((r) => r.data),
  get: (id) => api.get(`/cases/${id}`).then((r) => r.data),
  stats: () => api.get('/stats').then((r) => r.data),
  suspects: (caseId) => api.get(`/cases/${caseId}/suspects`).then((r) => r.data),
  evidence: (caseId) => api.get(`/cases/${caseId}/evidence`).then((r) => r.data),
};
