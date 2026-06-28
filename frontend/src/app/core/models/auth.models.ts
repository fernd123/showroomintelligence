/** Roles del backoffice (espejo del enum del backend). */
export type Role = 'ADMIN' | 'MANAGER' | 'SALES';

export interface AuthUser {
  email: string;
  fullName: string;
  role: Role;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresInSeconds: number;
  user: AuthUser;
}
