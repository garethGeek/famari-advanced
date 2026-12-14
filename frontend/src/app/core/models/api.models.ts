/** Response shapes of the Spring Boot API (common-module/response). */

export interface ApiResponse<T> {
  status: boolean;
  code: number;
  description: string;
  data: T;
}

export interface ListResponse<T> {
  status: boolean;
  code: number;
  description: string;
  totalElements: number;
  data: T[];
}

/** Paged list. pageNumber is zero-based. */
export interface PageResponse<T> {
  status: boolean;
  code: number;
  description: string;
  data: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface FieldError {
  field: string | null;
  message: string;
  rejectedValue?: unknown;
}

export interface ErrorResponse {
  status: false;
  code: number;
  description: string;
  errors?: FieldError[];
  path?: string;
  timestamp?: string;
}

/** id/name pair for dropdowns (GET .../lookup). */
export interface Lookup {
  id: number;
  name: string;
  code?: string | null;
}

/** Query parameters for list endpoints. page is zero-based. Extra keys become filters. */
export interface PageQuery {
  page?: number;
  size?: number;
  sortBy?: string;
  direction?: 'asc' | 'desc';
  search?: string;
  [key: string]: string | number | boolean | null | undefined;
}

/** Same numbers as common-module ResponseCode. */
export const ResponseCode = {
  SUCCESS: 6000,
  INVALID_REQUEST: 6001,
  BAD_REQUEST: 6002,
  UNAUTHORIZED: 6003,
  NO_RECORD_FOUND: 6004,
  FAILURE: 6005,
  DUPLICATE: 6006,
  DATA_IN_USE: 6007,
  METHOD_NOT_ALLOWED: 6008,
  RESTRICTED_ACCESS: 6009,
  INVALID_STATE: 6010,
  INSUFFICIENT_STOCK: 6011,
  EXTERNAL_SERVICE_ERROR: 6012,
  ACCOUNT_DISABLED: 6013,
  INVALID_TOKEN: 6014,
  EMAIL_NOT_VERIFIED: 6015,
  PASSWORD_CHANGE_REQUIRED: 6016,
} as const;
