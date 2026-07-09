import { Component, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, NgClass } from '@angular/common';

interface Ticket {
  id: string;
  title: string;
  description: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  status: 'OPEN' | 'IN_PROGRESS' | 'WAITING_CLIENT' | 'RESOLVED' | 'CLOSED';
  category: string;
  assignedTo: string;
  slaDeadline: string | null;
  createdAt: string;
}

interface Comment {
  id: string;
  userId: string;
  content: string;
  isInternal: boolean;
  createdAt: string;
}

interface Dashboard {
  totalOpen: number;
  inProgress: number;
  waitingClient: number;
  resolvedThisMonth: number;
  slaBreached: number;
  slaCompliance: number;
  byPriority: Record<string, number>;
}

const PRIORITY_CONFIG = {
  LOW: { label: 'Baixa', color: 'gray', bg: 'bg-gray-100 dark:bg-gray-700', text: 'text-gray-700 dark:text-gray-300' },
  MEDIUM: { label: 'Média', color: 'blue', bg: 'bg-blue-100 dark:bg-blue-900/30', text: 'text-blue-700 dark:text-blue-400' },
  HIGH: { label: 'Alta', color: 'orange', bg: 'bg-orange-100 dark:bg-orange-900/30', text: 'text-orange-700 dark:text-orange-400' },
  CRITICAL: { label: 'Crítico', color: 'red', bg: 'bg-red-100 dark:bg-red-900/30', text: 'text-red-700 dark:text-red-400' },
};

const STATUS_COLUMNS = [
  { key: 'OPEN' as const, label: 'Abertos' },
  { key: 'IN_PROGRESS' as const, label: 'Em Andamento' },
  { key: 'WAITING_CLIENT' as const, label: 'Aguardando Cliente' },
  { key: 'RESOLVED' as const, label: 'Resolvidos' },
];

@Component({
  selector: 'app-support',
  standalone: true,
  imports: [FormsModule, NgClass, DatePipe],
  template: `
    <div class="flex flex-col gap-4 animate-fade-in">
      <div class="flex items-center justify-between">
        <h1 class="text-lg font-bold text-gray-900 dark:text-white">Suporte</h1>
        <button (click)="showCreateDialog.set(true)" class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center gap-2">
          <span class="material-symbols-outlined text-lg">add</span>
          Novo Ticket
        </button>
      </div>

      <div class="grid grid-cols-5 gap-3">
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-blue-600">confirmation_number</span>
            </div>
            <div>
              <p class="text-xs text-gray-500 dark:text-gray-400">Abertos</p>
              <p class="text-xl font-bold text-gray-900 dark:text-white">{{ dashboard().totalOpen }}</p>
            </div>
          </div>
        </div>
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl bg-orange-100 dark:bg-orange-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-orange-600">schedule</span>
            </div>
            <div>
              <p class="text-xs text-gray-500 dark:text-gray-400">SLA Expirado</p>
              <p class="text-xl font-bold text-red-600">{{ dashboard().slaBreached }}</p>
            </div>
          </div>
        </div>
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl bg-green-100 dark:bg-green-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-green-600">check_circle</span>
            </div>
            <div>
              <p class="text-xs text-gray-500 dark:text-gray-400">Resolvidos (mês)</p>
              <p class="text-xl font-bold text-gray-900 dark:text-white">{{ dashboard().resolvedThisMonth }}</p>
            </div>
          </div>
        </div>
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl bg-purple-100 dark:bg-purple-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-purple-600">gavel</span>
            </div>
            <div>
              <p class="text-xs text-gray-500 dark:text-gray-400">Conformidade SLA</p>
              <p class="text-xl font-bold text-gray-900 dark:text-white">{{ dashboard().slaCompliance.toFixed(1) }}%</p>
            </div>
          </div>
        </div>
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl bg-amber-100 dark:bg-amber-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-amber-600">priority_high</span>
            </div>
            <div>
              <p class="text-xs text-gray-500 dark:text-gray-400">Críticos</p>
              <p class="text-xl font-bold text-red-600">{{ dashboard().byPriority['CRITICAL'] || 0 }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-4 gap-3 flex-1 min-h-0">
        @for (col of STATUS_COLUMNS; track col.key) {
          <div class="rounded-2xl bg-gray-50 dark:bg-gray-900/50 border border-gray-200 dark:border-gray-800 flex flex-col">
            <div class="px-4 py-3 border-b border-gray-200 dark:border-gray-800 flex items-center justify-between">
              <h3 class="text-sm font-semibold text-gray-900 dark:text-white">{{ col.label }}</h3>
              <span class="text-xs font-medium text-gray-500 bg-gray-200 dark:bg-gray-700 px-2 py-0.5 rounded-full">{{ ticketsByStatus(col.key).length }}</span>
            </div>
            <div class="flex-1 overflow-y-auto custom-scrollbar p-3 space-y-2">
              @for (ticket of ticketsByStatus(col.key); track ticket.id) {
                <div (click)="selectTicket(ticket)" class="p-3 rounded-xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-700 hover:shadow-md transition-shadow cursor-pointer">
                  <div class="flex items-start justify-between gap-2 mb-2">
                    <span class="text-sm font-medium text-gray-900 dark:text-white leading-tight truncate">{{ ticket.title }}</span>
                    <span class="px-2 py-0.5 rounded-md text-[10px] font-semibold whitespace-nowrap"
                      [class.bg-gray-100]="ticket.priority === 'LOW'"
                      [class.text-gray-700]="ticket.priority === 'LOW'"
                      [class.dark:bg-gray-700]="ticket.priority === 'LOW'"
                      [class.dark:text-gray-300]="ticket.priority === 'LOW'"
                      [class.bg-blue-100]="ticket.priority === 'MEDIUM'"
                      [class.text-blue-700]="ticket.priority === 'MEDIUM'"
                      [class.dark:bg-blue-900/30]="ticket.priority === 'MEDIUM'"
                      [class.dark:text-blue-400]="ticket.priority === 'MEDIUM'"
                      [class.bg-orange-100]="ticket.priority === 'HIGH'"
                      [class.text-orange-700]="ticket.priority === 'HIGH'"
                      [class.dark:bg-orange-900/30]="ticket.priority === 'HIGH'"
                      [class.dark:text-orange-400]="ticket.priority === 'HIGH'"
                      [class.bg-red-100]="ticket.priority === 'CRITICAL'"
                      [class.text-red-700]="ticket.priority === 'CRITICAL'"
                      [class.dark:bg-red-900/30]="ticket.priority === 'CRITICAL'"
                      [class.dark:text-red-400]="ticket.priority === 'CRITICAL'"
                    >
                      {{ PRIORITY_CONFIG[ticket.priority].label }}
                    </span>
                  </div>
                  @if (ticket.category) {
                    <span class="text-[11px] text-gray-500 dark:text-gray-400 bg-gray-100 dark:bg-gray-800 px-2 py-0.5 rounded">{{ ticket.category }}</span>
                  }
                  <div class="flex items-center justify-between mt-2">
                    @if (ticket.assignedTo) {
                      <span class="text-[11px] text-gray-500 dark:text-gray-400 flex items-center gap-1">
                        <span class="material-symbols-outlined text-[14px]">person</span>
                        {{ ticket.assignedTo | slice:0:8 }}...
                      </span>
                    }
                    @if (ticket.slaDeadline) {
                      <span class="text-[10px] font-medium flex items-center gap-1"
                        [class.text-green-600]="!isSlaNearBreach(ticket.slaDeadline) && !isSlaBreached(ticket.slaDeadline)"
                        [class.text-yellow-600]="isSlaNearBreach(ticket.slaDeadline) && !isSlaBreached(ticket.slaDeadline)"
                        [class.text-red-600]="isSlaBreached(ticket.slaDeadline)">
                        <span class="material-symbols-outlined text-[12px]">schedule</span>
                        {{ ticket.slaDeadline | date:'dd/MM HH:mm' }}
                      </span>
                    }
                  </div>
                </div>
              } @empty {
                <div class="flex flex-col items-center justify-center py-8 text-gray-400">
                  <span class="material-symbols-outlined text-3xl mb-2">inbox</span>
                  <p class="text-xs">Nenhum ticket</p>
                </div>
              }
            </div>
          </div>
        }
      </div>
    </div>

    @if (selectedTicket()) {
      <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-fade-in" (click)="selectedTicket.set(null)">
        <div class="w-full max-w-2xl bg-white dark:bg-surface-card rounded-3xl shadow-2xl border border-gray-200 dark:border-gray-800 overflow-hidden max-h-[90vh] flex flex-col" (click)="$event.stopPropagation()">
          <div class="p-6 border-b border-gray-200 dark:border-gray-800 flex items-start justify-between">
            <div>
              <div class="flex items-center gap-2 mb-1">
                <span class="px-2 py-0.5 rounded-md text-xs font-semibold"
                  [class.bg-gray-100]="selectedTicket()!.priority === 'LOW'"
                  [class.text-gray-700]="selectedTicket()!.priority === 'LOW'"
                  [class.bg-blue-100]="selectedTicket()!.priority === 'MEDIUM'"
                  [class.text-blue-700]="selectedTicket()!.priority === 'MEDIUM'"
                  [class.bg-orange-100]="selectedTicket()!.priority === 'HIGH'"
                  [class.text-orange-700]="selectedTicket()!.priority === 'HIGH'"
                  [class.bg-red-100]="selectedTicket()!.priority === 'CRITICAL'"
                  [class.text-red-700]="selectedTicket()!.priority === 'CRITICAL'"
                >
                  {{ PRIORITY_CONFIG[selectedTicket()!.priority].label }}
                </span>
                <span class="text-xs text-gray-500">{{ selectedTicket()!.category }}</span>
              </div>
              <h2 class="text-lg font-bold text-gray-900 dark:text-white">{{ selectedTicket()!.title }}</h2>
            </div>
            <button (click)="selectedTicket.set(null)" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <span class="material-symbols-outlined text-gray-400">close</span>
            </button>
          </div>
          <div class="flex-1 overflow-y-auto p-6 space-y-4">
            <p class="text-sm text-gray-600 dark:text-gray-400">{{ selectedTicket()!.description || 'Sem descrição' }}</p>

            @if (selectedTicket()!.slaDeadline) {
              <div class="flex items-center gap-2 px-3 py-2 rounded-xl text-xs font-medium"
                [class.bg-green-50]="!isSlaNearBreach(selectedTicket()!.slaDeadline!) && !isSlaBreached(selectedTicket()!.slaDeadline!)"
                [class.text-green-700]="!isSlaNearBreach(selectedTicket()!.slaDeadline!) && !isSlaBreached(selectedTicket()!.slaDeadline!)"
                [class.bg-yellow-50]="isSlaNearBreach(selectedTicket()!.slaDeadline!) && !isSlaBreached(selectedTicket()!.slaDeadline!)"
                [class.text-yellow-700]="isSlaNearBreach(selectedTicket()!.slaDeadline!) && !isSlaBreached(selectedTicket()!.slaDeadline!)"
                [class.bg-red-50]="isSlaBreached(selectedTicket()!.slaDeadline!)"
                [class.text-red-700]="isSlaBreached(selectedTicket()!.slaDeadline!)">
                <span class="material-symbols-outlined text-base">schedule</span>
                SLA: {{ selectedTicket()!.slaDeadline | date:'dd/MM/yyyy HH:mm' }}
              </div>
            }

            <div class="flex gap-2">
              <button (click)="changeStatus(selectedTicket()!.id, 'IN_PROGRESS')" class="px-3 py-1.5 rounded-xl bg-blue-100 dark:bg-blue-900/30 text-blue-700 dark:text-blue-400 text-xs font-medium hover:bg-blue-200 dark:hover:bg-blue-900/50 transition-colors">Iniciar</button>
              <button (click)="changeStatus(selectedTicket()!.id, 'WAITING_CLIENT')" class="px-3 py-1.5 rounded-xl bg-yellow-100 dark:bg-yellow-900/30 text-yellow-700 dark:text-yellow-400 text-xs font-medium hover:bg-yellow-200 dark:hover:bg-yellow-900/50 transition-colors">Aguardar Cliente</button>
              <button (click)="changeStatus(selectedTicket()!.id, 'RESOLVED')" class="px-3 py-1.5 rounded-xl bg-green-100 dark:bg-green-900/30 text-green-700 dark:text-green-400 text-xs font-medium hover:bg-green-200 dark:hover:bg-green-900/50 transition-colors">Resolver</button>
              <button (click)="changeStatus(selectedTicket()!.id, 'CLOSED')" class="px-3 py-1.5 rounded-xl bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 text-xs font-medium hover:bg-gray-200 dark:hover:bg-gray-600 transition-colors">Fechar</button>
            </div>

            <div class="border-t border-gray-200 dark:border-gray-800 pt-4">
              <h4 class="text-sm font-semibold text-gray-900 dark:text-white mb-3">Comentários</h4>
              <div class="space-y-3 mb-4">
                @for (comment of comments(); track comment.id) {
                  <div class="p-3 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700">
                    <div class="flex items-center justify-between mb-1">
                      <span class="text-xs font-medium text-gray-500">{{ comment.userId | slice:0:8 }}...</span>
                      <span class="text-[10px] text-gray-400">{{ comment.createdAt | date:'dd/MM/yyyy HH:mm' }}</span>
                    </div>
                    <p class="text-sm text-gray-700 dark:text-gray-300">{{ comment.content }}</p>
                    @if (comment.isInternal) {
                      <span class="text-[10px] text-amber-600 font-medium mt-1 inline-block">Interno</span>
                    }
                  </div>
                } @empty {
                  <p class="text-sm text-gray-400 text-center py-3">Nenhum comentário</p>
                }
              </div>
              <div class="flex gap-2">
                <input [(ngModel)]="newComment" placeholder="Adicionar comentário..." class="flex-1 px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
                <button (click)="addComment(selectedTicket()!.id)" class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25">Enviar</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    }

    @if (showCreateDialog()) {
      <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-fade-in">
        <div class="w-full max-w-lg bg-white dark:bg-surface-card rounded-3xl shadow-2xl border border-gray-200 dark:border-gray-800 overflow-hidden">
          <div class="p-6 border-b border-gray-200 dark:border-gray-800 flex items-center justify-between">
            <h2 class="text-lg font-bold text-gray-900 dark:text-white">Novo Ticket</h2>
            <button (click)="showCreateDialog.set(false)" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <span class="material-symbols-outlined text-gray-400">close</span>
            </button>
          </div>
          <div class="p-6 space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Título</label>
              <input [(ngModel)]="formTitle" type="text" placeholder="Título do ticket" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Descrição</label>
              <textarea [(ngModel)]="formDescription" rows="3" placeholder="Descreva o problema..." class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm resize-none"></textarea>
            </div>
            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Prioridade</label>
                <select [(ngModel)]="formPriority" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100">
                  <option value="LOW">Baixa</option>
                  <option value="MEDIUM">Média</option>
                  <option value="HIGH">Alta</option>
                  <option value="CRITICAL">Crítico</option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Categoria</label>
                <input [(ngModel)]="formCategory" type="text" placeholder="Ex: Suporte Técnico" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
            </div>
          </div>
          <div class="p-6 border-t border-gray-200 dark:border-gray-800 flex justify-end gap-3">
            <button (click)="showCreateDialog.set(false)" class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">Cancelar</button>
            <button (click)="createTicket()" class="px-6 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25">Criar Ticket</button>
          </div>
        </div>
      </div>
    }
  `,
})
export class SupportComponent {
  protected readonly PRIORITY_CONFIG = PRIORITY_CONFIG;
  protected readonly STATUS_COLUMNS = STATUS_COLUMNS;

  protected tickets = signal<Ticket[]>(mockTickets);
  protected comments = signal<Comment[]>([]);
  protected selectedTicket = signal<Ticket | null>(null);
  protected showCreateDialog = signal(false);
  protected newComment = '';

  protected formTitle = '';
  protected formDescription = '';
  protected formPriority: string = 'MEDIUM';
  protected formCategory = '';

  protected dashboard = computed(() => {
    const tickets = this.tickets();
    const totalOpen = tickets.filter(t => t.status === 'OPEN').length;
    const inProgress = tickets.filter(t => t.status === 'IN_PROGRESS').length;
    const waitingClient = tickets.filter(t => t.status === 'WAITING_CLIENT').length;
    const resolvedThisMonth = tickets.filter(t => t.status === 'RESOLVED').length;
    const slaBreached = tickets.filter(t => t.slaDeadline && this.isSlaBreached(t.slaDeadline)).length;
    const totalSla = tickets.filter(t => t.slaDeadline).length;
    const slaCompliance = totalSla > 0 ? ((totalSla - slaBreached) / totalSla) * 100 : 100;
    const byPriority: Record<string, number> = {};
    for (const p of ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL']) {
      byPriority[p] = tickets.filter(t => t.priority === p).length;
    }
    return { totalOpen, inProgress, waitingClient, resolvedThisMonth, slaBreached, slaCompliance, byPriority };
  });

  protected ticketsByStatus(status: string): Ticket[] {
    return this.tickets().filter(t => t.status === status);
  }

  protected selectTicket(ticket: Ticket): void {
    this.selectedTicket.set(ticket);
    if (ticket.id === '1') {
      this.comments.set(mockComments);
    } else {
      this.comments.set([]);
    }
  }

  protected isSlaBreached(deadline: string): boolean {
    return new Date(deadline) < new Date();
  }

  protected isSlaNearBreach(deadline: string): boolean {
    const diff = new Date(deadline).getTime() - new Date().getTime();
    return diff > 0 && diff < 4 * 60 * 60 * 1000;
  }

  protected changeStatus(id: string, status: string): void {
    this.tickets.update(tickets =>
      tickets.map(t => t.id === id ? { ...t, status: status as Ticket['status'] } : t)
    );
    if (this.selectedTicket()?.id === id) {
      this.selectedTicket.update(t => t ? { ...t, status: status as Ticket['status'] } : null);
    }
  }

  protected addComment(ticketId: string): void {
    if (!this.newComment.trim()) return;
    const comment: Comment = {
      id: Date.now().toString(),
      userId: 'current-user',
      content: this.newComment,
      isInternal: false,
      createdAt: new Date().toISOString(),
    };
    this.comments.update(c => [...c, comment]);
    this.newComment = '';
  }

  protected createTicket(): void {
    if (!this.formTitle.trim()) return;
    const ticket: Ticket = {
      id: Date.now().toString(),
      title: this.formTitle,
      description: this.formDescription,
      priority: this.formPriority as Ticket['priority'],
      status: 'OPEN',
      category: this.formCategory,
      assignedTo: '',
      slaDeadline: null,
      createdAt: new Date().toISOString(),
    };
    this.tickets.update(t => [ticket, ...t]);
    this.showCreateDialog.set(false);
    this.formTitle = '';
    this.formDescription = '';
    this.formPriority = 'MEDIUM';
    this.formCategory = '';
  }
}

const mockTickets: Ticket[] = [
  { id: '1', title: 'Erro ao gerar relatório financeiro', description: 'O sistema apresenta erro 500 ao tentar gerar o relatório mensal de vendas.', priority: 'HIGH', status: 'OPEN', category: 'Relatórios', assignedTo: 'user-001', slaDeadline: new Date(Date.now() + 2 * 60 * 60 * 1000).toISOString(), createdAt: new Date(Date.now() - 86400000).toISOString() },
  { id: '2', title: 'Nota fiscal não está sendo emitida', description: 'Ao clicar em emitir NF, o sistema retorna "falha na comunicação com SEFAZ".', priority: 'CRITICAL', status: 'IN_PROGRESS', category: 'Fiscal', assignedTo: 'user-002', slaDeadline: new Date(Date.now() - 1 * 60 * 60 * 1000).toISOString(), createdAt: new Date(Date.now() - 172800000).toISOString() },
  { id: '3', title: 'Usuário não consegue fazer login', description: 'Usuário reporta que após redefinir a senha, não consegue acessar o sistema.', priority: 'HIGH', status: 'WAITING_CLIENT', category: 'Acesso', assignedTo: 'user-001', slaDeadline: new Date(Date.now() + 6 * 60 * 60 * 1000).toISOString(), createdAt: new Date(Date.now() - 259200000).toISOString() },
  { id: '4', title: 'Dúvida sobre módulo de vendas', description: 'Cliente gostaria de saber como configurar desconto por quantidade.', priority: 'LOW', status: 'OPEN', category: 'Dúvida', assignedTo: '', slaDeadline: new Date(Date.now() + 48 * 60 * 60 * 1000).toISOString(), createdAt: new Date(Date.now() - 3600000).toISOString() },
  { id: '5', title: 'Integração com WhatsApp parou', description: 'Mensagens não estão sendo enviadas via WhatsApp desde ontem.', priority: 'CRITICAL', status: 'IN_PROGRESS', category: 'Integração', assignedTo: 'user-003', slaDeadline: new Date(Date.now() - 3 * 60 * 60 * 1000).toISOString(), createdAt: new Date(Date.now() - 345600000).toISOString() },
  { id: '6', title: 'Atualizar cadastro de cliente', description: 'Solicitação de alteração de endereço e telefone do cliente ABC Ltda.', priority: 'MEDIUM', status: 'RESOLVED', category: 'Cadastro', assignedTo: 'user-002', slaDeadline: null, createdAt: new Date(Date.now() - 604800000).toISOString() },
  { id: '7', title: 'Sistema lento no módulo financeiro', description: 'Ao acessar contas a pagar, o sistema demora mais de 30 segundos para carregar.', priority: 'HIGH', status: 'OPEN', category: 'Performance', assignedTo: '', slaDeadline: new Date(Date.now() + 60 * 60 * 1000).toISOString(), createdAt: new Date(Date.now() - 7200000).toISOString() },
];

const mockComments: Comment[] = [
  { id: 'c1', userId: 'user-002', content: 'Já identificamos o problema. O relatório está tentando acessar uma view que foi removida.', isInternal: true, createdAt: new Date(Date.now() - 86400000 + 3600000).toISOString() },
  { id: 'c2', userId: 'user-001', content: 'Consegue me dar mais detalhes sobre o erro? Preciso do código exato para abrir chamado.', isInternal: false, createdAt: new Date(Date.now() - 86400000 + 7200000).toISOString() },
  { id: 'c3', userId: 'user-002', content: 'Erro 500 - NullPointerException na linha 234 do FinancialReportService.', isInternal: true, createdAt: new Date(Date.now() - 43200000).toISOString() },
];
