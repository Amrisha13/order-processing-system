# Order Processing System

A robust E-commerce Order Processing System built with Java and Spring Boot that handles order management, status tracking, and automated order processing.

## Features

- ✅ **Create Orders**: Place orders with multiple items
- ✅ **Retrieve Order Details**: Fetch order information by ID
- ✅ **Update Order Status**: Manual status updates with validation
- ✅ **List Orders**: Retrieve all orders with optional status filtering
- ✅ **Cancel Orders**: Cancel orders (only in PENDING status)
- ✅ **Automated Processing**: Background job automatically updates PENDING orders to PROCESSING every 5 minutes

## Order Status Flow

```
PENDING → PROCESSING → SHIPPED → DELIVERED
   ↓
CANCELLED (only from PENDING)
```

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Maven**
- **Lombok**
- **JUnit 5 & Mockito** (for testing)

## Project Structure

```
order-processing-system/
├── src/
│   ├── main/
│   │   ├── java/com/ecommerce/orderprocessing/
│   │   │   ├── model/
│   │   │   │   ├── Order.java
│   │   │   │   ├── OrderItem.java
│   │   │   │   └── OrderStatus.java
│   │   │   ├── repository/
│   │   │   │   └── OrderRepository.java
│   │   │   ├── service/
│   │   │   │   └── OrderService.java
│   │   │   ├── controller/
│   │   │   │   └── OrderController.java
│   │   │   ├── scheduler/
│   │   │   │   └── OrderStatusScheduler.java
│   │   │   └── OrderProcessingApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/ecommerce/orderprocessing/
│           └── OrderServiceTest.java
└── pom.xml
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Setup and Installation

1. **Clone or navigate to the project directory**:
   ```bash
   cd order-processing-system
   ```

2. **Build the project**:
   ```bash
   mvn clean install
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

   Or run the JAR file:
   ```bash
   java -jar target/order-processing-system-1.0.0.jar
   ```

4. **Access the application**:
   - API Base URL: `http://localhost:8080/api/orders`
   - H2 Console: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:orderdb`
     - Username: `sa`
     - Password: (leave empty)

## API Endpoints

### 1. Create Order
**POST** `/api/orders`

**Request Body**:
```json
{
  "customerName": "John Doe",
  "customerEmail": "john@example.com",
  "items": [
    {
      "productName": "Laptop",
      "quantity": 1,
      "price": 999.99
    },
    {
      "productName": "Mouse",
      "quantity": 2,
      "price": 25.50
    }
  ]
}
```

**Response**: `201 Created`
```json
{
  "id": 1,
  "customerName": "John Doe",
  "customerEmail": "john@example.com",
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "items": [...],
  "totalAmount": 1050.99
}
```

### 2. Get Order by ID
**GET** `/api/orders/{id}`

**Response**: `200 OK`
```json
{
  "id": 1,
  "customerName": "John Doe",
  "customerEmail": "john@example.com",
  "status": "PENDING",
  "items": [...],
  "totalAmount": 1050.99
}
```

### 3. Get All Orders
**GET** `/api/orders`

**Optional Query Parameter**: `?status=PENDING`

**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "customerName": "John Doe",
    "status": "PENDING",
    ...
  },
  {
    "id": 2,
    "customerName": "Jane Smith",
    "status": "PROCESSING",
    ...
  }
]
```

### 4. Update Order Status
**PUT** `/api/orders/{id}/status`

**Request Body**:
```json
{
  "status": "PROCESSING"
}
```

**Response**: `200 OK` (updated order)

**Error Responses**:
- `400 Bad Request`: Invalid status
- `404 Not Found`: Order not found
- `409 Conflict`: Invalid status transition

### 5. Cancel Order
**POST** `/api/orders/{id}/cancel`

**Response**: `200 OK` (cancelled order)

**Error Responses**:
- `404 Not Found`: Order not found
- `409 Conflict`: Order cannot be cancelled (not in PENDING status)

### 6. Health Check
**GET** `/api/orders/health`

**Response**: `200 OK`
```json
{
  "status": "UP",
  "service": "Order Processing System"
}
```

## Testing with cURL

### Create an Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "customerEmail": "john@example.com",
    "items": [
      {
        "productName": "Laptop",
        "quantity": 1,
        "price": 999.99
      }
    ]
  }'
```

### Get Order by ID
```bash
curl http://localhost:8080/api/orders/1
```

### Get All Orders
```bash
curl http://localhost:8080/api/orders
```

### Get Orders by Status
```bash
curl http://localhost:8080/api/orders?status=PENDING
```

### Update Order Status
```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "PROCESSING"}'
```

### Cancel Order
```bash
curl -X POST http://localhost:8080/api/orders/1/cancel
```

## Running Tests

Run all unit tests:
```bash
mvn test
```

Run tests with coverage:
```bash
mvn clean test jacoco:report
```

## Background Job

The system includes a scheduled job that runs every 5 minutes to automatically update all PENDING orders to PROCESSING status. This simulates an automated order processing workflow.

**Schedule**: Every 5 minutes (300,000 milliseconds)

You can monitor the job execution in the application logs:
```
INFO  c.e.o.scheduler.OrderStatusScheduler - Starting scheduled job to update PENDING orders to PROCESSING
INFO  c.e.o.scheduler.OrderStatusScheduler - Scheduled job completed. Updated 3 orders
```

## Business Rules

1. **Order Creation**: Orders are created with PENDING status by default
2. **Status Transitions**:
   - PENDING → PROCESSING or CANCELLED
   - PROCESSING → SHIPPED or CANCELLED
   - SHIPPED → DELIVERED
   - DELIVERED and CANCELLED are terminal states
3. **Cancellation**: Only orders in PENDING status can be cancelled
4. **Validation**: All orders must have at least one item

## Configuration

Key configuration properties in `application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:h2:mem:orderdb

# Scheduling
spring.task.scheduling.pool.size=2
```

## Error Handling

The API returns appropriate HTTP status codes:

- `200 OK`: Successful operation
- `201 Created`: Resource created successfully
- `400 Bad Request`: Invalid input data
- `404 Not Found`: Resource not found
- `409 Conflict`: Business rule violation (e.g., invalid status transition)

## License

This project is created for educational purposes as part of a take-home assignment.
