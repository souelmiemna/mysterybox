import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { authService } from '../services/authService';

const AuthContext = createContext(null);

/** Keeps the logged-in user in memory and exposes login / register / logout. */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(authService.hasToken());

  // On page load: if a token exists, ask the backend who we are.
  useEffect(() => {
    if (!authService.hasToken()) return;
    authService
      .me()
      .then(setUser)
      .catch(() => authService.logout())
      .finally(() => setLoading(false));
  }, []);

  const login = useCallback(async (username, password) => setUser(await authService.login(username, password)), []);
  const register = useCallback(async (payload) => setUser(await authService.register(payload)), []);
  const logout = useCallback(() => {
    authService.logout();
    setUser(null);
  }, []);
  // Re-reads the user (used after the score changes).
  const refreshUser = useCallback(async () => {
    try {
      setUser(await authService.me());
    } catch {
      /* ignore */
    }
  }, []);

  const value = useMemo(
    () => ({ user, loading, isAdmin: user?.role === 'ADMIN', login, register, logout, refreshUser }),
    [user, loading, login, register, logout, refreshUser]
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
