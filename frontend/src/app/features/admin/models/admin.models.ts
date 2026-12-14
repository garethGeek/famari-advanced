import { CurrentUser } from '../../../core/auth/auth.models';

/** GET /users and /users/{id}: same shape as the signed-in user. */
export type UserDto = CurrentUser;

export interface UserRequest {
  name: string;
  email: string;
  /** Required on create. On update, blank keeps the current password. */
  password?: string;
  passwordConfirmation?: string;
  roleIds: number[];
}

export interface RoleDto {
  id: number;
  name: string;
  displayName: string;
  description: string | null;
  level: number;
  userCount: number;
  permissions: string[];
}

export interface PermissionDto {
  id: number;
  name: string;
  displayName: string;
  description: string | null;
  module: string;
  action: string;
}

export interface PermissionGroupDto {
  module: string;
  permissions: PermissionDto[];
}

export interface AuditLogDto {
  id: number;
  userId: number | null;
  userName: string | null;
  userEmail: string | null;
  action: string;
  details: string | null;
  ipAddress: string | null;
  userAgent: string | null;
  url: string | null;
  modelType: string | null;
  modelId: number | null;
  oldValues: string | null;
  newValues: string | null;
  createdAt: string;
}
