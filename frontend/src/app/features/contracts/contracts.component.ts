import { Component, signal, computed } from '@angular/core';
import { DatePipe, NgClass } from '@angular/common';

interface ContractVersion {
  version: number;
  content: string;
  createdAt: Date;
  updatedBy: string;
  changes: string;
}

interface Contract {
  id: string;
  title: string;
  company: string;
  person: string;
  status: 'draft' | 'active' | 'signed' | 'expired' | 'cancelled';
  value: number;
  startDate: Date;
  endDate: Date;
  currentVersion: number;
  versions: ContractVersion[];
}

@Component({
  selector: 'app-contracts',
  standalone: true,
  imports: [DatePipe, NgClass],
  template: `
    <div class="space-y-6 animate-fade-in">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Contratos</h1>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Gerencie contratos e versionamento</p>
        </div>
        <button class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center gap-2">
          <span class="material-symbols-outlined text-lg">add</span>
          Novo Contrato
        </button>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div class="lg:col-span-2 space-y-4">
          @for (contract of contracts(); track contract.id) {
            <div
              class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6 transition-all duration-300 hover:shadow-lg cursor-pointer"
              (click)="selectedContract.set(contract)"
              [class.ring-2]="selectedContract()?.id === contract.id"
              [class.ring-primary-500]="selectedContract()?.id === contract.id"
            >
              <div class="flex items-start justify-between">
                <div class="flex items-start gap-4">
                  <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center flex-shrink-0 shadow-lg">
                    <span class="material-symbols-outlined text-white text-2xl">description</span>
                  </div>
                  <div>
                    <h3 class="text-base font-semibold text-gray-900 dark:text-white">{{ contract.title }}</h3>
                    <p class="text-sm text-gray-500 dark:text-gray-400">{{ contract.company }}</p>
                    <div class="flex items-center gap-4 mt-2">
                      <span class="text-xs text-gray-400">Contato: {{ contract.person }}</span>
                      <span class="text-xs text-gray-400">Valor: R$ {{ contract.value.toFixed(2).replace('.', ',') }}</span>
                    </div>
                    <div class="flex items-center gap-4 mt-1">
                      <span class="text-xs text-gray-400">Início: {{ contract.startDate | date:'dd/MM/yyyy' }}</span>
                      <span class="text-xs text-gray-400">Término: {{ contract.endDate | date:'dd/MM/yyyy' }}</span>
                    </div>
                  </div>
                </div>
                <div class="flex items-center gap-2">
                  <span class="px-3 py-1 text-xs font-medium rounded-full"
                    [class.bg-gray-100]="contract.status === 'draft'"
                    [class.text-gray-700]="contract.status === 'draft'"
                    [class.bg-blue-100]="contract.status === 'active'"
                    [class.text-blue-700]="contract.status === 'active'"
                    [class.bg-green-100]="contract.status === 'signed'"
                    [class.text-green-700]="contract.status === 'signed'"
                    [class.bg-yellow-100]="contract.status === 'expired'"
                    [class.text-yellow-700]="contract.status === 'expired'"
                    [class.bg-red-100]="contract.status === 'cancelled'"
                    [class.text-red-700]="contract.status === 'cancelled'"
                  >
                    {{ contract.status === 'draft' ? 'Rascunho' : contract.status === 'active' ? 'Ativo' : contract.status === 'signed' ? 'Assinado' : contract.status === 'expired' ? 'Expirado' : 'Cancelado' }}
                  </span>
                  <span class="px-2 py-1 text-xs font-medium rounded-full bg-gray-100 dark:bg-gray-800 text-gray-600 dark:text-gray-400">
                    v{{ contract.currentVersion }}
                  </span>
                </div>
              </div>
            </div>
          }
        </div>

        <div class="space-y-4">
          @if (selectedContract(); as contract) {
            <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 overflow-hidden">
              <div class="p-4 border-b border-gray-200 dark:border-gray-800">
                <h3 class="text-sm font-semibold text-gray-900 dark:text-white">Conteúdo do Contrato</h3>
                <p class="text-xs text-gray-500">Versão {{ contract.currentVersion }}</p>
              </div>
              <div class="p-4 max-h-80 overflow-y-auto custom-scrollbar">
                <div class="prose prose-sm dark:prose-invert max-w-none">
                  <p class="text-sm text-gray-700 dark:text-gray-300 whitespace-pre-wrap leading-relaxed">{{ currentVersionContent() }}</p>
                </div>
              </div>
              <div class="p-4 border-t border-gray-200 dark:border-gray-800 flex gap-2">
                <button class="flex-1 px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center justify-center gap-2">
                  <span class="material-symbols-outlined text-lg">download</span>
                  Download
                </button>
                @if (contract.status === 'active' || contract.status === 'draft') {
                  <button (click)="showSignDialog.set(true)" class="flex-1 px-4 py-2 rounded-xl bg-green-600 hover:bg-green-500 text-white text-sm font-semibold transition-all shadow-lg shadow-green-500/25 flex items-center justify-center gap-2">
                    <span class="material-symbols-outlined text-lg">signature</span>
                    Assinar
                  </button>
                }
              </div>
            </div>

            <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
              <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Histórico de Versões</h3>
              <div class="relative">
                <div class="absolute left-4 top-0 bottom-0 w-px bg-gray-200 dark:bg-gray-700"></div>
                <div class="space-y-4">
                  @for (version of contract.versions; track version.version) {
                    <div class="relative pl-10">
                      <div class="absolute left-2.5 top-1.5 w-3 h-3 rounded-full border-2"
                        [class.border-primary-500]="version.version === contract.currentVersion"
                        [class.border-gray-300]="version.version !== contract.currentVersion"
                        [class.bg-primary-500]="version.version === contract.currentVersion"
                        [class.bg-white]="version.version !== contract.currentVersion"
                        [class.dark:bg-gray-800]="version.version !== contract.currentVersion"
                      ></div>
                      <div class="p-3 rounded-xl bg-gray-50 dark:bg-gray-800/30 border border-gray-200 dark:border-gray-700">
                        <div class="flex items-center justify-between">
                          <span class="text-xs font-bold text-primary-600 dark:text-primary-400">v{{ version.version }}</span>
                          <span class="text-xs text-gray-400">{{ version.createdAt | date:'dd/MM/yyyy' }}</span>
                        </div>
                        <p class="text-xs text-gray-600 dark:text-gray-400 mt-1">{{ version.changes }}</p>
                        <p class="text-xs text-gray-500 mt-1">por {{ version.updatedBy }}</p>
                      </div>
                    </div>
                  }
                </div>
              </div>
            </div>
          } @else {
            <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6 text-center">
              <div class="w-16 h-16 rounded-2xl bg-gray-100 dark:bg-gray-800 flex items-center justify-center mx-auto mb-3">
                <span class="material-symbols-outlined text-3xl text-gray-400">description</span>
              </div>
              <p class="text-sm text-gray-500">Selecione um contrato para visualizar</p>
            </div>
          }
        </div>
      </div>

      @if (showSignDialog()) {
        <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-fade-in">
          <div class="w-full max-w-md bg-white dark:bg-surface-card rounded-3xl shadow-2xl border border-gray-200 dark:border-gray-800 overflow-hidden">
            <div class="p-6 border-b border-gray-200 dark:border-gray-800">
              <div class="flex items-center justify-between">
                <h2 class="text-lg font-bold text-gray-900 dark:text-white">Assinar Contrato</h2>
                <button (click)="showSignDialog.set(false)" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
                  <span class="material-symbols-outlined text-gray-400">close</span>
                </button>
              </div>
            </div>
            <div class="p-6 space-y-4">
              <div class="p-4 rounded-xl bg-purple-50 dark:bg-purple-900/20 border border-purple-200 dark:border-purple-800/30">
                <div class="flex items-center gap-2">
                  <span class="material-symbols-outlined text-purple-600">info</span>
                  <p class="text-sm text-purple-700 dark:text-purple-300">Ao assinar, você concorda com todos os termos do contrato.</p>
                </div>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Nome completo</label>
                <input type="text" placeholder="Seu nome completo" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">CPF/CNPJ</label>
                <input type="text" placeholder="000.000.000-00" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
              <button class="w-full py-3 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center justify-center gap-2">
                <span class="material-symbols-outlined text-lg">signature</span>
                Assinar Eletronicamente
              </button>
            </div>
          </div>
        </div>
      }
    </div>
  `,
})
export class ContractsComponent {
  protected showSignDialog = signal(false);
  protected selectedContract = signal<Contract | null>(null);

  protected contracts = signal<Contract[]>([
    {
      id: '1', title: 'Contrato de Prestação de Serviços', company: 'Tech Solutions Ltda', person: 'Ana Silva',
      status: 'active', value: 120000, startDate: new Date(2025, 0, 1), endDate: new Date(2025, 11, 31),
      currentVersion: 2,
      versions: [
        { version: 1, content: 'CONTRATO DE PRESTAÇÃO DE SERVIÇOS\n\nPrimeira versão do contrato...', createdAt: new Date(2024, 11, 15), updatedBy: 'Admin', changes: 'Versão inicial' },
        { version: 2, content: 'CONTRATO DE PRESTAÇÃO DE SERVIÇOS\n\nCláusula 1 - Escopo: Serviços de consultoria em tecnologia da informação...', createdAt: new Date(2025, 0, 1), updatedBy: 'Admin', changes: 'Atualização das cláusulas de escopo e valores' },
      ],
    },
    {
      id: '2', title: 'Contrato de Licenciamento de Software', company: 'Inovação Sistemas', person: 'Carlos Santos',
      status: 'signed', value: 45000, startDate: new Date(2025, 2, 1), endDate: new Date(2026, 1, 28),
      currentVersion: 1,
      versions: [
        { version: 1, content: 'CONTRATO DE LICENCIAMENTO DE SOFTWARE\n\nLicenciamento de uso do sistema Império CRM...', createdAt: new Date(2025, 1, 15), updatedBy: 'Admin', changes: 'Versão inicial' },
      ],
    },
    {
      id: '3', title: 'Contrato de Manutenção e Suporte', company: 'Digital Cloud', person: 'Maria Oliveira',
      status: 'draft', value: 36000, startDate: new Date(2025, 5, 1), endDate: new Date(2026, 4, 31),
      currentVersion: 1,
      versions: [
        { version: 1, content: 'CONTRATO DE MANUTENÇÃO E SUPORTE\n\nEscopo: Suporte técnico nível 1, 2 e 3...', createdAt: new Date(2025, 4, 20), updatedBy: 'Admin', changes: 'Versão inicial' },
      ],
    },
  ]);

  protected currentVersionContent = computed(() => {
    const contract = this.selectedContract();
    if (!contract) return '';
    const version = contract.versions.find(v => v.version === contract.currentVersion);
    return version?.content || '';
  });
}
