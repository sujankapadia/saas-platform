import { createContext, useContext, useState, useCallback, type ReactNode } from 'react';
import { loginApi, registerApi } from '../api/auth';
import { storeTokens, clearTokens, getStoredToken } from '../api/client';
import type { LoginRequest, RegisterRequest } from '../types';

interface AuthState {
  isAuthenticated: boolean;
  userId: string | null;
  tenantId: string | null;
  login: (request: LoginRequest) => Promise<void>;
  register: (request: RegisterRequest) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [isAuthenticated, setIsAuthenticated] = useState(() => !!getStoredToken());
  const [userId, setUserId] = useState(() => localStorage.getItem('auth_user_id'));
  const [tenantId, setTenantId] = useState(() => localStorage.getItem('auth_tenant_id'));

  const login = useCallback(async (request: LoginRequest) => {
    const response = await loginApi(request);
    storeTokens(response.token, response.refreshToken);
    localStorage.setItem('auth_user_id', response.userId);
    localStorage.setItem('auth_tenant_id', response.tenantId);
    setUserId(response.userId);
    setTenantId(response.tenantId);
    setIsAuthenticated(true);
  }, []);

  const register = useCallback(async (request: RegisterRequest) => {
    const response = await registerApi(request);
    storeTokens(response.token, response.refreshToken);
    localStorage.setItem('auth_user_id', response.userId);
    localStorage.setItem('auth_tenant_id', response.tenantId);
    setUserId(response.userId);
    setTenantId(response.tenantId);
    setIsAuthenticated(true);
  }, []);

  const logout = useCallback(() => {
    clearTokens();
    setUserId(null);
    setTenantId(null);
    setIsAuthenticated(false);
  }, []);

  return (
    <AuthContext.Provider value={{ isAuthenticated, userId, tenantId, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthState {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
}
