# Welcome Mobile City - React Frontend

A comprehensive React.js frontend for "Welcome Mobile City" - a mobile shop e-commerce website with advanced features for both users and administrators.

## 🚀 Features

### For Users
- **Product Browsing & Search**: Browse products by category with advanced filtering and search
- **Product Request System**: Request products not currently in stock
- **Advance Booking**: Book available products in advance
- **Repair Service Tracking**: Submit and track repair service requests
- **User Dashboard**: Comprehensive dashboard with activity overview
- **Profile Management**: Update personal information and preferences

### For Admins
- **Product Management**: Full CRUD operations for products
- **Request Management**: Review and manage user product requests
- **Booking Management**: Handle advance bookings and confirmations
- **Repair Management**: Track and update repair service status
- **Notification System**: Send notifications to users via SMS, email, and in-app
- **Admin Dashboard**: Complete overview of all system activities

## 🛠️ Tech Stack

- **React.js** with functional components and hooks
- **React Router** for navigation and protected routes
- **Axios** for API calls with JWT authentication
- **Tailwind CSS** for responsive, mobile-first design
- **Context API** for state management
- **React Toastify** for notifications

## 📱 Mobile-First Design

The application is designed with a mobile-first approach, ensuring optimal user experience across all devices:
- Responsive navigation with mobile menu
- Touch-friendly interface elements
- Optimized layouts for small screens
- Fast loading and performance optimized

## 🔐 Authentication & Authorization

- JWT-based authentication system
- Protected routes for admin and user dashboards
- Role-based access control (Admin/User)
- Secure token management with automatic refresh

## 🎨 UI Components

Reusable component library including:
- Buttons with multiple variants
- Form inputs with validation
- Cards and layouts
- Badges and status indicators
- Loading spinners
- Modal dialogs

## 📁 Project Structure

```
src/
├── components/
│   ├── Layout/
│   │   ├── Layout.js
│   │   ├── Header.js
│   │   ├── Footer.js
│   │   └── MobileMenu.js
│   └── UI/
│       ├── Button.js
│       ├── Input.js
│       ├── Card.js
│       ├── Badge.js
│       └── LoadingSpinner.js
├── context/
│   └── AuthContext.js
├── pages/
│   ├── Home.js
│   ├── Products.js
│   ├── ProductDetail.js
│   ├── Auth/
│   │   ├── Login.js
│   │   └── Register.js
│   ├── User/
│   │   ├── Dashboard.js
│   │   ├── Profile.js
│   │   ├── ProductRequest.js
│   │   ├── AdvanceBooking.js
│   │   └── RepairTracking.js
│   └── Admin/
│       ├── Dashboard.js
│       ├── Products.js
│       ├── Requests.js
│       ├── Bookings.js
│       ├── Repairs.js
│       └── Notifications.js
├── services/
│   └── api.js
├── App.js
├── index.js
└── index.css
```

## 🚀 Getting Started

### Prerequisites

- Node.js (v14 or higher)
- npm or yarn
- Spring Boot backend running on `http://localhost:8080`

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd welcome-mobile-city
```

2. Install dependencies:
```bash
npm install
```

3. Create environment file:
```bash
cp .env.example .env
```

4. Update environment variables:
```env
REACT_APP_API_URL=http://localhost:8080/api
```

5. Start the development server:
```bash
npm start
```

6. Open [http://localhost:3000](http://localhost:3000) to view it in the browser.

## 🔧 Available Scripts

- `npm start` - Runs the app in development mode
- `npm build` - Builds the app for production
- `npm test` - Launches the test runner
- `npm eject` - Ejects from Create React App (one-way operation)

## 📡 API Integration

The frontend integrates with a Spring Boot backend through RESTful APIs:

### Authentication Endpoints
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `GET /api/auth/profile` - Get user profile
- `PUT /api/auth/profile` - Update user profile

### Product Endpoints
- `GET /api/products` - Get all products
- `GET /api/products/:id` - Get product by ID
- `POST /api/products` - Create product (Admin)
- `PUT /api/products/:id` - Update product (Admin)
- `DELETE /api/products/:id` - Delete product (Admin)

### Request Endpoints
- `GET /api/requests` - Get all requests
- `POST /api/requests` - Create request
- `PUT /api/requests/:id` - Update request
- `PATCH /api/requests/:id/status` - Update request status

### Booking Endpoints
- `GET /api/bookings` - Get all bookings
- `POST /api/bookings` - Create booking
- `PUT /api/bookings/:id` - Update booking
- `PATCH /api/bookings/:id/status` - Update booking status

### Repair Endpoints
- `GET /api/repairs` - Get all repairs
- `POST /api/repairs` - Create repair request
- `PUT /api/repairs/:id` - Update repair
- `PATCH /api/repairs/:id/status` - Update repair status

### Notification Endpoints
- `GET /api/notifications` - Get all notifications
- `POST /api/notifications` - Send notification
- `PATCH /api/notifications/:id/read` - Mark as read

## 🎯 Key Features Implementation

### Form Validation
- Client-side validation with error handling
- Real-time validation feedback
- Required field validation
- Email and phone number format validation

### Error Handling
- Global error handling with toast notifications
- API error interception
- Loading states for better UX
- Graceful fallbacks for failed requests

### Responsive Design
- Mobile-first CSS approach
- Flexible grid layouts
- Responsive navigation
- Touch-friendly interface elements

### State Management
- Context API for authentication state
- Local state management with hooks
- Optimistic updates for better UX
- Persistent authentication state

## 🔒 Security Features

- JWT token management
- Automatic token refresh
- Protected route implementation
- Role-based access control
- Secure API communication

## 📱 Mobile Optimization

- Progressive Web App features
- Touch gesture support
- Optimized images and assets
- Fast loading times
- Offline capability considerations

## 🎨 Design System

- Consistent color palette
- Typography hierarchy
- Spacing system
- Component variants
- Dark/light mode ready

## 🚀 Deployment

### Build for Production

```bash
npm run build
```

This creates a `build` folder with optimized production files.

### Deploy to Netlify

1. Connect your GitHub repository to Netlify
2. Set build command: `npm run build`
3. Set publish directory: `build`
4. Add environment variables in Netlify dashboard

### Deploy to Vercel

1. Install Vercel CLI: `npm i -g vercel`
2. Run: `vercel`
3. Follow the prompts to deploy

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature-name`
3. Commit changes: `git commit -am 'Add feature'`
4. Push to branch: `git push origin feature-name`
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support, email support@welcomemobilecity.com or create an issue in the repository.

## 🔮 Future Enhancements

- Real-time notifications with WebSocket
- Advanced search with filters
- Product comparison feature
- Wishlist functionality
- Order tracking system
- Multi-language support
- Dark mode implementation
- Progressive Web App features
