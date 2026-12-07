import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from './api';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private http = inject(HttpClient);

  ask(query: string, conversationId: string) {
    return this.http.get(`${API_URL}/chat`, { params: { query, conversationId }, responseType: 'text' });
  }
}
