# Welcome Mobile City - Complete Backend API

A comprehensive Spring Boot backend API for "Welcome Mobile City" - a mobile shop e-commerce platform with full CRUD operations, user management, and advanced features.

## 🚀 Features

### Core Functionality
- **User Authentication & Authorization** - JWT-based with role management
- **Product Management** - Full CRUD with categories, inventory, and search
- **Product Requests** - User requests for unavailable products
- **Advance Bookings** - Product booking system with status tracking
- **Repair Services** - Repair request management and tracking
- **Notification System** - Real-time notifications for users and admins
- **Admin Dashboard** - Comprehensive admin panel with statistics
- **User Dashboard** - Personal user dashboard with activity tracking

### Security Features
- JWT token authentication with 24-hour expiration
- Role-based access control (Admin/User)
- Password encryption with BCrypt
- CORS configuration for frontend integration
- Input validation and error handling

## 📋 API Endpoints

### Authentication (`/api/auth`)
- `POST /auth/register` - User registration
- `POST /auth/login` - User login
- `GET /auth/profile` - Get current user profile
- `PUT /auth/profile` - Update user profile
- `POST /auth/logout` - User logout

### Products (`/api/products`)
- `GET /products` - Get all products (with pagination, filtering, search)
- `GET /products/{id}` - Get product by ID
- `POST /products` - Create product (Admin only)
- `PUT /products/{id}` - Update product (Admin only)
- `DELETE /products/{id}` - Delete product (Admin only)
- `GET /products/category/{category}` - Get products by category
- `GET /products/search?q={query}` - Search products

### Product Requests (`/api/requests`)
- `GET /requests` - Get all requests (Admin) / User's requests (User)
- `GET /requests/user` - Get user's requests
- `GET /requests/{id}` - Get request by ID
- `POST /requests` - Create product request
- `PUT /requests/{id}` - Update request
- `PATCH /requests/{id}/status` - Update request status (Admin)
- `DELETE /requests/{id}` - Delete request
- `GET /requests/stats` - Get request statistics (Admin)

### Advance Bookings (`/api/bookings`)
- `GET /bookings` - Get all bookings (Admin) / User's bookings (User)
- `GET /bookings/user` - Get user's bookings
- `GET /bookings/{id}` - Get booking by ID
- `POST /bookings` - Create advance booking
- `PUT /bookings/{id}` - Update booking
- `PATCH /bookings/{id}/status` - Update booking status (Admin)
- `DELETE /bookings/{id}` - Delete booking
- `GET /bookings/stats` - Get booking statistics (Admin)

### Repair Services (`/api/repairs`)
- `GET /repairs` - Get all repairs (Admin) / User's repairs (User)
- `GET /repairs/user` - Get user's repairs
- `GET /repairs/{id}` - Get repair by ID
- `POST /repairs` - Create repair request
- `PUT /repairs/{id}` - Update repair
- `PATCH /repairs/{id}/status` - Update repair status (Admin)
- `DELETE /repairs/{id}` - Delete repair
- `GET /repairs/stats` - Get repair statistics (Admin)

### Notifications (`/api/notifications`)
- `GET /notifications` - Get all notifications (Admin) / User's notifications (User)
- `GET /notifications/user` - Get user's notifications
- `GET /notifications/unread` - Get unread notifications
- `GET /notifications/{id}` - Get notification by ID
- `POST /notifications` - Send notification (Admin)
- `PUT /notifications/{id}` - Update notification (Admin)
- `PATCH /notifications/{id}/read` - Mark notification as read
- `PATCH /notifications/read-all` - Mark all notifications as read
- `DELETE /notifications/{id}` - Delete notification (Admin)
- `GET /notifications/stats` - Get notification statistics (Admin)

### Admin Panel (`/api/admin`)
- `GET /admin/dashboard` - Get admin dashboard statistics
- `GET /admin/users` - Get all users (Admin only)

### User Panel (`/api/user`)
- `GET /user/dashboard` - Get user dashboard data
- `GET /user/stats` - Get user statistics

## 🛠️ Tech Stack

- **Spring Boot 3.2.0** - Main framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database (development)
- **MySQL** - Production database support
- **JWT** - Token-based authentication
- **Lombok** - Code generation
- **Validation** - Input validation
- **Mail** - Email notifications

## 📊 Database Schema

### Users Table
- `id` - Primary key
- `name` - User's full name
- `email` - Unique email address
- `password` - Encrypted password
- `phone` - Phone number
- `address` - User address
- `role` - USER or ADMIN
- `active` - Account status
- `created_at` - Creation timestamp
- `updated_at` - Last update timestamp

### Products Table
- `id` - Primary key
- `name` - Product name
- `description` - Product description
- `price` - Product price
- `quantity` - Available quantity
- `category` - Product category
- `brand` - Product brand
- `sku` - Product SKU
- `image_url` - Product image URL
- `active` - Product status
- `created_at` - Creation timestamp
- `updated_at` - Last update timestamp

### Product Requests Table
- `id` - Primary key
- `product_name` - Requested product name
- `category` - Product category
- `description` - Request description
- `expected_price` - Expected price
- `urgency` - Request urgency level
- `status` - Request status
- `admin_reply` - Admin response
- `user_id` - Foreign key to users
- `created_at` - Creation timestamp
- `updated_at` - Last update timestamp

### Advance Bookings Table
- `id` - Primary key
- `product_id` - Foreign key to products
- `user_id` - Foreign key to users
- `quantity` - Booking quantity
- `total_amount` - Total booking amount
- `preferred_date` - Preferred booking date
- `notes` - Booking notes
- `status` - Booking status
- `admin_notes` - Admin notes
- `created_at` - Creation timestamp
- `updated_at` - Last update timestamp

### Repair Services Table
- `id` - Primary key
- `device_model` - Device model
- `issue` - Issue description
- `description` - Detailed description
- `contact_number` - Contact number
- `preferred_date` - Preferred service date
- `status` - Service status
- `estimated_cost` - Estimated repair cost
- `admin_notes` - Admin notes
- `completion_date` - Service completion date
- `user_id` - Foreign key to users
- `created_at` - Creation timestamp
- `updated_at` - Last update timestamp

### Notifications Table
- `id` - Primary key
- `title` - Notification title
- `message` - Notification message
- `type` - Notification type
- `target_users` - Target user group
- `recipient_count` - Number of recipients
- `is_read` - Read status
- `user_id` - Foreign key to users (for user-specific notifications)
- `created_at` - Creation timestamp

## 🔐 Security & Access Control

### Role-Based Access
- **ADMIN**: Full access to all endpoints and data
- **USER**: Access to own data and public endpoints

### Protected Endpoints
- All `/admin/*` endpoints require ADMIN role
- User-specific endpoints require authentication
- Product CRUD operations require ADMIN role

### Authentication Headers
```
Authorization: Bearer <your-jwt-token>
```

## 📝 Request/Response Examples

### Login Request
```json
POST /api/auth/login
{
  "email": "user@example.com",
  "password": "user123"
}
```

### Login Response
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "user@example.com",
    "role": "USER",
    "phone": "+1234567890",
    "address": "123 Main St"
  }
}
```

### Create Product Request
```json
POST /api/products
{
  "name": "iPhone 15 Pro",
  "description": "Latest iPhone with advanced features",
  "price": 999.99,
  "quantity": 10,
  "category": "MOBILE_PHONES",
  "brand": "Apple",
  "sku": "IPH15PRO",
  "imageUrl": "https://example.com/iphone15pro.jpg"
}
```

### Create Product Request (User)
```json
POST /api/requests
{
  "productName": "Samsung Galaxy S25",
  "category": "MOBILE_PHONES",
  "description": "Looking for the latest Samsung flagship",
  "expectedPrice": 899.99,
  "urgency": "MEDIUM"
}
```

### Create Advance Booking
```json
POST /api/bookings
{
  "product": {
    "id": 1
  },
  "quantity": 2,
  "preferredDate": "2024-02-15",
  "notes": "Please deliver on weekend"
}
```

### Create Repair Request
```json
POST /api/repairs
{
  "deviceModel": "iPhone 14 Pro",
  "issue": "Screen cracked",
  "description": "Screen cracked after accidental drop",
  "contactNumber": "+1234567890",
  "preferredDate": "2024-02-10"
}
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 (for production)

### Installation
1. Clone the repository
2. Navigate to the WMC directory
3. Run `mvn clean install`
4. Start the application with `mvn spring-boot:run`

### Default Accounts
- **Admin**: `admin@welcomemobilecity.com` / `admin123`
- **User**: `user@example.com` / `user123`

### API Base URL
```
http://localhost:8080/api
```

### H2 Console (Development)
- URL: `http://localhost:8080/api/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

## 🔧 Configuration

### Application Properties
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:mem:testdb
    username: sa
    password: password
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
  h2:
    console:
      enabled: true

jwt:
  secret: mySecretKey123456789012345678901234567890
  expiration: 86400000

cors:
  allowed-origins: http://localhost:3000
  allowed-methods: GET,POST,PUT,DELETE,PATCH,OPTIONS
  allowed-headers: "*"
  allow-credentials: true
```

## 📊 Sample Data

The application includes sample data initialization:
- Admin and user accounts
- Sample products in all categories
- Product categories: Mobile Phones, Speakers, Back Cases, Headsets, Accessories

## 🧪 Testing

### API Testing with cURL

#### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@welcomemobilecity.com","password":"admin123"}'
```

#### Get Products
```bash
curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer <your-jwt-token>"
```

#### Create Product Request
```bash
curl -X POST http://localhost:8080/api/requests \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "productName": "iPhone 16",
    "category": "MOBILE_PHONES",
    "description": "Looking for the latest iPhone",
    "expectedPrice": 1099.99,
    "urgency": "HIGH"
  }'
```

## 🚀 Deployment

### Production Configuration
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/welcome_mobile_city
    username: your_username
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    database-platform: org.hibernate.dialect.MySQL8Dialect
```

### Environment Variables
```env
JWT_SECRET=your-production-secret-key
DB_URL=jdbc:mysql://your-db-host:3306/welcome_mobile_city
DB_USERNAME=your-db-username
DB_PASSWORD=your-db-password
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For support, email support@welcomemobilecity.com or create an issue in the repository.

---

**Welcome Mobile City Backend API** - Complete e-commerce solution for mobile shop management.
