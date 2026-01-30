package pt.ipleiria.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.Asynchronous;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.academics.ai.OllamaClient;
import pt.ipleiria.estg.dei.ei.dae.academics.ai.PDFTextExtractor;
import pt.ipleiria.estg.dei.ei.dae.academics.entities.Publication;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class SummaryAIBean {

    private static final Logger LOGGER = Logger.getLogger(SummaryAIBean.class.getName());

    @PersistenceContext
    private EntityManager entityManager;

    @EJB
    private OllamaClient ollamaClient;

    @EJB
    private PDFTextExtractor pdfTextExtractor;

    @EJB
    private PublicationLogBean publicationLogBean;

    @EJB
    private PublicationBean publicationBean;

    public String generateSummary(Long publicationId) throws MyEntityNotFoundException, IOException {
        Publication publication = entityManager.find(Publication.class, publicationId);

        if (publication == null) {
            throw new MyEntityNotFoundException("Publication " + publicationId + " not found");
        }

        String filePath = publication.getFilepath();

        // Checks if it is PDF
        if (!publication.getFilename().toLowerCase().endsWith(".pdf")) {
            throw new IOException("Only PDF files are supported for AI summary generation");
        }

        // Extracts text from pdf
        String pdfContent = pdfTextExtractor.extractText(filePath);

        if (pdfContent == null || pdfContent.trim().isEmpty()) {
            throw new IOException("Could not extract text from PDF");
        }
        LOGGER.log(Level.SEVERE, pdfContent);

        // Make summary with Ollama
        String summary = ollamaClient.generateSummary(pdfContent);

        if (summary != null && !summary.isEmpty()) {
            publication.setSummaryAI(summary);
            entityManager.merge(publication);
            LOGGER.info("AI Summary generated for publication " + publicationId);
        }

        return summary;
    }
    public Publication updateSummary(Long publicationId, String newSummary, String username) throws MyEntityNotFoundException {
        Publication publication = publicationBean.find(publicationId);

        publication.setSummaryAI(newSummary);

        // Log da ação
        try {
            publicationLogBean.logAction(
                    username,
                    "AI_SUMMARY_EDITED",
                    publicationId,
                    "AI summary was manually edited"
            );
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to log summary edit", e);
        }

        return publication;
    }


    @Asynchronous
    public void generateSummaryAsync(Long publicationId, String username) {
        try {
            String summary = generateSummary(publicationId);

            if (summary != null) {
                publicationLogBean.logAction(
                        username,
                        "AI_SUMMARY_GENERATED",
                        publicationId,
                        "AI summary generated successfully"
                );
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to generate AI summary for publication " + publicationId, e);
        }
    }

    public boolean isAIServiceAvailable() {
        return ollamaClient.isAvailable();
    }
}
