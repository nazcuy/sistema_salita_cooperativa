import { createContext, useCallback, useMemo, useState } from 'react';
import { apiRequest } from '../../../shared/api/apiClient.js';

export const AuthContext = createContext(null);
const TOKEN_KEY = 'salita.accessToken';

export function AuthProvider({ children }) {
  const [accessToken, setAccessToken] = useState(() => sessionStorage.getItem(TOKEN_KEY));

  const login = useCallback(async (nombreUsuario, password) => {
    const response = await apiRequest('/api/auth/login', {
      method: 'POST',
      body: { nombreUsuario, password },
      auth: false,
    });

    if (!response?.accessToken) {
      throw new Error('El servidor no devolvió un token de acceso.');
    }

    sessionStorage.setItem(TOKEN_KEY, response.accessToken);
    setAccessToken(response.accessToken);
    return response;
  }, []);

  const logout = useCallback(() => {
    sessionStorage.removeItem(TOKEN_KEY);
    setAccessToken(null);
  }, []);

  const value = useMemo(() => ({
    accessToken,
    isAuthenticated: Boolean(accessToken),
    login,
    logout,
  }), [accessToken, login, logout]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
