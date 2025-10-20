# Welcome Mobile City (WMC)

A comprehensive full-stack e-commerce platform for mobile shop management, built with Spring Boot backend and React frontend. This project provides a complete solution for mobile device sales, repair services, and customer management.

## 🏢 Project Overview

Welcome Mobile City is a modern e-commerce platform designed specifically for mobile device retailers. It offers a complete ecosystem for managing products, customer requests, advance bookings, repair services, and administrative operations.

## 🚀 Key Features

### For Customers
- **Product Catalog**: Browse and search mobile devices, accessories, and related products
- **Product Requests**: Request products not currently in stock
- **Advance Booking**: Reserve products before they become available
- **Repair Services**: Submit and track repair service requests
- **User Dashboard**: Personal dashboard with activity tracking and history
- **Profile Management**: Update personal information and preferences

### For Administrators
- **Product Management**: Complete CRUD operations for product catalog
- **Request Management**: Review and respond to customer product requests
- **Booking Management**: Handle advance bookings and confirmations
- **Repair Management**: Track and update repair service status
- **Notification System**: Send notifications via SMS, email, and in-app
- **Analytics Dashboard**: Comprehensive overview of business metrics
- **User Management**: Manage customer accounts and permissions

## 🛠️ Technology Stack

### Backend
- **Spring Boot 3.5.6** - Main application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence layer
- **MySQL** - Production database
- **H2 Database** - Development database
- **JWT** - Token-based authentication
- **Lombok** - Code generation and boilerplate reduction
- **ModelMapper** - Object mapping
- **Maven** - Dependency management

### Frontend
- **React 18.2.0** - User interface framework
- **React Router 6.11.0** - Client-side routing
- **Axios 1.4.0** - HTTP client for API communication
- **Tailwind CSS 3.3.2** - Utility-first CSS framework
- **React Context API** - State management
- **React Toastify** - Notification system
- **Node.js** - Runtime environment

## 📁 Project Structure

```
WMC/
├── BackEnd/                    # Spring Boot Backend
│   ├── src/main/java/com/welcomemobilecity/
│   │   ├── config/            # Configuration classes
│   │   ├── controller/        # REST API controllers
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── entity/           # JPA entities
│   │   ├── repository/       # Data repositories
│   │   ├── security/         # Security configuration
│   │   └── service/          # Business logic services
│   ├── src/main/resources/
│   │   ├── application.yml   # Application configuration
│   │   └── static/          # Static resources
│   ├── pom.xml              # Maven dependencies
│   └── README.md            # Backend documentation
├── FrontEnd/                  # React Frontend
│   ├── src/
│   │   ├── components/       # Reusable UI components
│   │   ├── context/         # React context providers
│   │   ├── pages/           # Page components
│   │   ├── services/        # API service layer
│   │   └── App.js           # Main application component
│   ├── package.json         # Node.js dependencies
│   └── README.md            # Frontend documentation
└── README.md                # This file
```

## 🚀 Quick Start

### Prerequisites
- **Java 17** or higher
- **Node.js 14** or higher
- **Maven 3.6** or higher
- **MySQL 8.0** (for production)
- **Git**

### Backend Setup

1. **Navigate to Backend Directory**
   ```bash
   cd BackEnd
   ```

2. **Install Dependencies**
   ```bash
   mvn clean install
   ```

3. **Configure Database**
   - For development: H2 database (configured by default)
   - For production: Update `application.yml` with MySQL credentials

4. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the API**
   - API Base URL: `http://localhost:8080/api`
   - H2 Console: `http://localhost:8080/api/h2-console`

### Frontend Setup

1. **Navigate to Frontend Directory**
   ```bash
   cd FrontEnd
   ```

2. **Install Dependencies**
   ```bash
   npm install
   ```

3. **Start Development Server**
   ```bash
   npm start
   ```

4. **Access the Application**
   - Frontend URL: `http://localhost:3000`

## 🔐 Default Accounts

### Admin Account
- **Email**: `admin@welcomemobilecity.com`
- **Password**: `admin123`
- **Role**: Administrator

### User Account
- **Email**: `user@example.com`
- **Password**: `user123`
- **Role**: Customer

## 📊 Core Features

### Product Management
- Complete product catalog with categories
- Advanced search and filtering
- Inventory management
- Product image handling
- SKU and brand management

### Request System
- Customer product requests
- Urgency levels (LOW, MEDIUM, HIGH)
- Admin response system
- Status tracking (PENDING, APPROVED, REJECTED, COMPLETED)

### Advance Booking
- Product reservation system
- Quantity management
- Preferred date selection
- Admin confirmation workflow
- Status tracking (PENDING, CONFIRMED, CANCELLED, COMPLETED)

### Repair Services
- Device repair request submission
- Issue categorization
- Cost estimation
- Service tracking
- Completion management

### Notification System
- Multi-channel notifications (SMS, Email, In-app)
- Targeted user groups
- Notification templates
- Read/unread status tracking

## 🔧 Configuration

### Backend Configuration (`application.yml`)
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

jwt:
  secret: mySecretKey123456789012345678901234567890
  expiration: 86400000

cors:
  allowed-origins: http://localhost:3000
  allowed-methods: GET,POST,PUT,DELETE,PATCH,OPTIONS
  allowed-headers: "*"
  allow-credentials: true
```

### Frontend Configuration
Create a `.env` file in the FrontEnd directory:
```env
REACT_APP_API_URL=http://localhost:8080/api
```

## 🧪 Testing

### Backend Testing
```bash
cd BackEnd
mvn test
```

### Frontend Testing
```bash
cd FrontEnd
npm test
```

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

## 🚀 Deployment

### Backend Deployment
1. **Build JAR file**
   ```bash
   mvn clean package
   ```

2. **Run JAR file**
   ```bash
   java -jar target/WMC-0.0.1-SNAPSHOT.jar
   ```

### Frontend Deployment
1. **Build for production**
   ```bash
   npm run build
   ```

2. **Deploy build folder** to your preferred hosting service (Netlify, Vercel, etc.)

### Production Configuration
- Update database configuration for MySQL
- Set secure JWT secret
- Configure CORS for production domain
- Set up SSL certificates
- Configure environment variables

## 📱 Mobile-First Design

The application is designed with a mobile-first approach:
- Responsive design for all screen sizes
- Touch-friendly interface elements
- Optimized performance for mobile devices
- Progressive Web App capabilities

## 🔒 Security Features

- JWT-based authentication with 24-hour expiration
- Role-based access control (Admin/User)
- Password encryption with BCrypt
- CORS configuration for secure cross-origin requests
- Input validation and sanitization
- SQL injection prevention through JPA

## 📈 Performance Features

- Database indexing for optimal query performance
- Pagination for large datasets
- Image optimization and lazy loading
- Caching strategies for frequently accessed data
- Optimized API responses

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature-name`
3. Commit your changes: `git commit -am 'Add feature'`
4. Push to the branch: `git push origin feature-name`
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Email: support@welcomemobilecity.com
- Create an issue in the repository
- Check the individual README files in BackEnd and FrontEnd directories

## 🔮 Future Enhancements

- Real-time notifications with WebSocket
- Advanced analytics and reporting
- Multi-language support
- Dark mode implementation
- Mobile app development
- Payment gateway integration
- Inventory management system
- Customer review and rating system
- Loyalty program integration

---

**Welcome Mobile City** - Complete e-commerce solution for mobile shop management and customer service.
