import { Routes } from '@angular/router';

/** Inventory screens (PHP resources/views/inventory/**). */
export const INVENTORY_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'items' },

  // Items
  { path: 'items', title: 'Inventory Items', loadComponent: () => import('./items/item-list/item-list.component').then((m) => m.ItemListComponent) },
  { path: 'items/new', title: 'Add Item', loadComponent: () => import('./items/item-form/item-form.component').then((m) => m.ItemFormComponent) },
  { path: 'items/:id', title: 'Item Details', loadComponent: () => import('./items/item-detail/item-detail.component').then((m) => m.ItemDetailComponent) },
  { path: 'items/:id/edit', title: 'Edit Item', loadComponent: () => import('./items/item-form/item-form.component').then((m) => m.ItemFormComponent) },

  // Suppliers
  { path: 'suppliers', title: 'Suppliers', loadComponent: () => import('./suppliers/supplier-list/supplier-list.component').then((m) => m.SupplierListComponent) },
  { path: 'suppliers/new', title: 'Add Supplier', loadComponent: () => import('./suppliers/supplier-form/supplier-form.component').then((m) => m.SupplierFormComponent) },
  { path: 'suppliers/:id', title: 'Supplier Details', loadComponent: () => import('./suppliers/supplier-detail/supplier-detail.component').then((m) => m.SupplierDetailComponent) },
  { path: 'suppliers/:id/edit', title: 'Edit Supplier', loadComponent: () => import('./suppliers/supplier-form/supplier-form.component').then((m) => m.SupplierFormComponent) },

  // Stock movements
  { path: 'movements', title: 'Stock Movements', loadComponent: () => import('./movements/movement-list/movement-list.component').then((m) => m.MovementListComponent) },
  { path: 'movements/new', title: 'Record Stock Movement', loadComponent: () => import('./movements/movement-form/movement-form.component').then((m) => m.MovementFormComponent) },
];
