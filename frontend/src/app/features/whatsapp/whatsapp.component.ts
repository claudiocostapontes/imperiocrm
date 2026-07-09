import { Component, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, NgClass } from '@angular/common';

interface Contact {
  id: string;
  name: string;
  phone: string;
  avatar: string;
  lastMessage: string;
  lastMessageTime: Date;
  unread: number;
  status: 'sent' | 'delivered' | 'read';
  online: boolean;
}

interface ChatMessage {
  id: string;
  content: string;
  timestamp: Date;
  type: 'sent' | 'received';
  status?: 'sent' | 'delivered' | 'read';
}

interface Template {
  id: string;
  name: string;
  content: string;
  category: string;
}

@Component({
  selector: 'app-whatsapp',
  standalone: true,
  imports: [FormsModule, NgClass, DatePipe],
  template: `
    <div class="flex h-[calc(100vh-8rem)] rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 overflow-hidden animate-fade-in">
      <div class="w-96 flex-shrink-0 border-r border-gray-200 dark:border-gray-800 flex flex-col">
        <div class="p-4 border-b border-gray-200 dark:border-gray-800">
          <div class="flex items-center justify-between mb-3">
            <h2 class="text-lg font-bold text-gray-900 dark:text-white">WhatsApp</h2>
            <span class="text-xs text-gray-500">{{ contacts().length }} conversas</span>
          </div>
          <div class="relative">
            <span class="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 text-lg">search</span>
            <input
              [(ngModel)]="searchQuery"
              type="text"
              placeholder="Buscar conversas..."
              class="w-full pl-10 pr-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"
            />
          </div>
        </div>

        <div class="flex-1 overflow-y-auto custom-scrollbar">
          @for (contact of filteredContacts(); track contact.id) {
            <button
              (click)="selectedContact.set(contact)"
              class="w-full text-left px-4 py-3 transition-all duration-200 border-l-[3px]"
              [class.border-primary-500]="selectedContact()?.id === contact.id"
              [class.border-transparent]="selectedContact()?.id !== contact.id"
              [class.bg-primary-50]="selectedContact()?.id === contact.id"
              [class.dark:bg-primary-900/20]="selectedContact()?.id === contact.id"
              [class.hover:bg-gray-50]="selectedContact()?.id !== contact.id"
              [class.dark:hover:bg-gray-800/30]="selectedContact()?.id !== contact.id"
            >
              <div class="flex items-center gap-3">
                <div class="relative flex-shrink-0">
                  <div class="w-12 h-12 rounded-full bg-gradient-to-br from-primary-400 to-accent-500 flex items-center justify-center text-white text-sm font-bold">
                    {{ getInitials(contact.name) }}
                  </div>
                  @if (contact.online) {
                    <div class="absolute -bottom-0.5 -right-0.5 w-3.5 h-3.5 rounded-full bg-green-500 border-2 border-white dark:border-surface-card"></div>
                  }
                </div>
                <div class="flex-1 min-w-0">
                  <div class="flex items-center justify-between">
                    <p class="text-sm font-medium text-gray-900 dark:text-white truncate">{{ contact.name }}</p>
                    <span class="text-xs text-gray-400 flex-shrink-0">{{ contact.lastMessageTime | date:'HH:mm' }}</span>
                  </div>
                  <div class="flex items-center justify-between mt-0.5">
                    <p class="text-xs text-gray-500 dark:text-gray-400 truncate">{{ contact.lastMessage }}</p>
                    @if (contact.unread > 0) {
                      <span class="ml-2 px-1.5 py-0.5 text-xs font-bold rounded-full bg-primary-500 text-white flex-shrink-0">{{ contact.unread }}</span>
                    }
                  </div>
                  <div class="flex items-center gap-1 mt-0.5">
                    @if (contact.status === 'read') {
                      <span class="material-symbols-outlined text-[10px] text-primary-500">done_all</span>
                    } @else if (contact.status === 'delivered') {
                      <span class="material-symbols-outlined text-[10px] text-gray-400">done_all</span>
                    } @else {
                      <span class="material-symbols-outlined text-[10px] text-gray-400">done</span>
                    }
                  </div>
                </div>
              </div>
            </button>
          }
        </div>
      </div>

      <div class="flex-1 flex flex-col">
        @if (selectedContact(); as contact) {
          <div class="px-6 py-4 border-b border-gray-200 dark:border-gray-800 flex items-center justify-between">
            <div class="flex items-center gap-3">
              <div class="relative">
                <div class="w-10 h-10 rounded-full bg-gradient-to-br from-primary-400 to-accent-500 flex items-center justify-center text-white text-sm font-bold">
                  {{ getInitials(contact.name) }}
                </div>
                @if (contact.online) {
                  <div class="absolute -bottom-0.5 -right-0.5 w-3 h-3 rounded-full bg-green-500 border-2 border-white dark:border-surface-card"></div>
                }
              </div>
              <div>
                <h3 class="text-sm font-semibold text-gray-900 dark:text-white">{{ contact.name }}</h3>
                <p class="text-xs text-green-500">{{ contact.online ? 'Online' : 'Offline' }}</p>
              </div>
            </div>
            <div class="flex items-center gap-2">
              <button class="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors text-gray-500">
                <span class="material-symbols-outlined text-xl">phone</span>
              </button>
              <button class="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors text-gray-500">
                <span class="material-symbols-outlined text-xl">more_vert</span>
              </button>
            </div>
          </div>

          <div class="flex-1 overflow-y-auto p-6 space-y-3 custom-scrollbar bg-gray-50/50 dark:bg-gray-900/30">
            @for (msg of messages(); track msg.id) {
              <div class="flex" [class.justify-end]="msg.type === 'sent'">
                <div
                  class="max-w-[70%] px-4 py-2.5 rounded-2xl text-sm leading-relaxed shadow-sm"
                  [class.bg-gradient-to-r]="msg.type === 'sent'"
                  [class.from-primary-600]="msg.type === 'sent'"
                  [class.to-primary-700]="msg.type === 'sent'"
                  [class.text-white]="msg.type === 'sent'"
                  [class.bg-white]="msg.type === 'received'"
                  [class.dark:bg-gray-800]="msg.type === 'received'"
                  [class.text-gray-900]="msg.type === 'received'"
                  [class.dark:text-gray-100]="msg.type === 'received'"
                  [class.rounded-br-md]="msg.type === 'sent'"
                  [class.rounded-bl-md]="msg.type === 'received'"
                >
                  <p>{{ msg.content }}</p>
                  <div class="flex items-center justify-end gap-1 mt-1">
                    <span class="text-xs opacity-60">{{ msg.timestamp | date:'HH:mm' }}</span>
                    @if (msg.type === 'sent' && msg.status) {
                      <span class="material-symbols-outlined text-[12px] opacity-60"
                        [class.text-primary-300]="msg.status === 'read'"
                      >
                        {{ msg.status === 'read' ? 'done_all' : msg.status === 'delivered' ? 'done_all' : 'done' }}
                      </span>
                    }
                  </div>
                </div>
              </div>
            }
          </div>

          <div class="px-6 py-4 border-t border-gray-200 dark:border-gray-800 space-y-3">
            <div class="flex items-center gap-2 overflow-x-auto custom-scrollbar pb-1">
              @for (template of templates; track template.id) {
                <button
                  (click)="insertTemplate(template)"
                  class="px-3 py-1.5 rounded-xl bg-gray-100 dark:bg-gray-800/50 text-xs font-medium text-gray-600 dark:text-gray-400 hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors whitespace-nowrap flex-shrink-0"
                >
                  {{ template.name }}
                </button>
              }
            </div>
            <div class="flex items-center gap-3">
              <button class="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors text-gray-400 flex-shrink-0">
                <span class="material-symbols-outlined text-2xl">attach_file</span>
              </button>
              <div class="flex-1 relative">
                <input
                  [(ngModel)]="inputMessage"
                  (keydown.enter)="sendMessage()"
                  placeholder="Digite sua mensagem..."
                  class="w-full pl-4 pr-12 py-3 rounded-2xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400 transition-all"
                />
                @if (inputMessage().trim()) {
                  <button (click)="sendMessage()" class="absolute right-2 top-1/2 -translate-y-1/2 p-1.5 rounded-xl bg-primary-600 hover:bg-primary-500 text-white transition-all shadow-lg shadow-primary-500/25">
                    <span class="material-symbols-outlined text-lg">send</span>
                  </button>
                }
              </div>
            </div>
          </div>
        } @else {
          <div class="flex-1 flex items-center justify-center bg-gray-50/50 dark:bg-gray-900/30">
            <div class="text-center">
              <div class="w-24 h-24 rounded-3xl bg-gradient-to-br from-primary-500/20 to-accent-500/20 flex items-center justify-center mx-auto mb-4">
                <span class="material-symbols-outlined text-5xl text-primary-500">whatsapp</span>
              </div>
              <h3 class="text-lg font-semibold text-gray-900 dark:text-white">WhatsApp Business</h3>
              <p class="text-sm text-gray-500 dark:text-gray-400 mt-1 max-w-sm">Selecione uma conversa para começar a enviar mensagens</p>
            </div>
          </div>
        }
      </div>
    </div>
  `,
})
export class WhatsAppComponent {
  protected searchQuery = signal('');
  protected inputMessage = signal('');
  protected selectedContact = signal<Contact | null>(null);

  protected templates: Template[] = [
    { id: 't1', name: 'Olá, tudo bem?', content: 'Olá, tudo bem? Como posso ajudar?', category: 'saudacao' },
    { id: 't2', name: 'Confirmação agendamento', content: 'Olá! Confirmamos seu agendamento para o dia {data} às {horario}.', category: 'agenda' },
    { id: 't3', name: 'Lembrete reunião', content: 'Lembramos da nossa reunião amanhã às {horario}. Confirma presença?', category: 'agenda' },
    { id: 't4', name: 'Proposta enviada', content: 'Sua proposta foi enviada! Você receberá nosso retorno em até 48h.', category: 'proposta' },
  ];

  protected contacts = signal<Contact[]>([
    { id: 'c1', name: 'Ana Silva', phone: '(11) 99999-0001', avatar: '', lastMessage: 'Obrigada! Vou analisar a proposta.', lastMessageTime: new Date(), unread: 2, status: 'read', online: true },
    { id: 'c2', name: 'Carlos Santos', phone: '(11) 99999-0002', avatar: '', lastMessage: 'Podemos marcar uma reunião amanhã?', lastMessageTime: new Date(Date.now() - 1800000), unread: 0, status: 'read', online: false },
    { id: 'c3', name: 'Maria Oliveira', phone: '(21) 99999-0003', avatar: '', lastMessage: 'Recebi o contrato. Vou assinar hoje.', lastMessageTime: new Date(Date.now() - 3600000), unread: 1, status: 'delivered', online: true },
    { id: 'c4', name: 'Pedro Costa', phone: '(31) 99999-0004', avatar: '', lastMessage: 'Qual o prazo de entrega?', lastMessageTime: new Date(Date.now() - 7200000), unread: 0, status: 'sent', online: false },
    { id: 'c5', name: 'Julia Lima', phone: '(41) 99999-0005', avatar: '', lastMessage: 'Perfeito! Fechamos então.', lastMessageTime: new Date(Date.now() - 14400000), unread: 0, status: 'read', online: false },
  ]);

  protected messages = signal<ChatMessage[]>([
    { id: 'm1', content: 'Olá! Gostaria de saber mais sobre o CRM de vocês.', timestamp: new Date(Date.now() - 3600000), type: 'received' },
    { id: 'm2', content: 'Claro! Temos uma demonstração gratuita. Posso agendar?', timestamp: new Date(Date.now() - 3300000), type: 'sent', status: 'read' },
    { id: 'm3', content: 'Sim, por favor! Poderia ser amanhã às 14h?', timestamp: new Date(Date.now() - 3000000), type: 'received' },
    { id: 'm4', content: 'Perfeito! Confirmado para amanhã às 14h. Enviarei o link.', timestamp: new Date(Date.now() - 2700000), type: 'sent', status: 'read' },
    { id: 'm5', content: 'Obrigada! Vou analisar a proposta.', timestamp: new Date(Date.now() - 600000), type: 'received' },
  ]);

  protected filteredContacts = computed(() => {
    const q = this.searchQuery().toLowerCase();
    return this.contacts().filter(c => c.name.toLowerCase().includes(q) || c.phone.includes(q));
  });

  protected getInitials(name: string): string {
    return name.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase();
  }

  protected sendMessage(): void {
    const content = this.inputMessage().trim();
    if (!content) return;

    this.messages.update(msgs => [
      ...msgs,
      { id: crypto.randomUUID(), content, timestamp: new Date(), type: 'sent', status: 'sent' },
    ]);
    this.inputMessage.set('');
  }

  protected insertTemplate(template: Template): void {
    this.inputMessage.set(template.content);
  }
}
