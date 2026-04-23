# API Testing Examples

This document provides ready-to-use examples for testing the Order Processing System API.

## Base URL
```
http://localhost:8080/api/orders
```

## 1. Create Order Examples

### Example 1: Single Item Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Alice Johnson",
    "customerEmail": "alice@example.com",
    "items": [
      {
        "productName": "Laptop",
        "quantity": 1,
        "price": 1299.99
      }
    ]
  }'
```

### Example 2: Multiple Items Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Bob Smith",
    "customerEmail": "bob@example.com",
    "items": [
      {
        "productName": "Smartphone",
        "quantity": 2,
        "price": 699.99
      },
      {
        "productName": "Phone Case",
        "quantity": 2,
        "price": 19.99
      },
      {
        "productName": "Screen Protector",
        "quantity": 4,
        "price": 9.99
      }
    ]
  }'
```

### Example 3: Large Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Carol White",
    "customerEmail": "carol@example.com",
    "items": [
      {
        "productName": "Gaming Console",
        "quantity": 1,
        "price": 499.99
      },
      {
        "productName": "Controller",
        "quantity": 2,
        "price": 59.99
      },
      {
        "productName": "Game Title 1",
        "quantity": 3,
        "price": 59.99
      },
      {
        "productName": "Game Title 2",
        "quantity": 2,
        "price": 49.99
      },
      {
        "productName": "HDMI Cable",
        "quantity": 1,
        "price": 15.99
      }
    ]
  }'
```

## 2. Retrieve Orders

### Get Specific Order
```bash
# Replace {id} with actual order ID
curl http://localhost:8080/api/orders/1
```

### Get All Orders
```bash
curl http://localhost:8080/api/orders
```

### Get Orders by Status
```bash
# PENDING orders
curl http://localhost:8080/api/orders?status=PENDING

# PROCESSING orders
curl http://localhost:8080/api/orders?status=PROCESSING

# SHIPPED orders
curl http://localhost:8080/api/orders?status=SHIPPED

# DELIVERED orders
curl http://localhost:8080/api/orders?status=DELIVERED

# CANCELLED orders
curl http://localhost:8080/api/orders?status=CANCELLED
```

## 3. Update Order Status

### Update to PROCESSING
```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "PROCESSING"}'
```

### Update to SHIPPED
```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "SHIPPED"}'
```

### Update to DELIVERED
```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "DELIVERED"}'
```

## 4. Cancel Order

### Cancel a PENDING Order (Success)
```bash
curl -X POST http://localhost:8080/api/orders/1/cancel
```

### Try to Cancel a PROCESSING Order (Will Fail)
```bash
# This will return 409 Conflict
curl -X POST http://localhost:8080/api/orders/2/cancel
```

## 5. Health Check
```bash
curl http://localhost:8080/api/orders/health
```

## Complete Test Scenario

Here's a complete test scenario you can run step by step:

```bash
# Step 1: Create an order
echo "Creating order..."
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Test User",
    "customerEmail": "test@example.com",
    "items": [
      {
        "productName": "Test Product",
        "quantity": 1,
        "price": 99.99
      }
    ]
  }'

echo -e "\n\n"

# Step 2: Get all orders
echo "Fetching all orders..."
curl http://localhost:8080/api/orders

echo -e "\n\n"

# Step 3: Get order by ID (assuming ID is 1)
echo "Fetching order 1..."
curl http://localhost:8080/api/orders/1

echo -e "\n\n"

# Step 4: Get PENDING orders
echo "Fetching PENDING orders..."
curl http://localhost:8080/api/orders?status=PENDING

echo -e "\n\n"

# Step 5: Update order status to PROCESSING
echo "Updating order 1 to PROCESSING..."
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "PROCESSING"}'

echo -e "\n\n"

# Step 6: Update order status to SHIPPED
echo "Updating order 1 to SHIPPED..."
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "SHIPPED"}'

echo -e "\n\n"

# Step 7: Update order status to DELIVERED
echo "Updating order 1 to DELIVERED..."
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "DELIVERED"}'

echo -e "\n\n"

# Step 8: Create another order for cancellation test
echo "Creating another order for cancellation..."
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Cancel Test User",
    "customerEmail": "cancel@example.com",
    "items": [
      {
        "productName": "Cancel Test Product",
        "quantity": 1,
        "price": 49.99
      }
    ]
  }'

echo -e "\n\n"

# Step 9: Cancel the order (assuming ID is 2)
echo "Cancelling order 2..."
curl -X POST http://localhost:8080/api/orders/2/cancel

echo -e "\n\n"

# Step 10: Get all orders to see final state
echo "Fetching all orders (final state)..."
curl http://localhost:8080/api/orders

echo -e "\n\n"
```

## Testing Invalid Scenarios

### Invalid Status Transition
```bash
# Try to move from DELIVERED back to PENDING (will fail)
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "PENDING"}'
```

### Cancel Non-PENDING Order
```bash
# Try to cancel an order that's not PENDING (will fail)
curl -X POST http://localhost:8080/api/orders/1/cancel
```

### Invalid Order ID
```bash
# Try to get non-existent order (will return 404)
curl http://localhost:8080/api/orders/9999
```

### Invalid Status Value
```bash
# Try to set invalid status (will fail)
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "INVALID_STATUS"}'
```

## Using Postman

If you prefer using Postman, import these requests:

1. **Create Order**: POST `http://localhost:8080/api/orders`
   - Body (JSON): Use any of the examples above

2. **Get Order**: GET `http://localhost:8080/api/orders/{id}`

3. **Get All Orders**: GET `http://localhost:8080/api/orders`

4. **Get Orders by Status**: GET `http://localhost:8080/api/orders?status=PENDING`

5. **Update Status**: PUT `http://localhost:8080/api/orders/{id}/status`
   - Body (JSON): `{"status": "PROCESSING"}`

6. **Cancel Order**: POST `http://localhost:8080/api/orders/{id}/cancel`

## Monitoring the Scheduled Job

To see the scheduled job in action:

1. Create several orders (they will be in PENDING status)
2. Wait for 5 minutes
3. Check the application logs - you should see:
   ```
   INFO  c.e.o.scheduler.OrderStatusScheduler - Starting scheduled job to update PENDING orders to PROCESSING
   INFO  c.e.o.service.OrderService - Order 1 auto-updated from PENDING to PROCESSING
   INFO  c.e.o.scheduler.OrderStatusScheduler - Scheduled job completed. Updated 1 orders
   ```
4. Query the orders again - PENDING orders should now be PROCESSING

## Expected Response Formats

### Successful Order Creation (201 Created)
```json
{
  "id": 1,
  "customerName": "Alice Johnson",
  "customerEmail": "alice@example.com",
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "items": [
    {
      "id": 1,
      "productName": "Laptop",
      "quantity": 1,
      "price": 1299.99,
      "totalPrice": 1299.99
    }
  ],
  "totalAmount": 1299.99
}
```

### Order Not Found (404 Not Found)
```
(Empty response body)
```

### Invalid Status Transition (409 Conflict)
```
(Empty response body)
```

### Successful Cancellation (200 OK)
```json
{
  "id": 2,
  "customerName": "Bob Smith",
  "customerEmail": "bob@example.com",
  "status": "CANCELLED",
  "createdAt": "2024-01-15T10:35:00",
  "updatedAt": "2024-01-15T10:40:00",
  "items": [...],
  "totalAmount": 1439.96
}