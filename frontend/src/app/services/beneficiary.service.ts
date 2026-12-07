import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL, Beneficiary, BeneficiaryRequest } from './api';

@Injectable({ providedIn: 'root' })
export class BeneficiaryService {
  private http = inject(HttpClient);

  // Query side
  all() {
    return this.http.get<Beneficiary[]>(`${API_URL}/query/beneficiaries`);
  }
  search(keyword: string) {
    return this.http.get<Beneficiary[]>(`${API_URL}/query/beneficiaries/search`, { params: { keyword } });
  }

  // Command side
  create(request: BeneficiaryRequest) {
    return this.http.post(`${API_URL}/commands/beneficiaries`, request, { responseType: 'text' });
  }
  update(id: string, request: BeneficiaryRequest) {
    return this.http.put(`${API_URL}/commands/beneficiaries/${id}`, request);
  }
  delete(id: string) {
    return this.http.delete(`${API_URL}/commands/beneficiaries/${id}`);
  }
}
