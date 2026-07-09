import { Component, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, NgClass } from '@angular/common';

interface Message {
  id: string;
  content: string;
  role: 'user' | 'assistant';
  timestamp: Date;
}

interface Conversation {
  id: string;
  title: string;
  lastMessage: string;
  timestamp: Date;
  messageCount: number;
}

interface Agent {
  value: string;
  label: string;
  icon: string;
  color: string;
}

@Component({
  selector: 'app-ai',
  standalone: true,
  imports: [FormsModule, NgClass, DatePipe],
  template: `
    <div class="flex h-[calc(100vh-8rem)] gap-4 animate-fade-in">
      <div class="w-80 flex-shrink-0 flex flex-col rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div class="p-4 border-b border-gray-200 dark:border-gray-800">
          <h2 class="text-sm font-semibold text-gray-900 dark:text-white">Conversas</h2>
          <p class="text-xs text-gray-500 dark:text-gray-400 mt-0.5">{{ conversations().length }} conversas</p>
        </div>
        <div class="flex-1 overflow-y-auto custom-scrollbar">
          @for (conv of conversations(); track conv.id) {
            <button
              (click)="selectedConversationId.set(conv.id)"
              class="w-full text-left px-4 py-3 transition-all duration-200 border-l-[3px]"
              [class.border-primary-500]="selectedConversationId() === conv.id"
              [class.border-transparent]="selectedConversationId() !== conv.id"
              [class.bg-primary-50]="selectedConversationId() === conv.id"
              [class.dark:bg-primary-900/20]="selectedConversationId() === conv.id"
              [class.hover:bg-gray-50]="selectedConversationId() !== conv.id"
              [class.dark:hover:bg-gray-800/30]="selectedConversationId() !== conv.id"
            >
              <p class="text-sm font-medium text-gray-900 dark:text-white truncate">{{ conv.title }}</p>
              <p class="text-xs text-gray-500 dark:text-gray-400 truncate mt-0.5">{{ conv.lastMessage }}</p>
              <div class="flex items-center gap-2 mt-1">
                <span class="text-xs text-gray-400">{{ conv.timestamp | date:'dd/MM HH:mm' }}</span>
                <span class="text-xs text-gray-400">{{ conv.messageCount }} mensagens</span>
              </div>
            </button>
          }
        </div>
        <div class="p-3 border-t border-gray-200 dark:border-gray-800">
          <button class="w-full py-2 px-3 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-xs font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center justify-center gap-1.5">
            <span class="material-symbols-outlined text-base">add</span>
            Nova Conversa
          </button>
        </div>
      </div>

      <div class="flex-1 flex flex-col rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div class="px-6 py-4 border-b border-gray-200 dark:border-gray-800 flex items-center justify-between">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center shadow-lg shadow-primary-500/30">
              <span class="material-symbols-outlined text-white text-xl">psychology</span>
            </div>
            <div>
              <h2 class="text-sm font-semibold text-gray-900 dark:text-white">Assistente IA</h2>
              <p class="text-xs text-gray-500">{{ typing() ? 'Digitando...' : 'Online' }}</p>
            </div>
          </div>
          <div class="flex items-center gap-2">
            <span class="text-xs text-gray-500 dark:text-gray-400">Agente:</span>
            <select
              [(ngModel)]="selectedAgent"
              class="px-3 py-1.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 text-sm text-gray-700 dark:text-gray-300 outline-none focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20"
            >
              @for (agent of agents; track agent.value) {
                <option [value]="agent.value">{{ agent.label }}</option>
              }
            </select>
          </div>
        </div>

        <div class="flex-1 overflow-y-auto p-6 space-y-4 custom-scrollbar">
          @if (messages().length === 0) {
            <div class="flex flex-col items-center justify-center h-full text-center">
              <div class="w-20 h-20 rounded-3xl bg-gradient-to-br from-primary-500/20 to-accent-500/20 flex items-center justify-center mb-4">
                <span class="material-symbols-outlined text-4xl text-primary-500">psychology</span>
              </div>
              <h3 class="text-lg font-semibold text-gray-900 dark:text-white">Como posso ajudar?</h3>
              <p class="text-sm text-gray-500 dark:text-gray-400 mt-1 max-w-md">
                Pergunte sobre vendas, clientes, relatórios ou qualquer assunto relacionado ao seu negócio.
              </p>
              <div class="grid grid-cols-2 gap-2 mt-6 w-full max-w-md">
                @for (suggestion of suggestions; track suggestion) {
                  <button
                    (click)="sendQuickMessage(suggestion)"
                    class="px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 text-sm text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors text-left"
                  >
                    {{ suggestion }}
                  </button>
                }
              </div>
            </div>
          }

          @for (msg of messages(); track msg.id) {
            <div class="flex gap-3" [class.justify-end]="msg.role === 'user'">
              @if (msg.role === 'assistant') {
                <div class="w-9 h-9 rounded-xl bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center flex-shrink-0 shadow-lg shadow-primary-500/30 mt-1">
                  <span class="material-symbols-outlined text-white text-base">psychology</span>
                </div>
              }
              <div
                class="max-w-[70%] px-4 py-3 rounded-2xl text-sm leading-relaxed"
                [class.bg-gradient-to-r]="msg.role === 'user'"
                [class.from-primary-600]="msg.role === 'user'"
                [class.to-primary-700]="msg.role === 'user'"
                [class.text-white]="msg.role === 'user'"
                [class.bg-gray-100]="msg.role === 'assistant'"
                [class.dark:bg-gray-800/50]="msg.role === 'assistant'"
                [class.text-gray-900]="msg.role === 'assistant'"
                [class.dark:text-gray-100]="msg.role === 'assistant'"
                [class.rounded-tr-md]="msg.role === 'user'"
                [class.rounded-tl-md]="msg.role === 'assistant'"
              >
                <p class="whitespace-pre-wrap">{{ msg.content }}</p>
                <p class="text-xs mt-1.5 opacity-60 text-right">{{ msg.timestamp | date:'HH:mm' }}</p>
              </div>
              @if (msg.role === 'user') {
                <div class="w-9 h-9 rounded-xl bg-gradient-to-br from-accent-500 to-pink-500 flex items-center justify-center flex-shrink-0 shadow-lg shadow-accent-500/30 mt-1">
                  <span class="material-symbols-outlined text-white text-base">person</span>
                </div>
              }
            </div>
          }

          @if (typing()) {
            <div class="flex gap-3">
              <div class="w-9 h-9 rounded-xl bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center flex-shrink-0 shadow-lg shadow-primary-500/30">
                <span class="material-symbols-outlined text-white text-base">psychology</span>
              </div>
              <div class="px-4 py-3 rounded-2xl bg-gray-100 dark:bg-gray-800/50 rounded-tl-md">
                <div class="flex gap-1.5">
                  <span class="w-2 h-2 rounded-full bg-gray-400 animate-bounce" style="animation-delay:0ms"></span>
                  <span class="w-2 h-2 rounded-full bg-gray-400 animate-bounce" style="animation-delay:150ms"></span>
                  <span class="w-2 h-2 rounded-full bg-gray-400 animate-bounce" style="animation-delay:300ms"></span>
                </div>
              </div>
            </div>
          }
        </div>

        <div class="px-6 py-4 border-t border-gray-200 dark:border-gray-800">
          <div class="flex items-center gap-3">
            <div class="flex-1 relative">
              <input
                [(ngModel)]="inputMessage"
                (keydown.enter)="sendMessage()"
                placeholder="Digite sua mensagem..."
                class="w-full pl-4 pr-12 py-3 rounded-2xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400 transition-all"
              />
              @if (inputMessage().trim()) {
                <button
                  (click)="sendMessage()"
                  class="absolute right-2 top-1/2 -translate-y-1/2 p-1.5 rounded-xl bg-primary-600 hover:bg-primary-500 text-white transition-all shadow-lg shadow-primary-500/25"
                >
                  <span class="material-symbols-outlined text-lg">send</span>
                </button>
              }
            </div>
          </div>
          <p class="text-xs text-gray-400 mt-2 text-center">O assistente usa IA para gerar respostas. Verifique informações importantes.</p>
        </div>
      </div>
    </div>
  `,
})
export class AiComponent {
  protected selectedAgent = signal('comercial');
  protected inputMessage = signal('');
  protected typing = signal(false);
  protected selectedConversationId = signal<string | null>(null);

  protected agents: Agent[] = [
    { value: 'comercial', label: 'Comercial', icon: 'trending_up', color: '#7c3aed' },
    { value: 'financeiro', label: 'Financeiro', icon: 'payments', color: '#10b981' },
    { value: 'tecnico', label: 'Técnico', icon: 'build', color: '#06b6d4' },
    { value: 'marketing', label: 'Marketing', icon: 'campaign', color: '#f59e0b' },
    { value: 'juridico', label: 'Jurídico', icon: 'gavel', color: '#ef4444' },
    { value: 'atendimento', label: 'Atendimento', icon: 'headset_mic', color: '#ec4899' },
  ];

  protected suggestions = [
    'Resumo de vendas do mês',
    'Clientes com maior potencial',
    'Oportunidades perdidas esta semana',
    'Análise de pipeline atual',
  ];

  protected messages = signal<Message[]>([
    {
      id: '1',
      content: 'Olá! Sou o assistente de IA do Império CRM. Como posso ajudar você hoje?',
      role: 'assistant',
      timestamp: new Date(),
    },
  ]);

  protected conversations = signal<Conversation[]>([
    { id: 'c1', title: 'Análise de vendas', lastMessage: 'Resumo de vendas do mês...', timestamp: new Date(), messageCount: 5 },
    { id: 'c2', title: 'Pipeline comercial', lastMessage: 'Oportunidades em andamento...', timestamp: new Date(Date.now() - 3600000), messageCount: 3 },
    { id: 'c3', title: 'Dúvidas financeiras', lastMessage: 'Fluxo de caixa projetado...', timestamp: new Date(Date.now() - 86400000), messageCount: 8 },
  ]);

  protected get selectedAgentObj(): Agent {
    return this.agents.find(a => a.value === this.selectedAgent()) || this.agents[0];
  }

  protected sendMessage(): void {
    const content = this.inputMessage().trim();
    if (!content) return;

    this.messages.update(msgs => [
      ...msgs,
      { id: crypto.randomUUID(), content, role: 'user', timestamp: new Date() },
    ]);
    this.inputMessage.set('');
    this.typing.set(true);

    setTimeout(() => {
      this.typing.set(false);
      const agent = this.selectedAgentObj();
      this.messages.update(msgs => [
        ...msgs,
        {
          id: crypto.randomUUID(),
          content: `Recebi sua mensagem sobre "${content.substring(0, 50)}..." no agente ${agent.label}. Estou processando sua solicitação e em breve terei uma resposta completa para você.`,
          role: 'assistant',
          timestamp: new Date(),
        },
      ]);
    }, 1500 + Math.random() * 1000);
  }

  protected sendQuickMessage(suggestion: string): void {
    this.inputMessage.set(suggestion);
    this.sendMessage();
  }
}
