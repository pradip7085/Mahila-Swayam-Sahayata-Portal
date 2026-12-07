import { createContext, useContext, useState } from 'react';
import { authService } from '../services/portalService';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('mssp_token'));
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('mssp_user');
    try {
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  const persistAuth = (authData) => {
    const userPayload = {
      userId: authData.userId,
      fullName: authData.fullName,
      email: authData.email,
      phone: authData.phone,
      role: authData.role,
      preferredLanguage: authData.preferredLanguage,
      shgVerificationStatus: authData.shgVerificationStatus
    };
    localStorage.setItem('mssp_token', authData.token);
    localStorage.setItem('mssp_user', JSON.stringify(userPayload));
    setToken(authData.token);
    setUser(userPayload);
    return userPayload;
  };

  const login = async (credentials) => {
    const data = await authService.login(credentials);
    return persistAuth(data);
  };

  const registerCustomer = async (payload) => {
    const data = await authService.registerCustomer(payload);
    return persistAuth(data);
  };

  const registerShg = async (payload) => {
    const data = await authService.registerShg(payload);
    return persistAuth(data);
  };

  const updateStoredUser = (partial) => {
    const updated = { ...user, ...partial };
    localStorage.setItem('mssp_user', JSON.stringify(updated));
    setUser(updated);
  };

  const logout = () => {
    authService.logout().catch(() => {});
    localStorage.removeItem('mssp_token');
    localStorage.removeItem('mssp_user');
    setToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{
        token,
        user,
        isAuthenticated: Boolean(token && user),
        login,
        registerCustomer,
        registerShg,
        updateStoredUser,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
