# Salesforce CRM Integration — Java REST API Client

A Java-based enterprise integration client that connects to the **Salesforce REST API** to perform full **CRUD operations** on CRM Lead records using **OAuth 2.0** authentication.

Built to demonstrate real-world enterprise API integration patterns — the same patterns used in Salesforce consulting and MuleSoft integration projects.

---

## What it does

| Operation | Description |
|-----------|-------------|
| **Authenticate** | OAuth 2.0 Username-Password flow to obtain access token |
| **Create** | POST a new Lead record to Salesforce |
| **Read** | GET a Lead by ID or query all Leads via SOQL |
| **Update** | PATCH an existing Lead's fields |
| **Delete** | DELETE a Lead record by ID |

---

## Project Structure

```
salesforce-crm-integration/
├── src/
│   ├── AuthService.java    ← OAuth 2.0 authentication layer
│   ├── ApiClient.java      ← HTTP communication with Salesforce REST API
│   ├── LeadModel.java      ← OOP model for CRM Lead records
│   └── Main.java           ← Entry point — runs full CRUD demo
├── pom.xml                 ← Maven build config
└── README.md
```

Each class has a single responsibility (SRP), keeping the architecture clean and extensible.

---

## Tech Stack

- **Language:** Java 17
- **Protocol:** HTTP (REST)
- **Auth:** OAuth 2.0 (Username-Password flow)
- **Data Format:** JSON
- **Build Tool:** Maven
- **API:** Salesforce REST API v57.0

---

## Setup & Running

### Prerequisites
- Java 17+
- Maven 3.8+
- Free [Salesforce Developer account](https://developer.salesforce.com)

### Step 1 — Get Salesforce credentials
1. Log in to your Salesforce Developer org
2. Go to **Setup → Apps → App Manager → New Connected App**
3. Enable OAuth, add `api` and `refresh_token` scopes
4. Copy your **Client ID** and **Client Secret**
5. Get your **Security Token** from Setup → My Personal Information → Reset Security Token

### Step 2 — Configure credentials
Open `src/Main.java` and replace the placeholders:

```java
private static final String CLIENT_ID     = "YOUR_CLIENT_ID";
private static final String CLIENT_SECRET = "YOUR_CLIENT_SECRET";
private static final String USERNAME      = "your@email.com";
private static final String PASSWORD      = "yourPasswordPlusSecurityToken";
```

### Step 3 — Build and run

```bash
# Build
mvn clean package

# Run
java -jar target/salesforce-crm-integration-1.0.0-jar-with-dependencies.jar
```

### Expected output

```
===== STEP 1: OAuth 2.0 Authentication =====
[AuthService] Authentication successful.
[AuthService] Instance URL: https://yourorg.salesforce.com

===== STEP 2: Create Lead =====
[ApiClient] Lead created successfully. ID: 00Q5g00000XXXXXX

===== STEP 3: Fetch Lead by ID =====
[ApiClient] Fetched lead: Lead { id='00Q5g00000XXXXXX', name='Lalatendu Biswal', ... }

===== STEP 4: List All Leads (SOQL) =====
[ApiClient] Fetched 3 lead(s).

===== STEP 5: Update Lead Status =====
[ApiClient] Lead updated successfully. ID: 00Q5g00000XXXXXX

===== STEP 6: Verify Update =====
Updated status: Working

===== STEP 7: Delete Lead =====
[ApiClient] Lead deleted successfully. ID: 00Q5g00000XXXXXX

===== COMPLETE: Full CRUD lifecycle executed successfully =====
```

---

## Key Concepts Demonstrated

- **OOP Design** — separate classes for Auth, API communication, and data modelling
- **REST API integration** — HTTP methods (GET, POST, PATCH, DELETE) with proper headers
- **OAuth 2.0** — token-based authentication with Salesforce identity server
- **JSON parsing** — request serialization and response deserialization
- **SOQL** — Salesforce Object Query Language for querying CRM records
- **Error handling** — HTTP status code handling and exception propagation
- **Maven** — dependency management and build automation

---

## Author

**Lalatendu Biswal**
B.Tech — Artificial Intelligence & Data Science, CGC University, Mohali
[GitHub](https://github.com/Lalatendu2004Biswal) | [LinkedIn](https://linkedin.com/in/lalatendu-biswal) | [LeetCode](https://leetcode.com)
