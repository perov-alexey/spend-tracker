# Spend Tracker Application

A Spring Boot web application for parsing and analyzing shop receipts. Upload receipts, parse them using an external service, store the data in PostgreSQL, and generate detailed spending reports.

## Features

- **Receipt Upload & Parsing**: Upload receipt images to be parsed by an external service
- **Data Storage**: Automatically stores parsed receipt data in PostgreSQL database
- **Receipt Management**: View, edit and delete receipts, and see the original receipt image
- **Validation**: Receipts with missing or suspicious data are marked as invalid so you can review and fix them; unusually high totals are flagged
- **Spending Reports**: Generate comprehensive reports including:
  - Spending by category
  - Spending by shop
  - Daily spending trends
  - Overall statistics and summaries
- **Simple UI**: Clean and intuitive web interface for easy navigation

## Project Structure

```
spend-tracker/
├── src/
│   ├── main/
│   │   ├── java/io/github/perovalexey/spendtracker/
│   │   │   ├── Main.java                 # Spring Boot Application
│   │   │   ├── client/
│   │   │   │   └── ReceiptParserClient.java # Calls the external parsing service
│   │   │   ├── config/
│   │   │   │   └── WebClientConfig.java  # WebClient configuration
│   │   │   ├── controller/
│   │   │   │   ├── PageController.java   # UI page routing
│   │   │   │   ├── ReceiptController.java # Receipt API endpoints
│   │   │   │   └── ReportController.java  # Report API endpoints
│   │   │   ├── dto/
│   │   │   │   ├── ReceiptDataDTO.java   # Response from the parsing service
│   │   │   │   └── UpdateReceiptDTO.java # Request body for editing a receipt
│   │   │   ├── entity/
│   │   │   │   ├── Category.java         # Category enum
│   │   │   │   ├── Receipt.java          # Receipt entity
│   │   │   │   └── ValidationStatus.java # VALID / INVALID
│   │   │   ├── repository/
│   │   │   │   └── ReceiptRepository.java # Receipt data access
│   │   │   └── service/
│   │   │       ├── ReceiptService.java   # Upload, storage, validation, editing
│   │   │       └── ReportService.java    # Report generation logic
│   │   └── resources/
│   │       ├── application.properties    # Application configuration
│   │       └── templates/
│   │           ├── layout.html           # Shared page layout
│   │           ├── index.html            # Home page
│   │           ├── upload.html           # Upload receipt page
│   │           ├── receipts.html         # View receipts page
│   │           ├── edit_receipt.html     # Edit receipt page
│   │           └── reports.html          # Reports page
│   └── test/
│       └── java/io/github/perovalexey/spendtracker/
│           └── service/
│               └── ReceiptServiceTest.java # ReceiptService unit tests
├── .env.example                          # Template for local configuration
├── pom.xml                               # Maven dependencies
├── docker-compose.yml                    # PostgreSQL Docker setup
└── README.md                             # This file
```

## Requirements

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- A receipt parsing service running at the URL set in `RECEIPT_PARSER_URL`

## Installation & Setup

### 1. Configure Environment and Start PostgreSQL Database

Copy `.env.example` to `.env` and fill in your values. `.env` is ignored by git and is read by both Docker Compose and the application.

| Variable | Description |
|---|---|
| `POSTGRES_HOST` | Database host |
| `POSTGRES_PORT` | Database port |
| `POSTGRES_DB` | Database name |
| `POSTGRES_USER` | Database user |
| `POSTGRES_PASSWORD` | Database password |
| `RECEIPT_PARSER_URL` | URL of the receipt parsing service |
| `RECEIPT_STORAGE_PATH` | Directory where uploaded receipt images are stored |

The application imports `.env` as a `.properties` file, so don't wrap values in quotes, and use forward slashes in Windows paths (`D:/receipts/`) or escape backslashes (`D:\\receipts\\`). Real environment variables with the same names take precedence over `.env`.

Then start the database:

```bash
docker-compose up -d
```

This will start PostgreSQL with the database, user and password from `.env`. These values are applied only when the database volume is first created. To change them later, update the role manually or recreate the volume (`docker-compose down -v` deletes all data).

### 2. Build the Application

```bash
mvn clean install
```

### 3. Configure External Service

Set `RECEIPT_PARSER_URL` in `.env` to point to your receipt parsing service:

```properties
RECEIPT_PARSER_URL=http://localhost:8090/parse-receipt
```

The external service should accept a `multipart/form-data` POST request with the receipt image in a part named `file`, and return JSON in the following format:

```json
{
  "shop_name": "Store Name",
  "date": "2024-01-15",
  "time": "14:30",
  "category": "FOOD_GROCERIES",
  "total": "45.75"
}
```

- All values are strings. `date` uses `YYYY-MM-DD`, `time` uses `HH:mm`, and `category` must be one of the [categories](#categories).
- Any field may be `null` if the service can't read it. The receipt is still saved, but marked as invalid (see [Validation](#validation)).

### 4. Run the Application

```bash
mvn spring-boot:run
```

Or build and run the JAR:

```bash
mvn package
java -jar target/spend-tracker-1.0-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## Running Tests

```bash
mvn test
```

The unit tests use JUnit 5 and Mockito. They don't need the database, the parsing service or a `.env` file.

## API Endpoints

### Receipt Management

- **Upload Receipts**
  - POST `/api/receipts/upload` (`multipart/form-data`, one or more images in the `receiptFiles` field)
  - Returns the stored receipt, or a list of receipts when several files are uploaded

- **Get All Receipts**
  - GET `/api/receipts?page=0&size=10`
  - Returns paginated list of receipts

- **Get Receipt by ID**
  - GET `/api/receipts/{id}`
  - Returns the receipt with both parsed and raw (as returned by the parsing service) values

- **Get Receipt Image**
  - GET `/api/receipts/{id}/image`
  - Returns the original uploaded image

- **Update Receipt**
  - PUT `/api/receipts/{id}`
  - JSON body with any of `shopName`, `date` (`YYYY-MM-DD`), `time` (`HH:mm`), `category`, `total`; omitted fields are left unchanged
  - Re-runs validation and returns the updated receipt

- **Delete Receipt**
  - DELETE `/api/receipts/{id}`
  - Deletes the receipt and its stored image

### Reports

- **Spending by Category**
  - GET `/api/reports/spending-by-category?startDate={YYYY-MM-DD}&endDate={YYYY-MM-DD}`

- **Spending by Shop**
  - GET `/api/reports/spending-by-shop?startDate={YYYY-MM-DD}&endDate={YYYY-MM-DD}`

- **Daily Spending**
  - GET `/api/reports/daily-spending?startDate={YYYY-MM-DD}&endDate={YYYY-MM-DD}`

- **Total Spending**
  - GET `/api/reports/total-spending?startDate={YYYY-MM-DD}&endDate={YYYY-MM-DD}`

- **Statistics**
  - GET `/api/reports/statistics?startDate={YYYY-MM-DD}&endDate={YYYY-MM-DD}`

- **Summary**
  - GET `/api/reports/summary?startDate={YYYY-MM-DD}&endDate={YYYY-MM-DD}`
  - Returns all receipts in the range, sorted by date and total

## Web Pages

- **Home** (`/`): Dashboard with recent receipts overview
- **Upload Receipt** (`/upload`): Upload one or more receipt images to be parsed
- **My Receipts** (`/receipts`): List all receipts with their validation status, view details and the original image, edit or delete them
- **Edit Receipt** (`/receipts/{id}/edit`): Edit a single receipt
- **Reports** (`/reports`): Generate and view spending reports with charts

## Database Schema

The `receipts` table is created and updated automatically by Hibernate (`spring.jpa.hibernate.ddl-auto=update`); there are no migration scripts.

| Column | Description |
|---|---|
| `id` | Primary key |
| `shop_name`, `date`, `time`, `category`, `total` | Parsed values; `null` if a value couldn't be parsed |
| `shop_name_raw`, `date_raw`, `time_raw`, `category_raw`, `total_raw` | Values exactly as returned by the parsing service |
| `validation_status` | `VALID` or `INVALID`, see [Validation](#validation) |
| `filename` | Name of the stored image in `RECEIPT_STORAGE_PATH` |

`category` and `validation_status` are stored as the enum's position number (JPA's default), not as text. Add new values at the end of `Category` and `ValidationStatus`; reordering or removing values changes the meaning of existing rows.

## Categories

Each receipt has a single category:
- `FOOD_GROCERIES`
- `UTILITIES`
- `TRANSPORTATION`
- `ENTERTAINMENT_HOBBIES`
- `HEALTHCARE`
- `MISCELLANEOUS`

## Validation

A receipt is marked as `INVALID` unless all of the following hold:
- the shop name is not empty;
- the date is within the last 60 days and not later than tomorrow;
- the time and category are set;
- the total is not negative.

Validation runs on upload and again every time a receipt is edited, so fixing the values in the UI makes an invalid receipt valid. On the receipts page, invalid receipts are marked with ❌, and receipts with a total above 5000 are marked with 💵.

## Configuration

Environment-specific values (database connection details, external service URL, receipt storage path) are set in `.env`; see [step 1](#1-configure-environment-and-start-postgresql-database).

Edit `src/main/resources/application.properties` to customize:

- Server port
- JPA/Hibernate settings
- Logging levels

## Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running: `docker ps`
- Check database credentials in `.env`
- Verify the port set in `POSTGRES_PORT` is not blocked

### Receipt Parsing Issues
- Verify the external parsing service is running
- Check `RECEIPT_PARSER_URL` in `.env`
- Review logs for detailed error messages

### Port Already in Use
- Change `server.port` in `application.properties`
- Or kill the process using port 8080

## Future Enhancements

- Multi-user support with authentication
- Receipt sharing and collaboration features
- Budget alerts and spending goals
- Export reports to PDF/Excel
- Mobile app
- Advanced analytics and ML-based insights
- Receipt searching and filtering
- Monthly/yearly spending comparisons

## Dependencies

- Spring Boot 3.2.0
- Spring Data JPA
- Spring Web
- Spring WebFlux
- PostgreSQL JDBC Driver
- Thymeleaf
- Lombok
- Jackson (JSON processing)
- Chart.js (loaded from a CDN on the reports page)

## Support

For issues, questions, or contributions, please open an issue or create a pull request.

