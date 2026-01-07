# Frontend Implementation Guide

## 📋 Overview

This document explains the frontend structure and how it integrates with the Spring Boot backend.

## 🏗️ Architecture

### Folder Structure
```
src/main/resources/static/
├── index.html                    # Landing page
├── css/                           # Stylesheets
│   ├── main.css                  # Global styles
│   ├── auth.css                  # Authentication styles
│   └── dashboard.css             # Dashboard styles
├── js/                           # JavaScript files
│   ├── config.js                 # API configuration
│   ├── api/                      # API service layer
│   │   ├── auth-api.js
│   │   ├── admin-api.js
│   │   ├── doctor-api.js
│   │   ├── patient-api.js
│   │   └── public-api.js
│   ├── services/                 # Core services
│   │   └── auth-service.js      # JWT & authentication
│   └── utils/                    # Utilities
│       └── helpers.js            # Helper functions
└── pages/                        # HTML pages
    ├── auth/                     # Authentication pages
    ├── admin/                    # Admin dashboards
    ├── doctor/                   # Doctor dashboards
    ├── patient/                  # Patient dashboards
    └── public/                   # Public pages
```

## 🔗 API Integration

### Base URL Configuration
- **Backend Context Path**: `/api/v1` (configured in `application.properties`)
- **Frontend API Base**: `/api/v1` (configured in `js/config.js`)

### API Endpoints Mapping

| Frontend Page | Backend Endpoint | Method | Auth Required |
|--------------|------------------|--------|---------------|
| Login | `/api/v1/auth/login` | POST | No |
| Signup | `/api/v1/auth/signup` | POST | No |
| Public Doctors | `/api/v1/public/doctors` | GET | No |
| Admin Patients | `/api/v1/admin/patients` | GET | Yes (ADMIN) |
| Onboard Doctor | `/api/v1/admin/onBoardNewDoctor` | POST | Yes (ADMIN) |
| Doctor Appointments | `/api/v1/doctors/appointments` | GET | Yes (DOCTOR/ADMIN) |
| Book Appointment | `/api/v1/patients/appointments` | POST | Yes |
| Patient Profile | `/api/v1/patients/profile` | GET | Yes |

## 🔐 Authentication Flow

1. **User logs in** via `/pages/auth/login.html`
2. **JWT token received** from `/api/v1/auth/login`
3. **Token stored** in `localStorage` via `auth-service.js`
4. **Token included** in all subsequent API requests as `Authorization: Bearer <token>`
5. **Role-based routing** redirects users to appropriate dashboard

### JWT Token Management
- Token stored in `localStorage` with key `jwt_token`
- User data stored with key `user_data`
- Token automatically included in API requests via `authService.getAuthHeaders()`
- Logout clears both token and user data

## 🎨 Features

### Responsive Design
- Mobile-first approach
- Responsive grid layouts
- Adaptive navigation

### User Experience
- Toast notifications for success/error messages
- Loading states with spinners
- Form validation
- Protected routes (redirects to login if not authenticated)
- Role-based navigation

### Security
- JWT token-based authentication
- Role-based access control (ADMIN, DOCTOR, PATIENT)
- Protected routes check authentication before rendering
- Automatic token inclusion in API requests

## 🚀 Running the Application

### Prerequisites
- Spring Boot application running on port 8080
- MySQL database configured
- Backend API endpoints accessible

### Accessing the Frontend

1. **Start the Spring Boot application**
   ```bash
   mvn spring-boot:run
   ```

2. **Access the frontend**
   - Home page: `http://localhost:8080/index.html`
   - Login: `http://localhost:8080/pages/auth/login.html`
   - Signup: `http://localhost:8080/pages/auth/signup.html`

### Note on Context Path
The backend is configured with `server.servlet.context-path=/api/v1`, which means:
- **API endpoints** are at: `http://localhost:8080/api/v1/...`
- **Static files** are served at: `http://localhost:8080/...` (root)

Spring Boot serves static files from `/static` regardless of the context path.

## 📱 Pages Overview

### Public Pages
- **index.html**: Landing page with features overview
- **pages/public/doctors.html**: Public listing of all doctors

### Authentication Pages
- **pages/auth/login.html**: User login form
- **pages/auth/signup.html**: User registration form

### Admin Pages (ADMIN role)
- **pages/admin/dashboard.html**: Admin dashboard with stats
- **pages/admin/patients.html**: Patient management with pagination
- **pages/admin/doctors.html**: Onboard new doctors

### Doctor Pages (DOCTOR/ADMIN role)
- **pages/doctor/dashboard.html**: Doctor dashboard
- **pages/doctor/appointments.html**: View doctor's appointments

### Patient Pages (Authenticated)
- **pages/patient/dashboard.html**: Patient dashboard
- **pages/patient/appointments.html**: Book new appointments
- **pages/patient/profile.html**: View patient profile

## 🔧 Customization

### Changing API Base URL
Edit `src/main/resources/static/js/config.js`:
```javascript
const API_CONFIG = {
    BASE_URL: '/api/v1',  // Change this if needed
    // ...
};
```

### Adding New Pages
1. Create HTML file in appropriate folder under `pages/`
2. Include required scripts:
   ```html
   <script src="/js/config.js"></script>
   <script src="/js/utils/helpers.js"></script>
   <script src="/js/services/auth-service.js"></script>
   <script src="/js/api/[relevant]-api.js"></script>
   ```
3. Add authentication check if needed:
   ```javascript
   if (!authService.isAuthenticated()) {
       window.location.href = '/pages/auth/login.html';
   }
   ```

### Styling
- Global styles: `css/main.css`
- Auth-specific: `css/auth.css`
- Dashboard-specific: `css/dashboard.css`
- CSS variables defined in `:root` for easy theming

## 🐛 Troubleshooting

### Static files not loading
- Check that files are in `src/main/resources/static/`
- Verify security config allows static resources
- Clear browser cache

### API calls failing
- Check browser console for errors
- Verify backend is running
- Check CORS configuration if needed
- Verify JWT token is being sent in headers

### Authentication issues
- Check `localStorage` for `jwt_token`
- Verify token hasn't expired
- Check user role matches required role

### 401 Unauthorized errors
- Token may have expired
- User may not have required role
- Token not being sent in request headers

## 📝 Next Steps

1. **Add more features**:
   - Appointment cancellation
   - Patient history
   - Doctor schedule management
   - Notifications

2. **Enhancements**:
   - Real-time updates (WebSocket)
   - File uploads (prescriptions, reports)
   - Advanced search and filtering
   - Export functionality (PDF, Excel)

3. **Testing**:
   - Add unit tests for JavaScript functions
   - Integration tests for API calls
   - E2E testing with Selenium/Playwright

## 📚 Resources

- [Spring Boot Static Resources](https://docs.spring.io/spring-boot/docs/current/reference/html/spring-boot-features.html#boot-features-spring-mvc-static-content)
- [JWT Authentication](https://jwt.io/)
- [Fetch API](https://developer.mozilla.org/en-US/docs/Web/API/Fetch_API)

