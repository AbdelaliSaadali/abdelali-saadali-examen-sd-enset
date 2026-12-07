// Every call goes through the API gateway, never directly to a micro-service.
export const API_URL = 'http://localhost:8888';

export type PersonType = 'PHYSIQUE' | 'MORALE';
export type TransferType = 'NORMAL' | 'INSTANT';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Beneficiary {
  id: string;
  firstName: string | null;
  lastName: string;
  rib: string;
  personType: PersonType;
  createdAt: string;
  updatedAt: string;
}

export interface BeneficiaryRequest {
  firstName: string | null;
  lastName: string;
  rib: string;
  personType: PersonType;
}

export interface Transfer {
  id: string;
  beneficiaryId: string;
  beneficiaryName: string;
  sourceRib: string;
  amount: number;
  description: string;
  date: string;
  type: TransferType;
  status: TransferStatus;
  statusReason: string | null;
  lastUpdate: string;
}

export interface TransferRequest {
  beneficiaryId: string;
  sourceRib: string;
  amount: number | null;
  description: string;
  type: TransferType;
}

/** Extracts the business message returned by the backend ({status, message}). */
export function errorMessage(err: any): string {
  const body = err?.error;
  if (typeof body === 'string') {
    try { return JSON.parse(body).message ?? body; } catch { return body; }
  }
  return body?.message ?? err?.message ?? 'Erreur inconnue';
}
