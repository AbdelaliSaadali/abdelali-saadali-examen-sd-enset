import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { marked } from 'marked';
import { ChatService } from '../../services/chat.service';
import { errorMessage } from '../../services/api';

interface Message {
  from: 'user' | 'bot';
  text: string;
  html?: SafeHtml;
}

@Component({
  selector: 'app-assistant',
  imports: [FormsModule],
  templateUrl: './assistant.html',
})
export class AssistantPage {
  private chat = inject(ChatService);
  private sanitizer = inject(DomSanitizer);
  private conversationId = crypto.randomUUID();

  messages = signal<Message[]>([]);
  question = '';
  waiting = signal(false);

  readonly examples = [
    'Quels sont mes bénéficiaires ?',
    'Quels virements sont en attente ?',
    'Quel est le total de mes virements exécutés ?',
  ];

  send(text = this.question) {
    const query = text.trim();
    if (!query || this.waiting()) return;
    this.question = '';
    this.messages.update(m => [...m, { from: 'user', text: query }]);
    this.waiting.set(true);
    this.chat.ask(query, this.conversationId).subscribe({
      next: answer => this.addBot(answer),
      error: err => this.addBot(`Erreur : ${errorMessage(err)}`),
    });
  }

  private addBot(text: string) {
    // The agent answers in Markdown (tables, lists): render it to HTML.
    const html = this.sanitizer.bypassSecurityTrustHtml(marked.parse(text, { async: false }) as string);
    this.messages.update(m => [...m, { from: 'bot', text, html }]);
    this.waiting.set(false);
  }
}
