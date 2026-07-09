package br.com.imperiosites.crm.shared.enums;

public enum AgentType {
    COMMERCIAL("Assistente Comercial", "Gera propostas, faz follow-up, prioriza leads"),
    FINANCIAL("Assistente Financeiro", "Analisa finanças, fluxo de caixa"),
    TECHNICAL("Assistente Técnico", "Suporte técnico, debug"),
    MARKETING("Assistente Marketing", "Campanhas, segmentação"),
    LEGAL("Assistente Jurídico", "Contratos, conformidade"),
    SUPPORT("Assistente Atendimento", "Respostas, FAQ");

    private final String displayName;
    private final String description;

    AgentType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
