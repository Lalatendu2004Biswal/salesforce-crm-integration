import org.json.JSONObject;

/**
 * LeadModel is an OOP representation of a Salesforce Lead CRM record.
 * Encapsulates all Lead fields and provides serialization to/from JSON.
 * Follows the Single Responsibility Principle — this class only models data.
 */
public class LeadModel {

    private String id;           // Salesforce record ID (set after creation)
    private String firstName;
    private String lastName;
    private String company;
    private String email;
    private String phone;
    private String status;       // e.g. Open, Working, Closed

    // ── Constructors ──────────────────────────────────────────────────────────

    public LeadModel() {}

    public LeadModel(String firstName, String lastName, String company,
                     String email, String phone, String status) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.company   = company;
        this.email     = email;
        this.phone     = phone;
        this.status    = status;
    }

    // ── Serialization ─────────────────────────────────────────────────────────

    /**
     * Converts this LeadModel into a JSON payload for Salesforce REST API requests.
     */
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        if (firstName != null) json.put("FirstName", firstName);
        if (lastName  != null) json.put("LastName",  lastName);
        if (company   != null) json.put("Company",   company);
        if (email     != null) json.put("Email",      email);
        if (phone     != null) json.put("Phone",      phone);
        if (status    != null) json.put("Status",     status);
        return json;
    }

    /**
     * Constructs a LeadModel from a Salesforce API JSON response.
     */
    public static LeadModel fromJson(JSONObject json) {
        LeadModel lead = new LeadModel();
        lead.id        = json.optString("Id",        null);
        lead.firstName = json.optString("FirstName", null);
        lead.lastName  = json.optString("LastName",  null);
        lead.company   = json.optString("Company",   null);
        lead.email     = json.optString("Email",     null);
        lead.phone     = json.optString("Phone",     null);
        lead.status    = json.optString("Status",    null);
        return lead;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getId()        { return id; }
    public void   setId(String id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void   setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName()  { return lastName; }
    public void   setLastName(String lastName)   { this.lastName = lastName; }

    public String getCompany()   { return company; }
    public void   setCompany(String company)     { this.company = company; }

    public String getEmail()     { return email; }
    public void   setEmail(String email)         { this.email = email; }

    public String getPhone()     { return phone; }
    public void   setPhone(String phone)         { this.phone = phone; }

    public String getStatus()    { return status; }
    public void   setStatus(String status)       { this.status = status; }

    // ── Display ───────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format(
            "Lead { id='%s', name='%s %s', company='%s', email='%s', phone='%s', status='%s' }",
            id, firstName, lastName, company, email, phone, status
        );
    }
}
