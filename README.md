# 🍊 Citrus Integration Hub

Enterprise integration service connecting Citrus to accounting software, cloud storage, and automation platforms.

## Features

### Accounting Integrations
- **QuickBooks Online** - OAuth2 + expense sync
- **Xero** - OAuth2 + bills/expenses sync
- **FreshBooks** - OAuth2 + expense tracking

### Cloud Storage
- **Google Drive** - Automated receipt backup with folder structure
- **Dropbox** - Receipt sync and backup

### Automation & Tools
- **Zapier Webhooks** - Real-time receipt event triggers
- **Email Forwarding** - Parse receipts from email attachments
- **CSV/JSON Import/Export** - Bulk data operations

## Quick Start

### Build & Run

```bash
./gradlew run
```

Server starts on port **8081** (http://localhost:8081)

### Health Check

```bash
curl http://localhost:8081/health
```

## API Endpoints

### QuickBooks

**Authenticate**
```bash
POST /api/integrations/quickbooks/auth
Content-Type: application/json

{
  "provider": "quickbooks",
  "authCode": "YOUR_AUTH_CODE",
  "redirectUri": "https://yourapp.com/callback"
}
```

**Sync Receipts**
```bash
POST /api/integrations/quickbooks/sync
Authorization: Bearer YOUR_ACCESS_TOKEN
Content-Type: application/json

{
  "userId": "user123",
  "startDate": "2024-01-01",
  "endDate": "2024-01-31"
}
```

### Xero

**Authenticate**
```bash
POST /api/integrations/xero/auth
```

**Sync Receipts**
```bash
POST /api/integrations/xero/sync
Authorization: Bearer YOUR_ACCESS_TOKEN
```

### FreshBooks

**Authenticate**
```bash
POST /api/integrations/freshbooks/auth
```

**Sync Receipts**
```bash
POST /api/integrations/freshbooks/sync
Authorization: Bearer YOUR_ACCESS_TOKEN
```

### Google Drive Backup

**Authenticate**
```bash
POST /api/integrations/gdrive/auth
```

**Backup Receipts**
```bash
POST /api/integrations/gdrive/backup
Authorization: Bearer YOUR_ACCESS_TOKEN

{
  "userId": "user123"
}
```

### Dropbox Sync

**Authenticate**
```bash
POST /api/integrations/dropbox/auth
```

**Sync Receipts**
```bash
POST /api/integrations/dropbox/sync
Authorization: Bearer YOUR_ACCESS_TOKEN
```

### Zapier Webhooks

**Configure Webhook**
```bash
POST /api/integrations/zapier/webhook
Content-Type: application/json

{
  "userId": "user123",
  "webhookUrl": "https://hooks.zapier.com/YOUR_WEBHOOK",
  "events": ["receipt.created", "receipt.updated", "receipt.deleted"],
  "secret": "optional_secret"
}
```

**Get Webhook Config**
```bash
GET /api/integrations/zapier/webhook/{userId}
```

**Remove Webhook**
```bash
DELETE /api/integrations/zapier/webhook/{userId}
```

### Email Forwarding

**Configure Email**
```bash
POST /api/integrations/email/configure
Content-Type: application/json

{
  "userId": "user123",
  "emailAddress": "",
  "forwardingEnabled": true
}
```

**Get Email Config**
```bash
GET /api/integrations/email/config/{userId}
```

**Disable Forwarding**
```bash
POST /api/integrations/email/disable/{userId}
```

### Import/Export

**Import CSV**
```bash
POST /api/integrations/import/csv?userId=user123
Content-Type: text/csv

ID,User ID,Vendor,Amount,Currency,Date,Category,Description,Image URL
receipt_001,user123,Starbucks,12.50,USD,2024-01-15,Meals,Coffee,
```

**Import JSON**
```bash
POST /api/integrations/import/json?userId=user123
Content-Type: application/json

[
  {
    "id": "receipt_001",
    "userId": "user123",
    "vendor": "Starbucks",
    "amount": 12.50,
    "date": "2024-01-15",
    "category": "Meals"
  }
]
```

**Export CSV**
```bash
GET /api/integrations/export/csv?userId=user123&startDate=2024-01-01&endDate=2024-01-31
```

**Export JSON**
```bash
GET /api/integrations/export/json?userId=user123
```

## Tech Stack

- **Kotlin 2.1** - Modern JVM language
- **Ktor 3.0** - Lightweight web framework
- **Kotlin Serialization** - JSON handling
- **OAuth2** - Third-party authentication
- **Logback** - Comprehensive logging

## Project Structure

```
src/main/kotlin/com/citrus/
├── Application.kt          # Main application entry point
├── models/
│   └── Models.kt          # Data models
├── services/
│   ├── QuickBooksService.kt
│   ├── XeroService.kt
│   ├── FreshBooksService.kt
│   ├── GoogleDriveService.kt
│   ├── DropboxService.kt
│   ├── ZapierService.kt
│   ├── EmailService.kt
│   └── ExportService.kt
├── routes/
│   └── IntegrationRoutes.kt
└── plugins/
    ├── Serialization.kt
    ├── HTTP.kt
    ├── Monitoring.kt
    └── Routing.kt
```

## Configuration

Set environment variables or update service constants:

```kotlin
// QuickBooks
QUICKBOOKS_CLIENT_ID
QUICKBOOKS_CLIENT_SECRET

// Xero
XERO_CLIENT_ID
XERO_CLIENT_SECRET

// FreshBooks
FRESHBOOKS_CLIENT_ID
FRESHBOOKS_CLIENT_SECRET

// Google Drive
GOOGLE_CLIENT_ID
GOOGLE_CLIENT_SECRET

// Dropbox
DROPBOX_CLIENT_ID
DROPBOX_CLIENT_SECRET
```

## Development

### Build
```bash
./gradlew build
```

### Run Tests
```bash
./gradlew test
```

### Run Application
```bash
./gradlew run
```

## Logging

Logs are written to:
- **Console**: Real-time output
- **File**: `logs/citrus-integration-hub.log`
- **Rolling**: 30-day retention

## License

Part of Citrus Enterprise Platform
