import { Component, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, NgClass } from '@angular/common';

interface Appointment {
  id: string;
  title: string;
  type: 'meeting' | 'call' | 'visit' | 'task';
  date: Date;
  time: string;
  duration: number;
  location: string;
  description: string;
  person: string;
  company: string;
}

interface CalendarDay {
  date: Date;
  isCurrentMonth: boolean;
  isToday: boolean;
  appointments: Appointment[];
}

const TYPE_CONFIG = {
  meeting: { label: 'Reunião', icon: 'group', color: 'blue', bg: 'bg-blue-100 dark:bg-blue-900/30', text: 'text-blue-700 dark:text-blue-400', dot: 'bg-blue-500' },
  call: { label: 'Ligação', icon: 'call', color: 'green', bg: 'bg-green-100 dark:bg-green-900/30', text: 'text-green-700 dark:text-green-400', dot: 'bg-green-500' },
  visit: { label: 'Visita', icon: 'near_me', color: 'orange', bg: 'bg-orange-100 dark:bg-orange-900/30', text: 'text-orange-700 dark:text-orange-400', dot: 'bg-orange-500' },
  task: { label: 'Tarefa', icon: 'task', color: 'purple', bg: 'bg-purple-100 dark:bg-purple-900/30', text: 'text-purple-700 dark:text-purple-400', dot: 'bg-purple-500' },
};

@Component({
  selector: 'app-agenda',
  standalone: true,
  imports: [FormsModule, NgClass, DatePipe],
  template: `
    <div class="flex h-[calc(100vh-8rem)] gap-4 animate-fade-in">
      <div class="flex-1 flex flex-col rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div class="px-6 py-4 border-b border-gray-200 dark:border-gray-800 flex items-center justify-between">
          <div class="flex items-center gap-4">
            <h1 class="text-lg font-bold text-gray-900 dark:text-white">Agenda</h1>
            <div class="flex bg-gray-100 dark:bg-gray-800/50 rounded-xl p-0.5">
              @for (view of views; track view.key) {
                <button
                  (click)="calendarView.set(view.key)"
                  class="px-3 py-1.5 text-xs font-medium rounded-lg transition-all"
                  [class.bg-white]="calendarView() === view.key"
                  [class.shadow-sm]="calendarView() === view.key"
                  [class.text-primary-600]="calendarView() === view.key"
                  [class.dark:bg-gray-700]="calendarView() === view.key"
                  [class.text-gray-500]="calendarView() !== view.key"
                >
                  {{ view.label }}
                </button>
              }
            </div>
          </div>
          <div class="flex items-center gap-2">
            <button class="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors text-gray-600 dark:text-gray-400">
              <span class="material-symbols-outlined">chevron_left</span>
            </button>
            <span class="text-sm font-semibold text-gray-900 dark:text-white min-w-[140px] text-center">
              {{ currentMonthLabel() }}
            </span>
            <button class="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors text-gray-600 dark:text-gray-400">
              <span class="material-symbols-outlined">chevron_right</span>
            </button>
            <div class="w-px h-6 bg-gray-200 dark:bg-gray-700 mx-2"></div>
            <button (click)="showCreateDialog.set(true)" class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center gap-2">
              <span class="material-symbols-outlined text-lg">add</span>
              Novo Evento
            </button>
          </div>
        </div>

        <div class="flex-1 overflow-auto custom-scrollbar">
          <div class="grid grid-cols-7 border-b border-gray-200 dark:border-gray-800">
            @for (day of weekDays; track day) {
              <div class="px-3 py-3 text-xs font-medium text-gray-500 dark:text-gray-400 text-center">{{ day }}</div>
            }
          </div>
          <div class="grid grid-cols-7">
            @for (day of calendarDays(); track day.date.getTime()) {
              <div
                class="min-h-[100px] px-2 py-2 border-b border-r border-gray-100 dark:border-gray-800/50 transition-colors cursor-pointer hover:bg-gray-50 dark:hover:bg-gray-800/30"
                (click)="selectDay(day)"
                [class.bg-primary-50]="isSelectedDay(day.date)"
                [class.dark:bg-primary-900/20]="isSelectedDay(day.date)"
              >
                <div class="flex items-center justify-center mb-1">
                  <span
                    class="w-7 h-7 flex items-center justify-center text-xs font-medium rounded-full"
                    [class.text-gray-400]="!day.isCurrentMonth"
                    [class.text-gray-900]="day.isCurrentMonth && !day.isToday"
                    [class.dark:text-gray-300]="day.isCurrentMonth && !day.isToday"
                    [class.bg-primary-600]="day.isToday"
                    [class.text-white]="day.isToday"
                  >
                    {{ day.date.getDate() }}
                  </span>
                </div>
                <div class="space-y-1">
                  @for (apt of day.appointments.slice(0, 3); track apt.id) {
                    <div
                      class="px-1.5 py-0.5 rounded-md text-xs font-medium truncate"
                      [class.bg-blue-100]="apt.type === 'meeting'"
                      [class.text-blue-700]="apt.type === 'meeting'"
                      [class.bg-green-100]="apt.type === 'call'"
                      [class.text-green-700]="apt.type === 'call'"
                      [class.bg-orange-100]="apt.type === 'visit'"
                      [class.text-orange-700]="apt.type === 'visit'"
                      [class.bg-purple-100]="apt.type === 'task'"
                      [class.text-purple-700]="apt.type === 'task'"
                    >
                      {{ apt.time }} {{ apt.title }}
                    </div>
                  }
                  @if (day.appointments.length > 3) {
                    <span class="text-xs text-gray-400 px-1">+{{ day.appointments.length - 3 }} mais</span>
                  }
                </div>
              </div>
            }
          </div>
        </div>
      </div>

      <div class="w-80 flex-shrink-0 flex flex-col gap-4">
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
          <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-3">{{ selectedDateLabel() }}</h3>
          <div class="space-y-2">
            @for (apt of selectedDayAppointments(); track apt.id) {
              <div class="p-3 rounded-xl border border-gray-200 dark:border-gray-700 hover:shadow-sm transition-shadow">
                <div class="flex items-center gap-2 mb-1">
                  <span class="w-2 h-2 rounded-full flex-shrink-0"
                    [class.bg-blue-500]="apt.type === 'meeting'"
                    [class.bg-green-500]="apt.type === 'call'"
                    [class.bg-orange-500]="apt.type === 'visit'"
                    [class.bg-purple-500]="apt.type === 'task'"
                  ></span>
                  <span class="text-sm font-medium text-gray-900 dark:text-white flex-1 truncate">{{ apt.title }}</span>
                  <span class="text-xs text-gray-400">{{ apt.time }}</span>
                </div>
                <p class="text-xs text-gray-500 dark:text-gray-400 ml-4">{{ apt.person }}{{ apt.company ? ' - ' + apt.company : '' }}</p>
              </div>
            } @empty {
              <p class="text-sm text-gray-400 text-center py-4">Nenhum compromisso neste dia</p>
            }
          </div>
        </div>

        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
          <div class="flex items-center justify-between mb-3">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white">Próximos Eventos</h3>
            <span class="text-xs text-gray-400">4 eventos</span>
          </div>
          <div class="space-y-3">
            @for (apt of upcomingAppointments(); track apt.id) {
              <div class="flex items-start gap-3">
                <div class="flex flex-col items-center min-w-[40px]">
                  <span class="text-sm font-bold text-gray-900 dark:text-white">{{ apt.date | date:'dd' }}</span>
                  <span class="text-xs text-gray-500">{{ apt.date | date:'MMM' }}</span>
                </div>
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-gray-900 dark:text-white truncate">{{ apt.title }}</p>
                  <p class="text-xs text-gray-500 flex items-center gap-1 mt-0.5">
                    <span class="material-symbols-outlined text-xs">{{ TYPE_CONFIG[apt.type].icon }}</span>
                    {{ apt.time }} - {{ apt.person }}
                  </p>
                </div>
              </div>
            }
          </div>
        </div>

        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-4">
          <div class="flex items-center justify-between mb-3">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white">Sincronizar</h3>
          </div>
          <div class="space-y-2">
            <button class="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
              <div class="w-8 h-8 rounded-lg bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
                <span class="material-symbols-outlined text-blue-600 text-lg">calendar_month</span>
              </div>
              <span class="text-sm font-medium text-gray-700 dark:text-gray-300 flex-1 text-left">Google Calendar</span>
              <div class="w-10 h-6 rounded-full bg-gray-200 dark:bg-gray-700 relative">
                <div class="w-4 h-4 rounded-full bg-white shadow absolute top-1 left-1 transition-transform"></div>
              </div>
            </button>
            <button class="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
              <div class="w-8 h-8 rounded-lg bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
                <svg class="w-4 h-4 text-blue-600" viewBox="0 0 24 24"><path fill="currentColor" d="M11.4 24H0V12.6h11.4V24zM24 24H12.6V12.6H24V24zM11.4 11.4H0V0h11.4v11.4zM24 11.4H12.6V0H24v11.4z"/></svg>
              </div>
              <span class="text-sm font-medium text-gray-700 dark:text-gray-300 flex-1 text-left">Outlook Calendar</span>
              <div class="w-10 h-6 rounded-full bg-gray-200 dark:bg-gray-700 relative">
                <div class="w-4 h-4 rounded-full bg-white shadow absolute top-1 left-1 transition-transform"></div>
              </div>
            </button>
          </div>
        </div>
      </div>
    </div>

    @if (showCreateDialog()) {
      <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-fade-in">
        <div class="w-full max-w-lg bg-white dark:bg-surface-card rounded-3xl shadow-2xl border border-gray-200 dark:border-gray-800 overflow-hidden">
          <div class="p-6 border-b border-gray-200 dark:border-gray-800 flex items-center justify-between">
            <h2 class="text-lg font-bold text-gray-900 dark:text-white">Novo Compromisso</h2>
            <button (click)="showCreateDialog.set(false)" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <span class="material-symbols-outlined text-gray-400">close</span>
            </button>
          </div>
          <div class="p-6 space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Título</label>
              <input type="text" placeholder="Título do evento" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
            </div>
            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Data</label>
                <input type="date" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Horário</label>
                <input type="time" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Tipo</label>
              <select class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100">
                <option value="meeting">Reunião</option>
                <option value="call">Ligação</option>
                <option value="visit">Visita</option>
                <option value="task">Tarefa</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Local</label>
              <input type="text" placeholder="Local ou link" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
            </div>
            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Contato</label>
                <input type="text" placeholder="Nome" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Empresa</label>
                <input type="text" placeholder="Empresa" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Descrição</label>
              <textarea rows="3" placeholder="Descrição..." class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm resize-none"></textarea>
            </div>
          </div>
          <div class="p-6 border-t border-gray-200 dark:border-gray-800 flex justify-end gap-3">
            <button (click)="showCreateDialog.set(false)" class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">Cancelar</button>
            <button class="px-6 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25">Criar Evento</button>
          </div>
        </div>
      </div>
    }
  `,
})
export class AgendaComponent {
  protected readonly TYPE_CONFIG = TYPE_CONFIG;

  protected showCreateDialog = signal(false);
  protected calendarView = signal<'month' | 'week' | 'day'>('month');
  protected selectedDate = signal(new Date());
  protected currentMonth = signal(new Date());

  protected views = [
    { key: 'month' as const, label: 'Mês' },
    { key: 'week' as const, label: 'Semana' },
    { key: 'day' as const, label: 'Dia' },
  ];

  protected weekDays = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb'];

  protected appointments = signal<Appointment[]>([
    { id: '1', title: 'Reunião com Tech Solutions', type: 'meeting', date: new Date(), time: '09:00', duration: 60, location: 'Sala 302', description: 'Apresentar nova proposta', person: 'Ana Silva', company: 'Tech Solutions Ltda' },
    { id: '2', title: 'Ligar para Inovação Sistemas', type: 'call', date: new Date(), time: '14:30', duration: 30, location: '', description: 'Follow-up proposta', person: 'Carlos Santos', company: 'Inovação Sistemas' },
    { id: '3', title: 'Visita técnica Digital Cloud', type: 'visit', date: new Date(Date.now() + 86400000), time: '10:00', duration: 120, location: 'Av. Paulista, 1000', description: 'Instalação de sistema', person: 'Maria Oliveira', company: 'Digital Cloud' },
    { id: '4', title: 'Revisar contrato Mega Corp', type: 'task', date: new Date(Date.now() + 172800000), time: '16:00', duration: 45, location: '', description: 'Revisar cláusulas contratuais', person: 'Pedro Costa', company: 'Mega Corp' },
    { id: '5', title: 'Almoço com parceiros', type: 'meeting', date: new Date(Date.now() + 259200000), time: '12:00', duration: 90, location: 'Restaurante Terraço', description: '', person: 'Vários', company: '' },
  ]);

  protected calendarDays = computed(() => {
    const year = this.currentMonth().getFullYear();
    const month = this.currentMonth().getMonth();
    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month + 1, 0);
    const startPad = firstDay.getDay();
    const days: CalendarDay[] = [];

    for (let i = startPad - 1; i >= 0; i--) {
      const d = new Date(year, month, -i);
      days.push({ date: d, isCurrentMonth: false, isToday: this.isToday(d), appointments: [] });
    }
    for (let d = 1; d <= lastDay.getDate(); d++) {
      const date = new Date(year, month, d);
      days.push({ date, isCurrentMonth: true, isToday: this.isToday(date), appointments: this.getAppointmentsForDate(date) });
    }
    const endPad = 42 - days.length;
    for (let i = 1; i <= endPad; i++) {
      const d = new Date(year, month + 1, i);
      days.push({ date: d, isCurrentMonth: false, isToday: this.isToday(d), appointments: [] });
    }
    return days;
  });

  protected currentMonthLabel = computed(() => {
    return this.currentMonth().toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' });
  });

  protected selectedDayAppointments = computed(() => {
    return this.getAppointmentsForDate(this.selectedDate());
  });

  protected selectedDateLabel = computed(() => {
    return this.selectedDate().toLocaleDateString('pt-BR', { weekday: 'long', day: 'numeric', month: 'long' });
  });

  protected upcomingAppointments = computed(() => {
    return this.appointments()
      .filter(a => a.date.getTime() >= new Date().getTime() - 86400000)
      .sort((a, b) => a.date.getTime() - b.date.getTime())
      .slice(0, 4);
  });

  private isToday(date: Date): boolean {
    const today = new Date();
    return date.getDate() === today.getDate() && date.getMonth() === today.getMonth() && date.getFullYear() === today.getFullYear();
  }

  private getAppointmentsForDate(date: Date): Appointment[] {
    return this.appointments().filter(a =>
      a.date.getDate() === date.getDate() &&
      a.date.getMonth() === date.getMonth() &&
      a.date.getFullYear() === date.getFullYear()
    );
  }

  protected selectDay(day: CalendarDay): void {
    this.selectedDate.set(day.date);
  }

  protected isSelectedDay(date: Date): boolean {
    const sel = this.selectedDate();
    return date.getDate() === sel.getDate() && date.getMonth() === sel.getMonth() && date.getFullYear() === sel.getFullYear();
  }
}
