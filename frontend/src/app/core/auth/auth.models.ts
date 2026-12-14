/** Mirrors uaa-module UserResponseDto / LoginResponseDto. */

export interface RoleSummary {
  id: number;
  name: string;
  displayName: string;
}

export interface CurrentUser {
  id: number;
  name: string;
  email: string;
  emailVerified: boolean;
  emailVerifiedAt: string | null;
  enabled: boolean;
  locked: boolean;
  mustChangePassword: boolean;
  lastLoginAt: string | null;
  roles: RoleSummary[];
  /** Permission codes such as "fleet.view". Identified only: the API does not enforce them yet. */
  permissions: string[];
  createdAt: string;
  updatedAt: string | null;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  /** Access-token lifetime in seconds. */
  expiresIn: number;
  user: CurrentUser;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  passwordConfirmation: string;
}

export interface ResetPasswordRequest {
  token: string;
  email: string;
  password: string;
  passwordConfirmation: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  password: string;
  passwordConfirmation: string;
}
