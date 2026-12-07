import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Beneficiary, Transfer, TransferRequest, TransferStatus, errorMessage } from '../../services/api';
import { BeneficiaryService } from '../../services/beneficiary.service';
import { TransferService } from '../../services/transfer.service';

const STATUS_LABELS: Record<TransferStatus, string> = {
  PENDING: 'En attente',
  EXECUTED: 'Exécuté',
  REJECTED: 'Rejeté',
  CANCELED: 'Annulé',
};

@Component({
  selector: 'app-transfers',
  imports: [FormsModule, DatePipe, DecimalPipe],
  templateUrl: './transfers.html',
})
export class TransfersPage implements OnInit {
  private transferService = inject(TransferService);
  private beneficiaryService = inject(BeneficiaryService);

  readonly statuses: TransferStatus[] = ['PENDING', 'EXECUTED', 'REJECTED', 'CANCELED'];
  readonly labels = STATUS_LABELS;

  transfers = signal<Transfer[]>([]);
  beneficiaries = signal<Beneficiary[]>([]);
  filter = signal<TransferStatus | null>(null);
  error = signal<string | null>(null);
  info = signal<string | null>(null);

  form: TransferRequest = this.emptyForm();

  ngOnInit() {
    this.beneficiaryService.all().subscribe(list => this.beneficiaries.set(list));
    this.load();
  }

  private emptyForm(): TransferRequest {
    return { beneficiaryId: '', sourceRib: '007780000123456789012396', amount: null, description: '', type: 'NORMAL' };
  }

  load() {
    const status = this.filter();
    (status ? this.transferService.byStatus(status) : this.transferService.all()).subscribe({
      next: list => this.transfers.set(list),
      error: err => this.error.set(errorMessage(err)),
    });
  }

  setFilter(status: TransferStatus | null) {
    this.filter.set(status);
    this.load();
  }

  private reloadSoon() {
    setTimeout(() => this.load(), 400);
  }

  create() {
    this.error.set(null);
    this.info.set(null);
    this.transferService.create({ ...this.form, sourceRib: this.form.sourceRib.replace(/\s/g, '') }).subscribe({
      next: () => {
        this.info.set(this.form.type === 'INSTANT' ? 'Virement instantané exécuté.' : 'Virement enregistré, en attente d\'exécution.');
        this.form = this.emptyForm();
        this.reloadSoon();
      },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  change(t: Transfer, status: TransferStatus) {
    let reason: string | null = null;
    if (status === 'REJECTED') {
      reason = prompt('Motif du rejet :');
      if (reason === null) return;
    }
    if (status === 'CANCELED' && !confirm('Annuler ce virement ?')) return;
    this.error.set(null);
    this.info.set(null);
    this.transferService.changeStatus(t.id, status, reason).subscribe({
      next: () => {
        this.info.set(`Virement ${STATUS_LABELS[status].toLowerCase()}.`);
        this.reloadSoon();
      },
      error: err => this.error.set(errorMessage(err)),
    });
  }
}
