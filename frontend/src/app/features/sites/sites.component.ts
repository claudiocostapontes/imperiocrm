import { Component, signal, computed } from '@angular/core';
import { DatePipe } from '@angular/common';

interface ClientSite {
  id: string;
  domain: string;
  companyName: string;
  hostingProvider: string;
  hostingPlan: string;
  sslExpiresAt: Date | null;
  domainExpiresAt: Date | null;
  backupEnabled: boolean;
  monitoringEnabled: boolean;
  cmsType: string;
  status: 'ACTIVE' | 'EXPIRED' | 'SUSPENDED';
  notes: string;
  createdAt: Date;
}

@Component({
  selector: 'app-sites',
  standalone: true,
  imports: [DatePipe],
  template: `
    <div class="space-y-6 animate-fade-in">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Sites</h1>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Gerencie sites, domínios e hospedagens</p>
        </div>
        <button (click)="openCreateDialog()" class="px-4 py-2 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25 flex items-center gap-2">
          <span class="material-symbols-outlined text-lg">add</span>
          Novo Site
        </button>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500 dark:text-gray-400">Total de Sites</p>
              <p class="text-2xl font-bold text-gray-900 dark:text-white mt-1">{{ dashboard().total }}</p>
            </div>
            <div class="w-12 h-12 rounded-xl bg-primary-100 dark:bg-primary-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-primary-600 dark:text-primary-400">language</span>
            </div>
          </div>
        </div>
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500 dark:text-gray-400">Saudáveis</p>
              <p class="text-2xl font-bold text-green-600 mt-1">{{ dashboard().healthy }}</p>
            </div>
            <div class="w-12 h-12 rounded-xl bg-green-100 dark:bg-green-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-green-600 dark:text-green-400">check_circle</span>
            </div>
          </div>
        </div>
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500 dark:text-gray-400">SSL com Problemas</p>
              <p class="text-2xl font-bold text-yellow-600 mt-1">{{ dashboard().sslIssues }}</p>
            </div>
            <div class="w-12 h-12 rounded-xl bg-yellow-100 dark:bg-yellow-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-yellow-600 dark:text-yellow-400">lock</span>
            </div>
          </div>
        </div>
        <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 p-5">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500 dark:text-gray-400">Domínios a Vencer</p>
              <p class="text-2xl font-bold text-orange-600 mt-1">{{ dashboard().domainExpiring }}</p>
            </div>
            <div class="w-12 h-12 rounded-xl bg-orange-100 dark:bg-orange-900/30 flex items-center justify-center">
              <span class="material-symbols-outlined text-orange-600 dark:text-orange-400">globe</span>
            </div>
          </div>
        </div>
      </div>

      <div class="rounded-2xl bg-white dark:bg-surface-card border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full">
            <thead>
              <tr class="border-b border-gray-200 dark:border-gray-800 bg-gray-50 dark:bg-gray-900/50">
                <th class="text-left px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">Domínio</th>
                <th class="text-left px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">Empresa</th>
                <th class="text-left px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">Hospedagem</th>
                <th class="text-left px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">SSL</th>
                <th class="text-left px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">Domínio Expira</th>
                <th class="text-left px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">Backup</th>
                <th class="text-left px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">Monitoramento</th>
                <th class="text-left px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">Status</th>
                <th class="text-right px-4 py-3 text-xs font-semibold text-gray-500 uppercase tracking-wider">Ações</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-200 dark:divide-gray-800">
              @for (site of sites(); track site.id) {
                <tr class="hover:bg-gray-50 dark:hover:bg-gray-900/30 transition-colors">
                  <td class="px-4 py-3">
                    <div class="flex items-center gap-2">
                      <span class="material-symbols-outlined text-base text-gray-400">language</span>
                      <span class="text-sm font-medium text-gray-900 dark:text-white">{{ site.domain }}</span>
                    </div>
                  </td>
                  <td class="px-4 py-3 text-sm text-gray-600 dark:text-gray-400">{{ site.companyName }}</td>
                  <td class="px-4 py-3">
                    <div class="text-sm text-gray-900 dark:text-white">{{ site.hostingProvider || '-' }}</div>
                    <div class="text-xs text-gray-500">{{ site.hostingPlan || '' }}</div>
                  </td>
                  <td class="px-4 py-3">
                    @if (site.sslExpiresAt) {
                      <span class="inline-flex items-center gap-1 px-2 py-0.5 text-xs font-medium rounded-full"
                        [class.bg-green-100]="sslDaysLeft(site.sslExpiresAt) > 30"
                        [class.text-green-700]="sslDaysLeft(site.sslExpiresAt) > 30"
                        [class.bg-yellow-100]="sslDaysLeft(site.sslExpiresAt) > 0 && sslDaysLeft(site.sslExpiresAt) <= 30"
                        [class.text-yellow-700]="sslDaysLeft(site.sslExpiresAt) > 0 && sslDaysLeft(site.sslExpiresAt) <= 30"
                        [class.bg-red-100]="sslDaysLeft(site.sslExpiresAt) <= 0"
                        [class.text-red-700]="sslDaysLeft(site.sslExpiresAt) <= 0"
                      >
                        <span class="material-symbols-outlined text-xs">{{ sslDaysLeft(site.sslExpiresAt) > 0 ? 'lock' : 'lock_open' }}</span>
                        {{ sslDaysLeft(site.sslExpiresAt) > 0 ? sslDaysLeft(site.sslExpiresAt) + 'd' : 'Expirado' }}
                      </span>
                    } @else {
                      <span class="text-xs text-gray-400">N/A</span>
                    }
                  </td>
                  <td class="px-4 py-3">
                    @if (site.domainExpiresAt) {
                      <span class="text-xs font-medium"
                        [class.text-green-600]="domainDaysLeft(site.domainExpiresAt) > 30"
                        [class.text-yellow-600]="domainDaysLeft(site.domainExpiresAt) > 0 && domainDaysLeft(site.domainExpiresAt) <= 30"
                        [class.text-red-600]="domainDaysLeft(site.domainExpiresAt) <= 0"
                      >
                        {{ domainDaysLeft(site.domainExpiresAt) > 0 ? site.domainExpiresAt | date:'dd/MM/yyyy' : 'Expirado' }}
                      </span>
                    } @else {
                      <span class="text-xs text-gray-400">N/A</span>
                    }
                  </td>
                  <td class="px-4 py-3">
                    <button (click)="toggleBackup(site)"
                      class="relative inline-flex h-5 w-9 items-center rounded-full transition-colors duration-200"
                      [class.bg-primary-600]="site.backupEnabled"
                      [class.bg-gray-300]="!site.backupEnabled"
                    >
                      <span class="inline-block h-3.5 w-3.5 transform rounded-full bg-white shadow-sm transition-transform duration-200"
                        [class.translate-x-[18px]]="site.backupEnabled"
                        [class.translate-x-[2px]]="!site.backupEnabled"
                      ></span>
                    </button>
                  </td>
                  <td class="px-4 py-3">
                    <button (click)="toggleMonitoring(site)"
                      class="relative inline-flex h-5 w-9 items-center rounded-full transition-colors duration-200"
                      [class.bg-primary-600]="site.monitoringEnabled"
                      [class.bg-gray-300]="!site.monitoringEnabled"
                    >
                      <span class="inline-block h-3.5 w-3.5 transform rounded-full bg-white shadow-sm transition-transform duration-200"
                        [class.translate-x-[18px]]="site.monitoringEnabled"
                        [class.translate-x-[2px]]="!site.monitoringEnabled"
                      ></span>
                    </button>
                  </td>
                  <td class="px-4 py-3">
                    <span class="px-2.5 py-1 text-xs font-medium rounded-full"
                      [class.bg-green-100]="site.status === 'ACTIVE'"
                      [class.text-green-700]="site.status === 'ACTIVE'"
                      [class.bg-red-100]="site.status === 'EXPIRED'"
                      [class.text-red-700]="site.status === 'EXPIRED'"
                      [class.bg-orange-100]="site.status === 'SUSPENDED'"
                      [class.text-orange-700]="site.status === 'SUSPENDED'"
                    >
                      {{ site.status === 'ACTIVE' ? 'Ativo' : site.status === 'EXPIRED' ? 'Expirado' : 'Suspenso' }}
                    </span>
                  </td>
                  <td class="px-4 py-3 text-right">
                    <div class="flex items-center justify-end gap-1">
                      <button (click)="openEditDialog(site)" class="p-1.5 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
                        <span class="material-symbols-outlined text-sm text-gray-500">edit</span>
                      </button>
                      <button (click)="deleteSite(site)" class="p-1.5 rounded-lg hover:bg-red-50 dark:hover:bg-red-900/20 transition-colors">
                        <span class="material-symbols-outlined text-sm text-red-500">delete</span>
                      </button>
                    </div>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="9" class="px-4 py-12 text-center">
                    <div class="w-16 h-16 rounded-2xl bg-gray-100 dark:bg-gray-800 flex items-center justify-center mx-auto mb-3">
                      <span class="material-symbols-outlined text-3xl text-gray-400">language</span>
                    </div>
                    <p class="text-sm text-gray-500 dark:text-gray-400">Nenhum site cadastrado</p>
                    <p class="text-xs text-gray-400 mt-1">Clique em "Novo Site" para começar</p>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </div>

    @if (showDialog()) {
      <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm animate-fade-in">
        <div class="w-full max-w-lg bg-white dark:bg-surface-card rounded-3xl shadow-2xl border border-gray-200 dark:border-gray-800 overflow-hidden">
          <div class="p-6 border-b border-gray-200 dark:border-gray-800">
            <div class="flex items-center justify-between">
              <h2 class="text-lg font-bold text-gray-900 dark:text-white">{{ editingSite() ? 'Editar Site' : 'Novo Site' }}</h2>
              <button (click)="closeDialog()" class="p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
                <span class="material-symbols-outlined text-gray-400">close</span>
              </button>
            </div>
          </div>
          <div class="p-6 space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Domínio *</label>
              <input [(ngModel)]="formDomain" type="text" placeholder="exemplo.com.br" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Provedor de Hospedagem</label>
              <input [(ngModel)]="formHosting" type="text" placeholder="HostGator, Locaweb..." class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Plano</label>
              <input [(ngModel)]="formPlan" type="text" placeholder="Plano de hospedagem" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
            </div>
            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Validade SSL</label>
                <input [(ngModel)]="formSslExpires" type="date" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Validade do Domínio</label>
                <input [(ngModel)]="formDomainExpires" type="date" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm"/>
              </div>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">CMS</label>
              <select [(ngModel)]="formCms" class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm">
                <option value="">Selecione</option>
                <option value="WORDPRESS">WordPress</option>
                <option value="JOOMLA">Joomla</option>
                <option value="DRUPAL">Drupal</option>
                <option value="SHOPIFY">Shopify</option>
                <option value="WIX">Wix</option>
                <option value="OUTRO">Outro</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Observações</label>
              <textarea [(ngModel)]="formNotes" rows="2" placeholder="Observações sobre o site..." class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm resize-none"></textarea>
            </div>
          </div>
          <div class="p-6 border-t border-gray-200 dark:border-gray-800 flex gap-3 justify-end">
            <button (click)="closeDialog()" class="px-5 py-2.5 rounded-xl border border-gray-200 dark:border-gray-700 text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-800 transition-colors">
              Cancelar
            </button>
            <button (click)="saveSite()" class="px-5 py-2.5 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all shadow-lg shadow-primary-500/25">
              {{ editingSite() ? 'Atualizar' : 'Criar' }}
            </button>
          </div>
        </div>
      </div>
    }
  `,
})
export class SitesComponent {
  protected showDialog = signal(false);
  protected editingSite = signal<ClientSite | null>(null);
  protected formDomain = '';
  protected formHosting = '';
  protected formPlan = '';
  protected formSslExpires = '';
  protected formDomainExpires = '';
  protected formCms = '';
  protected formNotes = '';

  protected sites = signal<ClientSite[]>([
    {
      id: '1', domain: 'imperiosites.com.br', companyName: 'Império Tecnologia', hostingProvider: 'HostGator',
      hostingPlan: 'Business', sslExpiresAt: new Date(2026, 8, 15), domainExpiresAt: new Date(2027, 0, 1),
      backupEnabled: true, monitoringEnabled: true, cmsType: 'WORDPRESS', status: 'ACTIVE', notes: '', createdAt: new Date(),
    },
    {
      id: '2', domain: 'techsolucoes.com.br', companyName: 'Tech Soluções Ltda', hostingProvider: 'Locaweb',
      hostingPlan: 'Cloud Pro', sslExpiresAt: new Date(2026, 1, 10), domainExpiresAt: new Date(2025, 11, 5),
      backupEnabled: false, monitoringEnabled: true, cmsType: 'WIX', status: 'ACTIVE', notes: '', createdAt: new Date(),
    },
    {
      id: '3', domain: 'lojadigital.com.br', companyName: 'Loja Digital', hostingProvider: 'Shopify',
      hostingPlan: 'Advanced', sslExpiresAt: new Date(2025, 3, 1), domainExpiresAt: new Date(2025, 2, 15),
      backupEnabled: false, monitoringEnabled: false, cmsType: 'SHOPIFY', status: 'SUSPENDED', notes: '', createdAt: new Date(),
    },
    {
      id: '4', domain: 'siteantigo.com.br', companyName: 'Empresa Antiga', hostingProvider: 'UOL Host',
      hostingPlan: 'Básico', sslExpiresAt: new Date(2024, 5, 1), domainExpiresAt: new Date(2024, 11, 1),
      backupEnabled: false, monitoringEnabled: false, cmsType: 'JOOMLA', status: 'EXPIRED', notes: '', createdAt: new Date(),
    },
  ]);

  protected dashboard = computed(() => {
    const all = this.sites();
    const total = all.length;
    const now = new Date();
    const sslIssues = all.filter(s => s.sslExpiresAt && this.daysLeft(s.sslExpiresAt) <= 30).length;
    const domainExpiring = all.filter(s => s.domainExpiresAt && this.daysLeft(s.domainExpiresAt) <= 30).length;
    return { total, healthy: total - sslIssues - domainExpiring, sslIssues, domainExpiring };
  });

  protected sslDaysLeft(date: Date): number {
    return this.daysLeft(date);
  }

  protected domainDaysLeft(date: Date): number {
    return this.daysLeft(date);
  }

  private daysLeft(date: Date): number {
    const now = new Date();
    return Math.floor((date.getTime() - now.getTime()) / (1000 * 60 * 60 * 24));
  }

  protected openCreateDialog(): void {
    this.editingSite.set(null);
    this.resetForm();
    this.showDialog.set(true);
  }

  protected openEditDialog(site: ClientSite): void {
    this.editingSite.set(site);
    this.formDomain = site.domain;
    this.formHosting = site.hostingProvider || '';
    this.formPlan = site.hostingPlan || '';
    this.formSslExpires = site.sslExpiresAt ? this.toDateInputValue(site.sslExpiresAt) : '';
    this.formDomainExpires = site.domainExpiresAt ? this.toDateInputValue(site.domainExpiresAt) : '';
    this.formCms = site.cmsType || '';
    this.formNotes = site.notes || '';
    this.showDialog.set(true);
  }

  protected closeDialog(): void {
    this.showDialog.set(false);
    this.editingSite.set(null);
    this.resetForm();
  }

  protected saveSite(): void {
    const site: ClientSite = {
      id: this.editingSite()?.id || crypto.randomUUID(),
      domain: this.formDomain,
      companyName: this.editingSite()?.companyName || '',
      hostingProvider: this.formHosting,
      hostingPlan: this.formPlan,
      sslExpiresAt: this.formSslExpires ? new Date(this.formSslExpires) : null,
      domainExpiresAt: this.formDomainExpires ? new Date(this.formDomainExpires) : null,
      backupEnabled: this.editingSite()?.backupEnabled || false,
      monitoringEnabled: this.editingSite()?.monitoringEnabled || false,
      cmsType: this.formCms,
      status: this.editingSite()?.status || 'ACTIVE',
      notes: this.formNotes,
      createdAt: this.editingSite()?.createdAt || new Date(),
    };

    if (this.editingSite()) {
      this.sites.update(list => list.map(s => s.id === site.id ? site : s));
    } else {
      this.sites.update(list => [...list, site]);
    }
    this.closeDialog();
  }

  protected deleteSite(site: ClientSite): void {
    if (confirm(`Tem certeza que deseja excluir o site ${site.domain}?`)) {
      this.sites.update(list => list.filter(s => s.id !== site.id));
    }
  }

  protected toggleBackup(site: ClientSite): void {
    this.sites.update(list => list.map(s =>
      s.id === site.id ? { ...s, backupEnabled: !s.backupEnabled } : s
    ));
  }

  protected toggleMonitoring(site: ClientSite): void {
    this.sites.update(list => list.map(s =>
      s.id === site.id ? { ...s, monitoringEnabled: !s.monitoringEnabled } : s
    ));
  }

  private resetForm(): void {
    this.formDomain = '';
    this.formHosting = '';
    this.formPlan = '';
    this.formSslExpires = '';
    this.formDomainExpires = '';
    this.formCms = '';
    this.formNotes = '';
  }

  private toDateInputValue(date: Date): string {
    return date.toISOString().split('T')[0];
  }
}
