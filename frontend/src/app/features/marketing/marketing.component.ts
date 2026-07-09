import { Component, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, NgClass } from '@angular/common';

interface Campaign {
  id: string;
  name: string;
  type: 'email' | 'whatsapp' | 'sms' | 'social';
  status: 'draft' | 'scheduled' | 'sending' | 'sent' | 'paused';
  stats: { sent: number; delivered: number; opened: number; clicked: number; bounced: number };
  scheduledDate?: Date;
  createdAt: Date;
}

interface EmailTemplate {
  id: string;
  name: string;
  subject: string;
  content: string;
  category: string;
}

interface Segment {
  id: string;
  name: string;
  filters: { field: string; operator: string; value: string }[];
  count: number;
}

@Component({
  selector: 'app-marketing',
  standalone: true,
  imports: [FormsModule, NgClass, DatePipe],
  template: `
    <div class="space-y-6 animate-fade-in">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Marketing</h1>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Gerencie campanhas, templates e segmentos</p>
        </div>
        <div class="flex items-center gap-3">
          <button (click)="activeTab.set('create')" class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center gap-2">
            <span class="material-symbols-outlined text-lg">add</span>
            Nova Campanha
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

      @if (activeTab() === 'campanhas') {
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
            <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">Total de Campanhas</p>
            <p class="text-2xl font-bold text-gray-900 dark:text-white mt-1">{{ campaigns().length }}</p>
          </div>
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
            <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">Enviadas</p>
            <p class="text-2xl font-bold text-green-500 mt-1">{{ campaigns().filter(c => c.status === 'sent').length }}</p>
          </div>
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
            <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">Taxa de Abertura</p>
            <p class="text-2xl font-bold text-primary-500 mt-1">34.8%</p>
          </div>
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
            <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">Taxa de Cliques</p>
            <p class="text-2xl font-bold text-accent-500 mt-1">12.3%</p>
          </div>
        </div>

        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 overflow-hidden">
          <div class="p-4 border-b border-gray-200 dark:border-gray-800 flex items-center gap-2">
            <div class="flex-1 relative">
              <span class="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 text-lg">search</span>
              <input type="text" placeholder="Buscar campanhas..." class="w-full pl-10 pr-4 py-2 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
            </div>
          </div>
          <div class="overflow-x-auto">
            <table class="w-full text-sm">
              <thead>
                <tr class="text-left border-b border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-800/30">
                  <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Nome</th>
                  <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Tipo</th>
                  <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Status</th>
                  <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Enviadas</th>
                  <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Abertas</th>
                  <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Cliques</th>
                  <th class="px-6 py-4 font-medium text-gray-500 dark:text-gray-400">Data</th>
                </tr>
              </thead>
              <tbody>
                @for (camp of campaigns(); track camp.id) {
                  <tr class="border-b border-gray-100 dark:border-gray-800/50 hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                    <td class="px-6 py-4 font-medium text-gray-900 dark:text-white">{{ camp.name }}</td>
                    <td class="px-6 py-4 text-gray-500">
                      <span class="flex items-center gap-1">
                        <span class="material-symbols-outlined text-base">
                          {{ camp.type === 'email' ? 'email' : camp.type === 'whatsapp' ? 'chat' : camp.type === 'sms' ? 'sms' : 'share' }}
                        </span>
                        {{ camp.type === 'email' ? 'Email' : camp.type === 'whatsapp' ? 'WhatsApp' : camp.type === 'sms' ? 'SMS' : 'Redes Sociais' }}
                      </span>
                    </td>
                    <td class="px-6 py-4">
                      <span class="px-2.5 py-1 text-xs font-medium rounded-full"
                        [class.bg-gray-100]="camp.status === 'draft'"
                        [class.text-gray-700]="camp.status === 'draft'"
                        [class.bg-blue-100]="camp.status === 'scheduled'"
                        [class.text-blue-700]="camp.status === 'scheduled'"
                        [class.bg-yellow-100]="camp.status === 'sending'"
                        [class.text-yellow-700]="camp.status === 'sending'"
                        [class.bg-green-100]="camp.status === 'sent'"
                        [class.text-green-700]="camp.status === 'sent'"
                        [class.bg-red-100]="camp.status === 'paused'"
                        [class.text-red-700]="camp.status === 'paused'"
                      >
                        {{ camp.status === 'draft' ? 'Rascunho' : camp.status === 'scheduled' ? 'Agendada' : camp.status === 'sending' ? 'Enviando' : camp.status === 'sent' ? 'Enviada' : 'Pausada' }}
                      </span>
                    </td>
                    <td class="px-6 py-4 text-gray-700 dark:text-gray-300">{{ camp.stats.sent }}</td>
                    <td class="px-6 py-4 text-gray-700 dark:text-gray-300">{{ camp.stats.opened }}</td>
                    <td class="px-6 py-4 text-gray-700 dark:text-gray-300">{{ camp.stats.clicked }}</td>
                    <td class="px-6 py-4 text-gray-500">{{ camp.createdAt | date:'dd/MM/yyyy' }}</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      }

      @if (activeTab() === 'templates') {
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Seus Templates</h3>
            <div class="space-y-2">
              @for (template of templates(); track template.id) {
                <button (click)="selectedTemplate.set(template)" class="w-full text-left p-4 rounded-xl border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors"
                  [class.ring-2]="selectedTemplate()?.id === template.id"
                  [class.ring-primary-500]="selectedTemplate()?.id === template.id"
                >
                  <div class="flex items-center justify-between">
                    <span class="text-sm font-medium text-gray-900 dark:text-white">{{ template.name }}</span>
                    <span class="text-xs text-gray-400">{{ template.category }}</span>
                  </div>
                  <p class="text-xs text-gray-500 mt-1 truncate">{{ template.subject || 'Sem assunto' }}</p>
                </button>
              }
            </div>
            <button class="w-full mt-4 py-2.5 rounded-xl border-2 border-dashed border-gray-300 dark:border-gray-600 text-sm text-gray-500 hover:border-primary-500 hover:text-primary-500 transition-colors flex items-center justify-center gap-2">
              <span class="material-symbols-outlined text-lg">add</span>
              Novo Template
            </button>
          </div>

          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            @if (selectedTemplate(); as tmpl) {
              <div>
                <div class="flex items-center justify-between mb-4">
                  <h3 class="text-sm font-semibold text-gray-900 dark:text-white">{{ tmpl.name }}</h3>
                  <button class="px-3 py-1.5 rounded-xl bg-primary-600 hover:bg-primary-500 text-white text-xs font-medium transition-colors flex items-center gap-1">
                    <span class="material-symbols-outlined text-sm">edit</span>
                    Editar
                  </button>
                </div>
                <div class="space-y-3">
                  <div>
                    <label class="block text-xs font-medium text-gray-500 mb-1">Assunto</label>
                    <div class="px-3 py-2 rounded-lg bg-gray-50 dark:bg-gray-800/50 text-sm text-gray-900 dark:text-gray-100">{{ tmpl.subject }}</div>
                  </div>
                  <div>
                    <label class="block text-xs font-medium text-gray-500 mb-1">Conteúdo</label>
                    <div class="p-4 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 min-h-[200px]">
                      <div class="prose prose-sm dark:prose-invert max-w-none" [innerHTML]="tmpl.content"></div>
                    </div>
                  </div>
                </div>
              </div>
            } @else {
              <div class="flex flex-col items-center justify-center h-full text-center">
                <div class="w-16 h-16 rounded-2xl bg-gray-100 dark:bg-gray-800 flex items-center justify-center mb-3">
                  <span class="material-symbols-outlined text-3xl text-gray-400">mail</span>
                </div>
                <p class="text-sm text-gray-500">Selecione um template para editar</p>
              </div>
            }
          </div>
        </div>
      }

      @if (activeTab() === 'segmentos') {
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div class="lg:col-span-2 rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Segmentos</h3>
            <div class="space-y-3">
              @for (segment of segments(); track segment.id) {
                <div class="p-4 rounded-xl border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                  <div class="flex items-center justify-between mb-2">
                    <span class="text-sm font-medium text-gray-900 dark:text-white">{{ segment.name }}</span>
                    <span class="text-xs text-gray-500">{{ segment.count }} contatos</span>
                  </div>
                  <div class="flex flex-wrap gap-1.5">
                    @for (filter of segment.filters; track filter) {
                      <span class="px-2 py-0.5 text-xs rounded-full bg-primary-50 dark:bg-primary-900/20 text-primary-700 dark:text-primary-400 border border-primary-200 dark:border-primary-800/30 flex items-center gap-1">
                        {{ filter.field }} {{ filter.operator }} {{ filter.value }}
                        <span class="material-symbols-outlined text-[10px] cursor-pointer hover:text-red-500">close</span>
                      </span>
                    }
                  </div>
                </div>
              }
            </div>
          </div>
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Construir Segmento</h3>
            <div class="space-y-3">
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">Campo</label>
                <select class="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 text-sm outline-none focus:border-primary-500">
                  <option>Setor</option>
                  <option>Cargo</option>
                  <option>Localização</option>
                  <option>Receita</option>
                  <option>Interações</option>
                </select>
              </div>
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">Operador</label>
                <select class="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 text-sm outline-none focus:border-primary-500">
                  <option>É igual a</option>
                  <option>Contém</option>
                  <option>Maior que</option>
                  <option>Menor que</option>
                  <option>Diferente de</option>
                </select>
              </div>
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">Valor</label>
                <input type="text" placeholder="Ex: Tecnologia" class="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 text-sm outline-none focus:border-primary-500"/>
              </div>
              <button class="w-full py-2.5 rounded-xl bg-primary-600 hover:bg-primary-500 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center justify-center gap-2">
                <span class="material-symbols-outlined text-lg">add</span>
                Adicionar Filtro
              </button>
              <button class="w-full py-2.5 rounded-xl border-2 border-dashed border-gray-300 dark:border-gray-600 text-sm text-gray-500 hover:border-primary-500 hover:text-primary-500 transition-colors">
                Salvar Segmento
              </button>
            </div>
          </div>
        </div>
      }

      @if (activeTab() === 'importar') {
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <div class="text-center py-12">
            <div class="w-20 h-20 rounded-3xl bg-gradient-to-br from-primary-500/20 to-accent-500/20 flex items-center justify-center mx-auto mb-4">
              <span class="material-symbols-outlined text-4xl text-primary-500">cloud_upload</span>
            </div>
            <h3 class="text-lg font-semibold text-gray-900 dark:text-white">Importar Contatos</h3>
            <p class="text-sm text-gray-500 dark:text-gray-400 mt-1 mb-6">Arraste e solte seu arquivo CSV ou Excel aqui</p>
            <div class="max-w-md mx-auto p-8 rounded-2xl border-2 border-dashed border-gray-300 dark:border-gray-600 hover:border-primary-500 hover:bg-primary-50/30 dark:hover:bg-primary-900/10 transition-all cursor-pointer">
              <span class="material-symbols-outlined text-4xl text-gray-300 dark:text-gray-600">upload_file</span>
              <p class="text-sm text-gray-500 mt-2">Clique para selecionar ou arraste o arquivo</p>
              <p class="text-xs text-gray-400 mt-1">Formatos aceitos: CSV, XLS, XLSX</p>
            </div>
            <div class="mt-6 flex items-center justify-center gap-4 text-xs text-gray-500">
              <span class="flex items-center gap-1"><span class="material-symbols-outlined text-sm text-green-500">check_circle</span> UTF-8</span>
              <span class="flex items-center gap-1"><span class="material-symbols-outlined text-sm text-green-500">check_circle</span> Até 10.000 linhas</span>
              <span class="flex items-center gap-1"><span class="material-symbols-outlined text-sm text-green-500">check_circle</span> Mapeamento automático</span>
            </div>
          </div>
        </div>
      }

      @if (activeTab() === 'create') {
        <div class="max-w-2xl mx-auto space-y-6">
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <div class="flex items-center gap-2 mb-6">
              @for (step of wizardSteps; track step.key; let i = $index) {
                <div class="flex items-center gap-2 flex-1">
                  <div class="w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold transition-colors"
                    [class.bg-primary-600]="wizardStep() >= i" [class.text-white]="wizardStep() >= i"
                    [class.bg-gray-200]="wizardStep() < i" [class.text-gray-500]="wizardStep() < i"
                    [class.dark:bg-gray-700]="wizardStep() < i">
                    {{ i + 1 }}
                  </div>
                  <span class="text-xs font-medium" [class.text-primary-600]="wizardStep() >= i" [class.text-gray-400]="wizardStep() < i">{{ step.label }}</span>
                  @if (i < wizardSteps.length - 1) {
                    <div class="flex-1 h-px mx-2" [class.bg-primary-300]="wizardStep() > i" [class.bg-gray-200]="wizardStep() <= i" [class.dark:bg-gray-700]="wizardStep() <= i"></div>
                  }
                </div>
              }
            </div>

            @if (wizardStep() === 0) {
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Nome da Campanha</label>
                  <input type="text" placeholder="Ex: Campanha de Boas-Vindas" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 outline-none text-sm"/>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Tipo de Campanha</label>
                  <div class="grid grid-cols-2 gap-3">
                    @for (type of campaignTypes; track type.value) {
                      <button class="p-4 rounded-xl border-2 text-left transition-all"
                        [class.border-primary-500]="newCampaignType() === type.value"
                        [class.border-gray-200]="newCampaignType() !== type.value"
                        [class.dark:border-gray-700]="newCampaignType() !== type.value"
                        (click)="newCampaignType.set(type.value)"
                      >
                        <span class="material-symbols-outlined text-2xl block mb-1" [style.color]="type.color">{{ type.icon }}</span>
                        <span class="text-sm font-medium text-gray-900 dark:text-white">{{ type.label }}</span>
                      </button>
                    }
                  </div>
                </div>
              </div>
            }

            @if (wizardStep() === 1) {
              <div class="space-y-4">
                <p class="text-sm text-gray-500 dark:text-gray-400">Selecione o template que deseja usar para esta campanha.</p>
                <div class="grid grid-cols-2 gap-3">
                  @for (template of templates(); track template.id) {
                    <button class="p-4 rounded-xl border-2 text-left transition-all"
                      [class.border-primary-500]="selectedTemplate()?.id === template.id"
                      [class.border-gray-200]="selectedTemplate()?.id !== template.id"
                      [class.dark:border-gray-700]="selectedTemplate()?.id !== template.id"
                      (click)="selectedTemplate.set(template)"
                    >
                      <span class="text-sm font-medium text-gray-900 dark:text-white">{{ template.name }}</span>
                      <p class="text-xs text-gray-500 mt-1">{{ template.subject }}</p>
                    </button>
                  }
                </div>
              </div>
            }

            @if (wizardStep() === 2) {
              <div class="space-y-4">
                <p class="text-sm text-gray-500 dark:text-gray-400">Selecione os segmentos de destinatários.</p>
                @for (segment of segments(); track segment.id) {
                  <label class="flex items-center gap-3 p-4 rounded-xl border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-800/30 cursor-pointer transition-colors">
                    <input type="checkbox" class="w-4 h-4 rounded border-gray-300 dark:border-gray-600 text-primary-600 focus:ring-primary-500"/>
                    <div>
                      <span class="text-sm font-medium text-gray-900 dark:text-white">{{ segment.name }}</span>
                      <p class="text-xs text-gray-500">{{ segment.count }} contatos</p>
                    </div>
                  </label>
                }
              </div>
            }

            @if (wizardStep() === 3) {
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Data de Agendamento</label>
                  <input type="datetime-local" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 outline-none text-sm"/>
                </div>
                <div class="p-4 rounded-xl bg-primary-50 dark:bg-primary-900/20 border border-primary-200 dark:border-primary-800/30">
                  <div class="flex items-center gap-2">
                    <span class="material-symbols-outlined text-primary-600">info</span>
                    <p class="text-sm text-primary-700 dark:text-primary-300">A campanha será enviada automaticamente na data agendada.</p>
                  </div>
                </div>
              </div>
            }

            <div class="flex items-center justify-between mt-6 pt-6 border-t border-gray-200 dark:border-gray-800">
              <button (click)="prevWizardStep()" [disabled]="wizardStep() === 0"
                class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors disabled:opacity-50">
                Voltar
              </button>
              <div class="flex items-center gap-3">
                <button class="px-4 py-2 rounded-xl text-sm font-medium text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">Cancelar</button>
                @if (wizardStep() < 3) {
                  <button (click)="nextWizardStep()" class="px-6 py-2 rounded-xl bg-primary-600 hover:bg-primary-500 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25">Próximo</button>
                }
                @if (wizardStep() === 3) {
                  <button class="px-6 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25">Criar Campanha</button>
                }
              </div>
            </div>
          </div>
        </div>
      }
    </div>
  `,
})
export class MarketingComponent {
  protected activeTab = signal('campanhas');
  protected wizardStep = signal(0);
  protected newCampaignType = signal('email');
  protected selectedTemplate = signal<EmailTemplate | null>(null);

  protected tabs = [
    { key: 'campanhas', label: 'Campanhas', icon: 'campaign' },
    { key: 'templates', label: 'Templates', icon: 'mail' },
    { key: 'segmentos', label: 'Segmentos', icon: 'group_work' },
    { key: 'importar', label: 'Importar', icon: 'upload_file' },
    { key: 'create', label: 'Nova Campanha', icon: 'add_circle' },
  ];

  protected wizardSteps = [
    { key: 'type', label: 'Tipo/Nome' },
    { key: 'template', label: 'Template' },
    { key: 'recipients', label: 'Destinatários' },
    { key: 'schedule', label: 'Agendamento' },
  ];

  protected campaignTypes = [
    { value: 'email', label: 'Email Marketing', icon: 'email', color: '#7c3aed' },
    { value: 'whatsapp', label: 'WhatsApp', icon: 'chat', color: '#10b981' },
    { value: 'sms', label: 'SMS', icon: 'sms', color: '#f59e0b' },
    { value: 'social', label: 'Redes Sociais', icon: 'share', color: '#06b6d4' },
  ];

  protected campaigns = signal<Campaign[]>([
    { id: '1', name: 'Boas-Vindas Clientes', type: 'email', status: 'sent', stats: { sent: 1250, delivered: 1180, opened: 890, clicked: 345, bounced: 12 }, createdAt: new Date(Date.now() - 86400000) },
    { id: '2', name: 'Promoção Julho', type: 'whatsapp', status: 'scheduled', stats: { sent: 0, delivered: 0, opened: 0, clicked: 0, bounced: 0 }, scheduledDate: new Date(Date.now() + 604800000), createdAt: new Date(Date.now() - 172800000) },
    { id: '3', name: 'Newsletter Tech', type: 'email', status: 'sending', stats: { sent: 3450, delivered: 3400, opened: 1200, clicked: 450, bounced: 50 }, createdAt: new Date(Date.now() - 259200000) },
    { id: '4', name: 'Campanha SMS Oferta', type: 'sms', status: 'draft', stats: { sent: 0, delivered: 0, opened: 0, clicked: 0, bounced: 0 }, createdAt: new Date(Date.now() - 345600000) },
  ]);

  protected templates = signal<EmailTemplate[]>([
    { id: 't1', name: 'Boas-Vindas', subject: 'Bem-vindo ao Império CRM!', content: '<h1>Olá!</h1><p>Bem-vindo à plataforma...</p>', category: 'Onboarding' },
    { id: 't2', name: 'Promoção Mensal', subject: 'Ofertas exclusivas para você', content: '<h1>Promoção do Mês</h1><p>Confira nossas ofertas...</p>', category: 'Vendas' },
    { id: 't3', name: 'Lembrete', subject: 'Não esqueça do seu agendamento', content: '<h1>Lembrete</h1><p>Você tem um compromisso...</p>', category: 'Notificação' },
    { id: 't4', name: 'Relatório Mensal', subject: 'Seu relatório está pronto', content: '<h1>Relatório</h1><p>Acompanhe seus resultados...</p>', category: 'Relatório' },
  ]);

  protected segments = signal<Segment[]>([
    { id: 's1', name: 'Clientes Ativos', filters: [{ field: 'Status', operator: '=', value: 'Ativo' }], count: 1250 },
    { id: 's2', name: 'Leads Quentes', filters: [{ field: 'Score', operator: '>', value: '80' }], count: 347 },
    { id: 's3', name: 'Empresas Tech', filters: [{ field: 'Setor', operator: '=', value: 'Tecnologia' }], count: 523 },
    { id: 's4', name: 'Último Contato > 30 dias', filters: [{ field: 'Último Contato', operator: '>', value: '30 dias' }], count: 892 },
  ]);

  protected nextWizardStep(): void {
    if (this.wizardStep() < 3) this.wizardStep.update(s => s + 1);
  }

  protected prevWizardStep(): void {
    if (this.wizardStep() > 0) this.wizardStep.update(s => s - 1);
  }
}
