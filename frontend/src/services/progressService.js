import api from './api';

export const progressService = {
  start: (caseId) => api.post(`/cases/${caseId}/start`).then((r) => r.data),
  get: (caseId) => api.get(`/progress/${caseId}`).then((r) => r.data),
  myCases: () => api.get('/progress/my-cases').then((r) => r.data),
  accuse: (caseId, payload) => api.post(`/cases/${caseId}/accuse`, payload).then((r) => r.data),
  result: (caseId) => api.get(`/progress/${caseId}/result`).then((r) => r.data),
};
