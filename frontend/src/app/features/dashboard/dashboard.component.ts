import { Component, signal, computed } from '@angular/core';
import { NgxChartsModule } from '@swimlane/ngx-charts';
import { NgClass } from '@angular/common';

interface SummaryCard {
  label: string;
  value: string;
  change: number;
  icon: string;
  color: string;
}

interface Activity {
  id: string;
  user: string;
  action: string;
  target: string;
  time: string;
  avatar?: string;
}

interface Task {
  id: string;
  title: string;
  dueDate: string;
  priority: 'high' | 'medium' | 'low';
  completed: boolean;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [NgxChartsModule, NgClass],
  template: `
    <div class="space-y-6 animate-fade-in">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Dashboard</h1>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Bem-vindo de volta! Aqui está o resumo do seu negócio.</p>
        </div>
        <div class="flex items-center gap-3">
          <button class="px-4 py-2 rounded-xl bg-primary-600 hover:bg-primary-500 text-white text-sm font-medium transition-all shadow-lg shadow-primary-500/25">
            <span class="flex items-center gap-2">
              <span class="material-symbols-outlined text-lg">download</span>
              Exportar
            </span>
          </button>
        </div>
      </div>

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
                  <span class="text-xs text-gray-400">vs mês anterior</span>
                </div>
              </div>
              <div class="w-12 h-12 rounded-2xl flex items-center justify-center flex-shrink-0 shadow-sm"
                   [style.background]="card.color + '20'">
                <span class="material-symbols-outlined text-2xl" [style.color]="card.color">{{ card.icon }}</span>
              </div>
            </div>
            <div class="absolute bottom-0 left-0 right-0 h-1 rounded-full mx-5 mb-4 opacity-30"
                 [style.background]="'linear-gradient(90deg, ' + card.color + ', transparent)'">
            </div>
          </div>
        }
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div class="lg:col-span-2 rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <div class="flex items-center justify-between mb-6">
            <h2 class="text-sm font-semibold text-gray-900 dark:text-white">Receita Mensal</h2>
            <div class="flex items-center gap-2">
              <span class="w-3 h-3 rounded-full bg-primary-500"></span>
              <span class="text-xs text-gray-500">2024</span>
              <span class="w-3 h-3 rounded-full bg-accent-500"></span>
              <span class="text-xs text-gray-500">2025</span>
            </div>
          </div>
          <ngx-charts-line-chart
            [results]="revenueData()"
            [xAxis]="true"
            [yAxis]="true"
            [legend]="false"
            [showXAxisLabel]="false"
            [showYAxisLabel]="false"
            [autoScale]="true"
            [animations]="true"
            [timeline]="false"
            [scheme]="colorScheme"
            [gradient]="false"
            [tooltipDisabled]="false"
            class="h-72 -mx-4"
          />
        </div>

        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <h2 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Pipeline</h2>
          <ngx-charts-bar-horizontal-stacked
            [results]="pipelineData()"
            [xAxis]="false"
            [yAxis]="true"
            [legend]="false"
            [showXAxisLabel]="false"
            [showYAxisLabel]="false"
            [scheme]="pipelineScheme"
            [animations]="true"
            class="h-72 -mx-4"
          />
        </div>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <div class="flex items-center justify-between mb-4">
            <h2 class="text-sm font-semibold text-gray-900 dark:text-white">Atividades Recentes</h2>
            <button class="text-xs text-primary-600 dark:text-primary-400 hover:underline">Ver todas</button>
          </div>
          <div class="space-y-3">
            @for (activity of activities(); track activity.id) {
              <div class="flex items-start gap-3 p-3 rounded-xl hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                <div class="w-8 h-8 rounded-full bg-gradient-to-br from-primary-400 to-accent-500 flex items-center justify-center flex-shrink-0 text-white text-xs font-bold">
                  {{ getInitials(activity.user) }}
                </div>
                <div class="flex-1 min-w-0">
                  <p class="text-sm text-gray-700 dark:text-gray-300">
                    <span class="font-medium">{{ activity.user }}</span>
                    {{ activity.action }}
                    <span class="font-medium text-primary-600 dark:text-primary-400">{{ activity.target }}</span>
                  </p>
                  <p class="text-xs text-gray-400 mt-0.5">{{ activity.time }}</p>
                </div>
              </div>
            }
          </div>
        </div>

        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <div class="flex items-center justify-between mb-4">
            <h2 class="text-sm font-semibold text-gray-900 dark:text-white">Tarefas & Lembretes</h2>
            <button class="text-xs text-primary-600 dark:text-primary-400 hover:underline">Nova tarefa</button>
          </div>
          <div class="space-y-2">
            @for (task of tasks(); track task.id) {
              <div class="flex items-center gap-3 p-3 rounded-xl hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                <input
                  type="checkbox"
                  [checked]="task.completed"
                  class="w-4 h-4 rounded border-gray-300 dark:border-gray-600 text-primary-600 focus:ring-primary-500 cursor-pointer"
                />
                <div class="flex-1 min-w-0">
                  <p class="text-sm text-gray-700 dark:text-gray-300"
                     [class.line-through]="task.completed"
                     [class.opacity-50]="task.completed">
                    {{ task.title }}
                  </p>
                  <p class="text-xs text-gray-400 mt-0.5">Vence em {{ task.dueDate }}</p>
                </div>
                <span class="px-2 py-0.5 text-xs font-medium rounded-full"
                      [class.bg-red-100]="task.priority === 'high'"
                      [class.text-red-700]="task.priority === 'high'"
                      [class.bg-yellow-100]="task.priority === 'medium'"
                      [class.text-yellow-700]="task.priority === 'medium'"
                      [class.bg-green-100]="task.priority === 'low'"
                      [class.text-green-700]="task.priority === 'low'">
                  {{ task.priority === 'high' ? 'Alta' : task.priority === 'medium' ? 'Média' : 'Baixa' }}
                </span>
              </div>
            }
          </div>
        </div>
      </div>
    </div>
  `,
})
export class DashboardComponent {
  protected readonly colorScheme = {
    domain: ['#7c3aed', '#2dd4bf'],
  };
  protected readonly pipelineScheme = {
    domain: ['#7c3aed', '#8b5cf6', '#a78bfa', '#c4b5fd'],
  };

  protected summaryCards = signal<SummaryCard[]>([
    { label: 'Clientes Ativos', value: '1.284', change: 12.5, icon: 'people', color: '#7c3aed' },
    { label: 'Leads', value: '347', change: -3.2, icon: 'funnel', color: '#f59e0b' },
    { label: 'Receita', value: 'R$ 847.500', change: 8.1, icon: 'payments', color: '#10b981' },
    { label: 'Conversão', value: '24.8%', change: 2.4, icon: 'trending_up', color: '#06b6d4' },
  ]);

  protected revenueData = signal([
    {
      name: '2024',
      series: [
        { name: 'Jan', value: 420000 },
        { name: 'Fev', value: 450000 },
        { name: 'Mar', value: 480000 },
        { name: 'Abr', value: 510000 },
        { name: 'Mai', value: 490000 },
        { name: 'Jun', value: 530000 },
        { name: 'Jul', value: 560000 },
        { name: 'Ago', value: 590000 },
        { name: 'Set', value: 620000 },
        { name: 'Out', value: 650000 },
        { name: 'Nov', value: 680000 },
        { name: 'Dez', value: 720000 },
      ],
    },
    {
      name: '2025',
      series: [
        { name: 'Jan', value: 680000 },
        { name: 'Fev', value: 710000 },
        { name: 'Mar', value: 740000 },
        { name: 'Abr', value: 780000 },
        { name: 'Mai', value: 810000 },
        { name: 'Jun', value: 847500 },
      ],
    },
  ]);

  protected pipelineData = signal([
    { name: 'Novos', series: [{ name: 'Leads', value: 120 }, { name: 'Qualificados', value: 85 }, { name: 'Proposta', value: 45 }, { name: 'Fechados', value: 30 }] },
  ]);

  protected activities = signal<Activity[]>([
    { id: '1', user: 'Ana Silva', action: 'adicionou novo cliente', target: 'Tech Solutions Ltda', time: 'Há 5 minutos' },
    { id: '2', user: 'Carlos Santos', action: 'fechou negócio com', target: 'Inovação Sistemas', time: 'Há 23 minutos' },
    { id: '3', user: 'Maria Oliveira', action: 'atualizou pipeline de', target: 'Digital Cloud', time: 'Há 1 hora' },
    { id: '4', user: 'Pedro Costa', action: 'enviou proposta para', target: 'Mega Corp', time: 'Há 2 horas' },
    { id: '5', user: 'Julia Lima', action: 'agendou reunião com', target: 'Alpha Ventures', time: 'Há 3 horas' },
  ]);

  protected tasks = signal<Task[]>([
    { id: '1', title: 'Revisar contrato do cliente XYZ', dueDate: '10/07', priority: 'high', completed: false },
    { id: '2', title: 'Preparar relatório mensal de vendas', dueDate: '12/07', priority: 'medium', completed: false },
    { id: '3', title: 'Atualizar base de contatos', dueDate: '15/07', priority: 'low', completed: true },
    { id: '4', title: 'Ligar para lead qualificado', dueDate: '09/07', priority: 'high', completed: false },
    { id: '5', title: 'Revisar campanha de email marketing', dueDate: '14/07', priority: 'medium', completed: false },
  ]);

  constructor() {}

  protected getInitials(name: string): string {
    return name.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase();
  }
}
