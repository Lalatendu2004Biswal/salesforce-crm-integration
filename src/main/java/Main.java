import java.util.List;

/**
 * Main entry point for the Salesforce CRM Integration project.
 *
 * Demonstrates a full CRUD lifecycle against the Salesforce REST API:
 *   1. Authenticate via OAuth 2.0
 *   2. Create a new Lead record
 *   3. Fetch the Lead by ID
 *   4. List all Leads (SOQL query)
 *   5. Update the Lead's status
 *   6. Delete the Lead
 *
 * Replace the placeholder credentials below with your
 * Salesforce Developer org credentials before running.
 */
public class Main {

    // ── Salesforce credentials ─────────────────────────────────────────────
    // Get these from: Setup → Apps → App Manager → New Connected App
    private static final String LOGIN_URL     = "https://login.salesforce.com";
    private static final String CLIENT_ID     = "YOUR_CLIENT_ID";
    private static final String CLIENT_SECRET = "YOUR_CLIENT_SECRET";
    private static final String USERNAME      = "your@email.com";
    private static final String PASSWORD      = "yourPasswordPlusSecurityToken";
    // ──────────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        try {
            // ── Step 1: Authenticate ───────────────────────────────────────
            System.out.println("\n===== STEP 1: OAuth 2.0 Authentication =====");
            AuthService authService = new AuthService(
                LOGIN_URL, CLIENT_ID, CLIENT_SECRET, USERNAME, PASSWORD
            );
            AuthService.AuthToken token = authService.authenticate();

            // ── Step 2: Initialise API client ──────────────────────────────
            ApiClient apiClient = new ApiClient(token.instanceUrl, token.accessToken);

            // ── Step 3: Create a Lead ──────────────────────────────────────
            System.out.println("\n===== STEP 2: Create Lead =====");
            LeadModel newLead = new LeadModel(
                "Lalatendu", "Biswal",
                "CGC University",
                "lalatendu118@gmail.com",
                "+91-7888945981",
                "Open"
            );
            String leadId = apiClient.createLead(newLead);

            // ── Step 4: Fetch the Lead by ID ───────────────────────────────
            System.out.println("\n===== STEP 3: Fetch Lead by ID =====");
            LeadModel fetched = apiClient.getLeadById(leadId);
            System.out.println("Retrieved: " + fetched);

            // ── Step 5: List all Leads ─────────────────────────────────────
            System.out.println("\n===== STEP 4: List All Leads (SOQL) =====");
            List<LeadModel> allLeads = apiClient.getAllLeads();
            allLeads.forEach(lead -> System.out.println("  → " + lead));

            // ── Step 6: Update the Lead ────────────────────────────────────
            System.out.println("\n===== STEP 5: Update Lead Status =====");
            LeadModel updatePayload = new LeadModel();
            updatePayload.setStatus("Working");
            apiClient.updateLead(leadId, updatePayload);

            // ── Step 7: Verify update ──────────────────────────────────────
            System.out.println("\n===== STEP 6: Verify Update =====");
            LeadModel updated = apiClient.getLeadById(leadId);
            System.out.println("Updated status: " + updated.getStatus());

            // ── Step 8: Delete the Lead ────────────────────────────────────
            System.out.println("\n===== STEP 7: Delete Lead =====");
            apiClient.deleteLead(leadId);

            System.out.println("\n===== COMPLETE: Full CRUD lifecycle executed successfully =====");

        } catch (Exception e) {
            System.err.println("[ERROR] " + e.getMessage());
            e.printStackTrace();
        }
    }
}
