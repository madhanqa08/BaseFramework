package com.appscrip.framework.ai;
import com.appscrip.framework.config.ConfigManager;
import com.appscrip.framework.config.SecretReader;
import com.appscrip.framework.ocrextract.TesseractOCR;
import com.appscrip.framework.validators.OcrExtract;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
public class GroqDescriptionService
{
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile";
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String websiteName;
    private final String apiKey;
    public String ocr;
    public GroqDescriptionService(String websiteName)
    {
        this.websiteName = websiteName;
        this.apiKey = requireKey();
    }
    public String generateDescription(
                                      String module,
                                      String title,
                                      String expectedResult,
                                      String actualError,String path)
    {


        if(ConfigManager.getBoolean("test.ocr.run.tesseract"))
        {
            OcrExtract ocrExtract = new OcrExtract();
            String ocrText = TesseractOCR.extractText("reports/"+path);
            ocr = ocrExtract.prepareOCRText(ocrText);
        }
        String prompt = buildPrompt(module, title, expectedResult, actualError,ocr);

        try {
            String body = """
                    {
                      "model": "%s",
                      "messages": [
                        {"role": "system", "content": "You are a senior QA automation engineer."},
                        {"role": "user", "content": %s}
                      ],
                      "temperature": 0.2
                    }
                    """.formatted(MODEL, toJsonString(prompt));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GROQ_API_URL))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200)
            {
                throw new RuntimeException("Groq API failed: " + response.statusCode() + " - " + response.body());
            }
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");

            if (contentNode.isMissingNode() || contentNode.asText().isBlank()) {
                return websiteName + " || " + normalizeModule(module) + " || Description not generated || Expected result not generated";
            }

            return cleanup(contentNode.asText());

        } catch (Exception e) {
            throw new RuntimeException("Error calling Groq API", e);
        }
    }

    private String requireKey()
    {
        String key = SecretReader.get("GROQ_API_KEY");

        if (key == null || key.isBlank())
        {
            key = System.getenv("GROQ_API_KEY");
        }

        if (key == null || key.isBlank())
        {
            throw new IllegalStateException("GROQ_API_KEY is missing");
        }
        return key.trim();
    }

    private String buildPrompt(String module, String title,
            String expectedResult,
            String actualError,
            String ocrText)
    {

        return """
        You are a senior QA engineer.

        Analyze the failed test and generate ONE bug report based only on the visible issue.

        Output:
        Website || Module || Description || Expected Result

        Rules:
        - Website = %s
        - Module must be lowercase
        - Use simple end-user language and third-person style
        - Never mention technical errors, automation details, Selenium, exceptions, stack traces, locators, DOM, XPath, CSS selectors, or WebDriver
        - Describe only the visible UI or business issue
        - Keep Website || Module || Description within 255 characters
        - Expected Result has no length limit
        - Expected Result must start with:
          "Expected Result : The user should...",
          "Expected Result : The page should...",
          or
          "Expected Result : The system should..."
        - OCR text is optional and may be empty
        - OCR text is only a reference and must NOT be treated as the main source
        - Prefer Test Title, Expected Result, and Failure Log over OCR text
        - Use OCR text only when it clearly matches the failure context
        - Ignore unrelated or suspicious OCR text
        - Output one line only
        - No markdown or bullets

        Module:
        %s

        Test Title:
        %s

        Expected Result:
        %s

        Failure Log:
        %s

        OCR Text:
        %s
        """.formatted(
                websiteName,
                module,
                title,
                expectedResult,
                actualError,
                ocrText
        );
    }

    private String toJsonString(String text) throws IOException
    {
        return objectMapper.writeValueAsString(text);
    }

    private String normalizeModule(String module)
    {
        if (module == null) return "";
        return module.trim().toLowerCase().replace(" ", "").replace("-", "").replace("_", "");
    }

    private String cleanup(String text) {
        return text.replace("\n", " ").replace("\r", " ").trim();
    }
}