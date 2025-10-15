# Parcel Management System - API Documentation

## Base URL
```
http://localhost:8080
```

---

## 🔐 Authentication APIs

### 1. User Registration
**POST** `/api/auth/register`

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "address": "123 Main Street",
  "contact": "1234567890"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Registration successful",
  "customerId": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

### 2. User Login
**POST** `/api/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "success": true,
  "token": "TOKEN_1",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "role": "CUSTOMER"
  }
}
```

---

## 📦 Booking APIs

### 3. Create Booking
**POST** `/api/bookings`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer TOKEN_1
```

**Request Body:**
```json
{
  "receiverName": "Jane Smith",
  "receiverAddress": "456 Oak Avenue",
  "receiverContact": "0987654321",
  "parcelDescription": "Documents",
  "weight": 0.5,
  "dimensions": "10x8x2"
}
```

**Response:**
```json
{
  "success": true,
  "bookingId": 1,
  "serviceCost": 6.0,
  "message": "Booking created successfully"
}
```

### 4. Get Booking Details
**GET** `/api/bookings/{id}`

**Headers:**
```
Authorization: Bearer TOKEN_1
```

**Response:**
```json
{
  "success": true,
  "booking": {
    "id": 1,
    "customer": {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com"
    },
    "receiverName": "Jane Smith",
    "receiverAddress": "456 Oak Avenue",
    "receiverContact": "0987654321",
    "parcelDescription": "Documents",
    "weight": 0.5,
    "dimensions": "10x8x2",
    "serviceCost": 6.0,
    "status": "NEW",
    "bookingDate": "2024-01-01"
  }
}
```

### 5. Get My Bookings
**GET** `/api/bookings/my-bookings`

**Headers:**
```
Authorization: Bearer TOKEN_1
```

**Response:**
```json
{
  "success": true,
  "bookings": [
    {
      "id": 1,
      "receiverName": "Jane Smith",
      "parcelDescription": "Documents",
      "status": "NEW",
      "serviceCost": 6.0,
      "bookingDate": "2024-01-01"
    }
  ]
}
```

### 6. Cancel Booking
**PUT** `/api/bookings/{id}/cancel`

**Headers:**
```
Authorization: Bearer TOKEN_1
```

**Response:**
```json
{
  "success": true,
  "message": "Booking cancelled successfully"
}
```

---

## 💳 Payment APIs

### 7. Process Payment
**POST** `/api/payments`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer TOKEN_1
```

**Request Body:**
```json
{
  "bookingId": 1,
  "cardNumber": "1234567890123456",
  "expiryDate": "12/25",
  "cvv": "123",
  "cardholderName": "John Doe"
}
```

**Response:**
```json
{
  "success": true,
  "paymentId": 1,
  "transactionId": "TXN1704067200000",
  "bookingId": 1,
  "amount": 6.0,
  "status": "SUCCESS",
  "message": "Payment successful"
}
```

---

## 👮 Officer/Admin APIs

### 8. Get All Bookings (Paginated)
**GET** `/api/officer/bookings?page=0&size=10`

**Headers:**
```
Authorization: Bearer TOKEN_2
```

**Response:**
```json
{
  "success": true,
  "bookings": [
    {
      "id": 1,
      "customer": {
        "name": "John Doe",
        "email": "john@example.com"
      },
      "receiverName": "Jane Smith",
      "status": "NEW",
      "serviceCost": 6.0,
      "bookingDate": "2024-01-01"
    }
  ],
  "totalPages": 1,
  "totalElements": 1
}
```

### 9. Update Booking Status
**PUT** `/api/officer/bookings/{id}/status?status=SCHEDULED`

**Headers:**
```
Authorization: Bearer TOKEN_2
```

**Response:**
```json
{
  "success": true,
  "message": "Status updated successfully",
  "booking": {
    "id": 1,
    "status": "SCHEDULED",
    "receiverName": "Jane Smith",
    "serviceCost": 6.0
  }
}
```

### 10. Schedule Pickup
**PUT** `/api/officer/bookings/{id}/pickup-schedule?pickupDateTime=2024-01-15`

**Headers:**
```
Authorization: Bearer TOKEN_2
```

**Response:**
```json
{
  "success": true,
  "message": "Pickup scheduled successfully",
  "booking": {
    "id": 1,
    "pickupDate": "2024-01-15",
    "status": "SCHEDULED"
  }
}
```

---

## 📝 Feedback APIs

### 11. Submit Feedback
**POST** `/api/feedback?bookingId=1&description=Great service&rating=5`

**Headers:**
```
Authorization: Bearer TOKEN_1
```

**Response:**
```json
{
  "success": true,
  "message": "Feedback submitted successfully",
  "feedback": {
    "id": 1,
    "booking": {
      "id": 1
    },
    "customer": {
      "name": "John Doe"
    },
    "description": "Great service",
    "rating": 5,
    "feedbackDate": "2024-01-01"
  }
}
```

### 12. Get All Feedbacks (Officer/Admin)
**GET** `/api/feedback/all`

**Headers:**
```
Authorization: Bearer TOKEN_2
```

**Response:**
```json
{
  "success": true,
  "feedbacks": [
    {
      "id": 1,
      "customer": {
        "name": "John Doe"
      },
      "description": "Great service",
      "rating": 5,
      "feedbackDate": "2024-01-01"
    }
  ]
}
```

---

## ❌ Error Responses

All endpoints return error responses in this format:

```json
{
  "success": false,
  "message": "Error description"
}
```

**Common Error Codes:**
- `400 Bad Request` - Invalid input data
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## 🔑 Authentication Tokens

**Token Format:** `TOKEN_{userId}`

**Example Tokens:**
- Customer: `TOKEN_1`
- Officer: `TOKEN_2` 
- Admin: `TOKEN_3`

**Usage:**
```
Authorization: Bearer TOKEN_1
```

---

## 📊 Status Values

**Booking Status Flow:**
1. `NEW` - Initial booking
2. `SCHEDULED` - Pickup scheduled
3. `PICKED_UP` - Parcel collected
4. `ASSIGNED` - Assigned to agent
5. `BOOKED` - Payment completed
6. `IN_TRANSIT` - In delivery
7. `DELIVERED` - Successfully delivered
8. `CANCELLED` - Booking cancelled

**Payment Status:**
- `PENDING` - Payment processing
- `SUCCESS` - Payment successful
- `FAILED` - Payment failed

---

## 🧪 Test Data

**Default Users:**
```json
{
  "admin": {
    "email": "admin@parcel.com",
    "password": "admin123",
    "token": "TOKEN_3"
  },
  "officer": {
    "email": "officer@parcel.com", 
    "password": "officer123",
    "token": "TOKEN_2"
  },
  "customer": {
    "email": "customer@test.com",
    "password": "customer123", 
    "token": "TOKEN_1"
  }
}
```

**Sample Test Flow:**
1. Login as customer → Get token
2. Create booking → Get booking ID
3. Process payment → Complete booking
4. Submit feedback → Rate service
5. Login as officer → View all bookings
6. Update status → Track progress