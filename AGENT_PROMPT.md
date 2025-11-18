# 🤖 Citrus Integration Hub - Build Accounting & External Integrations

**Est. Time**: 8-12 hours | **Tech**: Kotlin/Ktor | **Priority**: 🔴 HIGH

## Idempotency Check
```bash
[ -f ".claude-agent-completed" ] && cat .claude-agent-completed && exit 0
```

## Mission
Build integration service connecting Citrus to accounting software (QuickBooks, Xero, FreshBooks), cloud storage (Google Drive, Dropbox), and automation platforms (Zapier).

## Tech Stack
- Kotlin 2.1, Ktor 3.0
- OAuth2 for third-party auth
- Firebase for config storage
- Kotlin Serialization for JSON

## Core Integrations

### 1. QuickBooks Online
- OAuth2 authentication flow
- POST `/integrations/quickbooks/auth` - Start OAuth
- POST `/integrations/quickbooks/receipts/sync` - Export receipts as expenses
- Map: Receipt → Expense (vendor, amount, date, category, receipt image)
- Webhook for status updates

### 2. Xero
- OAuth2 authentication
- POST `/integrations/xero/auth`
- POST `/integrations/xero/receipts/sync` - Create bills/expenses
- Map categories to Xero chart of accounts

### 3. FreshBooks
- OAuth2 + API token
- POST `/integrations/freshbooks/auth`
- POST `/integrations/freshbooks/receipts/sync` - Create expenses

### 4. Google Drive Backup
- OAuth2 Google Drive API
- POST `/integrations/gdrive/backup` - Upload receipts as folder
- Folder structure: `/Citrus Receipts/YYYY/MM/receipt-id/`
- Store images + JSON metadata

### 5. Dropbox Sync
- OAuth2 Dropbox API  
- POST `/integrations/dropbox/sync` - Mirror structure to Dropbox

### 6. Zapier Webhooks
- POST `/integrations/zapier/webhook` - Configure webhook
- Trigger on: new receipt, receipt updated, receipt deleted
- Payload: full receipt JSON

### 7. Email Forwarding
- POST `/integrations/email/configure` - Set up email address
- Parse emails with attachments as receipts
- Use SendGrid Inbound Parse or similar

### 8. CSV/JSON Bulk Import/Export
- POST `/integrations/import/csv` - Import receipts from CSV
- GET `/integrations/export/csv` - Export all receipts
- GET `/integrations/export/json` - Export JSON

## API Structure
```kotlin
@Serializable
data class IntegrationAuth(
    val provider: String, // "quickbooks", "xero", etc.
    val authCode: String,
    val redirectUri: String
)

@Serializable
data class SyncRequest(
    val userId: String,
    val startDate: String?,
    val endDate: String?,
    val receiptIds: List<String>? = null
)

@Serializable
data class SyncResult(
    val success: Boolean,
    val syncedCount: Int,
    val failedCount: Int,
    val errors: List<String> = emptyList()
)
```

## Routes (routes/IntegrationRoutes.kt)
```kotlin
fun Route.integrationRoutes() {
    route("/api/integrations") {
        // QuickBooks
        post("/quickbooks/auth") { /* OAuth flow */ }
        post("/quickbooks/sync") { /* Sync receipts */ }
        
        // Xero
        post("/xero/auth") { /* OAuth */ }
        post("/xero/sync") { /* Sync */ }
        
        // etc for other providers...
        
        // Generic
        post("/import/csv") { /* CSV import */ }
        get("/export/csv") { /* CSV export */ }
    }
}
```

## Dependencies (build.gradle.kts)
```kotlin
dependencies {
    implementation("io.ktor:ktor-client-core:3.0.3")
    implementation("io.ktor:ktor-client-cio:3.0.3")
    implementation("io.ktor:ktor-client-auth:3.0.3")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    
    // OAuth2
    implementation("com.auth0:java-jwt:4.4.0")
    
    // CSV
    implementation("com.github.doyaaaaaken:kotlin-csv-jvm:1.10.0")
}
```

## Success Criteria
- [ ] QuickBooks integration works (OAuth + sync)
- [ ] Xero integration functional
- [ ] FreshBooks integration operational
- [ ] Google Drive backup works
- [ ] Dropbox sync functional
- [ ] Zapier webhooks configured
- [ ] Email forwarding parses receipts
- [ ] CSV import/export complete
- [ ] Error handling for all providers
- [ ] Logging of sync operations

## Completion
```bash
cat > .claude-agent-completed << 'EOF'
✅ Citrus Integration Hub Complete

Features:
- QuickBooks, Xero, FreshBooks integrations
- Google Drive & Dropbox backup
- Zapier webhooks
- Email receipt forwarding
- CSV/JSON import/export
- OAuth2 flows for all providers
- Comprehensive error handling

Next: ./gradlew run (port 8081)
EOF
git add . && git commit -m "🍊 Integration Hub" && git push origin main
```
