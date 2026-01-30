package pt.ipleiria.estg.dei.ei.dae.academics.ai;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@Startup
public class OllamaClient {

    private static final Logger LOGGER = Logger.getLogger(OllamaClient.class.getName());
    private static final String DEFAULT_MODEL = "llama3.2:1b";

    private String ollamaHost;
    private int ollamaPort;
    private HttpClient httpClient;

    @PostConstruct
    public void init() {
        ollamaHost = System.getenv("OLLAMA_HOST") != null ? System.getenv("OLLAMA_HOST") : "localhost";
        ollamaPort = System.getenv("OLLAMA_PORT") != null ? Integer.parseInt(System.getenv("OLLAMA_PORT")) : 11434;

        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        LOGGER.info("OllamaClient initialized with host:  " + ollamaHost + ":" + ollamaPort);
    }

    public String generateSummary(String pdfContent) {
        return generateSummary(pdfContent, DEFAULT_MODEL);
    }

    public String generateSummary(String pdfContent, String model) {
        try {
            String prompt = buildSummaryPrompt(pdfContent);

            JsonObject requestBody = Json.createObjectBuilder()
                    .add("model", model)
                    .add("prompt", prompt)
                    .add("stream", false)
                    .add("options", Json.createObjectBuilder()
                            .add("temperature", 0.3)
                            .add("num_predict", 500))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://" + ollamaHost + ":" + ollamaPort + "/api/generate"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofMinutes(5))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
                    JsonObject jsonResponse = reader.readObject();
                    return jsonResponse.getString("response", "").trim();
                }
            } else {
                LOGGER.warning("Ollama API returned status:  " + response.statusCode());
                return null;
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error generating summary with Ollama", e);
            return null;
        }
    }

    private String buildSummaryPrompt(String content) {
        return """
                Please create a concise and informative summary of the following academic/scientific document.
                The summary should:
                - Be between 150–250 words
                - Highlight the main points and conclusions
                - Be written in English
                - Maintain an academic and professional tone
                
                Document: 
                \"\"\"
                %s
                \"\"\"
                
                Summary:
                """.formatted(truncateContent(content, 4000));
    }

    private String truncateContent(String content, int maxLength) {
        if (content == null || content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }

    public boolean isAvailable() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://" + ollamaHost + ":" + ollamaPort + "/api/tags"))
                    .GET()
                    .timeout(Duration.ofSeconds(5))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;

        } catch (Exception e) {
            LOGGER.warning("Ollama service not available: " + e.getMessage());
            return false;
        }
    }

    /**
     * Generate AI insights from platform statistics.
     * Analyzes the provided statistics and returns actionable insights.
     * 
     * @param statsJson JSON string representation of platform statistics
     * @return AI-generated insights text, or null if generation fails
     */
    public String generateStatisticsInsights(String statsJson) {
        return generateStatisticsInsights(statsJson, DEFAULT_MODEL);
    }

    public String generateStatisticsInsights(String statsJson, String model) {
        try {
            String prompt = buildStatisticsPrompt(statsJson);

            JsonObject requestBody = Json.createObjectBuilder()
                    .add("model", model)
                    .add("prompt", prompt)
                    .add("stream", false)
                    .add("options", Json.createObjectBuilder()
                            .add("temperature", 0.4)
                            .add("num_predict", 600))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://" + ollamaHost + ":" + ollamaPort + "/api/generate"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofMinutes(3))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
                    JsonObject jsonResponse = reader.readObject();
                    return jsonResponse.getString("response", "").trim();
                }
            } else {
                LOGGER.warning("Ollama API returned status: " + response.statusCode());
                return null;
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error generating statistics insights with Ollama", e);
            return null;
        }
    }

    private String buildStatisticsPrompt(String statsJson) {
        return """
                You are an analytics assistant for an academic publication management platform.
                Analyze the following platform statistics and provide actionable insights.
                
                Your response should:
                - Be concise (200-300 words maximum)
                - Highlight key trends and patterns
                - Identify areas of concern or opportunity
                - Suggest 2-3 actionable recommendations
                - Use a professional but accessible tone
                - Focus on the most important metrics
                
                Platform Statistics:
                \"\"\"
                %s
                \"\"\"
                
                Provide your analysis:
                """.formatted(truncateContent(statsJson, 3000));
    }
}
