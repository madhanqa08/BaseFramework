package com.appscrip.framework.ai;
import com.appscrip.framework.config.SecretReader;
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
    public GroqDescriptionService(String websiteName)
    {
        this.websiteName = websiteName;
        this.apiKey = requireKey();
    }
    public String generateDescription(String testCaseId,
                                      String module,
                                      String title,
                                      String expectedResult,
                                      String priority,
                                      String label,
                                      String actualError)
    {
        String prompt = buildPrompt(testCaseId, module, title, expectedResult, priority, label, actualError);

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

    private String buildPrompt(String testCaseId,
                               String module,
                               String title,
                               String expectedResult,
                               String priority,
                               String label,
                               String actualError) {
        return """
                You are a senior QA automation engineer.

                Analyze the failed automation test case and actual console error.

                Generate ONE accurate bug report based ONLY on the real visible issue.

                Output format:
                Website || Module || Description || Expected Result

                Important Requirement:
                - The output format was previously:
                  Website || Module || Description
                - Now the format is changed to:
                  Website || Module || Description || Expected Result
                - The 255 character limit applies ONLY to:
                  Website || Module || Description
                - Expected Result does NOT have a character limit and can be longer if required
                - Expected Result is separated after:
                  ||
                - Expected Result MUST always start with:
                  "Expected Result : "

                Example:
                Marche Centrale || sign up || The Sign Up button is enabled when the Terms and Conditions checkbox is unchecked. || Expected Result : The system should keep the Sign Up button disabled when the Terms and Conditions checkbox is unchecked.

                Rules:
                - Website must be: %s
                - Module should be lowercase
                - Description must be strict third-person format
                - Expected Result must also be strict third-person format
                - Description and Expected Result must sound like real manual tester bug report statements
                - Use simple business/user language only
                - Never mention technical terms or automation terms
                - Never mention stale element, timeout, exception, locator, selenium, stack trace, reference error, click intercepted, DOM, xpath, CSS selector, or webdriver
                - Never use phrases like:
                  "when attempting"
                  "during the process"
                  "does not respond properly"
                  "preventing the user"
                - Never mention automation execution details
                - Describe only visible UI or business issue
                - Keep Description short, direct, natural, and professional
                - Description must stay within the 255 character limit together with:
                  Website || Module || Description
                - Expected Result can be longer and has no strict limit
                - Expected Result must strongly describe what should happen from end-user perspective
                - Expected Result must start exactly with:
                  "Expected Result : "
                - After "Expected Result : " the sentence must begin with:
                  "The user should be able to"
                  or
                  "The page should"
                  or
                  "The system should"
                - Do not mention Test Case ID
                - Do not add markdown or bullets
                - Output must contain ONLY one line

                Test Case ID:
                %s

                Module:
                %s

                Test Title:
                %s

                Expected Result:
                %s

                Priority:
                %s

                Label:
                %s

                Actual Failure Log:
                %s
                """.formatted(
                websiteName,
                testCaseId,
                module,
                title,
                expectedResult,
                priority,
                label,
                actualError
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