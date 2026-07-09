package br.com.imperiosites.crm.infrastructure.ai;

import br.com.imperiosites.crm.infrastructure.integration.siteanalyzer.SiteAnalysisResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class CommercialIntelligenceService {

    private static final Logger log = LoggerFactory.getLogger(CommercialIntelligenceService.class);

    private final ChatClient.Builder chatClientBuilder;
    private final ObjectMapper objectMapper;

    public CommercialIntelligenceService(ChatClient.Builder chatClientBuilder, ObjectMapper objectMapper) {
        this.chatClientBuilder = chatClientBuilder;
        this.objectMapper = objectMapper;
    }

    public String generateProposal(SiteAnalysisResult result) {
        String analysisJson = toJson(result);
        if (analysisJson == null) {
            return "Erro ao gerar proposta: não foi possível processar os dados da análise.";
        }

        String systemPrompt = """
                Você é um especialista em inteligência comercial e consultor de transformação digital da Império Sites.
                Sua função é analisar sites e gerar propostas comerciais profissionais em português brasileiro.

                Com base nos dados técnicos fornecidos, você deve gerar uma proposta comercial completa contendo:

                1. **Resumo Executivo**: Uma visão geral profissional do estado atual do site analisado.
                2. **Análise por Categoria**:
                   - Design e Experiência Visual (nota de 0-100)
                   - Performance e Velocidade (nota de 0-100)
                   - SEO e Otimização para Buscas (nota de 0-100)
                   - Acessibilidade (nota de 0-100)
                   - Responsividade e Mobile (nota de 0-100)
                3. **Tecnologias Detectadas**: Liste as tecnologias encontradas no site.
                4. **Sugestões de Melhoria**: Recomendações práticas e priorizadas.
                5. **Estimativa de Investimento**: Faixa de valores para modernização do site.
                6. **Oportunidades de Upsell**: Sugira serviços complementares da Império Sites.
                7. **Próximos Passos**: Call-to-action claro para agendar uma reunião.

                Seja persuasivo mas profissional. Use linguagem técnica acessível.
                Destaque os pontos fortes e as oportunidades de melhoria.
                """;

        String userMessage = """
                Analise o site abaixo e gere uma proposta comercial completa em português brasileiro:

                %s

                Formate a resposta de forma clara e bem estruturada, utilizando seções com títulos em negrito.
                """.formatted(analysisJson);

        ChatClient chatClient = chatClientBuilder.build();

        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .call()
                .content();

        log.info("Commercial proposal generated for site: {}", result.url());

        return response;
    }

    private String toJson(SiteAnalysisResult result) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize analysis result to JSON", e);
            return null;
        }
    }
}
