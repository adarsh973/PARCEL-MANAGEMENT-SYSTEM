# Parcel Management System Backend

A complete Spring Boot backend for parcel management system with user authentication, booking management, payment processing, and feedback system.

## Features

- User Registration & Authentication (JWT)
- Role-based access control (Customer, Officer, Admin)
- Parcel booking and tracking
- Payment processing simulation
- Feedback system
- RESTful APIs

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- H2 Database (in-memory)
- JWT Authentication
- Maven

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Running the Application

1. Clone the repository
2. Navigate to project directory
3. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Database Console
Access H2 console at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:parceldb`
- Username: `sa`
- Password: (empty)

## Default Test Users

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@parcel.com | admin123 |
| Officer | officer@parcel.com | officer123 |
| Customer | customer@test.com | customer123 |

## API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login

### Bookings (Customer)
- `POST /api/bookings` - Create new booking
- `GET /api/bookings/{id}` - Get booking details
- `GET /api/bookings/my-bookings` - Get user's bookings
- `PUT /api/bookings/{id}/cancel` - Cancel booking

### Payments
- `POST /api/payments` - Process payment

### Officer/Admin Operations
- `GET /api/officer/bookings` - Get all bookings (paginated)
- `PUT /api/officer/bookings/{id}/status` - Update booking status
- `PUT /api/officer/bookings/{id}/pickup-schedule` - Schedule pickup

### Feedback
- `POST /api/feedback` - Submit feedback
- `GET /api/feedback/all` - Get all feedbacks (Officer/Admin only)

## Request/Response Examples

### User Registration
```json
POST /api/auth/register
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "address": "123 Main St",
  "contact": "1234567890"
}
```

### User Login
```json
POST /api/auth/login
{
  "email": "john@example.com",
  "password": "password123"
}
```

### Create Booking
```json
POST /api/bookings
Authorization: Bearer <token>
{
  "receiverName": "Jane Doe",
  "receiverAddress": "456 Oak St",
  "receiverContact": "0987654321",
  "parcelDescription": "Documents",
  "weight": 0.5,
  "dimensions": "10x8x2"
}
```

### Process Payment
```json
POST /api/payments
Authorization: Bearer <token>
{
  "bookingId": 1,
  "cardNumber": "1234567890123456",
  "expiryDate": "12/25",
  "cvv": "123",
  "cardholderName": "John Doe"
}
```

## Booking Status Flow
1. NEW - Initial booking created
2. SCHEDULED - Pickup scheduled
3. PICKED_UP - Parcel picked up
4. ASSIGNED - Assigned to delivery agent
5. BOOKED - Payment completed
6. IN_TRANSIT - In transit
7. DELIVERED - Successfully delivered
8. CANCELLED - Booking cancelled

## Security
- JWT-based authentication
- Role-based authorization
- Password encryption using BCrypt
- CORS enabled for frontend integration

## Error Handling
All endpoints return standardized error responses:
```json
{
  "success": false,
  "message": "Error description"
}
```

## Development Notes
- Uses H2 in-memory database (data resets on restart)
- Payment processing is simulated
- JWT secret should be changed in production
- Add proper logging and monitoring for production use