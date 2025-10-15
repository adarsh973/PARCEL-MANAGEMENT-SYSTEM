# Parcel Management System - Complete Backend Documentation

## Table of Contents
1. [System Overview](#system-overview)
2. [Architecture](#architecture)
3. [Database Design](#database-design)
4. [Entity Layer](#entity-layer)
5. [Repository Layer](#repository-layer)
6. [Service Layer](#service-layer)
7. [Controller Layer](#controller-layer)
8. [Security Implementation](#security-implementation)
9. [Configuration](#configuration)
10. [API Documentation](#api-documentation)
11. [Data Flow](#data-flow)

---

## System Overview

The Parcel Management System is a comprehensive Spring Boot application that handles:
- User registration and authentication
- Parcel booking and tracking
- Payment processing
- Feedback management
- Role-based access control

### Key Features
- **Multi-role System**: Customer, Officer, Admin
- **JWT Authentication**: Secure token-based authentication
- **RESTful APIs**: Complete REST API coverage
- **Database Integration**: H2 in-memory database
- **Payment Simulation**: Mock payment gateway
- **Status Tracking**: 8-stage parcel lifecycle

---

## Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Controllers   │────│    Services     │────│  Repositories   │
│   (REST APIs)   │    │ (Business Logic)│    │ (Data Access)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         │                       │                       │
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Security      │    │      DTOs       │    │    Entities     │
│ (JWT + Config)  │    │ (Data Transfer) │    │ (JPA Models)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Layer Responsibilities
- **Controllers**: Handle HTTP requests/responses
- **Services**: Implement business logic
- **Repositories**: Database operations
- **Entities**: Data models
- **DTOs**: Request/Response objects
- **Security**: Authentication & authorization

---

## Database Design

### Entity Relationship Diagram
```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│    User     │────▶│   Booking   │◀────│   Payment   │
│             │ 1:N │             │ 1:1 │             │
│ - id        │     │ - id        │     │ - id        │
│ - name      │     │ - customer  │     │ - booking   │
│ - email     │     │ - receiver  │     │ - amount    │
│ - role      │     │ - status    │     │ - status    │
└─────────────┘     └─────────────┘     └─────────────┘
                            │
                            │ 1:N
                            ▼
                    ┌─────────────┐
                    │  Feedback   │
                    │             │
                    │ - id        │
                    │ - booking   │
                    │ - customer  │
                    │ - rating    │
                    └─────────────┘
```

### Database Tables
- **users**: User accounts with roles
- **bookings**: Parcel booking information
- **payments**: Payment transactions
- **feedbacks**: Customer feedback

---

## Entity Layer

### 1. User Entity
```java
@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue
    private Long id;
    
    @NotBlank
    private String name;
    
    @Email @Column(unique = true)
    private String email;
    
    @NotBlank
    private String password;
    
    private String address;
    private String contact;
    
    @Enumerated(EnumType.STRING)
    private Role role = Role.CUSTOMER;
    
    public enum Role {
        CUSTOMER, OFFICER, ADMIN
    }
}
```

**Purpose**: Represents system users with different roles
**Key Features**:
- Unique email constraint
- Encrypted password storage
- Role-based access control
- Contact information storage

### 2. Booking Entity
```java
@Entity
@Table(name = "bookings")
public class Booking {
    @Id @GeneratedValue
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private User customer;
    
    // Receiver details
    private String receiverName;
    private String receiverAddress;
    private String receiverContact;
    
    // Parcel details
    private String parcelDescription;
    private Double weight;
    private String dimensions;
    private BigDecimal serviceCost;
    
    @Enumerated(EnumType.STRING)
    private Status status = Status.NEW;
    
    // Timestamps
    private LocalDateTime bookingDate = LocalDateTime.now();
    private LocalDateTime pickupDate;
    private LocalDateTime deliveryDate;
    
    public enum Status {
        NEW, SCHEDULED, PICKED_UP, ASSIGNED, 
        BOOKED, IN_TRANSIT, DELIVERED, CANCELLED
    }
}
```

**Purpose**: Core entity representing parcel bookings
**Key Features**:
- Links to customer (User)
- Complete receiver information
- Parcel specifications
- Status tracking through lifecycle
- Automatic cost calculation
- Timestamp tracking

**Status Flow**:
1. **NEW** → Initial booking created
2. **SCHEDULED** → Pickup scheduled by officer
3. **PICKED_UP** → Parcel collected
4. **ASSIGNED** → Assigned to delivery agent
5. **BOOKED** → Payment completed
6. **IN_TRANSIT** → In delivery process
7. **DELIVERED** → Successfully delivered
8. **CANCELLED** → Booking cancelled

### 3. Payment Entity
```java
@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;
    
    private String transactionId;
    private BigDecimal amount;
    private String cardNumber; // Masked
    private String cardholderName;
    
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;
    
    private LocalDateTime paymentDate = LocalDateTime.now();
    
    public enum Status {
        PENDING, SUCCESS, FAILED
    }
}
```

**Purpose**: Handles payment transactions
**Key Features**:
- One-to-one relationship with Booking
- Secure card number masking
- Transaction ID generation
- Payment status tracking
- Automatic timestamp

### 4. Feedback Entity
```java
@Entity
@Table(name = "feedbacks")
public class Feedback {
    @Id @GeneratedValue
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;
    
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private User customer;
    
    private String description;
    private Integer rating; // 1-5 scale
    private LocalDateTime feedbackDate = LocalDateTime.now();
}
```

**Purpose**: Customer feedback system
**Key Features**:
- Links to both booking and customer
- Rating system (1-5)
- Descriptive feedback
- Automatic timestamp

---

## Repository Layer

### 1. UserRepository
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

**Purpose**: User data access operations
**Methods**:
- `findByEmail()`: Authentication lookup
- `existsByEmail()`: Registration validation

### 2. BookingRepository
```java
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomer(User customer);
    Page<Booking> findByCustomer(User customer, Pageable pageable);
    Page<Booking> findAll(Pageable pageable);
}
```

**Purpose**: Booking data operations
**Methods**:
- `findByCustomer()`: Customer's bookings
- Pagination support for large datasets

### 3. PaymentRepository
```java
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByBooking(Booking booking);
}
```

**Purpose**: Payment data operations
**Methods**:
- `findByBooking()`: Payment lookup by booking

### 4. FeedbackRepository
```java
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    // Basic CRUD operations inherited
}
```

**Purpose**: Feedback data operations
**Features**: Standard JPA operations

---

## Service Layer

### 1. UserService
```java
@Service
public class UserService {
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;
    
    public User register(RegisterRequest request) {
        // Email uniqueness validation
        // Password encryption
        // User creation
    }
    
    public String login(String email, String password) {
        // Credential validation
        // JWT token generation
    }
    
    public User findByEmail(String email) {
        // User lookup
    }
}
```

**Purpose**: User management business logic
**Key Operations**:
- User registration with validation
- Authentication with JWT
- Password encryption
- User lookup operations

### 2. BookingService
```java
@Service
public class BookingService {
    @Autowired private BookingRepository bookingRepository;
    
    public Booking createBooking(BookingRequest request, User customer) {
        // Booking creation
        // Cost calculation
        // Status initialization
    }
    
    private BigDecimal calculateServiceCost(Double weight) {
        // Cost formula: $5 base + $2 per kg
        return BigDecimal.valueOf(5.0 + (weight * 2.0));
    }
    
    public Booking updateStatus(Long bookingId, Status status) {
        // Status updates
    }
    
    public Booking updatePickupDate(Long bookingId, LocalDateTime pickupDate) {
        // Pickup scheduling
    }
}
```

**Purpose**: Booking management business logic
**Key Operations**:
- Booking creation with cost calculation
- Status management
- Pickup scheduling
- Customer booking retrieval

### 3. PaymentService
```java
@Service
public class PaymentService {
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private BookingService bookingService;
    
    public Payment processPayment(PaymentRequest request) {
        // Payment simulation
        // Transaction ID generation
        // Status updates
    }
    
    private boolean simulatePaymentProcessing(PaymentRequest request) {
        // Mock payment gateway
        return request.getCardNumber().length() >= 16 && 
               request.getCvv().length() == 3;
    }
    
    private String maskCardNumber(String cardNumber) {
        // Security: Card number masking
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }
}
```

**Purpose**: Payment processing business logic
**Key Operations**:
- Payment simulation
- Card validation
- Transaction ID generation
- Security (card masking)

### 4. FeedbackService
```java
@Service
public class FeedbackService {
    @Autowired private FeedbackRepository feedbackRepository;
    @Autowired private BookingService bookingService;
    
    public Feedback submitFeedback(Long bookingId, String description, 
                                 Integer rating, User customer) {
        // Authorization validation
        // Delivery status check
        // Feedback creation
    }
}
```

**Purpose**: Feedback management business logic
**Key Operations**:
- Feedback submission validation
- Authorization checks
- Delivery status verification

---

## Controller Layer

### 1. AuthController
```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request)
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request)
}
```

**Purpose**: Authentication endpoints
**Endpoints**:
- `POST /api/auth/register`: User registration
- `POST /api/auth/login`: User authentication

### 2. BookingController
```java
@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequest request,
                                         @RequestHeader("Authorization") String token)
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id,
                                      @RequestHeader("Authorization") String token)
    
    @GetMapping("/my-bookings")
    public ResponseEntity<?> getMyBookings(@RequestHeader("Authorization") String token)
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id,
                                         @RequestHeader("Authorization") String token)
}
```

**Purpose**: Booking management endpoints
**Endpoints**:
- `POST /api/bookings`: Create booking
- `GET /api/bookings/{id}`: Get booking details
- `GET /api/bookings/my-bookings`: Customer's bookings
- `PUT /api/bookings/{id}/cancel`: Cancel booking

### 3. PaymentController
```java
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    @PostMapping
    public ResponseEntity<?> processPayment(@Valid @RequestBody PaymentRequest request,
                                          @RequestHeader("Authorization") String token)
}
```

**Purpose**: Payment processing endpoints
**Endpoints**:
- `POST /api/payments`: Process payment

### 4. OfficerController
```java
@RestController
@RequestMapping("/api/officer")
public class OfficerController {
    @GetMapping("/bookings")
    public ResponseEntity<?> getAllBookings(@RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestHeader("Authorization") String token)
    
    @PutMapping("/bookings/{id}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long id,
                                                @RequestParam String status,
                                                @RequestHeader("Authorization") String token)
    
    @PutMapping("/bookings/{id}/pickup-schedule")
    public ResponseEntity<?> schedulePickup(@PathVariable Long id,
                                          @RequestParam String pickupDateTime,
                                          @RequestHeader("Authorization") String token)
}
```

**Purpose**: Officer/Admin operations
**Endpoints**:
- `GET /api/officer/bookings`: View all bookings (paginated)
- `PUT /api/officer/bookings/{id}/status`: Update status
- `PUT /api/officer/bookings/{id}/pickup-schedule`: Schedule pickup

### 5. FeedbackController
```java
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {
    @PostMapping
    public ResponseEntity<?> submitFeedback(@RequestParam Long bookingId,
                                          @RequestParam String description,
                                          @RequestParam Integer rating,
                                          @RequestHeader("Authorization") String token)
    
    @GetMapping("/all")
    public ResponseEntity<?> getAllFeedbacks(@RequestHeader("Authorization") String token)
}
```

**Purpose**: Feedback management endpoints
**Endpoints**:
- `POST /api/feedback`: Submit feedback
- `GET /api/feedback/all`: View all feedbacks (Officer/Admin)

---

## Security Implementation

### 1. JWT Utility
```java
@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    public String generateToken(String email, String role) {
        // Token generation with claims
    }
    
    public String getEmailFromToken(String token) {
        // Extract email from token
    }
    
    public boolean validateToken(String token) {
        // Token validation
    }
}
```

**Purpose**: JWT token management
**Features**:
- Token generation with user claims
- Token validation
- Claim extraction
- Configurable expiration

### 2. Security Configuration
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/auth/**", "/h2-console/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/officer/**").hasAnyRole("OFFICER", "ADMIN")
                .anyRequest().authenticated()
            );
    }
}
```

**Purpose**: Spring Security configuration
**Features**:
- JWT-based stateless authentication
- Role-based authorization
- CORS configuration
- Public endpoint configuration

---

## Configuration

### 1. Application Configuration
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:parceldb
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create-drop
    show-sql: true
  h2:
    console:
      enabled: true

jwt:
  secret: mySecretKey123456789012345678901234567890
  expiration: 86400000

server:
  port: 8080
```

**Purpose**: Application configuration
**Features**:
- H2 database setup
- JPA configuration
- JWT settings
- Server configuration

### 2. Data Initialization
```java
@Component
public class DataInitializer implements CommandLineRunner {
    public void run(String... args) throws Exception {
        // Create default admin user
        // Create default officer user
        // Create test customer user
    }
}
```

**Purpose**: Initialize test data
**Features**:
- Default user accounts
- Role assignments
- Password encryption

---

## API Documentation

### Authentication APIs

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "address": "123 Main St",
  "contact": "1234567890"
}
```

**Response**:
```json
{
  "success": true,
  "message": "Registration successful",
  "customerId": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

#### Login User
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "password123"
}
```

**Response**:
```json
{
  "success": true,
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "role": "CUSTOMER"
  }
}
```

### Booking APIs

#### Create Booking
```http
POST /api/bookings
Authorization: Bearer <token>
Content-Type: application/json

{
  "receiverName": "Jane Doe",
  "receiverAddress": "456 Oak St",
  "receiverContact": "0987654321",
  "parcelDescription": "Documents",
  "weight": 0.5,
  "dimensions": "10x8x2"
}
```

**Response**:
```json
{
  "success": true,
  "bookingId": 1,
  "serviceCost": 6.00,
  "message": "Booking created successfully"
}
```

### Payment APIs

#### Process Payment
```http
POST /api/payments
Authorization: Bearer <token>
Content-Type: application/json

{
  "bookingId": 1,
  "cardNumber": "1234567890123456",
  "expiryDate": "12/25",
  "cvv": "123",
  "cardholderName": "John Doe"
}
```

**Response**:
```json
{
  "success": true,
  "paymentId": 1,
  "transactionId": "TXN12345678",
  "bookingId": 1,
  "amount": 6.00,
  "status": "SUCCESS",
  "message": "Payment successful"
}
```

---

## Data Flow

### 1. User Registration Flow
```
Client Request → AuthController → UserService → UserRepository → Database
                                      ↓
                              Password Encryption
                                      ↓
                              Validation Checks
                                      ↓
                              User Creation
```

### 2. Booking Creation Flow
```
Client Request → BookingController → BookingService → BookingRepository
                        ↓                   ↓
                JWT Validation      Cost Calculation
                        ↓                   ↓
                User Extraction     Status Setting
                        ↓                   ↓
                Authorization       Database Save
```

### 3. Payment Processing Flow
```
Client Request → PaymentController → PaymentService → PaymentRepository
                        ↓                   ↓
                JWT Validation      Payment Simulation
                        ↓                   ↓
                Booking Lookup      Transaction ID Gen
                        ↓                   ↓
                Status Update       Database Save
```

### 4. Status Update Flow
```
Officer Request → OfficerController → BookingService → BookingRepository
                        ↓                   ↓
                Role Validation     Status Validation
                        ↓                   ↓
                JWT Validation      Database Update
                        ↓                   ↓
                Authorization       Response
```

---

## Error Handling

### Standard Error Response
```json
{
  "success": false,
  "message": "Error description"
}
```

### Common Error Scenarios
1. **Authentication Errors**: Invalid credentials, expired tokens
2. **Authorization Errors**: Insufficient permissions
3. **Validation Errors**: Invalid input data
4. **Business Logic Errors**: Invalid status transitions
5. **Database Errors**: Constraint violations

---

## Testing

### Test Users
| Role | Email | Password | Purpose |
|------|-------|----------|---------|
| Admin | admin@parcel.com | admin123 | Full system access |
| Officer | officer@parcel.com | officer123 | Booking management |
| Customer | customer@test.com | customer123 | Customer operations |

### Testing Workflow
1. **Register/Login**: Test authentication
2. **Create Booking**: Test booking creation
3. **Process Payment**: Test payment flow
4. **Update Status**: Test officer operations
5. **Submit Feedback**: Test feedback system

---

## Deployment Notes

### Production Considerations
1. **Database**: Replace H2 with production database (MySQL/PostgreSQL)
2. **Security**: Change JWT secret key
3. **Payment**: Integrate real payment gateway
4. **Logging**: Add comprehensive logging
5. **Monitoring**: Add health checks and metrics
6. **HTTPS**: Enable SSL/TLS
7. **Environment**: Use environment-specific configurations

### Performance Optimization
1. **Database Indexing**: Add indexes on frequently queried fields
2. **Caching**: Implement Redis for session management
3. **Pagination**: Implement for all list endpoints
4. **Connection Pooling**: Configure database connection pool
5. **Rate Limiting**: Add API rate limiting

This documentation provides a complete understanding of the parcel management system backend, covering all modules, their interactions, and implementation details.