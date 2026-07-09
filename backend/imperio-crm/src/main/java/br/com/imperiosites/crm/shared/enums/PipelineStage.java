package br.com.imperiosites.crm.shared.enums;

public enum PipelineStage {
    LEAD("Lead", 0),
    QUALIFIED("Qualificado", 1),
    PROPOSAL("Proposta", 2),
    NEGOTIATION("Negociação", 3),
    CLOSED_WON("Fechado - Ganho", 4),
    CLOSED_LOST("Fechado - Perdido", 5);

    private final String displayName;
    private final int order;

    PipelineStage(String displayName, int order) {
        this.displayName = displayName;
        this.order = order;
    }

    public String getDisplayName() { return displayName; }
    public int getOrder() { return order; }
}
