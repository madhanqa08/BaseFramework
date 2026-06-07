package com.appscrip.framework.api;
import com.appscrip.framework.config.ConfigManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PlaneIssueService
{

    private final HttpClient httpClient;
    private final String baseUrl;
    private final String apiToken;
    private final String workspaceSlug;
    private final String projectId;
    public PlaneIssueService()
    {

        this.httpClient = HttpClient.newHttpClient();
        this.baseUrl = ConfigManager.get("plane.base.url");
        this.apiToken = ConfigManager.get("plane.api.token");
        this.workspaceSlug = ConfigManager.get("plane.workspace.slug");
        this.projectId = ConfigManager.get("plane.project.id");
    }

    public void createIssue(
            String title,
            String description,
            String state,
            String priority,
            String imageUrl,
            String startDate,
            String targetDate) throws Exception
    {
        String stateId = getStateIdByName(state);
        String finalDescription =
                "<p>" + escapeJson(description) + "</p>";
        if (imageUrl != null && !imageUrl.isBlank()) {
            finalDescription =
                    finalDescription
                            + "<br><br>"
                            + "<b>Screenshot:</b><br>"
                            + "<img src=\""
                            + imageUrl
                            + "\" width=\"800\">";
        }
        priority = priority.trim().toLowerCase();

        String requestBody =
                "{"
                        + "\"name\":\"" + escapeJson(title) + "\","
                        + "\"description_html\":\""
                        + finalDescription
                        .replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "")
                        + "\","
                        + "\"priority\":\"" + priority + "\","
                        + "\"state\":\"" + stateId + "\","
                        + "\"start_date\":\"" + startDate + "\","
                        + "\"target_date\":\"" + targetDate + "\""
                        + "}";

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        baseUrl
                                                + "/api/v1/workspaces/"
                                                + workspaceSlug
                                                + "/projects/"
                                                + projectId
                                                + "/issues/"))
                        .header("Content-Type", "application/json")
                        .header("X-API-Key", apiToken)
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

        System.out.println("Plane Response Code : " + response.statusCode());
        System.out.println("Plane Response Body : " + response.body());

        if (response.statusCode() != 201) {

            throw new RuntimeException(
                    "Failed to create issue in Plane : "
                            + response.body());
        }

        System.out.println("Bug created successfully in Plane.");
    }

    private String getStateIdByName(String stateName) throws Exception {

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        baseUrl
                                                + "/api/v1/workspaces/"
                                                + workspaceSlug
                                                + "/projects/"
                                                + projectId
                                                + "/states/"))
                        .header("X-API-Key", apiToken)
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {

            throw new RuntimeException(
                    "Failed to fetch states : "
                            + response.body());
        }

        String responseBody = response.body();

        String searchText =
                "\"name\":\"" + stateName + "\"";

        int statePosition =
                responseBody.indexOf(searchText);

        if (statePosition == -1) {

            throw new RuntimeException(
                    "State not found : " + stateName);
        }

        int objectStart =
                responseBody.lastIndexOf("{", statePosition);

        int objectEnd =
                responseBody.indexOf("}", statePosition);

        String stateObject =
                responseBody.substring(
                        objectStart,
                        objectEnd);

        String idKey = "\"id\":\"";

        int idStart =
                stateObject.indexOf(idKey);

        if (idStart == -1) {

            throw new RuntimeException(
                    "Unable to find state id for : " + stateName);
        }

        idStart += idKey.length();

        int idEnd =
                stateObject.indexOf("\"", idStart);

        return stateObject.substring(
                idStart,
                idEnd);
    }

    private String escapeJson(String value)
    {
        if (value == null)
        {

            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}