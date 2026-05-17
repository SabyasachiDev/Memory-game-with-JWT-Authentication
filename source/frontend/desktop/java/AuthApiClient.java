import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuthApiClient {

    private final HttpClient httpClient;
    private final String baseUrl;

    public AuthApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    }

    public void register(String name, String email, String password) throws IOException, InterruptedException {
        post("/api/auth/register",
            "{\"name\":\"" + escapeJson(name) + "\","
                + "\"email\":\"" + escapeJson(email) + "\","
                + "\"password\":\"" + escapeJson(password) + "\"}");
    }

    public AuthSession login(String email, String password) throws IOException, InterruptedException {
        String responseBody = post("/api/auth/login",
            "{\"email\":\"" + escapeJson(email) + "\","
                + "\"password\":\"" + escapeJson(password) + "\"}");

        String token = requiredField(responseBody, "token");
        String name = requiredField(responseBody, "name");
        String normalizedEmail = requiredField(responseBody, "email");
        return new AuthSession(token, name, normalizedEmail);
    }

    public void verifyToken(String token) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/dashboard"))
            .timeout(Duration.ofSeconds(10))
            .header("Authorization", "Bearer " + token)
            .GET()
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IOException(readError(response.body(), response.statusCode()));
        }
    }

    private String post(String path, String jsonBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + path))
            .timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IOException(readError(response.body(), response.statusCode()));
        }
        return response.body();
    }

    private String readError(String body, int statusCode) {
        String error = extractField(body, "error");
        if (error != null && !error.isBlank()) {
            return error;
        }
        return "Request failed with status " + statusCode;
    }

    private String requiredField(String json, String fieldName) throws IOException {
        String value = extractField(json, fieldName);
        if (value == null) {
            throw new IOException("Missing '" + fieldName + "' in server response");
        }
        return value;
    }

    private String extractField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return null;
        }
        return matcher.group(1)
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
            .replace("\\n", "\n");
    }

    private String escapeJson(String value) {
        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n");
    }
}
