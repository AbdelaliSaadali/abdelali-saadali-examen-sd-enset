import { Routes } from '@angular/router';
import { BeneficiariesPage } from './pages/beneficiaries/beneficiaries';
import { TransfersPage } from './pages/transfers/transfers';
import { AssistantPage } from './pages/assistant/assistant';

export const routes: Routes = [
  { path: 'beneficiaires', component: BeneficiariesPage, title: 'Bénéficiaires — E-Bank' },
  { path: 'virements', component: TransfersPage, title: 'Virements — E-Bank' },
  { path: 'assistant', component: AssistantPage, title: 'Assistant — E-Bank' },
  { path: '', pathMatch: 'full', redirectTo: 'beneficiaires' },
];
