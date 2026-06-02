# Warranty & Receipt Tracker

A production-style Java desktop application for managing product warranties, receipts, and purchase records. Keep track of what you bought, when warranties expire, and where your receipts are stored — all in one place.

![Dashboard Screenshot](docs/screenshots/dashboard.png)

> Screenshot placeholder — run the app and capture your dashboard for demo purposes.

## Features

- **Product Management** — Track name, brand, model, serial number, category, store, purchase date, warranty, price, notes, receipts, and product images
- **Warranty Status** — Automatic Active / Expiring Soon / Expired badges with configurable threshold
- **Dashboard** — Overview cards, category breakdown, recently added products, and upcoming expirations
- **Search & Filter** — Find products by name, brand, model, or serial; filter by category and status; sort by date or price
- **Product Detail** — Full info view with warranty timeline, receipt/image preview, and file actions
- **File Handling** — Safe copy of attachments and images with duplicate auto-rename
- **Reminders** — Dashboard warnings and optional startup popup for expiring warranties
- **Export** — CSV (OpenCSV) and PDF (PDFBox) reports with summary statistics
- **Settings** — Default currency, expiring threshold, theme (dark/light), auto-open exports
- **Logging** — SLF4J + Logback for operational visibility

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| UI | JavaFX 21 |
| Database | SQLite (JDBC) |
| Build | Maven |
| Logging | SLF4J + Logback |
| CSV Export | OpenCSV |
| PDF Export | Apache PDFBox |
| Testing | JUnit 5 |

## Why Built

Personal electronics and appliances come with warranties that are easy to forget. Receipts end up scattered across email, drawers, and cloud folders. This app provides a single, offline-first desktop tool to organize purchases, track warranty deadlines, and keep receipts accessible — without relying on cloud services or subscriptions.

## Installation

### Prerequisites

- **Java 21 JDK** (e.g., [Eclipse Temurin](https://adoptium.net/))
- **Apache Maven 3.9+**

Verify installation:

```bash
java -version
mvn -version
```

### Clone & Build

```bash
git clone <repository-url>
cd warranty-receipt-tracker
mvn compile
```

## How to Run

From the project root:

```bash
mvn javafx:run
```

The application creates a local SQLite database at `data/app.db` and stores attachments in `data/attachments/`, images in `data/images/`, and exports in `data/exports/`.

## Warranty Calculation

Warranty end date is calculated automatically:

```
Warranty End Date = Purchase Date + Warranty Months
```

Status is determined relative to today:

| Status | Condition |
|--------|-----------|
| **Active** | End date is more than N days away (default N = 30) |
| **Expiring Soon** | End date is within N days (configurable in Settings) |
| **Expired** | End date is in the past |

## Folder Structure

```
warranty-receipt-tracker/
├── src/main/java/com/ohmmycode/warrantytracker/
│   ├── app/           # Application entry point
│   ├── ui/            # JavaFX views and components
│   ├── model/         # Domain models
│   ├── repository/    # Database access layer
│   ├── service/       # Business logic
│   ├── util/          # Utilities
│   └── exception/     # Custom exceptions
├── src/main/resources/
│   ├── styles/app.css
│   └── logback.xml
├── src/test/java/     # JUnit 5 tests
├── data/
│   ├── attachments/   # Copied receipt files
│   ├── images/        # Copied product images
│   └── exports/       # CSV/PDF exports
├── pom.xml
└── README.md
```

## Database Schema

### products

| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Auto-increment ID |
| name | TEXT | Product name (required) |
| brand | TEXT | Brand |
| model | TEXT | Model |
| serial_number | TEXT | Serial number |
| category | TEXT | Product category |
| store | TEXT | Purchase store |
| purchase_date | TEXT | ISO date (required) |
| warranty_months | INTEGER | Warranty duration |
| warranty_end_date | TEXT | Calculated end date |
| price | REAL | Purchase price |
| currency | TEXT | Currency code |
| notes | TEXT | Additional notes |
| receipt_path | TEXT | Path to receipt file |
| image_path | TEXT | Path to product image |
| created_at | TEXT | Creation timestamp |
| updated_at | TEXT | Last update timestamp |

### activity_logs

| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Auto-increment ID |
| action | TEXT | Action type (CREATE, UPDATE, DELETE, EXPORT) |
| details | TEXT | Action details |
| created_at | TEXT | Timestamp |

### settings

| Column | Type | Description |
|--------|------|-------------|
| key | TEXT PK | Setting key |
| value | TEXT | Setting value |

## Testing

Run the full test suite:

```bash
mvn test
```

Tests cover warranty calculation, status logic, product validation, safe file naming, file copy operations, dashboard statistics, CSV export format, and repository CRUD — all using temporary databases and files.

## Future Improvements

- **OCR** — Extract product details from receipt photos automatically
- **Email Reminders** — Send warranty expiration notifications via email
- **System Tray** — Background reminders from the system tray
- **Cloud Sync** — Optional backup and sync across devices
- **Mobile Companion** — Scan receipts on mobile, sync to desktop
- **Barcode Scanner** — Quick product lookup via barcode
- **Warranty Parser** — Parse warranty terms from uploaded documents
- **Multi-Device Sync** — Real-time sync between desktop instances
- **Analytics** — Spending trends and warranty coverage reports

## License

This project is provided as-is for personal and educational use. See repository license file for details.
