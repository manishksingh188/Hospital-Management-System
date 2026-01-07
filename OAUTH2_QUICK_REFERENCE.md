# OAuth2 Quick Reference & Testing Guide

## 🚀 Quick Start (5 Minutes)

### Prerequisites
- ✅ App running on `http://localhost:8080`
- ✅ Google OAuth2 credentials configured
- ✅ Your Google account

### Test OAuth2 Login

**Step 1: Open Login Page**
```
http://localhost:8080/pages/auth/login.html
```

**Step 2: Click "Sign in with Google"**
- Look for the Google button with text: "🔍 Sign in with Google"

**Step 3: Complete Google Login Flow**
1. Sign in with your Google account (if not already)
2. Click "Allow" to grant permissions
3. See "Signing you in..." briefly
4. Redirected to dashboard

**Step 4: Verify Success**
- You should see your dashboard (Patient or Doctor)
- In browser console (F12 → Console), check: `localStorage.getItem('authToken')` returns JWT
- You're logged in! ✅

---

## 📋 Verification Checklist

### Backend Verification

**1. Check Configuration**
```powershell
# Verify application.properties has Google config
Get-Content .\src\main\resources\application.properties | Select-String "google"
```
✅ Expected: Shows `client-id`, `client-secret`, `redirect-uri`

**2. Check Spring Security Is Enabled**
```powershell
# Verify app is running and logs show OAuth2 enabled
Get-Content .\logs\app.log -Tail 100 | Select-String "oauth2Login|OAuth2|TomcatWebServer"
```
✅ Expected: Shows "Tomcat started on port 8080" and Spring initialization logs

**3. Check Database Initialization**
```powershell
# Verify database was seeded with test data
Get-Content .\logs\app.log | Select-String "Created 10 doctors|Created 20 patients"
```
✅ Expected: Shows data initialization messages

### Frontend Verification

**1. Check Login Page Has Google Button**
```
http://localhost:8080/pages/auth/login.html
```
✅ Look for: "🔍 Sign in with Google" button

**2. Check Callback Page Exists**
```
http://localhost:8080/pages/auth/oauth-callback.html
```
✅ Expected: Blank page (but shouldn't give 404)

**3. Check Auth Service**
```powershell
# Verify auth-service.js exists
Get-ChildItem .\src\main\resources\static\js\services\auth-service.js
```
✅ Expected: File exists

---

## 🔍 Detailed Testing Steps

### Test 1: First-Time Google Login (New User)

**Before:**
- No user with your Google email in database

**Steps:**
1. Open `http://localhost:8080/pages/auth/login.html`
2. Click "Sign in with Google"
3. Sign in with a Google account (use test account)
4. Grant permissions
5. Watch for redirect

**After:**
- New User record created in database
- New Patient record linked to User
- JWT token generated and stored
- Redirected to Patient dashboard
- ✅ Can see appointment booking, patient profile, etc.

**Check Logs:**
```powershell
Get-Content .\logs\app.log -Tail 50 | Select-String "Created|login|oauth|redirect"
```
Should show user creation/linking messages.

---

### Test 2: Second Google Login (Existing User)

**Before:**
- User already exists in database

**Steps:**
1. Open `http://localhost:8080/pages/auth/login.html`
2. Click "Sign in with Google"
3. Sign in with same Google account
4. Grant permissions (if prompted)

**After:**
- No new User record created
- Existing User record reused
- New JWT token generated
- Redirected to dashboard
- ✅ Same user, no duplication

---

### Test 3: Try Different Role (If Available)

**How to Make a Doctor Account (Manual)**

Currently, all OAuth users get PATIENT role by default.

To create a Doctor account:
1. Use traditional email/password signup at `/pages/auth/signup.html`
2. During signup, select "Doctor" role
3. Sign up
4. Login with email/password
5. Verify Doctor dashboard loads

---

### Test 4: Check JWT Token

**After OAuth Login:**

1. Open browser DevTools (F12)
2. Go to Console tab
3. Type: `localStorage.getItem('authToken')`
4. ✅ Expected: Long JWT string (like `eyJhbGc...`)

**Decode JWT (Optional):**
- Go to https://jwt.io/
- Paste your JWT token
- See decoded payload: your username, userId, roles

---

## 🛠️ Common Testing Scenarios

### Scenario 1: Test Fails - "Redirect URI Mismatch"

**Error Message:**
```
Error: redirect_uri_mismatch
The redirect URI provided does not match the one registered with this application.
```

**Solution:**
1. Go to Google Cloud Console
2. APIs & Services → Credentials
3. Click your OAuth app
4. Check "Authorized redirect URIs"
5. Ensure `http://localhost:8080/login/oauth2/code/google` is listed
6. Try again

---

### Scenario 2: Test Fails - "User Not Authorized"

**Error Message:**
```
Error: Unauthorized. This application is not authorized to access Google accounts.
```

**Solution (Dev Mode):**
1. Go to Google Cloud Console
2. OAuth consent screen
3. Add your email as a test user
4. Try again

---

### Scenario 3: Test Fails - "User Not Created"

**Symptom:** Redirected back to login page after clicking "Allow"

**Debug Steps:**
1. Check server logs: `Get-Content .\logs\app.log -Tail 100`
2. Look for errors in `AuthService.handleOAuth2LoginRequest()`
3. Check database connection
4. Verify User entity constraints

---

### Scenario 4: JWT Token Not Stored

**Symptom:** Logged out immediately after OAuth callback

**Debug Steps:**
1. Open browser console (F12 → Console)
2. Check for JavaScript errors
3. Check if `authService.setToken()` is called
4. Verify `auth-service.js` is loaded: F12 → Network → look for `auth-service.js` (200 status)

---

## 📊 Test Matrix

| Test Case | Steps | Expected Result | Status |
|-----------|-------|-----------------|--------|
| New User OAuth Login | Click Google button → Grant → View dashboard | User created, redirected to Patient dashboard | ⬜ |
| Existing User OAuth Login | Second login with same account | User reused, no duplication | ⬜ |
| JWT Token Storage | Check localStorage after login | JWT stored in authToken key | ⬜ |
| Dashboard Access | Try accessing dashboard pages | Protected routes work with JWT | ⬜ |
| Logout | Logout button (if available) | Token cleared, redirected to home | ⬜ |
| Wrong Redirect URI | Test without exact redirect match | Google shows error | ⬜ |
| Unauthorized User (Dev Mode) | Test with unregistered email | App shows "not authorized" | ⬜ |

---

## 🔧 Monitoring While Testing

### Terminal 1: Watch Logs in Real-Time
```powershell
cd c:\Users\manis\OneDrive\Desktop\APP
Get-Content .\logs\app.log -Wait -Tail 100
```
Keep this running while you test. You'll see:
- OAuth2 authentication requests
- User creation/linking
- Token generation
- Redirects

### Terminal 2: Run App
```powershell
cd c:\Users\manis\OneDrive\Desktop\APP
java -jar target\hospitalManagement-0.0.1-SNAPSHOT.jar --logging.file.name=logs\\app.log
```

### Terminal 3: Test Commands
```powershell
# Check app is responding
curl http://localhost:8080

# Check logs for errors
Get-Content .\logs\app.log | Select-String "ERROR|Exception"

# Find running Java process
Get-Process java | ForEach-Object { "PID: $($_.Id)" }
```

---

## 🐛 Debugging Tips

### Enable Extra Logging

Add this to `application.properties`:
```properties
logging.level.org.springframework.security.oauth2=DEBUG
logging.level.com.codingshuttle.youtube.hospitalManagement.security=DEBUG
```

Then rebuild and restart:
```powershell
.\mvnw.cmd package -DskipTests
```

### Check Database for User Records

Log into MySQL:
```powershell
mysql -u root -p -e "SELECT * FROM hospitalDB.user;" 
# Password: ${DB_PASSWORD}  (set via environment variable DB_PASSWORD; do NOT commit actual passwords)
```

Or using MySQL Workbench:
- Connect to localhost:3306
- Query: `SELECT id, username, provider_type, roles FROM user;`

---

## 📝 Session Recording

While testing, you might want to record what you see:

1. **F12 DevTools → Console:**
   - Right-click → Save as (to save console output)
   - Watch for errors

2. **Logs:**
   - Redirect path: `logs/app.log`
   - Search for: "oauth", "login", "redirect", "created user"

3. **Screenshots:**
   - Before OAuth: Login page
   - During: Google permission screen
   - After: Dashboard page

---

## ✅ Success Indicators

You'll know OAuth2 is working when you see:

✅ **Login Flow Complete**
- Clicked Google button → Browser redirected → Permission granted → Dashboard loaded

✅ **JWT Token Created**
- `localStorage.getItem('authToken')` returns a token

✅ **User Created in Database**
- New row in `user` table with `provider_type='GOOGLE'`

✅ **No Errors in Logs**
- No stack traces in `logs/app.log`
- No errors in browser console (F12)

✅ **Proper Role Assignment**
- New OAuth users show up as PATIENT role
- Can access patient-only endpoints

---

## 🎯 Next Steps After Testing

### If OAuth2 Works ✅
1. Try booking an appointment (tests JWT auth + API calls)
2. Check multiple browser tabs (test token across sessions)
3. Try logging out (if logout implemented)
4. Clean up test users from database

### If Issues Found ❌
1. Check detailed troubleshooting in `OAUTH2_SETUP_README.md`
2. Review logs for specific error messages
3. Verify Google Cloud Console configuration
4. Try with different Google account

### Ready for Production 🚀
1. Use HTTPS (configure SSL)
2. Store secrets in environment variables
3. Test with production Google credentials
4. Deploy to cloud (AWS, Azure, GCP, etc.)

---

## 📚 Additional Resources

- **Full Setup Guide**: `OAUTH2_SETUP_README.md`
- **Implementation Summary**: `OAUTH2_IMPLEMENTATION_SUMMARY.md`
- **Google OAuth2 Docs**: https://developers.google.com/identity/protocols/oauth2
- **Spring Security OAuth2**: https://spring.io/projects/spring-security-oauth
- **JWT Decoder**: https://jwt.io/

---

## 💡 Pro Tips

1. **Use Different Google Accounts for Testing**
   - Main account: test new user flow
   - Secondary account: test existing user flow

2. **Clear Browser Cache**
   - If seeing old login page: Ctrl+F5 (hard refresh)
   - Or use Incognito window (Ctrl+Shift+N)

3. **Monitor Network Tab**
   - F12 → Network tab during OAuth flow
   - Watch redirect chain and API calls
   - Check for 401 (Unauthorized) responses

4. **Enable Browser Storage Debug**
   - F12 → Application → LocalStorage
   - Watch `authToken` being stored
   - Verify token content in DevTools

5. **Use OAuth Debug Tool**
   - https://tools.ietf.org/html/draft-ietf-oauth-security-topics
   - Helps understand OAuth2 flow details

---

**Happy Testing!** 🎉

If you run into any issues, refer to `OAUTH2_SETUP_README.md` for detailed troubleshooting.
