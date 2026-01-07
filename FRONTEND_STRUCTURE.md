# Frontend Structure & Mapping Document

## 📁 Folder Structure

```
src/main/resources/
├── static/
│   ├── index.html                 # Landing/Home page
│   ├── css/
│   │   ├── main.css               # Main stylesheet
│   │   ├── auth.css               # Authentication page styles
│   │   └── dashboard.css          # Dashboard styles
│   ├── js/
│   │   ├── config.js              # API configuration & constants
│   │   ├── api/
│   │   │   ├── auth-api.js        # Authentication API calls
│   │   │   ├── admin-api.js       # Admin API calls
│   │   │   ├── doctor-api.js      # Doctor API calls
│   │   │   ├── patient-api.js     # Patient API calls
│   │   │   └── public-api.js      # Public API calls
│   │   ├── services/
│   │   │   ├── auth-service.js    # JWT token management & auth state
│   │   │   └── router.js           # Client-side routing
│   │   └── utils/
│   │       ├── helpers.js          # Utility functions
│   │       └── validators.js       # Form validation
│   ├── pages/
│   │   ├── auth/
│   │   │   ├── login.html          # Login page
│   │   │   └── signup.html         # Signup page
│   │   ├── admin/
│   │   │   ├── dashboard.html      # Admin dashboard
│   │   │   ├── patients.html       # Patient management
│   │   │   └── doctors.html        # Doctor onboarding
│   │   ├── doctor/
│   │   │   ├── dashboard.html      # Doctor dashboard
│   │   │   └── appointments.html   # Doctor appointments
│   │   ├── patient/
│   │   │   ├── dashboard.html      # Patient dashboard
│   │   │   ├── appointments.html   # Book appointments
│   │   │   └── profile.html        # Patient profile
│   │   └── public/
│   │       ├── home.html           # Public home page
│   │       └── doctors.html        # Public doctor listing
│   └── assets/
│       └── images/                 # Images, logos, etc.
```

## 🔗 Backend API Mapping

### Base URL
- **Base Path**: `/api/v1`
- **Full Base URL**: `http://localhost:8080/api/v1`

### Authentication Endpoints (Public)
| Frontend Page | Endpoint | Method | Description |
|--------------|----------|--------|-------------|
| `login.html` | `/auth/login` | POST | User login |
| `signup.html` | `/auth/signup` | POST | User registration |

### Public Endpoints
| Frontend Page | Endpoint | Method | Description |
|--------------|----------|--------|-------------|
| `public/doctors.html` | `/public/doctors` | GET | Get all doctors (public) |

### Admin Endpoints (Protected - ADMIN role)
| Frontend Page | Endpoint | Method | Description |
|--------------|----------|--------|-------------|
| `admin/patients.html` | `/admin/patients?page=0&size=10` | GET | Get all patients (paginated) |
| `admin/doctors.html` | `/admin/onBoardNewDoctor` | POST | Onboard new doctor |

### Doctor Endpoints (Protected - DOCTOR/ADMIN role)
| Frontend Page | Endpoint | Method | Description |
|--------------|----------|--------|-------------|
| `doctor/appointments.html` | `/doctors/appointments` | GET | Get doctor's appointments |

### Patient Endpoints (Protected - Authenticated)
| Frontend Page | Endpoint | Method | Description |
|--------------|----------|--------|-------------|
| `patient/appointments.html` | `/patients/appointments` | POST | Create new appointment |
| `patient/profile.html` | `/patients/profile` | GET | Get patient profile |

## 🔐 Authentication Flow

1. **Login/Signup** → Get JWT token from `/auth/login` or `/auth/signup`
2. **Store Token** → Save in `localStorage` (or sessionStorage)
3. **API Calls** → Include token in `Authorization: Bearer <token>` header
4. **Route Protection** → Check token existence before accessing protected pages
5. **Token Expiry** → Handle 401 responses, redirect to login

## 🎨 UI/UX Features

- **Responsive Design**: Mobile-first approach
- **Role-Based Navigation**: Different nav bars for Admin/Doctor/Patient
- **Toast Notifications**: Success/error messages
- **Loading States**: Show spinners during API calls
- **Form Validation**: Client-side validation before API calls
- **Protected Routes**: Redirect to login if not authenticated

## 🚀 Implementation Order

1. ✅ Create folder structure
2. ✅ Create API configuration & base services
3. ✅ Create authentication service & JWT handling
4. ✅ Create shared CSS & utilities
5. ✅ Create authentication pages (login, signup)
6. ✅ Create public pages (home, doctors listing)
7. ✅ Create role-based dashboards
8. ✅ Update Spring Boot config for static file serving

