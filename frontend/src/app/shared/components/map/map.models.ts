export interface MapMarker {
  id?: number | string;
  lat: number;
  lng: number;
  /** Tooltip text on hover. */
  label?: string;
  /** HTML shown when the marker is clicked. Escape user data with escapeHtml(). */
  popup?: string;
  /** CSS color: draws a colored circle instead of the default pin. */
  color?: string;
}

export interface MapPolyline {
  points: [number, number][];
  color?: string;
  weight?: number;
}

export interface LatLng {
  lat: number;
  lng: number;
}

/** Dar es Salaam: default center when there is nothing to show. */
export const DEFAULT_CENTER: [number, number] = [-6.7924, 39.2083];

export function escapeHtml(value: unknown): string {
  return String(value ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}
