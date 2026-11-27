import api, { TOKEN_KEY } from './api';

export const authService = {
  async login(username, password) {
    const { data } = await api.post('/auth/login', { username, password });
    localStorage.setItem(TOKEN_KEY, data.token);
    return data.user;
  },
  async register(payload) {
    const { data } = await api.post('/auth/register', payload);
    localStorage.setItem(TOKEN_KEY, data.token);
    return data.user;
  },
  async me() {
    const { data } = await api.get('/auth/me');
    return data;
  },
  logout() {
    localStorage.removeItem(TOKEN_KEY);
  },
  hasToken() {
    return !!localStorage.getItem(TOKEN_KEY);
  },
};
