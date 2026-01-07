# 🚀 Application Launch Guide

## ✅ Application Status

The Spring Boot application is now starting in the background.

## ⏱️ Wait Time

Please wait **30-60 seconds** for the application to fully start. You'll know it's ready when you see:
```
Started HospitalManagementApplication in X.XXX seconds
```

## 🌐 Access Points

Once the application is running, you can access:

### Frontend Pages:
- **Home Page**: http://localhost:8080/index.html
- **Login**: http://localhost:8080/pages/auth/login.html
- **Signup**: http://localhost:8080/pages/auth/signup.html
- **Public Doctors**: http://localhost:8080/pages/public/doctors.html

### Backend API (for testing):
- **Health Check**: http://localhost:8080/api/v1/public/doctors
- **Login API**: http://localhost:8080/api/v1/auth/login

## ⚠️ Important Notes

### 1. Database Connection
Make sure your **MySQL database is running**:
- Database: `hospitalDB`
- Host: `localhost:3306`
- Username: `root`
- Password: `${DB_PASSWORD}`  (set via environment variable DB_PASSWORD; do NOT commit actual passwords)

If the database doesn't exist, Spring Boot will create it automatically (because `spring.jpa.hibernate.ddl-auto=create`).

### 2. Context Path
Your application uses context path `/api/v1`:
- **API endpoints**: `http://localhost:8080/api/v1/...`
- **Static files**: `http://localhost:8080/...` (root)

### 3. First Launch
On first launch, the database will be created and tables will be generated automatically.

## 🧪 Testing Steps

### Step 1: Check if Application Started
1. Open browser
2. Go to: http://localhost:8080/index.html
3. You should see the landing page

### Step 2: Test Public Endpoint
1. Go to: http://localhost:8080/pages/public/doctors.html
2. Should load without authentication

### Step 3: Test Authentication
1. Go to: http://localhost:8080/pages/auth/signup.html
2. Create a new account
3. After signup, you'll be redirected to login
4. Login with your credentials
5. You'll be redirected to the appropriate dashboard based on your role

## 🐛 Troubleshooting

### Application Won't Start?
- Check if MySQL is running
- Check if port 8080 is available
- Check console for error messages

### Database Connection Error?
- Verify MySQL is running: `mysql -u root -p`
- Check database exists: `SHOW DATABASES;`
- Create database if needed: `CREATE DATABASE hospitalDB;`

### Static Files Not Loading?
- Check browser console (F12) for 404 errors
- Verify files are in `src/main/resources/static/`
- Clear browser cache

### API Calls Failing?
- Check browser console (F12) → Network tab
- Verify backend is running on port 8080
- Check if CORS errors appear (we may need to configure CORS)

## 📝 Next Steps After Launch

Once the application is running successfully:

1. ✅ **Test the landing page** - Should load with navigation
2. ✅ **Test public doctors page** - Should show doctor listing
3. ✅ **Test signup** - Create a new user account
4. ✅ **Test login** - Login with credentials
5. ✅ **Test role-based dashboards** - Access appropriate dashboard

## 🔍 Check Application Logs

To see application logs, check the terminal where you ran `mvn spring-boot:run`. You should see:
- Database connection status
- Application startup messages
- Any errors or warnings

## 🛑 Stopping the Application

To stop the application:
- Press `Ctrl + C` in the terminal where it's running
- Or close the terminal window

---

**Ready to test!** Open your browser and navigate to http://localhost:8080/index.html

