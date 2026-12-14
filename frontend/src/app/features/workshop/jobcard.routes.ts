import { Routes } from '@angular/router';

const jobCardList = () => import('./job-cards/job-card-list.component').then((m) => m.JobCardListComponent);
const jobCardForm = () => import('./job-cards/job-card-form.component').then((m) => m.JobCardFormComponent);
const jobCardDetail = () => import('./job-cards/job-card-detail.component').then((m) => m.JobCardDetailComponent);
const requisitionList = () => import('./requisitions/requisition-list.component').then((m) => m.RequisitionListComponent);
const requisitionForm = () => import('./requisitions/requisition-form.component').then((m) => m.RequisitionFormComponent);
const requisitionDetail = () => import('./requisitions/requisition-detail.component').then((m) => m.RequisitionDetailComponent);
const requisitionQueue = () => import('./requisitions/requisition-queue.component').then((m) => m.RequisitionQueueComponent);

/**
 * Job cards and requisition lists (with manager and head approval queues).
 * Literal paths come before ":id" so "new" and the queues are not taken as ids.
 */
export const WORKSHOP_JOBCARD_ROUTES: Routes = [
  { path: 'job-cards', title: 'Job Cards', loadComponent: jobCardList },
  { path: 'job-cards/new', title: 'New Job Card', loadComponent: jobCardForm },
  { path: 'job-cards/:id/edit', title: 'Edit Job Card', loadComponent: jobCardForm },
  { path: 'job-cards/:id', title: 'Job Card', loadComponent: jobCardDetail },

  { path: 'requisitions', title: 'Requisitions', loadComponent: requisitionList },
  { path: 'requisitions/new', title: 'New Requisition', loadComponent: requisitionForm },
  { path: 'requisitions/manager-queue', title: 'Manager Queue', loadComponent: requisitionQueue, data: { level: 'manager' } },
  { path: 'requisitions/head-queue', title: 'Head Queue', loadComponent: requisitionQueue, data: { level: 'head' } },
  { path: 'requisitions/:id/edit', title: 'Edit Requisition', loadComponent: requisitionForm },
  { path: 'requisitions/:id', title: 'Requisition', loadComponent: requisitionDetail },
];
