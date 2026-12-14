/** Mirrors customer-module order DTOs (com.famari.customer.dto.order). */

export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export const ORDER_STATUSES: OrderStatus[] = ['PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'];

export interface CustomerOrderDto {
  id: number;
  orderNumber: string;
  customerId: number | null;
  customerName: string | null;
  customerPhone: string | null;
  pickupAddress: string;
  deliveryAddress: string;
  pickupDate: string;
  deliveryDate: string | null;
  weight: number | null;
  cargoDescription: string | null;
  amount: number;
  status: OrderStatus;
  notes: string | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string | null;
  updatedBy: string | null;
}

export interface CustomerOrderRequest {
  customerId: number;
  orderNumber?: string | null;
  pickupAddress: string;
  deliveryAddress: string;
  pickupDate: string;
  deliveryDate?: string | null;
  weight?: number | null;
  cargoDescription: string;
  amount: number;
  status?: OrderStatus | null;
  notes?: string | null;
}
