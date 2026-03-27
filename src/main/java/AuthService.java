import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/**
 * AuthService handles OAuth 2.0 authentication with Salesforce.
 * Sends a POST request to the Salesforce token endpoint and retrieves
 * an access token for subsequent API calls.
 */
public class AuthService {

    private final String loginUrl;
    private final String clientId;
    private final String clientSecret;
    private final String username;
    private final String password;

    public AuthService(String loginUrl, String clientId, String clientSecret,
                       String username, String password) {
        this.loginUrl    = loginUrl;
        this.clientId    = clientId;
        this.clientSecret = clientSecret;
        this.username    = username;
        this.password    = password;
    }

    /**
     * Authenticates with Salesforce using the Username-Password OAuth flow.
     * Returns an AuthToken containing the access token and instance URL.
     */
    public AuthToken authenticate() throws IOException {
        String params = "grant_type=password"
                + "&client_id="     + URLEncoder.encode(clientId,     StandardCharsets.UTF_8)
                + "&client_secret=" + URLEncoder.encode(clientSecret,  StandardCharsets.UTF_8)
                + "&username="      + URLEncoder.encode(username,      StandardCharsets.UTF_8)
                + "&password="      + URLEncoder.encode(password,      StandardCharsets.UTF_8);

        URL url = new URL(loginUrl + "/services/oauth2/token");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        try (OutputStream os = conn.getOutputStream()) {
            os.write(params.getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();
        InputStream is = (status >= 200 && status < 300)
                ? conn.getInputStream()
                : conn.getErrorStream();

        String response = new String(is.readAllBytes(), StandardCharsets.UTF_8);

        if (status != 200) {
            throw new IOException("Authentication failed [HTTP " + status + "]: " + response);
        }

        JSONObject json = new JSONObject(response);
        String accessToken  = json.getString("access_token");
        String instanceUrl  = json.getString("instance_url");

        System.out.println("[AuthService] Authentication successful.");
        System.out.println("[AuthService] Instance URL: " + instanceUrl);

        return new AuthToken(accessToken, instanceUrl);
    }

    /**
     * Simple data class to hold the OAuth token and Salesforce instance URL.
     */
    public static class AuthToken {
        public final String accessToken;
        public final String instanceUrl;

        public AuthToken(String accessToken, String instanceUrl) {
            this.accessToken = accessToken;
            this.instanceUrl = instanceUrl;
        }
    }
}
