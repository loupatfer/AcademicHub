package pt.ipleiria.estg.dei.ei.dae.academics.ai;

import jakarta.ejb.Stateless;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class PDFTextExtractor {

    private static final Logger LOGGER = Logger.getLogger(PDFTextExtractor.class.getName());
    private static final int MAX_PAGES = 10; // Limitar páginas para não sobrecarregar o LLM

    public String extractText(String filePath) throws IOException {
        File file = new File(filePath);

        if (!file.exists()) {
            throw new IOException("File not found: " + filePath);
        }

        try (PDDocument document = Loader. loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();

            int totalPages = document.getNumberOfPages();
            int pagesToExtract = Math.min(totalPages, MAX_PAGES);

            stripper.setStartPage(1);
            stripper.setEndPage(pagesToExtract);

            String text = stripper.getText(document);

            LOGGER.info("Extracted text from " + pagesToExtract + " pages of " + filePath);

            return cleanText(text);

        } catch (Exception e) {
            LOGGER.log(Level. SEVERE, "Error extracting text from PDF:  " + filePath, e);
            throw new IOException("Failed to extract text from PDF", e);
        }
    }

    private String cleanText(String text) {
        if (text == null) return "";

        // Remover múltiplas linhas em branco
        text = text.replaceAll("\\n{3,}", "\n\n");
        // Remover espaços múltiplos
        text = text.replaceAll(" {2,}", " ");
        // Trim
        return text.trim();
    }
}
