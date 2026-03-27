import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * ApiClient handles all HTTP communication with the Salesforce REST API.
 * Supports CRUD operations on Lead records using JSON over HTTP.
 * Follows the Single Responsibility Principle — this class only handles API calls.
 */
public class ApiClient {

    private final String instanceUrl;
    private final String accessToken;
    private static final String API_VERSION = "v57.0";

    public ApiClient(String instanceUrl, String accessToken) {
        this.instanceUrl = instanceUrl;
        this.accessToken = accessToken;
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    /**
     * Creates a new Lead record in Salesforce.
     * Returns the new record's Salesforce ID.
     */
    public String createLead(LeadModel lead) throws IOException {
        String endpoint = instanceUrl + "/services/data/" + API_VERSION + "/sobjects/Lead/";
        String body     = lead.toJson().toString();

        JSONObject response = sendRequest("POST", endpoint, body);
        String newId = response.getString("id");

        System.out.println("[ApiClient] Lead created successfully. ID: " + newId);
        return newId;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /**
     * Fetches a single Lead record by its Salesforce ID.
     */
    public LeadModel getLeadById(String leadId) throws IOException {
        String endpoint = instanceUrl + "/services/data/" + API_VERSION
                        + "/sobjects/Lead/" + leadId
                        + "?fields=Id,FirstName,LastName,Company,Email,Phone,Status";

        JSONObject response = sendRequest("GET", endpoint, null);
        LeadModel lead = LeadModel.fromJson(response);

        System.out.println("[ApiClient] Fetched lead: " + lead);
        return lead;
    }

    /**
     * Queries all Leads using Salesforce Object Query Language (SOQL).
     * Returns up to 10 records.
     */
    public List<LeadModel> getAllLeads() throws IOException {
        String soql     = "SELECT+Id,FirstName,LastName,Company,Email,Status+FROM+Lead+LIMIT+10";
        String endpoint = instanceUrl + "/services/data/" + API_VERSION + "/query?q=" + soql;

        JSONObject response = sendRequest("GET", endpoint, null);
        JSONArray  records  = response.getJSONArray("records");

        List<LeadModel> leads = new ArrayList<>();
        for (int i = 0; i < records.length(); i++) {
            leads.add(LeadModel.fromJson(records.getJSONObject(i)));
        }

        System.out.println("[ApiClient] Fetched " + leads.size() + " lead(s).");
        return leads;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    /**
     * Updates an existing Lead record by its Salesforce ID.
     * Only fields present in the LeadModel will be updated (partial update / PATCH).
     */
    public void updateLead(String leadId, LeadModel updatedFields) throws IOException {
        String endpoint = instanceUrl + "/services/data/" + API_VERSION
                        + "/sobjects/Lead/" + leadId;
        String body     = updatedFields.toJson().toString();

        sendRequest("PATCH", endpoint, body);
        System.out.println("[ApiClient] Lead updated successfully. ID: " + leadId);
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    /**
     * Deletes a Lead record by its Salesforce ID.
     */
    public void deleteLead(String leadId) throws IOException {
        String endpoint = instanceUrl + "/services/data/" + API_VERSION
                        + "/sobjects/Lead/" + leadId;

        sendRequest("DELETE", endpoint, null);
        System.out.println("[ApiClient] Lead deleted successfully. ID: " + leadId);
    }

    // ── HTTP CORE ─────────────────────────────────────────────────────────────

    /**
     * Core HTTP method — sends an authenticated request to the Salesforce REST API.
     * Handles GET, POST, PATCH, DELETE over HTTP with JSON payloads.
     * Returns parsed JSON response (null for DELETE / no-content responses).
     */
    private JSONObject sendRequest(String method, String endpoint, String body) throws IOException {
        URL url = new URL(endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod(method.equals("PATCH") ? "POST" : method);
        if (method.equals("PATCH")) {
            conn.setRequestProperty("X-HTTP-Method-Override", "PATCH");
        }

        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestProperty("Content-Type",  "application/json");
        conn.setRequestProperty("Accept",        "application/json");

        if (body != null) {
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }

        int status = conn.getResponseCode();

        // DELETE and PATCH return 204 No Content on success
        if (status == 204) return new JSONObject();

        InputStream is = (status >= 200 && status < 300)
                ? conn.getInputStream()
                : conn.getErrorStream();

        String response = new String(is.readAllBytes(), StandardCharsets.UTF_8);

        if (status < 200 || status >= 300) {
            throw new IOException("[" + method + " " + endpoint + "] HTTP " + status + ": " + response);
        }

        return new JSONObject(response);
    }
}
