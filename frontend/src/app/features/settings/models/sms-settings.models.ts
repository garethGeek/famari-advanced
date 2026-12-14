/** Shapes of the SMS settings API (notification-module, /settings/sms). */

export type SmsNotificationType =
  | 'MAINTENANCE_ASSIGNMENT'
  | 'PARTS_APPROVAL'
  | 'PARTS_SHORTAGE'
  | 'MAINTENANCE_COMPLETION'
  | 'TRIP_ASSIGNMENT'
  | 'TRIP_UPDATE'
  | 'TRIP_COMPLETION';

/** GET /settings/sms. The password and token are never returned, only whether they are set. */
export interface SmsSettingsDto {
  baseUrl: string | null;
  username: string | null;
  hasPassword: boolean;
  hasToken: boolean;
  senderId: string | null;
  notifications: Partial<Record<SmsNotificationType, boolean>>;
  templates: Partial<Record<SmsNotificationType, string>>;
}

/** PUT /settings/sms/api. Empty password/token keeps the stored value. */
export interface SmsApiSettingsRequest {
  baseUrl: string;
  username: string;
  password: string | null;
  token: string | null;
  senderId: string;
}

/** POST /settings/sms/test */
export interface TestSmsRequest {
  phoneNumber: string;
  testMessage: string;
}

/** Gateway call result (data = parsed gateway response). */
export interface SmsResultDto {
  success: boolean;
  data: unknown;
  error: string | null;
}

export interface SmsNotificationMeta {
  type: SmsNotificationType;
  group: 'maintenance' | 'trip';
  /** Checkbox label (PHP notifications tab). */
  switchLabel: string;
  /** Textarea label (PHP templates tab). */
  templateLabel: string;
  rows: number;
  /** Placeholders the backend fills for this message. */
  variables: string[];
}

/** Same order and labels as the PHP settings/sms view; variables from the backend SmsServiceImpl. */
export const SMS_NOTIFICATIONS: SmsNotificationMeta[] = [
  { type: 'MAINTENANCE_ASSIGNMENT', group: 'maintenance', switchLabel: 'Maintenance Assignment', templateLabel: 'Maintenance Assignment', rows: 4, variables: ['vehicle', 'priority', 'description', 'scheduled_date'] },
  { type: 'PARTS_APPROVAL', group: 'maintenance', switchLabel: 'Parts Approval', templateLabel: 'Parts Approval', rows: 3, variables: ['request_id', 'vehicle'] },
  { type: 'PARTS_SHORTAGE', group: 'maintenance', switchLabel: 'Parts Shortage Alert', templateLabel: 'Parts Shortage', rows: 3, variables: ['part_name', 'current_stock', 'minimum_stock'] },
  { type: 'MAINTENANCE_COMPLETION', group: 'maintenance', switchLabel: 'Maintenance Completion', templateLabel: 'Maintenance Completion', rows: 4, variables: ['vehicle', 'technician', 'status', 'cost'] },
  { type: 'TRIP_ASSIGNMENT', group: 'trip', switchLabel: 'Trip Assignment', templateLabel: 'Trip Assignment', rows: 4, variables: ['driver_name', 'vehicle', 'origin', 'destination', 'departure_time', 'customer'] },
  { type: 'TRIP_UPDATE', group: 'trip', switchLabel: 'Trip Status Updates', templateLabel: 'Trip Update', rows: 3, variables: ['origin', 'destination', 'vehicle', 'status', 'update_message'] },
  { type: 'TRIP_COMPLETION', group: 'trip', switchLabel: 'Trip Completion', templateLabel: 'Trip Completion', rows: 4, variables: ['origin', 'destination', 'driver_name', 'vehicle', 'completion_time'] },
];
