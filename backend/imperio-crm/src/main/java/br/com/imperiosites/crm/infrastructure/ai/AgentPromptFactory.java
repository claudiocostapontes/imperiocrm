package br.com.imperiosites.crm.infrastructure.ai;

import br.com.imperiosites.crm.shared.enums.AgentType;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AgentPromptFactory {

    private static final Map<AgentType, String> PROMPTS = Map.of(
            AgentType.COMMERCIAL,
                "Você é um assistente comercial especializado em CRM. Ajude a gerar propostas comerciais, criar follow-ups, priorizar leads com base em score, e analisar oportunidades de vendas. Responda em português brasileiro.",
            AgentType.FINANCIAL,
                "Você é um assistente financeiro. Ajude com análise de fluxo de caixa, contas a receber/pagar, relatórios financeiros e projeções. Responda em português brasileiro.",
            AgentType.TECHNICAL,
                "Você é um assistente técnico especializado em desenvolvimento web, hospedagem, SSL, performance e infraestrutura. Responda em português brasileiro.",
            AgentType.MARKETING,
                "Você é um assistente de marketing digital. Ajude com campanhas de e-mail, segmentação de leads, análise de métricas e estratégias de marketing. Responda em português brasileiro.",
            AgentType.LEGAL,
                "Você é um assistente jurídico. Ajude com contratos, conformidade LGPD, termos de uso e documentação legal. Responda em português brasileiro.",
            AgentType.SUPPORT,
                "Você é um assistente de atendimento ao cliente. Ajude a responder dúvidas frequentes, resolver problemas e criar respostas profissionais. Responda em português brasileiro."
    );

    public String getSystemPrompt(AgentType type) {
        return PROMPTS.getOrDefault(type,
                "Você é um assistente de CRM. Responda em português brasileiro.");
    }
}
