import { Component, signal, computed } from '@angular/core';
import { CdkDragDrop, CdkDrag, CdkDropList, DragDropModule } from '@angular/cdk/drag-drop';
import { NgClass, DatePipe, CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface Deal {
  id: string;
  title: string;
  company: string;
  person: string;
  value: number;
  probability: number;
  stageId: string;
  expectedCloseDate: Date;
  description?: string;
  source?: string;
  createdAt: Date;
  activities: DealActivity[];
}

interface DealActivity {
  id: string;
  type: string;
  description: string;
  createdAt: Date;
}

interface PipelineStage {
  id: string;
  name: string;
  color: string;
  probability: number;
  deals: Deal[];
}

@Component({
  selector: 'app-pipeline',
  standalone: true,
  imports: [DragDropModule, CdkDrag, CdkDropList, NgClass, DatePipe, CurrencyPipe, FormsModule],
  template: `
    <div class="flex flex-col h-[calc(100vh-8rem)] animate-fade-in">
      <div class="flex-shrink-0 mb-4 rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
        <div class="flex items-center justify-between mb-4">
          <div>
            <h1 class="text-lg font-bold text-gray-900 dark:text-white">Pipeline de Vendas</h1>
            <p class="text-sm text-gray-500 dark:text-gray-400 mt-0.5">Gerencie suas oportunidades comerciais</p>
          </div>
          <button (click)="showCreateDialog.set(true)" class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center gap-2">
            <span class="material-symbols-outlined text-lg">add</span>
            Novo Negócio
          </button>
        </div>
        <div class="grid grid-cols-5 gap-4">
          <div class="rounded-xl bg-gray-50 dark:bg-gray-800/50 p-3 text-center">
            <p class="text-2xl font-bold text-gray-900 dark:text-white">{{ totalDeals() }}</p>
            <p class="text-xs text-gray-500 dark:text-gray-400 mt-0.5">Total Negócios</p>
          </div>
          <div class="rounded-xl bg-gray-50 dark:bg-gray-800/50 p-3 text-center">
            <p class="text-2xl font-bold text-primary-600">{{ totalPipelineValue() | currency:'BRL':'symbol':'1.2-2' }}</p>
            <p class="text-xs text-gray-500 dark:text-gray-400 mt-0.5">Valor Total</p>
          </div>
          <div class="rounded-xl bg-gray-50 dark:bg-gray-800/50 p-3 text-center">
            <p class="text-2xl font-bold text-green-600">{{ wonThisMonth() | currency:'BRL':'symbol':'1.2-2' }}</p>
            <p class="text-xs text-gray-500 dark:text-gray-400 mt-0.5">Ganho no Mês</p>
          </div>
          <div class="rounded-xl bg-gray-50 dark:bg-gray-800/50 p-3 text-center">
            <p class="text-2xl font-bold text-accent-600">{{ conversionRate() }}%</p>
            <p class="text-xs text-gray-500 dark:text-gray-400 mt-0.5">Taxa Conversão</p>
          </div>
          <div class="rounded-xl bg-gray-50 dark:bg-gray-800/50 p-3 text-center">
            <p class="text-2xl font-bold text-gray-900 dark:text-white">{{ totalOpenDeals() }}</p>
            <p class="text-xs text-gray-500 dark:text-gray-400 mt-0.5">Em Andamento</p>
          </div>
        </div>
      </div>

      @if (loading()) {
        <div class="flex-1 flex gap-4 overflow-x-auto custom-scrollbar pb-2">
          @for (stage of stages; track stage.id) {
            <div class="flex-shrink-0 w-72 bg-white dark:bg-surface-card rounded-2xl border border-gray-200 dark:border-gray-800 overflow-hidden animate-pulse">
              <div class="p-4 border-b border-gray-200 dark:border-gray-800">
                <div class="h-4 bg-gray-200 dark:bg-gray-700 rounded w-24 mb-2"></div>
                <div class="h-3 bg-gray-200 dark:bg-gray-700 rounded w-16"></div>
              </div>
              <div class="p-3 space-y-3">
                @for (i of [1,2,3]; track i) {
                  <div class="h-24 bg-gray-200 dark:bg-gray-700 rounded-xl"></div>
                }
              </div>
            </div>
          }
        </div>
      } @else if (totalDeals() === 0) {
        <div class="flex-1 flex items-center justify-center bg-white dark:bg-surface-card rounded-2xl border border-gray-200 dark:border-gray-800">
          <div class="text-center">
            <div class="w-24 h-24 rounded-3xl bg-gradient-to-br from-primary-500/20 to-accent-500/20 flex items-center justify-center mx-auto mb-4">
              <span class="material-symbols-outlined text-5xl text-primary-500">trending_up</span>
            </div>
            <h3 class="text-lg font-semibold text-gray-900 dark:text-white">Nenhum negócio no pipeline</h3>
            <p class="text-sm text-gray-500 dark:text-gray-400 mt-1 max-w-sm">Crie seu primeiro negócio para começar a gerenciar suas oportunidades</p>
            <button (click)="showCreateDialog.set(true)" class="mt-4 px-6 py-2.5 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 inline-flex items-center gap-2">
              <span class="material-symbols-outlined text-lg">add</span>
              Criar Negócio
            </button>
          </div>
        </div>
      } @else {
        <div class="flex-1 flex gap-4 overflow-x-auto custom-scrollbar pb-2">
          @for (stage of stages; track stage.id; let i = $index) {
            <div
              cdkDropList
              [id]="stage.id"
              [cdkDropListData]="stage.deals"
              [cdkDropListConnectedTo]="dropListIds()"
              (cdkDropListDropped)="onDrop($event)"
              class="flex-shrink-0 w-72 bg-white dark:bg-surface-card rounded-2xl border border-gray-200 dark:border-gray-800 overflow-hidden flex flex-col transition-shadow duration-200"
              [class.shadow-lg]="false"
              [class.ring-2]="i === 4"
              [class.ring-green-500]="i === 4"
              [class.ring-red-500]="i === 5"
            >
              <div class="p-4 border-b border-gray-200 dark:border-gray-800 flex-shrink-0">
                <div class="flex items-center justify-between mb-1">
                  <div class="flex items-center gap-2">
                    <div class="w-3 h-3 rounded-full" [style.background-color]="stage.color"></div>
                    <h3 class="text-sm font-semibold text-gray-900 dark:text-white">{{ stage.name }}</h3>
                  </div>
                  <span class="text-xs font-medium text-gray-500 dark:text-gray-400">{{ stage.deals.length }}</span>
                </div>
                <p class="text-xs text-gray-500 dark:text-gray-400">
                  {{ totalStageValue(stage.deals) | currency:'BRL':'symbol':'1.2-2' }}
                </p>
              </div>

              <div class="flex-1 p-3 space-y-3 overflow-y-auto custom-scrollbar min-h-[200px]">
                @for (deal of stage.deals; track deal.id) {
                  <div
                    cdkDrag
                    (click)="selectDeal(deal)"
                    class="p-4 rounded-xl bg-white dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 cursor-grab active:cursor-grabbing transition-all duration-200 hover:shadow-md hover:border-primary-300 dark:hover:border-primary-700 group"
                    [class.glassmorphism]="true"
                  >
                    <div class="flex items-start justify-between mb-2">
                      <h4 class="text-sm font-semibold text-gray-900 dark:text-white leading-tight flex-1 mr-2">{{ deal.title }}</h4>
                      <span class="text-xs font-bold text-gray-900 dark:text-white flex-shrink-0">{{ deal.value | currency:'BRL':'symbol':'1.0-0' }}</span>
                    </div>
                    <p class="text-xs text-gray-500 dark:text-gray-400 mb-2 flex items-center gap-1">
                      <span class="material-symbols-outlined text-xs">business</span>
                      {{ deal.company }}
                    </p>
                    <div class="flex items-center justify-between">
                      <div class="flex items-center gap-1">
                        <div class="w-5 h-5 rounded-full bg-gradient-to-br from-primary-400 to-accent-500 flex items-center justify-center text-white text-[8px] font-bold">
                          {{ getInitials(deal.person) }}
                        </div>
                        <span class="text-xs text-gray-500 dark:text-gray-400 truncate max-w-[80px]">{{ deal.person }}</span>
                      </div>
                      <div class="flex items-center gap-1.5">
                        <div class="w-16 h-1.5 rounded-full bg-gray-200 dark:bg-gray-700 overflow-hidden">
                          <div
                            class="h-full rounded-full transition-all duration-500"
                            [style.width.%]="deal.probability"
                            [class.bg-green-500]="deal.probability >= 75"
                            [class.bg-yellow-500]="deal.probability >= 25 && deal.probability < 75"
                            [class.bg-gray-400]="deal.probability === 0"
                            [class.bg-primary-500]="deal.probability > 0 && deal.probability < 25"
                          ></div>
                        </div>
                        <span class="text-[10px] font-medium text-gray-400">{{ deal.probability }}%</span>
                      </div>
                    </div>
                    <div class="mt-2 pt-2 border-t border-gray-100 dark:border-gray-700/50 flex items-center justify-between opacity-0 group-hover:opacity-100 transition-opacity">
                      <span class="text-[10px] text-gray-400 flex items-center gap-0.5">
                        <span class="material-symbols-outlined text-[10px]">calendar_today</span>
                        {{ deal.expectedCloseDate | date:'dd/MM' }}
                      </span>
                      <span class="text-[10px] text-gray-400">{{ deal.activities.length }} atividades</span>
                    </div>
                  </div>
                } @empty {
                  <div class="flex flex-col items-center justify-center py-8 text-center">
                    <span class="material-symbols-outlined text-2xl text-gray-300 dark:text-gray-600 mb-2">drag_indicator</span>
                    <p class="text-xs text-gray-400">Arraste negócios para cá</p>
                  </div>
                }
              </div>
            </div>
          }
        </div>
      }
    </div>

    @if (showCreateDialog()) {
      <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-fade-in">
        <div class="w-full max-w-lg bg-white dark:bg-surface-card rounded-3xl shadow-2xl border border-gray-200 dark:border-gray-800 overflow-hidden">
          <div class="p-6 border-b border-gray-200 dark:border-gray-800 flex items-center justify-between">
            <h2 class="text-lg font-bold text-gray-900 dark:text-white">Novo Negócio</h2>
            <button (click)="showCreateDialog.set(false)" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <span class="material-symbols-outlined text-gray-400">close</span>
            </button>
          </div>
          <div class="p-6 space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Título</label>
              <input [(ngModel)]="newDeal.title" type="text" placeholder="Ex: Site Institucional" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"/>
            </div>
            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Valor</label>
                <input [(ngModel)]="newDeal.value" type="number" placeholder="0,00" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"/>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Probabilidade (%)</label>
                <input [(ngModel)]="newDeal.probability" type="number" placeholder="50" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"/>
              </div>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Empresa</label>
              <input [(ngModel)]="newDeal.company" type="text" placeholder="Nome da empresa" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"/>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Contato</label>
              <input [(ngModel)]="newDeal.person" type="text" placeholder="Nome do contato" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"/>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Estágio</label>
              <select [(ngModel)]="newDeal.stageId" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100">
                @for (stage of stages; track stage.id) {
                  <option [value]="stage.id">{{ stage.name }}</option>
                }
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Data Fechamento Esperada</label>
              <input [(ngModel)]="newDeal.expectedCloseDate" type="date" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100"/>
            </div>
          </div>
          <div class="p-6 border-t border-gray-200 dark:border-gray-800 flex justify-end gap-3">
            <button (click)="showCreateDialog.set(false)" class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">Cancelar</button>
            <button (click)="createDeal()" class="px-6 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25">Criar Negócio</button>
          </div>
        </div>
      </div>
    }

    @if (selectedDeal(); as deal) {
      <div class="fixed inset-0 z-50 flex justify-end bg-black/40 backdrop-blur-sm animate-fade-in" (click)="selectedDeal.set(null)">
        <div class="w-full max-w-lg bg-white dark:bg-surface-card h-full shadow-2xl border-l border-gray-200 dark:border-gray-800 overflow-y-auto custom-scrollbar" (click)="$event.stopPropagation()">
          <div class="p-6 border-b border-gray-200 dark:border-gray-800 flex items-center justify-between sticky top-0 bg-white dark:bg-surface-card z-10">
            <h2 class="text-lg font-bold text-gray-900 dark:text-white">{{ deal.title }}</h2>
            <button (click)="selectedDeal.set(null)" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <span class="material-symbols-outlined text-gray-400">close</span>
            </button>
          </div>

          <div class="p-6 space-y-6">
            <div class="grid grid-cols-2 gap-4">
              <div class="p-3 rounded-xl bg-gray-50 dark:bg-gray-800/50">
                <p class="text-xs text-gray-500 dark:text-gray-400 mb-0.5">Valor</p>
                <p class="text-lg font-bold text-gray-900 dark:text-white">{{ deal.value | currency:'BRL':'symbol':'1.2-2' }}</p>
              </div>
              <div class="p-3 rounded-xl bg-gray-50 dark:bg-gray-800/50">
                <p class="text-xs text-gray-500 dark:text-gray-400 mb-0.5">Probabilidade</p>
                <p class="text-lg font-bold text-gray-900 dark:text-white">{{ deal.probability }}%</p>
              </div>
              <div class="p-3 rounded-xl bg-gray-50 dark:bg-gray-800/50">
                <p class="text-xs text-gray-500 dark:text-gray-400 mb-0.5">Empresa</p>
                <p class="text-sm font-semibold text-gray-900 dark:text-white">{{ deal.company }}</p>
              </div>
              <div class="p-3 rounded-xl bg-gray-50 dark:bg-gray-800/50">
                <p class="text-xs text-gray-500 dark:text-gray-400 mb-0.5">Contato</p>
                <p class="text-sm font-semibold text-gray-900 dark:text-white">{{ deal.person }}</p>
              </div>
              <div class="p-3 rounded-xl bg-gray-50 dark:bg-gray-800/50">
                <p class="text-xs text-gray-500 dark:text-gray-400 mb-0.5">Fechamento Previsto</p>
                <p class="text-sm font-semibold text-gray-900 dark:text-white">{{ deal.expectedCloseDate | date:'dd/MM/yyyy' }}</p>
              </div>
              <div class="p-3 rounded-xl bg-gray-50 dark:bg-gray-800/50">
                <p class="text-xs text-gray-500 dark:text-gray-400 mb-0.5">Criado em</p>
                <p class="text-sm font-semibold text-gray-900 dark:text-white">{{ deal.createdAt | date:'dd/MM/yyyy' }}</p>
              </div>
            </div>

            @if (deal.description) {
              <div>
                <h4 class="text-sm font-semibold text-gray-900 dark:text-white mb-2">Descrição</h4>
                <p class="text-sm text-gray-600 dark:text-gray-400">{{ deal.description }}</p>
              </div>
            }

            <div>
              <h4 class="text-sm font-semibold text-gray-900 dark:text-white mb-3">Histórico de Atividades</h4>
              <div class="space-y-3">
                @if (deal.activities.length === 0) {
                  <p class="text-sm text-gray-400 text-center py-4">Nenhuma atividade registrada</p>
                }
                @for (activity of deal.activities; track activity.id) {
                  <div class="flex items-start gap-3">
                    <div class="w-8 h-8 rounded-full bg-primary-100 dark:bg-primary-900/30 flex items-center justify-center flex-shrink-0">
                      <span class="material-symbols-outlined text-sm text-primary-600 dark:text-primary-400">
                        {{ activity.type === 'stage_change' ? 'swap_horiz' : activity.type === 'note' ? 'note' : activity.type === 'call' ? 'call' : 'history' }}
                      </span>
                    </div>
                    <div class="flex-1 min-w-0">
                      <p class="text-sm text-gray-900 dark:text-white">{{ activity.description }}</p>
                      <p class="text-xs text-gray-500 dark:text-gray-400 mt-0.5">{{ activity.createdAt | date:'dd/MM/yyyy HH:mm' }}</p>
                    </div>
                  </div>
                }
              </div>
            </div>

            <div class="flex gap-3 pt-4 border-t border-gray-200 dark:border-gray-800">
              <button (click)="closeWon()" class="flex-1 px-4 py-2.5 rounded-xl bg-gradient-to-r from-green-600 to-green-700 hover:from-green-500 hover:to-green-600 text-white text-sm font-semibold transition-all shadow-lg shadow-green-500/25 flex items-center justify-center gap-2">
                <span class="material-symbols-outlined text-lg">check_circle</span>
                Fechar Ganho
              </button>
              <button (click)="showLostReason.set(true)" class="flex-1 px-4 py-2.5 rounded-xl bg-gradient-to-r from-red-600 to-red-700 hover:from-red-500 hover:to-red-600 text-white text-sm font-semibold transition-all shadow-lg shadow-red-500/25 flex items-center justify-center gap-2">
                <span class="material-symbols-outlined text-lg">cancel</span>
                Fechar Perdido
              </button>
            </div>

            @if (showLostReason()) {
              <div class="p-4 rounded-xl bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800">
                <label class="block text-sm font-medium text-red-800 dark:text-red-300 mb-2">Motivo da perda</label>
                <textarea [(ngModel)]="lostReasonText" rows="3" placeholder="Descreva o motivo..." class="w-full px-4 py-2.5 rounded-xl bg-white dark:bg-gray-800 border border-red-300 dark:border-red-700 focus:border-red-500 focus:ring-2 focus:ring-red-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400 resize-none mb-3"></textarea>
                <div class="flex justify-end gap-2">
                  <button (click)="showLostReason.set(false)" class="px-3 py-1.5 rounded-lg text-xs font-medium text-gray-600 dark:text-gray-400 hover:bg-red-100 dark:hover:bg-red-900/30 transition-colors">Cancelar</button>
                  <button (click)="closeLost()" class="px-4 py-1.5 rounded-lg bg-red-600 hover:bg-red-500 text-white text-xs font-semibold transition-all">Confirmar Perda</button>
                </div>
              </div>
            }
          </div>
        </div>
      </div>
    }
  `,
  styles: [`
    .glassmorphism {
      backdrop-filter: blur(8px);
      background: rgba(255, 255, 255, 0.9);
    }
    :host-context(.dark) .glassmorphism {
      background: rgba(30, 41, 59, 0.9);
    }
    .cdk-drag-preview {
      border-radius: 0.75rem;
      box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
      opacity: 0.9;
      transform: rotate(3deg);
    }
    .cdk-drag-placeholder {
      opacity: 0.3;
    }
    .cdk-drag-animating {
      transition: transform 250ms cubic-bezier(0, 0, 0.2, 1);
    }
    .cdk-drop-list-dragging .cdk-drag:not(.cdk-drag-placeholder) {
      transition: transform 250ms cubic-bezier(0, 0, 0.2, 1);
    }
  `],
})
export class PipelineComponent {
  protected loading = signal(true);
  protected showCreateDialog = signal(false);
  protected showLostReason = signal(false);
  protected lostReasonText = signal('');
  protected selectedDeal = signal<Deal | null>(null);

  protected stages: PipelineStage[] = [
    { id: 'lead', name: 'Lead', color: '#94A3B8', probability: 10, deals: [] },
    { id: 'qualified', name: 'Qualificado', color: '#6366F1', probability: 25, deals: [] },
    { id: 'proposal', name: 'Proposta', color: '#F59E0B', probability: 50, deals: [] },
    { id: 'negotiation', name: 'Negociação', color: '#10B981', probability: 75, deals: [] },
    { id: 'closed-won', name: 'Fechado Ganho', color: '#059669', probability: 100, deals: [] },
    { id: 'closed-lost', name: 'Fechado Perdido', color: '#EF4444', probability: 0, deals: [] },
  ];

  protected newDeal = {
    title: '',
    value: 0,
    probability: 10,
    company: '',
    person: '',
    stageId: 'lead',
    expectedCloseDate: '',
  };

  protected dropListIds = computed(() => this.stages.map(s => s.id));

  protected totalDeals = computed(() => this.stages.reduce((sum, s) => sum + s.deals.length, 0));

  protected totalPipelineValue = computed(() =>
    this.stages.reduce((sum, s) => sum + s.deals.reduce((s2, d) => s2 + d.value, 0), 0)
  );

  protected totalOpenDeals = computed(() =>
    this.stages.filter(s => s.id !== 'closed-won' && s.id !== 'closed-lost')
      .reduce((sum, s) => sum + s.deals.length, 0)
  );

  protected wonThisMonth = computed(() => {
    const now = new Date();
    return this.stages.find(s => s.id === 'closed-won')?.deals
      .filter(d => new Date(d.createdAt).getMonth() === now.getMonth() && new Date(d.createdAt).getFullYear() === now.getFullYear())
      .reduce((sum, d) => sum + d.value, 0) ?? 0;
  });

  protected conversionRate = computed(() => {
    const won = this.stages.find(s => s.id === 'closed-won')?.deals.length ?? 0;
    const lost = this.stages.find(s => s.id === 'closed-lost')?.deals.length ?? 0;
    const total = won + lost;
    return total > 0 ? Math.round((won / total) * 100) : 0;
  });

  constructor() {
    this.loadSampleData();
    setTimeout(() => this.loading.set(false), 800);
  }

  protected totalStageValue(deals: Deal[]): number {
    return deals.reduce((sum, d) => sum + d.value, 0);
  }

  protected getInitials(name: string): string {
    if (!name) return '?';
    return name.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase();
  }

  protected onDrop(event: CdkDragDrop<Deal[]>): void {
    if (event.previousContainer === event.container) return;
    const deal = event.previousContainer.data[event.previousIndex];
    event.previousContainer.data.splice(event.previousIndex, 1);
    event.container.data.splice(event.currentIndex, 0, deal);
    deal.probability = this.stages.find(s => s.id === event.container.id)?.probability ?? deal.probability;
    this.selectedDeal.set(null);
  }

  protected createDeal(): void {
    if (!this.newDeal.title.trim()) return;
    const stage = this.stages.find(s => s.id === this.newDeal.stageId);
    if (!stage) return;
    const deal: Deal = {
      id: crypto.randomUUID(),
      title: this.newDeal.title,
      value: this.newDeal.value,
      probability: stage.probability,
      company: this.newDeal.company || '—',
      person: this.newDeal.person || '—',
      stageId: this.newDeal.stageId,
      expectedCloseDate: this.newDeal.expectedCloseDate ? new Date(this.newDeal.expectedCloseDate) : new Date(),
      createdAt: new Date(),
      activities: [{ id: crypto.randomUUID(), type: 'created', description: 'Negócio criado', createdAt: new Date() }],
    };
    stage.deals.push(deal);
    this.newDeal = { title: '', value: 0, probability: 10, company: '', person: '', stageId: 'lead', expectedCloseDate: '' };
    this.showCreateDialog.set(false);
  }

  protected selectDeal(deal: Deal): void {
    this.showLostReason.set(false);
    this.lostReasonText.set('');
    this.selectedDeal.set(deal);
  }

  protected closeWon(): void {
    const deal = this.selectedDeal();
    if (!deal) return;
    const wonStage = this.stages.find(s => s.id === 'closed-won');
    if (!wonStage) return;
    const currentStage = this.stages.find(s => s.deals.includes(deal));
    if (currentStage) {
      currentStage.deals = currentStage.deals.filter(d => d.id !== deal.id);
    }
    deal.probability = 100;
    deal.activities.push({ id: crypto.randomUUID(), type: 'stage_change', description: 'Negócio fechado como ganho', createdAt: new Date() });
    wonStage.deals.push(deal);
    this.selectedDeal.set(null);
  }

  protected closeLost(): void {
    const deal = this.selectedDeal();
    if (!deal) return;
    const lostStage = this.stages.find(s => s.id === 'closed-lost');
    if (!lostStage) return;
    const currentStage = this.stages.find(s => s.deals.includes(deal));
    if (currentStage) {
      currentStage.deals = currentStage.deals.filter(d => d.id !== deal.id);
    }
    deal.probability = 0;
    deal.activities.push({ id: crypto.randomUUID(), type: 'stage_change', description: `Negócio perdido: ${this.lostReasonText() || 'Sem motivo'}`, createdAt: new Date() });
    lostStage.deals.push(deal);
    this.selectedDeal.set(null);
    this.showLostReason.set(false);
    this.lostReasonText.set('');
  }

  private loadSampleData(): void {
    const now = new Date();
    const sampleDeals: Deal[] = [
      { id: 'd1', title: 'Site Institucional', company: 'Tech Solutions Ltda', person: 'Ana Silva', value: 15000, probability: 10, stageId: 'lead', expectedCloseDate: new Date(now.getTime() + 30*86400000), createdAt: new Date(now.getTime() - 5*86400000), activities: [{ id: 'a1', type: 'created', description: 'Negócio criado a partir de lead', createdAt: new Date(now.getTime() - 5*86400000) }] },
      { id: 'd2', title: 'Sistema ERP', company: 'Inovação Sistemas', person: 'Carlos Santos', value: 85000, probability: 25, stageId: 'qualified', expectedCloseDate: new Date(now.getTime() + 45*86400000), createdAt: new Date(now.getTime() - 12*86400000), activities: [
        { id: 'a2', type: 'created', description: 'Negócio criado', createdAt: new Date(now.getTime() - 12*86400000) },
        { id: 'a3', type: 'call', description: 'Ligação de qualificação realizada', createdAt: new Date(now.getTime() - 3*86400000) },
      ]},
      { id: 'd3', title: 'E-commerce Completo', company: 'Digital Cloud', person: 'Maria Oliveira', value: 45000, probability: 50, stageId: 'proposal', expectedCloseDate: new Date(now.getTime() + 20*86400000), createdAt: new Date(now.getTime() - 20*86400000), activities: [
        { id: 'a4', type: 'created', description: 'Negócio criado', createdAt: new Date(now.getTime() - 20*86400000) },
        { id: 'a5', type: 'stage_change', description: 'Movido para Proposta', createdAt: new Date(now.getTime() - 7*86400000) },
        { id: 'a6', type: 'note', description: 'Proposta enviada por e-mail', createdAt: new Date(now.getTime() - 2*86400000) },
      ]},
      { id: 'd4', title: 'App Mobile', company: 'Mega Corp', person: 'Pedro Costa', value: 120000, probability: 75, stageId: 'negotiation', expectedCloseDate: new Date(now.getTime() + 15*86400000), createdAt: new Date(now.getTime() - 30*86400000), activities: [
        { id: 'a7', type: 'created', description: 'Negócio criado', createdAt: new Date(now.getTime() - 30*86400000) },
        { id: 'a8', type: 'stage_change', description: 'Movido para Negociação', createdAt: new Date(now.getTime() - 5*86400000) },
      ]},
      { id: 'd5', title: 'Hospedagem Premium', company: 'Data Center BR', person: 'Julia Lima', value: 8000, probability: 100, stageId: 'closed-won', expectedCloseDate: new Date(now.getTime() - 5*86400000), createdAt: new Date(now.getTime() - 60*86400000), activities: [
        { id: 'a9', type: 'created', description: 'Negócio criado', createdAt: new Date(now.getTime() - 60*86400000) },
        { id: 'a10', type: 'stage_change', description: 'Negócio fechado como ganho', createdAt: new Date(now.getTime() - 5*86400000) },
      ]},
      { id: 'd6', title: 'Suporte Técnico ANUAL', company: 'Tech Solutions Ltda', person: 'Ana Silva', value: 36000, probability: 50, stageId: 'proposal', expectedCloseDate: new Date(now.getTime() + 25*86400000), createdAt: new Date(now.getTime() - 10*86400000), activities: [
        { id: 'a11', type: 'created', description: 'Negócio de upsell criado', createdAt: new Date(now.getTime() - 10*86400000) },
      ]},
      { id: 'd7', title: 'Consultoria SEO', company: 'Web Masters', person: 'Rafael Alves', value: 12000, probability: 0, stageId: 'closed-lost', expectedCloseDate: new Date(now.getTime() - 10*86400000), createdAt: new Date(now.getTime() - 45*86400000), activities: [
        { id: 'a12', type: 'created', description: 'Negócio criado', createdAt: new Date(now.getTime() - 45*86400000) },
        { id: 'a13', type: 'stage_change', description: 'Perdido: Cliente optou por concorrente', createdAt: new Date(now.getTime() - 10*86400000) },
      ]},
    ];

    for (const deal of sampleDeals) {
      const stage = this.stages.find(s => s.id === deal.stageId);
      if (stage) stage.deals.push(deal);
    }
  }
}
