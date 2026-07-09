package br.com.imperiosites.crm.infrastructure.pdf;

import br.com.imperiosites.crm.core.domain.entity.Company;
import br.com.imperiosites.crm.core.domain.entity.Person;
import br.com.imperiosites.crm.core.domain.entity.Proposal;
import com.itextpdf.html2pdf.HtmlConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

@Service
public class PdfGenerationService {

    private static final Logger log = LoggerFactory.getLogger(PdfGenerationService.class);

    private final ITemplateEngine templateEngine;

    @Value("${app.pdf.output-dir:./pdfs}")
    private String pdfOutputDir;

    @Value("${app.pdf.base-url:http://localhost:8080/pdfs}")
    private String pdfBaseUrl;

    public PdfGenerationService(ITemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public byte[] generateProposalPdf(Proposal proposal, Company company, Person person) {
        var context = new Context(new Locale("pt", "BR"));
        context.setVariable("proposal", proposal);
        context.setVariable("company", company);
        context.setVariable("person", person);
        context.setVariable("generatedAt", LocalDateTime.now());

        var html = templateEngine.process("proposals/proposal-template", context);

        try (var baos = new ByteArrayOutputStream()) {
            HtmlConverter.convertToPdf(html, baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate proposal PDF", e);
        }
    }

    public String savePdf(UUID proposalId, byte[] pdfContent) {
        try {
            var dir = Paths.get(pdfOutputDir);
            Files.createDirectories(dir);

            var filename = "proposal_%s_%s.pdf".formatted(
                    proposalId.toString().substring(0, 8),
                    DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()));
            var filePath = dir.resolve(filename);
            Files.write(filePath, pdfContent);

            var url = "%s/%s".formatted(pdfBaseUrl, filename);
            log.info("PDF saved: {}", url);
            return url;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save proposal PDF to disk", e);
        }
    }

    public byte[] generateAndSavePdf(Proposal proposal, Company company, Person person) {
        var pdf = generateProposalPdf(proposal, company, person);
        var url = savePdf(proposal.id(), pdf);
        return pdf;
    }
}
