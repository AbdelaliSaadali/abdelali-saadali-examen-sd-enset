import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL, Transfer, TransferRequest, TransferStatus } from './api';

@Injectable({ providedIn: 'root' })
export class TransferService {
  private http = inject(HttpClient);

  // Query side
  all() {
    return this.http.get<Transfer[]>(`${API_URL}/query/transfers`);
  }
  byStatus(status: TransferStatus) {
    return this.http.get<Transfer[]>(`${API_URL}/query/transfers/status/${status}`);
  }

  // Command side
  create(request: TransferRequest) {
    return this.http.post(`${API_URL}/commands/transfers`, request, { responseType: 'text' });
  }
  changeStatus(id: string, status: TransferStatus, reason: string | null) {
    return this.http.put(`${API_URL}/commands/transfers/${id}/status`, { status, reason });
  }
}
