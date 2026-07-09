package br.com.imperiosites.crm.infrastructure.integration.siteanalyzer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.net.ssl.HttpsURLConnection;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.*;

@Component
public class SiteAnalyzerService {

    private static final Logger log = LoggerFactory.getLogger(SiteAnalyzerService.class);
    private static final int TIMEOUT_MS = 10_000;
    private static final List<String> CMS_PATTERNS = List.of(
            "wp-content", "wp-includes", "wordpress",
            "joomla", "drupal", "shopify", "magento",
            "wix-static", "squarespace",
            "ghost", "medium"
    );
    private static final Map<String, String> TECH_PATTERNS = Map.ofEntries(
            Map.entry("jquery", "jQuery"),
            Map.entry("react", "React"),
            Map.entry("vue", "Vue.js"),
            Map.entry("angular", "Angular"),
            Map.entry("nextjs", "Next.js"),
            Map.entry("nuxt", "Nuxt.js"),
            Map.entry("bootstrap", "Bootstrap"),
            Map.entry("tailwind", "Tailwind CSS"),
            Map.entry("fontawesome", "Font Awesome"),
            Map.entry("google-analytics", "Google Analytics"),
            Map.entry("gtag", "Google Analytics 4"),
            Map.entry("facebook-pixel", "Facebook Pixel"),
            Map.entry("hotjar", "Hotjar"),
            Map.entry("hubspot", "HubSpot"),
            Map.entry("laravel", "Laravel"),
            Map.entry("rails", "Ruby on Rails"),
            Map.entry("django", "Django"),
            Map.entry("asp.net", "ASP.NET"),
            Map.entry("flask", "Flask"),
            Map.entry("express", "Express.js")
    );

    private final ObjectMapper objectMapper;

    public SiteAnalyzerService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public SiteAnalysisResult analyze(String siteUrl) {
        String normalizedUrl = normalizeUrl(siteUrl);
        log.info("Analyzing site: {}", normalizedUrl);

        try {
            Document doc = Jsoup.connect(normalizedUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                               "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .timeout(TIMEOUT_MS)
                    .followRedirects(true)
                    .get();

            String pageTitle = extractTitle(doc);
            String metaDescription = extractMetaDescription(doc);
            boolean hasOgTags = hasOpenGraphTags(doc);
            String headingStructure = analyzeHeadings(doc);
            boolean sslValid = checkSsl(normalizedUrl);
            List<String> technologies = detectTechnologies(doc);
            String cmsDetected = detectCms(doc, normalizedUrl);
            String hostingDetected = detectHosting(normalizedUrl);
            boolean hasResponsiveMeta = hasResponsiveViewport(doc);
            long pageSizeBytes = doc.html().getBytes().length;
            int externalResourcesCount = countExternalResources(doc);

            BigDecimal visualScore = scoreVisual(doc, hasOgTags);
            BigDecimal performanceScore = scorePerformance(pageSizeBytes, externalResourcesCount);
            BigDecimal seoScore = scoreSeo(doc, pageTitle, metaDescription);
            BigDecimal accessibilityScore = scoreAccessibility(doc);
            BigDecimal responsivenessScore = scoreResponsiveness(hasResponsiveMeta);

            List<String> suggestions = generateSuggestions(
                    pageTitle, metaDescription, hasOgTags, sslValid,
                    hasResponsiveMeta, technologies, cmsDetected,
                    visualScore, performanceScore, seoScore,
                    accessibilityScore, responsivenessScore
            );

            Map<String, Object> rawData = new LinkedHashMap<>();
            rawData.put("title", pageTitle);
            rawData.put("metaDescription", metaDescription);
            rawData.put("hasOgTags", hasOgTags);
            rawData.put("headingStructure", headingStructure);
            rawData.put("technologies", technologies);
            rawData.put("cms", cmsDetected);
            rawData.put("hosting", hostingDetected);
            rawData.put("pageSizeBytes", pageSizeBytes);
            rawData.put("externalResources", externalResourcesCount);

            return new SiteAnalysisResult(
                    normalizedUrl, pageTitle, metaDescription, hasOgTags,
                    headingStructure, sslValid, technologies, cmsDetected,
                    hostingDetected, hasResponsiveMeta, pageSizeBytes,
                    externalResourcesCount, visualScore, performanceScore,
                    seoScore, accessibilityScore, responsivenessScore,
                    suggestions, rawData
            );

        } catch (IOException e) {
            log.error("Failed to analyze site {}: {}", normalizedUrl, e.getMessage());
            return createFallbackResult(normalizedUrl, e.getMessage());
        }
    }

    private String normalizeUrl(String url) {
        if (url == null || url.isBlank()) return url;
        url = url.trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        return url;
    }

    private String extractTitle(Document doc) {
        return doc.title();
    }

    private String extractMetaDescription(Document doc) {
        Element meta = doc.selectFirst("meta[name=description]");
        return meta != null ? meta.attr("content") : null;
    }

    private boolean hasOpenGraphTags(Document doc) {
        return !doc.select("meta[property^=og:]").isEmpty();
    }

    private String analyzeHeadings(Document doc) {
        Elements h1s = doc.select("h1");
        Elements h2s = doc.select("h2");
        Elements h3s = doc.select("h3");
        return "H1: %d, H2: %d, H3: %d".formatted(h1s.size(), h2s.size(), h3s.size());
    }

    private boolean checkSsl(String url) {
        try {
            if (!url.startsWith("https://")) return false;
            URL u = URI.create(url).toURL();
            HttpsURLConnection conn = (HttpsURLConnection) u.openConnection();
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setRequestMethod("HEAD");
            conn.connect();
            conn.disconnect();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private List<String> detectTechnologies(Document doc) {
        String html = doc.html().toLowerCase();
        List<String> found = new ArrayList<>();
        for (var entry : TECH_PATTERNS.entrySet()) {
            if (html.contains(entry.getKey())) {
                found.add(entry.getValue());
            }
        }
        return found;
    }

    private String detectCms(Document doc, String url) {
        String html = doc.html().toLowerCase();
        for (String cms : CMS_PATTERNS) {
            if (html.contains(cms)) {
                return switch (cms) {
                    case "wp-content", "wp-includes", "wordpress" -> "WordPress";
                    case "joomla" -> "Joomla";
                    case "drupal" -> "Drupal";
                    case "shopify" -> "Shopify";
                    case "magento" -> "Magento";
                    case "wix-static" -> "Wix";
                    case "squarespace" -> "Squarespace";
                    case "ghost" -> "Ghost";
                    case "medium" -> "Medium";
                    default -> cms;
                };
            }
        }
        Element generator = doc.selectFirst("meta[name=generator]");
        if (generator != null) {
            return generator.attr("content");
        }
        return null;
    }

    private String detectHosting(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            if (host == null) return null;
            String ip = java.net.InetAddress.getByName(host).getHostAddress();
            return "IP: " + ip;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean hasResponsiveViewport(Document doc) {
        Element viewport = doc.selectFirst("meta[name=viewport]");
        return viewport != null;
    }

    private int countExternalResources(Document doc) {
        return doc.select("link[rel=stylesheet], script[src], img[src]").size();
    }

    private BigDecimal scoreVisual(Document doc, boolean hasOgTags) {
        int score = 50;
        if (doc.title() != null && !doc.title().isBlank()) score += 10;
        if (hasOgTags) score += 15;
        if (!doc.select("img").isEmpty()) score += 10;
        if (!doc.select("nav, header, footer").isEmpty()) score += 15;
        return BigDecimal.valueOf(Math.min(score, 100));
    }

    private BigDecimal scorePerformance(long pageSizeBytes, int externalResources) {
        int score = 100;
        if (pageSizeBytes > 500_000) score -= 20;
        if (pageSizeBytes > 1_000_000) score -= 15;
        if (externalResources > 20) score -= 15;
        if (externalResources > 50) score -= 20;
        return BigDecimal.valueOf(Math.max(score, 0));
    }

    private BigDecimal scoreSeo(Document doc, String title, String metaDescription) {
        int score = 30;
        if (title != null && !title.isBlank()) {
            score += 20;
            if (title.length() >= 30 && title.length() <= 60) score += 10;
        }
        if (metaDescription != null && !metaDescription.isBlank()) {
            score += 20;
            if (metaDescription.length() >= 120 && metaDescription.length() <= 160) score += 10;
        }
        if (!doc.select("h1").isEmpty()) score += 10;
        return BigDecimal.valueOf(Math.min(score, 100));
    }

    private BigDecimal scoreAccessibility(Document doc) {
        int score = 40;
        if (!doc.select("img[alt]").isEmpty()) score += 15;
        if (!doc.select("[aria-label]").isEmpty()) score += 15;
        if (!doc.select("label").isEmpty()) score += 15;
        if (!doc.select("[role]").isEmpty()) score += 15;
        return BigDecimal.valueOf(Math.min(score, 100));
    }

    private BigDecimal scoreResponsiveness(boolean hasResponsiveMeta) {
        return hasResponsiveMeta ? BigDecimal.valueOf(80) : BigDecimal.valueOf(20);
    }

    private List<String> generateSuggestions(
            String title, String metaDescription, boolean hasOgTags, boolean sslValid,
            boolean hasResponsiveMeta, List<String> technologies, String cms,
            BigDecimal visualScore, BigDecimal performanceScore, BigDecimal seoScore,
            BigDecimal accessibilityScore, BigDecimal responsivenessScore) {
        List<String> suggestions = new ArrayList<>();

        if (title == null || title.isBlank()) {
            suggestions.add("Adicionar uma tag <title> relevante para SEO.");
        } else if (title.length() > 60) {
            suggestions.add("Reduzir o título da página para no máximo 60 caracteres.");
        } else if (title.length() < 30) {
            suggestions.add("Aumentar o título da página para pelo menos 30 caracteres.");
        }

        if (metaDescription == null || metaDescription.isBlank()) {
            suggestions.add("Adicionar meta description para melhorar o SEO.");
        } else if (metaDescription.length() > 160) {
            suggestions.add("Reduzir a meta description para no máximo 160 caracteres.");
        }

        if (!hasOgTags) {
            suggestions.add("Implementar Open Graph tags para melhor compartilhamento em redes sociais.");
        }

        if (!sslValid) {
            suggestions.add("Instalar certificado SSL válido (HTTPS) para segurança e SEO.");
        }

        if (!hasResponsiveMeta) {
            suggestions.add("Adicionar meta tag viewport para responsividade em dispositivos móveis.");
        }

        if (cms == null) {
            suggestions.add("Considere migrar para um CMS moderno como WordPress para facilitar a gestão de conteúdo.");
        }

        if (performanceScore.compareTo(BigDecimal.valueOf(50)) < 0) {
            suggestions.add("Otimizar o tamanho da página e reduzir o número de recursos externos para melhorar a performance.");
        }

        return suggestions;
    }

    private SiteAnalysisResult createFallbackResult(String url, String error) {
        Map<String, Object> raw = new LinkedHashMap<>();
        raw.put("error", error);

        return new SiteAnalysisResult(
                url, null, null, false, "No headings found",
                false, List.of(), null, null, false,
                0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO,
                List.of("Não foi possível acessar o site: " + error + ". Verifique se a URL está correta e o site está online."),
                raw
        );
    }
}
