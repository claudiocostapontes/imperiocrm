import { Component, signal, computed } from '@angular/core';
import { NgxChartsModule } from '@swimlane/ngx-charts';
import { DatePipe, NgClass } from '@angular/common';

interface SummaryCard {
  label: string;
  value: string;
  change: number;
  icon: string;
  color: string;
}

interface Transaction {
  id: string;
  description: string;
  category: string;
  value: number;
  type: 'revenue' | 'expense';
  status: 'paid' | 'pending' | 'overdue';
  date: Date;
  person: string;
}

interface Account {
  id: string;
  name: string;
  type: 'checking' | 'savings' | 'credit' | 'investment';
  balance: number;
  color: string;
}

@Component({
  selector: 'app-financial',
  standalone: true,
  imports: [NgxChartsModule, NgClass, DatePipe],
  template: `
    <div class="space-y-6 animate-fade-in">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Financeiro</h1>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Gerencie suas finanças com controle total</p>
        </div>
        <div class="flex items-center gap-3">
          <button class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center gap-2">
            <span class="material-symbols-outlined text-lg">add</span>
            Nova Transação
          </button>
        </div>
      </div>

      <div class="flex gap-2 p-1 rounded-2xl bg-gray-100 dark:bg-gray-800/50 w-fit">
        @for (tab of tabs; track tab.key) {
          <button
            (click)="activeTab.set(tab.key)"
            class="px-4 py-2 text-sm font-medium rounded-xl transition-all duration-200"
            [class.bg-white]="activeTab() === tab.key"
            [class.shadow-sm]="activeTab() === tab.key"
            [class.text-primary-600]="activeTab() === tab.key"
            [class.dark:bg-gray-700]="activeTab() === tab.key"
            [class.dark:text-primary-400]="activeTab() === tab.key"
            [class.text-gray-500]="activeTab() !== tab.key"
          >
            <span class="flex items-center gap-2">
              <span class="material-symbols-outlined text-lg">{{ tab.icon }}</span>
              {{ tab.label }}
            </span>
          </button>
        }
      </div>

      @if (activeTab() === 'dashboard') {
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          @for (card of summaryCards(); track card.label) {
            <div class="relative overflow-hidden rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5 transition-all duration-300 hover:shadow-lg hover:translate-y-[-2px]">
              <div class="flex items-start justify-between">
                <div>
                  <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">{{ card.label }}</p>
                  <p class="text-2xl font-bold text-gray-900 dark:text-white mt-1">{{ card.value }}</p>
                  <div class="flex items-center gap-1 mt-2">
                    <span class="material-symbols-outlined text-sm" [class.text-green-500]="card.change > 0" [class.text-red-500]="card.change < 0">
                      {{ card.change > 0 ? 'trending_up' : 'trending_down' }}
                    </span>
                    <span class="text-xs font-medium" [class.text-green-500]="card.change > 0" [class.text-red-500]="card.change < 0">
                      {{ card.change > 0 ? '+' : '' }}{{ card.change }}%
                    </span>
                  </div>
                </div>
                <div class="w-12 h-12 rounded-2xl flex items-center justify-center flex-shrink-0 shadow-sm" [style.background]="card.color + '20'">
                  <span class="material-symbols-outlined text-2xl" [style.color]="card.color">{{ card.icon }}</span>
                </div>
              </div>
              <div class="absolute bottom-0 left-0 right-0 h-1 rounded-full mx-5 mb-4 opacity-30" [style.background]="'linear-gradient(90deg, ' + card.color + ', transparent)'"></div>
            </div>
          }
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div class="lg:col-span-2 rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <div class="flex items-center justify-between mb-6">
              <h2 class="text-sm font-semibold text-gray-900 dark:text-white">Receitas vs Despesas</h2>
              <div class="flex items-center gap-3">
                <span class="flex items-center gap-1.5 text-xs text-gray-500">
                  <span class="w-3 h-3 rounded-full bg-primary-500"></span> Receitas
                </span>
                <span class="flex items-center gap-1.5 text-xs text-gray-500">
                  <span class="w-3 h-3 rounded-full bg-red-500"></span> Despesas
                </span>
              </div>
            </div>
            <ngx-charts-line-chart
              [results]="revenueExpenseData()"
              [xAxis]="true"
              [yAxis]="true"
              [legend]="false"
              [showXAxisLabel]="false"
              [showYAxisLabel]="false"
              [autoScale]="true"
              [animations]="true"
              [scheme]="{ domain: ['#7c3aed', '#ef4444'] }"
              class="h-72 -mx-4"
            />
          </div>

          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <h2 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Contas</h2>
            <div class="space-y-3">
              @for (acc of accounts(); track acc.id) {
                <div class="flex items-center gap-3 p-3 rounded-xl hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                  <div class="w-10 h-10 rounded-xl flex items-center justify-center" [style.background]="acc.color + '20'">
                    <span class="material-symbols-outlined text-lg" [style.color]="acc.color">
                      {{ acc.type === 'checking' ? 'account_balance' : acc.type === 'savings' ? 'savings' : acc.type === 'credit' ? 'credit_card' : 'trending_up' }}
                    </span>
                  </div>
                  <div class="flex-1 min-w-0">
                    <p class="text-sm font-medium text-gray-900 dark:text-white">{{ acc.name }}</p>
                    <p class="text-xs text-gray-500">{{ acc.type === 'checking' ? 'Conta Corrente' : acc.type === 'savings' ? 'Poupança' : acc.type === 'credit' ? 'Cartão de Crédito' : 'Investimentos' }}</p>
                  </div>
                  <p class="text-sm font-semibold text-gray-900 dark:text-white">R$ {{ acc.balance.toFixed(2).replace('.', ',') }}</p>
                </div>
              }
            </div>
          </div>
        </div>

        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <div class="flex items-center justify-between mb-4">
            <h2 class="text-sm font-semibold text-gray-900 dark:text-white">Transações Recentes</h2>
            <button class="text-xs text-primary-600 dark:text-primary-400 hover:underline">Ver todas</button>
          </div>
          <div class="overflow-x-auto">
            <table class="w-full text-sm">
              <thead>
                <tr class="text-left border-b border-gray-200 dark:border-gray-700">
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">Descrição</th>
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">Categoria</th>
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">Valor</th>
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">Status</th>
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">Data</th>
                </tr>
              </thead>
              <tbody>
                @for (tx of transactions(); track tx.id) {
                  <tr class="border-b border-gray-100 dark:border-gray-800/50 hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                    <td class="py-3">
                      <div>
                        <p class="font-medium text-gray-900 dark:text-white">{{ tx.description }}</p>
                        <p class="text-xs text-gray-500">{{ tx.person }}</p>
                      </div>
                    </td>
                    <td class="py-3 text-gray-500">{{ tx.category }}</td>
                    <td class="py-3">
                      <span class="font-semibold" [class.text-green-500]="tx.type === 'revenue'" [class.text-red-500]="tx.type === 'expense'">
                        {{ tx.type === 'revenue' ? '+' : '-' }} R$ {{ tx.value.toFixed(2).replace('.', ',') }}
                      </span>
                    </td>
                    <td class="py-3">
                      <span
                        class="px-2 py-0.5 text-xs font-medium rounded-full"
                        [class.bg-green-100]="tx.status === 'paid'"
                        [class.text-green-700]="tx.status === 'paid'"
                        [class.bg-yellow-100]="tx.status === 'pending'"
                        [class.text-yellow-700]="tx.status === 'pending'"
                        [class.bg-red-100]="tx.status === 'overdue'"
                        [class.text-red-700]="tx.status === 'overdue'"
                      >
                        {{ tx.status === 'paid' ? 'Pago' : tx.status === 'pending' ? 'Pendente' : 'Em Atraso' }}
                      </span>
                    </td>
                    <td class="py-3 text-gray-500">{{ tx.date | date:'dd/MM/yyyy' }}</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      }

      @if (activeTab() === 'contas') {
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <p class="text-gray-500 dark:text-gray-400 text-sm">Gestão de contas a pagar e receber em breve.</p>
        </div>
      }

      @if (activeTab() === 'transacoes') {
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <p class="text-gray-500 dark:text-gray-400 text-sm">Histórico completo de transações em breve.</p>
        </div>
      }

      @if (activeTab() === 'fluxo') {
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <p class="text-gray-500 dark:text-gray-400 text-sm">Fluxo de caixa projetado em breve.</p>
        </div>
      }
    </div>
  `,
})
export class FinancialComponent {
  protected activeTab = signal('dashboard');

  protected tabs = [
    { key: 'dashboard', label: 'Dashboard', icon: 'dashboard' },
    { key: 'contas', label: 'Contas', icon: 'account_balance' },
    { key: 'transacoes', label: 'Transações', icon: 'receipt_long' },
    { key: 'fluxo', label: 'Fluxo de Caixa', icon: 'currency_exchange' },
  ];

  protected summaryCards = signal<SummaryCard[]>([
    { label: 'Total a Receber', value: 'R$ 128.450', change: 12.5, icon: 'arrow_circle_down', color: '#10b981' },
    { label: 'Total a Pagar', value: 'R$ 67.320', change: -3.2, icon: 'arrow_circle_up', color: '#ef4444' },
    { label: 'Saldo', value: 'R$ 61.130', change: 8.1, icon: 'account_balance', color: '#7c3aed' },
    { label: 'Em Atraso', value: 'R$ 8.450', change: 2.4, icon: 'warning', color: '#f59e0b' },
  ]);

  protected revenueExpenseData = signal([
    {
      name: 'Receitas',
      series: [
        { name: 'Jan', value: 85000 }, { name: 'Fev', value: 92000 }, { name: 'Mar', value: 88000 },
        { name: 'Abr', value: 96000 }, { name: 'Mai', value: 102000 }, { name: 'Jun', value: 98400 },
      ],
    },
    {
      name: 'Despesas',
      series: [
        { name: 'Jan', value: 45000 }, { name: 'Fev', value: 48000 }, { name: 'Mar', value: 52000 },
        { name: 'Abr', value: 49000 }, { name: 'Mai', value: 51000 }, { name: 'Jun', value: 47300 },
      ],
    },
  ]);

  protected transactions = signal<Transaction[]>([
    { id: '1', description: 'Pagamento Cliente Tech Solutions', category: 'Serviços', value: 15000, type: 'revenue', status: 'paid', date: new Date(), person: 'Tech Solutions Ltda' },
    { id: '2', description: 'Fatura de Internet', category: 'Utilidades', value: 890, type: 'expense', status: 'paid', date: new Date(Date.now() - 86400000), person: 'Provedor' },
    { id: '3', description: 'Licenciamento de Software', category: 'Tecnologia', value: 4500, type: 'expense', status: 'pending', date: new Date(Date.now() - 172800000), person: 'Microsoft' },
    { id: '4', description: 'Consultoria Mega Corp', category: 'Consultoria', value: 22000, type: 'revenue', status: 'paid', date: new Date(Date.now() - 259200000), person: 'Mega Corp' },
    { id: '5', description: 'Material de Escritório', category: 'Suprimentos', value: 1250, type: 'expense', status: 'overdue', date: new Date(Date.now() - 345600000), person: 'Papelaria Central' },
  ]);

  protected accounts = signal<Account[]>([
    { id: 'a1', name: 'Conta Principal', type: 'checking', balance: 45230.80, color: '#7c3aed' },
    { id: 'a2', name: 'Poupança Empresarial', type: 'savings', balance: 120000.00, color: '#10b981' },
    { id: 'a3', name: 'Cartão Corporativo', type: 'credit', balance: -3240.50, color: '#ef4444' },
    { id: 'a4', name: 'Investimentos', type: 'investment', balance: 85000.00, color: '#f59e0b' },
  ]);
}
