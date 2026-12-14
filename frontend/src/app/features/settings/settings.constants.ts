/**
 * System values shown (read-only) on the General and User settings pages.
 * They come from the backend configuration (AppConstants, application.yml, uaa SecurityConstants /
 * PermissionCatalog); there is no settings API yet, so keep them in sync if the server config changes.
 */
export const SYSTEM_SETTINGS = {
  companyName: 'Famari Investment Company',
  timeZone: 'Africa/Dar_es_Salaam (EAT, UTC+3)',
  currency: 'TZS (Tanzanian Shilling)',
  dateFormat: 'YYYY-MM-DD',
  version: '1.0.0',
  backend: 'Spring Boot 3.5 · Java 21 · PostgreSQL',
} as const;

export const USER_POLICY = {
  defaultRole: 'Operations User',
  passwordRule: '8–100 characters with at least one letter and one number',
  mustChangePassword: 'Users created by an administrator must change their password at first sign-in',
  emailVerification: 'Self-registered users must verify their email address before using the system',
  sessionLength: 'Sign-in lasts 8 hours and is renewed automatically for up to 7 days',
  lockout: '5 failed sign-in attempts lock the account for 15 minutes',
} as const;
