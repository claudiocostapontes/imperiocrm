import { Component, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, NgClass } from '@angular/common';

interface Proposal {
  id: string;
  title: string;
  company: string;
  person: string;
  value: number;
  status: 'draft' | 'sent' | 'accepted' | 'refused' | 'expired';
  createdAt: Date;
  items: ProposalItem[];
}

interface ProposalItem {
  description: string;
  quantity: number;
  unitValue: number;
}

interface ProposalForm {
  title: string;
  description: string;
  company: string;
  person: string;
  items: ProposalItem[];
}

@Component({
  selector: 'app-proposals',
  standalone: true,
  imports: [FormsModule, NgClass, DatePipe],
  template: `
    <div class="space-y-6 animate-fade-in">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Propostas</h1>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Crie e gerencie propostas comerciais</p>
        </div>
        <button
          (click)="openCreateDialog()"
          class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center gap-2"
        >
          <span class="material-symbols-outlined text-lg">add</span>
          Nova Proposta
        </button>
      </div>

      <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div class="p-4 border-b border-gray-200 dark:border-gray-800 flex items-center gap-2">
          <div class="flex-1 relative">
            <span class="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 text-lg">search</span>
            <input
              [(ngModel)]="searchQuery"
              type="text"
              placeholder="Buscar propostas..."
              class="w-full pl-10 pr-4 py-2 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"
            />
          </div>
          <select class="px-3 py-2 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 text-sm text-gray-700 dark:text-gray-300 outline-none focus:border-primary-500">
            <option value="">Todos os status</option>
            <option value="draft">Rascunho</option>
            <option value="sent">Enviado</option>
            <option value="accepted">Aceito</option>
            <option value="refused">Recusado</option>
            <option value="expired">Expirado</option>
          </select>
        </div>

        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead>
              <tr class="text-left border-b border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-800/30">
                <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Título</th>
                <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Empresa</th>
                <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Valor</th>
                <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Status</th>
                <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Data</th>
                <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400"></th>
              </tr>
            </thead>
            <tbody>
              @for (prop of filteredProposals(); track prop.id) {
                <tr class="border-b border-gray-100 dark:border-gray-800/50 hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                  <td class="px-6 py-4">
                    <p class="font-medium text-gray-900 dark:text-white">{{ prop.title }}</p>
                    <p class="text-xs text-gray-500">{{ prop.person }}</p>
                  </td>
                  <td class="px-6 py-4 text-gray-700 dark:text-gray-300">{{ prop.company }}</td>
                  <td class="px-6 py-4 font-semibold text-gray-900 dark:text-white">R$ {{ prop.value.toFixed(2).replace('.', ',') }}</td>
                  <td class="px-6 py-4">
                    <span class="px-2.5 py-1 text-xs font-medium rounded-full"
                      [class.bg-gray-100]="prop.status === 'draft'"
                      [class.text-gray-700]="prop.status === 'draft'"
                      [class.bg-blue-100]="prop.status === 'sent'"
                      [class.text-blue-700]="prop.status === 'sent'"
                      [class.bg-green-100]="prop.status === 'accepted'"
                      [class.text-green-700]="prop.status === 'accepted'"
                      [class.bg-red-100]="prop.status === 'refused'"
                      [class.text-red-700]="prop.status === 'refused'"
                      [class.bg-yellow-100]="prop.status === 'expired'"
                      [class.text-yellow-700]="prop.status === 'expired'"
                    >
                      {{ prop.status === 'draft' ? 'Rascunho' : prop.status === 'sent' ? 'Enviado' : prop.status === 'accepted' ? 'Aceito' : prop.status === 'refused' ? 'Recusado' : 'Expirado' }}
                    </span>
                  </td>
                  <td class="px-6 py-4 text-gray-500">{{ prop.createdAt | date:'dd/MM/yyyy' }}</td>
                  <td class="px-6 py-4">
                    <div class="flex items-center gap-1">
                      <button (click)="selectedProposal.set(prop)" class="p-1.5 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors">
                        <span class="material-symbols-outlined text-lg">visibility</span>
                      </button>
                      <button class="p-1.5 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors">
                        <span class="material-symbols-outlined text-lg">download</span>
                      </button>
                      <button class="p-1.5 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors">
                        <span class="material-symbols-outlined text-lg">more_vert</span>
                      </button>
                    </div>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>

      @if (showCreateDialog()) {
        <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-fade-in">
          <div class="w-full max-w-2xl bg-white dark:bg-surface-card rounded-3xl shadow-2xl border border-gray-200 dark:border-gray-800 overflow-hidden max-h-[90vh] overflow-y-auto custom-scrollbar">
            <div class="p-6 border-b border-gray-200 dark:border-gray-800">
              <div class="flex items-center justify-between">
                <h2 class="text-lg font-bold text-gray-900 dark:text-white">Nova Proposta</h2>
                <button (click)="showCreateDialog.set(false)" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
                  <span class="material-symbols-outlined text-gray-400">close</span>
                </button>
              </div>
            </div>

            <div class="p-6 space-y-6">
              <div class="flex items-center gap-2 px-4 py-3 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700">
                @for (step of createSteps; track step.key; let i = $index) {
                  <div class="flex items-center gap-2 flex-1">
                    <div
                      class="w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold transition-colors"
                      [class.bg-primary-600]="createStep() >= i"
                      [class.text-white]="createStep() >= i"
                      [class.bg-gray-200]="createStep() < i"
                      [class.text-gray-500]="createStep() < i"
                      [class.dark:bg-gray-700]="createStep() < i"
                    >
                      {{ i + 1 }}
                    </div>
                    <span class="text-xs font-medium" [class.text-primary-600]="createStep() >= i" [class.text-gray-400]="createStep() < i">{{ step.label }}</span>
                    @if (i < createSteps.length - 1) {
                      <div class="flex-1 h-px mx-2" [class.bg-primary-300]="createStep() > i" [class.bg-gray-200]="createStep() <= i" [class.dark:bg-gray-700]="createStep() <= i"></div>
                    }
                  </div>
                }
              </div>

              @if (createStep() === 0) {
                <div class="space-y-4">
                  <div>
                    <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Título da Proposta</label>
                    <input
                      [(ngModel)]="proposalForm.title"
                      type="text"
                      placeholder="Ex: Proposta de Consultoria"
                      class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"
                    />
                  </div>
                  <div>
                    <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Descrição</label>
                    <textarea
                      [(ngModel)]="proposalForm.description"
                      rows="3"
                      placeholder="Descreva o escopo da proposta..."
                      class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm resize-none"
                    ></textarea>
                  </div>
                  <div class="grid grid-cols-2 gap-4">
                    <div>
                      <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Empresa</label>
                      <input
                        [(ngModel)]="proposalForm.company"
                        type="text"
                        placeholder="Nome da empresa"
                        class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"
                      />
                    </div>
                    <div>
                      <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Contato</label>
                      <input
                        [(ngModel)]="proposalForm.person"
                        type="text"
                        placeholder="Nome do contato"
                        class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"
                      />
                    </div>
                  </div>
                </div>
              }

              @if (createStep() === 1) {
                <div class="space-y-4">
                  <div class="flex items-center justify-between">
                    <h3 class="text-sm font-medium text-gray-900 dark:text-white">Itens da Proposta</h3>
                    <button (click)="addItem()" class="text-xs text-primary-600 dark:text-primary-400 hover:underline flex items-center gap-1">
                      <span class="material-symbols-outlined text-sm">add</span>
                      Adicionar item
                    </button>
                  </div>
                  @for (item of proposalForm.items; track item; let i = $index) {
                    <div class="flex items-start gap-3 p-4 rounded-xl bg-gray-50 dark:bg-gray-800/30 border border-gray-200 dark:border-gray-700">
                      <div class="flex-1 space-y-3">
                        <input
                          [(ngModel)]="item.description"
                          type="text"
                          placeholder="Descrição do item"
                          class="w-full px-3 py-2 rounded-lg bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"
                        />
                        <div class="grid grid-cols-2 gap-3">
                          <div>
                            <label class="block text-xs text-gray-500 mb-1">Quantidade</label>
                            <input
                              [(ngModel)]="item.quantity"
                              type="number"
                              min="1"
                              class="w-full px-3 py-2 rounded-lg bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"
                            />
                          </div>
                          <div>
                            <label class="block text-xs text-gray-500 mb-1">Valor Unitário</label>
                            <input
                              [(ngModel)]="item.unitValue"
                              type="number"
                              min="0"
                              step="0.01"
                              class="w-full px-3 py-2 rounded-lg bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"
                            />
                          </div>
                        </div>
                      </div>
                      <button (click)="removeItem(i)" class="p-1.5 rounded-lg hover:bg-red-100 dark:hover:bg-red-900/30 text-red-400 transition-colors mt-1">
                        <span class="material-symbols-outlined text-lg">delete</span>
                      </button>
                    </div>
                  }
                  <div class="p-4 rounded-xl bg-primary-50 dark:bg-primary-900/20 border border-primary-200 dark:border-primary-800/30">
                    <div class="flex items-center justify-between">
                      <span class="text-sm font-medium text-gray-700 dark:text-gray-300">Valor Total</span>
                      <span class="text-lg font-bold text-primary-600 dark:text-primary-400">
                        R$ {{ proposalForm.items.reduce((sum, item) => sum + (item.quantity || 0) * (item.unitValue || 0), 0).toFixed(2).replace('.', ',') }}
                      </span>
                    </div>
                  </div>
                </div>
              }

              @if (createStep() === 2) {
                <div class="space-y-4">
                  <div class="p-6 rounded-2xl bg-gradient-to-br from-primary-500/10 to-accent-500/10 border border-primary-200 dark:border-primary-800/30 text-center">
                    <div class="w-16 h-16 rounded-2xl bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center mx-auto mb-4 shadow-lg">
                      <span class="material-symbols-outlined text-white text-3xl">description</span>
                    </div>
                    <h3 class="text-lg font-bold text-gray-900 dark:text-white mb-2">{{ proposalForm.title || 'Nova Proposta' }}</h3>
                    <p class="text-sm text-gray-500 dark:text-gray-400 mb-1">{{ proposalForm.company }}</p>
                    <p class="text-sm text-gray-500 dark:text-gray-400">Contato: {{ proposalForm.person }}</p>
                    <div class="mt-4 p-4 rounded-xl bg-white/50 dark:bg-gray-800/50">
                      <p class="text-sm text-gray-700 dark:text-gray-300 whitespace-pre-wrap">{{ proposalForm.description }}</p>
                    </div>
                    <div class="mt-4 space-y-2">
                      @for (item of proposalForm.items; track item) {
                        <div class="flex items-center justify-between px-4 py-2 rounded-lg bg-white/50 dark:bg-gray-800/50 text-sm">
                          <span class="text-gray-700 dark:text-gray-300">{{ item.description }} (x{{ item.quantity }})</span>
                          <span class="font-semibold text-gray-900 dark:text-white">R$ {{ ((item.quantity || 0) * (item.unitValue || 0)).toFixed(2).replace('.', ',') }}</span>
                        </div>
                      }
                    </div>
                    <div class="mt-4 text-2xl font-bold text-primary-600 dark:text-primary-400">
                      Total: R$ {{ proposalForm.items.reduce((sum, item) => sum + (item.quantity || 0) * (item.unitValue || 0), 0).toFixed(2).replace('.', ',') }}
                    </div>
                  </div>
                </div>
              }
            </div>

            <div class="p-6 border-t border-gray-200 dark:border-gray-800 flex items-center justify-between">
              <button
                (click)="prevStep()"
                [disabled]="createStep() === 0"
                class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors disabled:opacity-50"
              >
                Voltar
              </button>
              <div class="flex items-center gap-3">
                <button
                  (click)="showCreateDialog.set(false)"
                  class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
                >
                  Cancelar
                </button>
                @if (createStep() < 2) {
                  <button
                    (click)="nextStep()"
                    class="px-6 py-2 rounded-xl bg-primary-600 hover:bg-primary-500 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25"
                  >
                    Próximo
                  </button>
                }
                @if (createStep() === 2) {
                  <button
                    (click)="saveProposal()"
                    class="px-6 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25"
                  >
                    Criar Proposta
                  </button>
                }
              </div>
            </div>
          </div>
        </div>
      }

      @if (selectedProposal(); as prop) {
        <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-fade-in">
          <div class="w-full max-w-3xl bg-white dark:bg-surface-card rounded-3xl shadow-2xl border border-gray-200 dark:border-gray-800 overflow-hidden max-h-[90vh] overflow-y-auto custom-scrollbar">
            <div class="p-6 border-b border-gray-200 dark:border-gray-800">
              <div class="flex items-center justify-between">
                <div class="flex items-center gap-3">
                  <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center shadow-lg">
                    <span class="material-symbols-outlined text-white text-2xl">description</span>
                  </div>
                  <div>
                    <h2 class="text-lg font-bold text-gray-900 dark:text-white">{{ prop.title }}</h2>
                    <p class="text-sm text-gray-500">{{ prop.company }} - {{ prop.person }}</p>
                  </div>
                </div>
                <button (click)="selectedProposal.set(null)" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
                  <span class="material-symbols-outlined text-gray-400">close</span>
                </button>
              </div>
            </div>

            <div class="p-6 space-y-6">
              <div class="flex items-center gap-3">
                <span class="text-3xl font-bold text-gray-900 dark:text-white">R$ {{ prop.value.toFixed(2).replace('.', ',') }}</span>
                <span
                  class="px-3 py-1 text-sm font-medium rounded-full"
                  [class.bg-gray-100]="prop.status === 'draft'"
                  [class.text-gray-700]="prop.status === 'draft'"
                  [class.bg-blue-100]="prop.status === 'sent'"
                  [class.text-blue-700]="prop.status === 'sent'"
                  [class.bg-green-100]="prop.status === 'accepted'"
                  [class.text-green-700]="prop.status === 'accepted'"
                  [class.bg-red-100]="prop.status === 'refused'"
                  [class.text-red-700]="prop.status === 'refused'"
                  [class.bg-yellow-100]="prop.status === 'expired'"
                  [class.text-yellow-700]="prop.status === 'expired'"
                >
                  {{ prop.status === 'draft' ? 'Rascunho' : prop.status === 'sent' ? 'Enviado' : prop.status === 'accepted' ? 'Aceito' : prop.status === 'refused' ? 'Recusado' : 'Expirado' }}
                </span>
              </div>

              <div class="space-y-3">
                @for (item of prop.items; track item) {
                  <div class="flex items-center justify-between p-4 rounded-xl bg-gray-50 dark:bg-gray-800/30 border border-gray-200 dark:border-gray-700">
                    <div>
                      <p class="text-sm font-medium text-gray-900 dark:text-white">{{ item.description }}</p>
                      <p class="text-xs text-gray-500">Qtd: {{ item.quantity }} x R$ {{ item.unitValue.toFixed(2).replace('.', ',') }}</p>
                    </div>
                    <span class="text-sm font-semibold text-gray-900 dark:text-white">R$ {{ (item.quantity * item.unitValue).toFixed(2).replace('.', ',') }}</span>
                  </div>
                }
              </div>

              <div class="flex items-center justify-between p-4 rounded-xl bg-primary-50 dark:bg-primary-900/20 border border-primary-200 dark:border-primary-800/30">
                <span class="text-base font-bold text-gray-900 dark:text-white">Valor Total</span>
                <span class="text-xl font-bold text-primary-600 dark:text-primary-400">R$ {{ prop.value.toFixed(2).replace('.', ',') }}</span>
              </div>

              <div class="flex items-center justify-center gap-3">
                @if (prop.status === 'draft') {
                  <button class="px-6 py-2.5 rounded-xl bg-blue-600 hover:bg-blue-500 text-white text-sm font-semibold transition-all shadow-lg shadow-blue-500/25 flex items-center gap-2">
                    <span class="material-symbols-outlined text-lg">send</span>
                    Enviar Proposta
                  </button>
                }
                @if (prop.status === 'sent') {
                  <button class="px-6 py-2.5 rounded-xl bg-green-600 hover:bg-green-500 text-white text-sm font-semibold transition-all shadow-lg shadow-green-500/25 flex items-center gap-2">
                    <span class="material-symbols-outlined text-lg">check</span>
                    Aceitar
                  </button>
                  <button class="px-6 py-2.5 rounded-xl bg-red-600 hover:bg-red-500 text-white text-sm font-semibold transition-all shadow-lg shadow-red-500/25 flex items-center gap-2">
                    <span class="material-symbols-outlined text-lg">close</span>
                    Recusar
                  </button>
                }
                <button class="px-6 py-2.5 rounded-xl bg-gray-100 dark:bg-gray-800 text-gray-700 dark:text-gray-300 text-sm font-semibold hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors flex items-center gap-2">
                  <span class="material-symbols-outlined text-lg">download</span>
                  Download PDF
                </button>
              </div>
            </div>
          </div>
        </div>
      }
    </div>
  `,
})
export class ProposalsComponent {
  protected searchQuery = signal('');
  protected showCreateDialog = signal(false);
  protected selectedProposal = signal<Proposal | null>(null);
  protected createStep = signal(0);

  protected createSteps = [
    { key: 'info', label: 'Informações' },
    { key: 'items', label: 'Itens' },
    { key: 'review', label: 'Revisão' },
  ];

  protected proposalForm: ProposalForm = {
    title: '',
    description: '',
    company: '',
    person: '',
    items: [
      { description: 'Consultoria Especializada', quantity: 1, unitValue: 5000 },
    ],
  };

  protected proposals = signal<Proposal[]>([
    { id: '1', title: 'Consultoria de Marketing Digital', company: 'Tech Solutions Ltda', person: 'Ana Silva', value: 15000, status: 'sent', createdAt: new Date(Date.now() - 86400000), items: [{ description: 'Consultoria Marketing Digital', quantity: 1, unitValue: 15000 }] },
    { id: '2', title: 'Desenvolvimento de Site Institucional', company: 'Inovação Sistemas', person: 'Carlos Santos', value: 28000, status: 'draft', createdAt: new Date(Date.now() - 172800000), items: [{ description: 'Desenvolvimento Site', quantity: 1, unitValue: 28000 }] },
    { id: '3', title: 'Suporte Técnico Mensal', company: 'Digital Cloud', person: 'Maria Oliveira', value: 3600, status: 'accepted', createdAt: new Date(Date.now() - 259200000), items: [{ description: 'Suporte Técnico (12 meses)', quantity: 12, unitValue: 300 }] },
    { id: '4', title: 'Implementação de CRM', company: 'Mega Corp', person: 'Pedro Costa', value: 45000, status: 'refused', createdAt: new Date(Date.now() - 345600000), items: [{ description: 'Implementação CRM', quantity: 1, unitValue: 45000 }] },
    { id: '5', title: 'Campanha de Email Marketing', company: 'Alpha Ventures', person: 'Julia Lima', value: 8900, status: 'expired', createdAt: new Date(Date.now() - 432000000), items: [{ description: 'Campanha Email Marketing', quantity: 1, unitValue: 8900 }] },
  ]);

  protected filteredProposals = computed(() => {
    const q = this.searchQuery().toLowerCase();
    return this.proposals().filter(p =>
      p.title.toLowerCase().includes(q) ||
      p.company.toLowerCase().includes(q) ||
      p.person.toLowerCase().includes(q)
    );
  });

  protected openCreateDialog(): void {
    this.showCreateDialog.set(true);
    this.createStep.set(0);
    this.proposalForm = {
      title: '',
      description: '',
      company: '',
      person: '',
      items: [{ description: '', quantity: 1, unitValue: 0 }],
    };
  }

  protected nextStep(): void {
    if (this.createStep() < 2) this.createStep.update(s => s + 1);
  }

  protected prevStep(): void {
    if (this.createStep() > 0) this.createStep.update(s => s - 1);
  }

  protected addItem(): void {
    this.proposalForm.items.push({ description: '', quantity: 1, unitValue: 0 });
  }

  protected removeItem(index: number): void {
    this.proposalForm.items.splice(index, 1);
  }

  protected saveProposal(): void {
    const total = this.proposalForm.items.reduce((sum, item) => sum + (item.quantity || 0) * (item.unitValue || 0), 0);
    this.proposals.update(list => [{
      id: crypto.randomUUID(),
      title: this.proposalForm.title,
      company: this.proposalForm.company,
      person: this.proposalForm.person,
      value: total,
      status: 'draft',
      createdAt: new Date(),
      items: [...this.proposalForm.items],
    }, ...list]);
    this.showCreateDialog.set(false);
  }
}
