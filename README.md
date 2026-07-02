# Receipt Reader Application

A Spring Boot web application for parsing and analyzing shop receipts. Upload receipts, parse them using an external service, store the data in PostgreSQL, and generate detailed spending reports.

## Features

- **Receipt Upload & Parsing**: Upload receipt images to be parsed by an external service
- **Data Storage**: Automatically stores parsed receipt data in PostgreSQL database
- **Receipt Management**: View all uploaded receipts with detailed item information
- **Spending Reports**: Generate comprehensive reports including:
  - Spending by category
  - Spending by shop
  - Daily spending trends
  - Overall statistics and summaries
- **Simple UI**: Clean and intuitive web interface for easy navigation

## Project Structure

```
receipt-reader/
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   │   ├── Main.java                 # Spring Boot Application
│   │   │   ├── config/
│   │   │   │   └── WebClientConfig.java  # WebClient configuration
│   │   │   ├── controller/
│   │   │   │   ├── PageController.java   # UI page routing
│   │   │   │   ├── ReceiptController.java # Receipt API endpoints
│   │   │   │   └── ReportController.java  # Report API endpoints
│   │   │   ├── dto/
│   │   │   │   ├── ItemDTO.java          # Item data transfer object
│   │   │   │   └── ReceiptDataDTO.java   # Receipt data transfer object
│   │   │   ├── entity/
│   │   │   │   ├── Category.java         # Category enum
│   │   │   │   ├── Item.java             # Item entity
│   │   │   │   └── Receipt.java          # Receipt entity
│   │   │   ├── repository/
│   │   │   │   ├── ItemRepository.java   # Item data access
│   │   │   │   └── ReceiptRepository.java # Receipt data access
│   │   │   └── service/
│   │   │       ├── ReceiptService.java   # Receipt business logic
│   │   │       └── ReportService.java    # Report generation logic
│   │   └── resources/
│   │       ├── application.properties    # Application configuration
│   │       └── templates/
│   │           ├── index.html            # Home page
│   │           ├── upload.html           # Upload receipt page
│   │           ├── receipts.html         # View receipts page
│   │           └── reports.html          # Reports page
│   └── test/
├── pom.xml                               # Maven dependencies
├── docker-compose.yml                    # PostgreSQL Docker setup
└── README.md                             # This file
```

## Requirements

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- A receipt parsing service running on `http://localhost:5000/parse`

## Installation & Setup

### 1. Start PostgreSQL Database

```bash
docker-compose up -d
```

This will start PostgreSQL on `localhost:5432` with:
- Database: `receipt_reader`
- Username: `postgres`
- Password: `postgres`

### 2. Build the Application

```bash
mvn clean install
```

### 3. Configure External Service

Update the `receipt.parser.url` in `src/main/resources/application.properties` to point to your receipt parsing service:

```properties
receipt.parser.url=http://localhost:5000/parse
```

The external service should accept a POST request with the receipt image path and return JSON in the following format:

```json
{
  "shop_name": "Store Name",
  "date": "2024-01-15",
  "time": "14:30",
  "items": [
    {
      "name": "Item Name",
      "english_name": "Item Name (English)",
      "category": "GROCERY",
      "price": 12.50
    }
  ],
  "total": 45.75
}
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

Or build and run the JAR:

```bash
mvn package
java -jar target/receipt-reader-1.0-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## API Endpoints

### Receipt Management

- **Upload Receipt**
  - POST `/api/receipts/upload?imagePath={path}`
  - Returns the parsed and stored receipt

- **Get All Receipts**
  - GET `/api/receipts?page=0&size=10`
  - Returns paginated list of receipts

- **Get Receipt by ID**
  - GET `/api/receipts/{id}`
  - Returns specific receipt with all items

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

## Web Pages

- **Home** (`/`): Dashboard with recent receipts overview
- **Upload Receipt** (`/upload`): Form to upload and parse new receipts
- **My Receipts** (`/receipts`): List all uploaded receipts with expandable details
- **Reports** (`/reports`): Generate and view spending reports with charts

## Database Schema

### Receipts Table
```sql
CREATE TABLE receipts (
    id SERIAL PRIMARY KEY,
    shop_name VARCHAR(255) NOT NULL,
    date DATE NOT NULL,
    time TIME NOT NULL,
    total DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

### Items Table
```sql
CREATE TABLE items (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    english_name VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DOUBLE PRECISION NOT NULL,
    receipt_id BIGINT NOT NULL REFERENCES receipts(id)
);
```

## Category Enum

The application supports the following item categories:
- GROCERY
- BEVERAGES
- SNACKS
- DAIRY
- MEAT
- PRODUCE
- BAKERY
- FROZEN
- HOUSEHOLD
- PERSONAL_CARE
- HEALTH_BEAUTY
- OTHER

## Configuration

Edit `src/main/resources/application.properties` to customize:

- Server port
- Database connection details
- External service URL
- JPA/Hibernate settings
- Logging levels

## Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running: `docker ps`
- Check database credentials in `application.properties`
- Verify port 5432 is not blocked

### Receipt Parsing Issues
- Verify the external parsing service is running
- Check the `receipt.parser.url` configuration
- Review logs for detailed error messages

### Port Already in Use
- Change `server.port` in `application.properties`
- Or kill the process using port 8080

## Future Enhancements

- OCR integration for direct image upload (instead of path)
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

## License

This project is open source and available under the MIT License.

## Support

For issues, questions, or contributions, please open an issue or create a pull request.

