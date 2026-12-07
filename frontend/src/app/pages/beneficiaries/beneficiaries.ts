import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Beneficiary, BeneficiaryRequest, errorMessage } from '../../services/api';
import { BeneficiaryService } from '../../services/beneficiary.service';

const EMPTY: BeneficiaryRequest = { firstName: '', lastName: '', rib: '', personType: 'PHYSIQUE' };

@Component({
  selector: 'app-beneficiaries',
  imports: [FormsModule, DatePipe],
  templateUrl: './beneficiaries.html',
})
export class BeneficiariesPage implements OnInit {
  private service = inject(BeneficiaryService);

  beneficiaries = signal<Beneficiary[]>([]);
  keyword = '';
  form: BeneficiaryRequest = { ...EMPTY };
  editingId = signal<string | null>(null);
  error = signal<string | null>(null);
  info = signal<string | null>(null);

  ngOnInit() {
    this.load();
  }

  load() {
    const request = this.keyword.trim() ? this.service.search(this.keyword.trim()) : this.service.all();
    request.subscribe({
      next: list => this.beneficiaries.set(list),
      error: err => this.error.set(errorMessage(err)),
    });
  }

  // The read model is updated asynchronously from the events: wait a little before reloading.
  private reloadSoon() {
    setTimeout(() => this.load(), 400);
  }

  save() {
    this.error.set(null);
    this.info.set(null);
    const request = { ...this.form, rib: this.form.rib.replace(/\s/g, '') };
    const id = this.editingId();
    const call = id ? this.service.update(id, request) : this.service.create(request);
    call.subscribe({
      next: () => {
        this.info.set(id ? 'Bénéficiaire modifié.' : 'Bénéficiaire ajouté.');
        this.cancelEdit();
        this.reloadSoon();
      },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  edit(b: Beneficiary) {
    this.editingId.set(b.id);
    this.form = { firstName: b.firstName ?? '', lastName: b.lastName, rib: b.rib, personType: b.personType };
    this.error.set(null);
    this.info.set(null);
  }

  cancelEdit() {
    this.editingId.set(null);
    this.form = { ...EMPTY };
  }

  remove(b: Beneficiary) {
    if (!confirm(`Supprimer le bénéficiaire ${b.firstName ?? ''} ${b.lastName} ?`)) return;
    this.service.delete(b.id).subscribe({
      next: () => {
        this.info.set('Bénéficiaire supprimé.');
        this.reloadSoon();
      },
      error: err => this.error.set(errorMessage(err)),
    });
  }

  formatRib(rib: string) {
    // 3 + 3 + 16 + 2 digits, as printed on a Moroccan RIB
    return rib?.length === 24 ? `${rib.slice(0, 3)} ${rib.slice(3, 6)} ${rib.slice(6, 22)} ${rib.slice(22)}` : rib;
  }
}
