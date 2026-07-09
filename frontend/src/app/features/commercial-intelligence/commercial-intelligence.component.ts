import { Component, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, NgClass } from '@angular/common';

interface AnalysisResult {
  url: string;
  scores: { label: string; value: number; color: string; icon: string }[];
  technologies: { name: string; category: string; color: string }[];
  cms: string;
  hosting: string;
  ssl: { valid: boolean; issuer: string; expiry: string };
  suggestions: { title: string; description: string; impact: 'high' | 'medium' | 'low' }[];
  costEstimate: { item: string; value: string }[];
  proposal: string;
  timestamp: Date;
}

interface AnalysisHistory {
  id: string;
  url: string;
  score: number;
  timestamp: Date;
  status: 'complete' | 'processing' | 'error';
}

@Component({
  selector: 'app-commercial-intelligence',
  standalone: true,
  imports: [FormsModule, NgClass, DatePipe],
  template: `
    <div class="space-y-6 animate-fade-in">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Inteligência Comercial</h1>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Analise sites e gere propostas comerciais inteligentes</p>
        </div>
      </div>

      <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
        <div class="flex items-center gap-4">
          <div class="flex-1 relative">
            <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-gray-400">search</span>
            <input
              [(ngModel)]="urlInput"
              (keydown.enter)="analyze()"
              type="url"
              placeholder="https://exemplo.com.br"
              class="w-full pl-12 pr-4 py-3.5 rounded-2xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400 transition-all"
            />
          </div>
          <button
            (click)="analyze()"
            [disabled]="!urlInput().trim() || loading()"
            class="px-8 py-3.5 rounded-2xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 hover:shadow-primary-500/40 disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-2"
          >
            @if (loading()) {
              <span class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
            }
            <span class="material-symbols-outlined text-lg">travel_explore</span>
            Analisar
          </button>
        </div>
      </div>

      @if (result(); as r) {
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
          @for (score of r.scores; track score.label) {
            <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6 transition-all duration-300 hover:shadow-lg hover:translate-y-[-2px]">
              <div class="flex items-center justify-between mb-4">
                <span class="text-sm font-medium text-gray-700 dark:text-gray-300">{{ score.label }}</span>
                <span class="material-symbols-outlined" [style.color]="score.color">{{ score.icon }}</span>
              </div>
              <div class="relative w-28 h-28 mx-auto">
                <svg class="w-28 h-28 -rotate-90" viewBox="0 0 120 120">
                  <circle cx="60" cy="60" r="52" fill="none" stroke="currentColor" stroke-width="8" class="text-gray-100 dark:text-gray-800"/>
                  <circle
                    cx="60" cy="60" r="52" fill="none"
                    [attr.stroke]="score.color"
                    stroke-width="8" stroke-linecap="round"
                    [attr.stroke-dasharray]="2 * Math.PI * 52"
                    [attr.stroke-dashoffset]="2 * Math.PI * 52 * (1 - score.value / 100)"
                    class="transition-all duration-1000 ease-out"
                  />
                </svg>
                <div class="absolute inset-0 flex items-center justify-center">
                  <span class="text-2xl font-bold" [style.color]="score.color">{{ score.value }}</span>
                </div>
              </div>
            </div>
          }
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Tecnologias Detectadas</h3>
            <div class="flex flex-wrap gap-2">
              @for (tech of r.technologies; track tech.name) {
                <span
                  class="px-3 py-1.5 rounded-xl text-xs font-medium border"
                  [style.border-color]="tech.color + '30'"
                  [style.background]="tech.color + '10'"
                  [style.color]="tech.color"
                >
                  {{ tech.name }}
                  <span class="opacity-60 ml-1">{{ tech.category }}</span>
                </span>
              }
            </div>
          </div>

          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Informações do Site</h3>
            <div class="space-y-3">
              <div class="flex items-center justify-between py-2 border-b border-gray-100 dark:border-gray-800">
                <span class="text-sm text-gray-500">CMS</span>
                <span class="text-sm font-medium text-gray-900 dark:text-white">{{ r.cms }}</span>
              </div>
              <div class="flex items-center justify-between py-2 border-b border-gray-100 dark:border-gray-800">
                <span class="text-sm text-gray-500">Hospedagem</span>
                <span class="text-sm font-medium text-gray-900 dark:text-white">{{ r.hosting }}</span>
              </div>
              <div class="flex items-center justify-between py-2">
                <span class="text-sm text-gray-500">SSL</span>
                <div class="flex items-center gap-2">
                  <span [class.text-green-500]="r.ssl.valid" [class.text-red-500]="!r.ssl.valid" class="material-symbols-outlined text-lg">
                    {{ r.ssl.valid ? 'verified' : 'warning' }}
                  </span>
                  <span class="text-sm font-medium" [class.text-green-500]="r.ssl.valid" [class.text-red-500]="!r.ssl.valid">
                    {{ r.ssl.valid ? 'Válido' : 'Inválido' }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Sugestões de Melhoria</h3>
          <div class="space-y-2">
            @for (s of r.suggestions; track s.title; let i = $index) {
              <details class="group rounded-xl border border-gray-200 dark:border-gray-700 overflow-hidden">
                <summary class="flex items-center gap-3 px-4 py-3 cursor-pointer hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                  <span
                    class="w-2 h-2 rounded-full flex-shrink-0"
                    [class.bg-red-500]="s.impact === 'high'"
                    [class.bg-yellow-500]="s.impact === 'medium'"
                    [class.bg-green-500]="s.impact === 'low'"
                  ></span>
                  <span class="flex-1 text-sm font-medium text-gray-900 dark:text-white">{{ s.title }}</span>
                  <span class="material-symbols-outlined text-gray-400 group-open:rotate-180 transition-transform text-lg">expand_more</span>
                </summary>
                <div class="px-4 pb-3">
                  <p class="text-sm text-gray-600 dark:text-gray-400">{{ s.description }}</p>
                  <span
                    class="inline-block mt-2 px-2 py-0.5 text-xs font-medium rounded-full"
                    [class.bg-red-100]="s.impact === 'high'"
                    [class.text-red-700]="s.impact === 'high'"
                    [class.bg-yellow-100]="s.impact === 'medium'"
                    [class.text-yellow-700]="s.impact === 'medium'"
                    [class.bg-green-100]="s.impact === 'low'"
                    [class.text-green-700]="s.impact === 'low'"
                  >
                    {{ s.impact === 'high' ? 'Alto impacto' : s.impact === 'medium' ? 'Médio impacto' : 'Baixo impacto' }}
                  </span>
                </div>
              </details>
            }
          </div>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Estimativa de Custos</h3>
            <div class="space-y-3">
              @for (item of r.costEstimate; track item.item) {
                <div class="flex items-center justify-between py-2 border-b border-gray-100 dark:border-gray-800 last:border-0">
                  <span class="text-sm text-gray-600 dark:text-gray-400">{{ item.item }}</span>
                  <span class="text-sm font-semibold text-gray-900 dark:text-white">{{ item.value }}</span>
                </div>
              }
              <div class="flex items-center justify-between pt-3">
                <span class="text-base font-bold text-gray-900 dark:text-white">Total Estimado</span>
                <span class="text-base font-bold text-primary-600 dark:text-primary-400">
                  R$ {{ r.costEstimate.reduce((sum, item) => sum + parseFloat(item.value.replace(/[^\d,]/g, '').replace(',', '.')), 0).toFixed(2).replace('.', ',') }}
                </span>
              </div>
            </div>
          </div>

          <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
            <div class="flex items-center justify-between mb-4">
              <h3 class="text-sm font-semibold text-gray-900 dark:text-white">Proposta Gerada</h3>
              <div class="flex gap-2">
                <button class="px-3 py-1.5 rounded-xl bg-gray-100 dark:bg-gray-800 text-gray-700 dark:text-gray-300 text-xs font-medium hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors flex items-center gap-1">
                  <span class="material-symbols-outlined text-sm">content_copy</span>
                  Copiar
                </button>
                <button class="px-3 py-1.5 rounded-xl bg-primary-600 hover:bg-primary-500 text-white text-xs font-medium transition-colors flex items-center gap-1 shadow-lg shadow-primary-500/25">
                  <span class="material-symbols-outlined text-sm">download</span>
                  Download
                </button>
              </div>
            </div>
            <div class="p-4 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700">
              <p class="text-sm text-gray-700 dark:text-gray-300 whitespace-pre-wrap leading-relaxed">{{ r.proposal }}</p>
            </div>
          </div>
        </div>
      }

      @if (history().length > 0) {
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-6">
          <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-4">Histórico de Análises</h3>
          <div class="overflow-x-auto">
            <table class="w-full text-sm">
              <thead>
                <tr class="text-left border-b border-gray-200 dark:border-gray-700">
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">URL</th>
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">Pontuação</th>
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">Data</th>
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400">Status</th>
                  <th class="pb-3 font-medium text-gray-500 dark:text-gray-400"></th>
                </tr>
              </thead>
              <tbody>
                @for (item of history(); track item.id) {
                  <tr class="border-b border-gray-100 dark:border-gray-800/50 hover:bg-gray-50 dark:hover:bg-gray-800/30 transition-colors">
                    <td class="py-3 text-gray-900 dark:text-white font-medium">{{ item.url }}</td>
                    <td class="py-3">
                      <span class="font-semibold" [class.text-green-500]="item.score >= 70" [class.text-yellow-500]="item.score >= 40 && item.score < 70" [class.text-red-500]="item.score < 40">
                        {{ item.score }}
                      </span>
                    </td>
                    <td class="py-3 text-gray-500">{{ item.timestamp | date:'dd/MM/yyyy HH:mm' }}</td>
                    <td class="py-3">
                      <span
                        class="px-2 py-0.5 text-xs font-medium rounded-full"
                        [class.bg-green-100]="item.status === 'complete'"
                        [class.text-green-700]="item.status === 'complete'"
                        [class.bg-yellow-100]="item.status === 'processing'"
                        [class.text-yellow-700]="item.status === 'processing'"
                        [class.bg-red-100]="item.status === 'error'"
                        [class.text-red-700]="item.status === 'error'"
                      >
                        {{ item.status === 'complete' ? 'Concluído' : item.status === 'processing' ? 'Processando' : 'Erro' }}
                      </span>
                    </td>
                    <td class="py-3">
                      <button class="text-primary-600 dark:text-primary-400 hover:underline text-xs font-medium">Ver detalhes</button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      }
    </div>
  `,
})
export class CommercialIntelligenceComponent {
  protected readonly Math = Math;

  protected urlInput = signal('');
  protected loading = signal(false);

  protected result = signal<AnalysisResult | null>(null);

  protected history = signal<AnalysisHistory[]>([
    { id: '1', url: 'exemplo.com.br', score: 78, timestamp: new Date(Date.now() - 86400000), status: 'complete' },
    { id: '2', url: 'inovacao.tech', score: 92, timestamp: new Date(Date.now() - 172800000), status: 'complete' },
    { id: '3', url: 'negociosonline.net', score: 45, timestamp: new Date(Date.now() - 259200000), status: 'complete' },
  ]);

  protected analyze(): void {
    if (!this.urlInput().trim()) return;
    this.loading.set(true);

    setTimeout(() => {
      this.result.set(this.generateMockResult(this.urlInput()));
      this.history.update(h => [{
        id: crypto.randomUUID(),
        url: this.urlInput(),
        score: Math.floor(Math.random() * 40) + 60,
        timestamp: new Date(),
        status: 'complete',
      }, ...h]);
      this.loading.set(false);
    }, 2000);
  }

  private generateMockResult(url: string): AnalysisResult {
    return {
      url,
      scores: [
        { label: 'Visual', value: 85, color: '#7c3aed', icon: 'palette' },
        { label: 'Performance', value: 72, color: '#10b981', icon: 'speed' },
        { label: 'SEO', value: 68, color: '#f59e0b', icon: 'travel_explore' },
        { label: 'Acessibilidade', value: 91, color: '#06b6d4', icon: 'accessibility' },
        { label: 'Responsividade', value: 78, color: '#ec4899', icon: 'devices' },
      ],
      technologies: [
        { name: 'React', category: 'Framework', color: '#61dafb' },
        { name: 'Next.js', category: 'SSR', color: '#000000' },
        { name: 'TailwindCSS', category: 'CSS', color: '#06b6d4' },
        { name: 'Vercel', category: 'Hosting', color: '#000000' },
        { name: 'Google Analytics', category: 'Analytics', color: '#e37400' },
        { name: 'Sentry', category: 'Monitoring', color: '#362d59' },
      ],
      cms: 'Headless (Next.js)',
      hosting: 'Vercel (Edge Network)',
      ssl: { valid: true, issuer: 'Let\'s Encrypt', expiry: '15/12/2026' },
      suggestions: [
        { title: 'Otimizar imagens', description: 'As imagens representam 65% do peso total da página. Recomendamos usar WebP e lazy loading para melhorar a performance.', impact: 'high' },
        { title: 'Melhorar meta tags', description: 'Faltam meta descriptions em 3 páginas principais. Isso afeta o ranking nos buscadores.', impact: 'high' },
        { title: 'Implementar PWA', description: 'O site ainda não possui suporte a Progressive Web App, o que limitaria a experiência mobile.', impact: 'medium' },
        { title: 'Adicionar schema.org', description: 'Dados estruturados não foram detectados. Isso ajuda nos rich snippets do Google.', impact: 'medium' },
        { title: 'Corrigir contraste', description: 'Alguns elementos têm contraste abaixo do recomendado pela WCAG 2.1 AA.', impact: 'low' },
      ],
      costEstimate: [
        { item: 'Desenvolvimento', value: 'R$ 15.000' },
        { item: 'Design UX/UI', value: 'R$ 8.000' },
        { item: 'SEO Técnico', value: 'R$ 3.500' },
        { item: 'Performance', value: 'R$ 4.000' },
        { item: 'Manutenção Mensal', value: 'R$ 1.200' },
      ],
      proposal: `PROPOSTA COMERCIAL - IMPÉRIO CRM\n\nCliente: ${url}\nData: ${new Date().toLocaleDateString('pt-BR')}\n\nApós análise detalhada do site, identificamos oportunidades significativas de melhoria que podem aumentar a taxa de conversão em até 35%.\n\nEscopo do Projeto:\n1. Redesign de interface (R$ 8.000)\n2. Otimização de performance (R$ 4.000)\n3. SEO Técnico Avançado (R$ 3.500)\n4. Implementação PWA (R$ 5.000)\n\nInvestimento Total: R$ 20.500\nPrazo: 45 dias\n\nBenefícios Esperados:\n- Aumento de 40% na velocidade de carregamento\n- Melhoria de 25% no ranking orgânico\n- Taxa de conversão estimada em +35%\n\nGarantia: 90 dias de suporte pós-implantação.`,
      timestamp: new Date(),
    };
  }
}
