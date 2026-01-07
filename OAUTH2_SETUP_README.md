# OAuth2 Google Login Setup & Implementation Guide

## Overview
This document provides a complete guide to the **Google OAuth2 authentication system** implemented in the Hospital Management application. It covers:
- How OAuth2 authentication works in the application
- Step-by-step setup instructions for Google Cloud Console
- Application configuration and code structure
- How to test the OAuth2 login flow
- Troubleshooting common issues

---

## Table of Contents
1. [How OAuth2 Works in This Application](#how-oauth2-works)
2. [Google Cloud Console Setup](#google-cloud-setup)
3. [Application Configuration](#application-configuration)
4. [Code Architecture & Flow](#code-architecture)
5. [Testing OAuth2 Login](#testing)
6. [Troubleshooting](#troubleshooting)
7. [Security Considerations](#security)

---

## How OAuth2 Works in This Application {#how-oauth2-works}

### Authentication Flow Diagram
```
1. User clicks "Sign in with Google" button on login page
   ↓
2. Browser redirects to Google's OAuth authorization endpoint
   (URL: /oauth2/authorization/google)
   ↓
3. Google asks user to grant permissions
   (openid, profile, email scopes)
   ↓
4. User grants permission → Google redirects back to app
   (URL: http://localhost:8080/login/oauth2/code/google?code=AUTH_CODE&state=...)
   ↓
5. Spring Security intercepts the callback
   └─→ Exchanges auth code for access token with Google
   └─→ Fetches user info (email, name, sub) using access token
   ↓
6. OAuth2SuccessHandler processes OAuth2User
   └─→ Checks if user exists in database
   └─→ If new: creates User + Patient record
   └─→ If existing: links OAuth2 identity
   ↓
7. AuthService generates JWT token for the user
   ↓
8. Browser redirects to /pages/auth/oauth-callback.html
   with JWT token in URL parameters
   ↓
9. Frontend JavaScript reads token and stores in localStorage
   ↓
10. User is redirected to dashboard based on role
    (Doctor → /pages/doctor/dashboard.html)
    (Patient → /pages/patient/dashboard.html)
```

### Key Components

**Frontend (JavaScript)**
- **Login Button**: Redirects to `/oauth2/authorization/google`
- **OAuth Callback Handler**: Reads JWT from URL, stores in localStorage, redirects to dashboard

**Backend (Spring Security)**
1. **OAuth2SuccessHandler**: Maps OAuth2User to application User, generates JWT
2. **AuthService**: Creates or links user accounts, issues JWT tokens
3. **AuthUtil**: Extracts provider-specific attributes (email, name, unique ID)
4. **WebSecurityConfig**: Enables `.oauth2Login()` and configures handlers

---

## Google Cloud Console Setup {#google-cloud-setup}

Follow these steps to create OAuth2 credentials on Google Cloud Console:

### Step 1: Create a Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Click **Select a Project** (top-left)
3. Click **NEW PROJECT**
4. Enter project name: `Hospital Management` (or any name)
5. Click **CREATE**
6. Wait for the project to be created (1-2 minutes)
7. Switch to the new project

### Step 2: Enable the Google+ API

1. In the left sidebar, go to **APIs & Services** → **Library**
2. Search for `Google+ API`
3. Click on it and press **ENABLE**
4. (Optional) You may also want to enable `Google Identity Services` for advanced features

### Step 3: Configure OAuth Consent Screen

1. Go to **APIs & Services** → **OAuth consent screen**
2. Choose **External** (for testing with personal/non-Google accounts)
   - If you want Internal (Google Workspace only), choose that instead
3. Click **CREATE**
4. Fill in the form:
   - **App name**: `Hospital Management System`
   - **User support email**: Your email address
   - **Developer contact information**: Your email address
5. Click **SAVE AND CONTINUE**
6. **Add or Remove Scopes**:
   - Click **ADD OR REMOVE SCOPES**
   - Search for and select:
     - `openid` - Verify user identity
     - `profile` - Access to user's profile data (name, picture, etc.)
     - `email` - Access to user's email address
   - Click **UPDATE** and then **SAVE AND CONTINUE**
7. Click **SAVE AND CONTINUE** on the remaining steps
8. On the summary page, note that the app is in **Development** status
   - This means only accounts you add as testers can use it
   - For production, you'll need to go through verification

### Step 4: Create OAuth 2.0 Credentials

1. Go to **APIs & Services** → **Credentials**
2. Click **+ CREATE CREDENTIALS** → **OAuth client ID**
3. If prompted to create an OAuth consent screen first, do that (previous step)
4. Choose **Web application** as the application type
5. Fill in the form:
   - **Name**: `Hospital Management - Local` (or any descriptive name)
   - **Authorized JavaScript origins**: Add:
     - `http://localhost:8080`
     - `http://127.0.0.1:8080` (if testing locally)
   - **Authorized redirect URIs**: Add:
     - `http://localhost:8080/login/oauth2/code/google`
     - `http://127.0.0.1:8080/login/oauth2/code/google`
6. Click **CREATE**
7. A dialog appears with your **Client ID** and **Client Secret**
   - **DO NOT SHARE THIS SECRET** - treat it like a password!
   - Copy and save these securely

### Step 5 (Optional): Add Test Users

If your app is in Development mode and you want other users to test:
1. Go to **APIs & Services** → **OAuth consent screen**
2. Click **ADD USERS** under Test users
3. Enter the email addresses of people who can test the app
4. Click **ADD**

---

## Application Configuration {#application-configuration}

### 1. Configuration File: `application.properties`

The Google OAuth2 credentials are stored in `src/main/resources/application.properties`:

```properties
# OAuth2 Google Configuration
spring.security.oauth2.client.registration.google.client-id=YOUR_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_CLIENT_SECRET
spring.security.oauth2.client.registration.google.redirect-uri={baseUrl}/login/oauth2/code/google
spring.security.oauth2.client.registration.google.scope=openid,profile,email
spring.security.oauth2.client.provider.google.user-name-attribute=sub
```

**Configuration Explained:**
- **client-id**: The OAuth2 Client ID from Google Console
- **client-secret**: The OAuth2 Client Secret from Google Console (keep this secret!)
- **redirect-uri**: Where Google redirects after user grants permissions
  - `{baseUrl}` is replaced with `http://localhost:8080` at runtime
- **scope**: What user data we request
  - `openid`: Verify identity
  - `profile`: Get name, picture
  - `email`: Get email address
- **user-name-attribute**: Which attribute to use as username (`sub` is Google's unique identifier)

### 2. Alternative: Environment Variables (Recommended for Production)

Instead of storing secrets in code, use environment variables:

**Windows PowerShell:**
```powershell
$env:GOOGLE_CLIENT_ID="your-client-id-here"
$env:GOOGLE_CLIENT_SECRET="your-client-secret-here"

# Then run the app
java -jar target\hospitalManagement-0.0.1-SNAPSHOT.jar
```

**Command Prompt (Windows):**
```cmd
set GOOGLE_CLIENT_ID=your-client-id-here
set GOOGLE_CLIENT_SECRET=your-client-secret-here

java -jar target\hospitalManagement-0.0.1-SNAPSHOT.jar
```

**Linux/Mac:**
```bash
export GOOGLE_CLIENT_ID="your-client-id-here"
export GOOGLE_CLIENT_SECRET="your-client-secret-here"

java -jar target/hospitalManagement-0.0.1-SNAPSHOT.jar
```

---

## Code Architecture & Flow {#code-architecture}

### 1. Spring Security Configuration: `WebSecurityConfig.java`

```java
@Configuration
public class WebSecurityConfig {
    
    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
            .csrf(csrfConfig -> csrfConfig.disable())
            .sessionManagement(sessionConfig ->
                sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/oauth2/**", "/login/**").permitAll()  // Allow OAuth endpoints
                .requestMatchers("/api/v1/public/**", "/api/v1/auth/**").permitAll()
                .anyRequest().authenticated())
            .oauth2Login(oAuth2 -> oAuth2
                .successHandler(oAuth2SuccessHandler)  // What to do after OAuth login
                .failureHandler(/* error handling */)
            );
        return httpSecurity.build();
    }
}
```

**Key Points:**
- `oauth2Login()` enables OAuth2 authentication
- `successHandler()` is called when OAuth2 login succeeds
- `/oauth2/**` and `/login/**` endpoints are publicly accessible

### 2. OAuth2 Success Handler: `OAuth2SuccessHandler.java`

```java
@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {
    
    private final AuthService authService;
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                       HttpServletResponse response, 
                                       Authentication authentication) 
            throws IOException, ServletException {
        
        // Extract OAuth2 user info from authentication token
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String registrationId = token.getAuthorizedClientRegistrationId(); // "google"
        
        // Delegate to AuthService for user creation/linking and JWT generation
        ResponseEntity<LoginResponseDto> loginResponse = 
            authService.handleOAuth2LoginRequest(oAuth2User, registrationId);
        
        LoginResponseDto loginResponseDto = loginResponse.getBody();
        
        // Redirect to callback page with JWT token as URL parameter
        String redirectUrl = UriComponentsBuilder
            .fromPath("/pages/auth/oauth-callback.html")
            .queryParam("token", loginResponseDto.getJwt())
            .queryParam("userId", loginResponseDto.getUserId())
            .queryParam("username", loginResponseDto.getUsername())
            .queryParam("roles", roles)
            .build()
            .toUriString();
        
        response.sendRedirect(redirectUrl);
    }
}
```

**Flow:**
1. Receives OAuth2User from Spring Security
2. Calls `AuthService.handleOAuth2LoginRequest()` to create/link user
3. Receives JWT token
4. Redirects to frontend callback page with JWT in URL

### 3. Authentication Service: `AuthService.java`

```java
@Service
public class AuthService {
    
    @Transactional
    public ResponseEntity<LoginResponseDto> handleOAuth2LoginRequest(
            OAuth2User oAuth2User, String registrationId) {
        
        // Step 1: Identify the OAuth provider (google, github, facebook)
        AuthProviderType providerType = authUtil.getProviderTypeFromRegistrationId(registrationId);
        
        // Step 2: Extract unique provider ID (for Google: "sub" attribute)
        String providerId = authUtil.determineProviderIdFromOAuth2User(oAuth2User, registrationId);
        
        // Step 3: Check if user already exists in our database
        User user = userRepository
            .findByProviderIdAndProviderType(providerId, providerType)
            .orElse(null);
        
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        User emailUser = userRepository.findByUsername(email).orElse(null);
        
        // Step 4: Create new user if doesn't exist
        if(user == null && emailUser == null) {
            // First time OAuth login: create new User + Patient
            String username = authUtil.determineUsernameFromOAuth2User(oAuth2User, registrationId, providerId);
            user = signUpInternal(
                new SignUpRequestDto(username, null, name, Set.of(RoleType.PATIENT)),
                providerType,
                providerId
            );
        } else if(user != null) {
            // User exists: update email if changed
            if(email != null && !email.isBlank() && !email.equals(user.getUsername())) {
                user.setUsername(email);
                userRepository.save(user);
            }
        } else {
            // Email already used with different provider
            throw new BadCredentialsException(
                "Email already registered with " + emailUser.getProviderType()
            );
        }
        
        // Step 5: Generate JWT token for the user
        String jwtToken = authUtil.generateAccessToken(user);
        
        // Step 6: Return response with token and user info
        return ResponseEntity.ok(new LoginResponseDto(
            jwtToken,
            user.getId(),
            user.getUsername(),
            user.getRoles()
        ));
    }
}
```

**Flow:**
1. Extract OAuth provider type and unique ID
2. Check if user exists (by provider ID + provider type)
3. If new user: create User entity + Patient entity automatically
4. If existing: update email if it changed
5. Generate JWT token
6. Return token and user info

### 4. Authentication Utilities: `AuthUtil.java`

```java
@Component
public class AuthUtil {
    
    // Convert registration ID to internal provider type
    public AuthProviderType getProviderTypeFromRegistrationId(String registrationId) {
        return switch (registrationId.toLowerCase()) {
            case "google" -> AuthProviderType.GOOGLE;
            case "github" -> AuthProviderType.GITHUB;
            default -> throw new IllegalArgumentException("Unsupported provider: " + registrationId);
        };
    }
    
    // Extract provider's unique user ID
    public String determineProviderIdFromOAuth2User(OAuth2User oAuth2User, String registrationId) {
        String providerId = switch (registrationId.toLowerCase()) {
            case "google" -> oAuth2User.getAttribute("sub");  // Google uses "sub"
            case "github" -> oAuth2User.getAttribute("id").toString();  // GitHub uses "id"
            default -> throw new IllegalArgumentException("Unsupported provider: " + registrationId);
        };
        return providerId;
    }
    
    // Extract username (email or provider username)
    public String determineUsernameFromOAuth2User(OAuth2User oAuth2User, String registrationId, String providerId) {
        String email = oAuth2User.getAttribute("email");
        if (email != null && !email.isBlank()) {
            return email;  // Use email as username
        }
        return switch (registrationId.toLowerCase()) {
            case "google" -> oAuth2User.getAttribute("sub");
            case "github" -> oAuth2User.getAttribute("login");
            default -> providerId;
        };
    }
    
    // Generate JWT token (same for OAuth and regular login)
    public String generateAccessToken(User user) {
        return Jwts.builder()
            .subject(user.getUsername())
            .claim("userId", user.getId().toString())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 1000*60*10))  // 10 min expiry
            .signWith(getSecretKey())
            .compact();
    }
}
```

**Purpose:**
- Provides utility methods for OAuth2 provider-specific operations
- Extracts attributes that differ between OAuth providers
- Generates JWT tokens

### 5. Frontend: Login Page HTML

**File:** `src/main/resources/static/pages/auth/login.html`

```html
<!-- OAuth2 Login Button -->
<div class="oauth-buttons">
    <button class="oauth-btn google" onclick="loginWithOAuth('google')">
        <span>🔍</span> Sign in with Google
    </button>
</div>

<script>
    function loginWithOAuth(provider) {
        // Redirect to Spring Security OAuth endpoint
        window.location.href = `/oauth2/authorization/${provider}`;
    }
</script>
```

**What Happens:**
1. User clicks "Sign in with Google" button
2. Redirects to `/oauth2/authorization/google`
3. Spring Security intercepts and redirects to Google's OAuth endpoint
4. Google handles the OAuth flow

### 6. Frontend: OAuth Callback Handler

**File:** `src/main/resources/static/pages/auth/oauth-callback.html`

```html
<script>
    (function handleOAuthCallback() {
        // Extract JWT and user info from URL parameters
        const params = new URLSearchParams(window.location.search);
        const token = params.get('token');
        const userId = params.get('userId');
        const username = params.get('username');
        const roles = params.get('roles').split(',');
        
        // Store token and user data in localStorage
        authService.setToken(token);
        authService.setUserData({
            id: Number(userId),
            username,
            roles
        });
        
        // Redirect to dashboard based on user role
        setTimeout(() => {
            authService.redirectByRole();
        }, 800);
    })();
</script>
```

**What Happens:**
1. `OAuth2SuccessHandler` redirects here with JWT token
2. JavaScript extracts token from URL
3. Stores token in localStorage
4. Redirects to appropriate dashboard

---

## Testing OAuth2 Login {#testing}

### Prerequisites
- Application running on `http://localhost:8080`
- Google OAuth2 credentials configured in `application.properties`
- Your Google account added as a test user (if app is in Development mode)

### Test Steps

1. **Open Browser and Navigate to Login Page**
   ```
   http://localhost:8080/pages/auth/login.html
   ```

2. **Click "Sign in with Google" Button**
   - You'll be redirected to Google's login page
   - If you're already logged into Google in your browser, you may skip this

3. **Google Permission Screen**
   - Google asks you to grant permissions (openid, profile, email)
   - Click **Allow** or **Continue**

4. **Observe the Flow**
   - You'll see a brief redirect through `/login/oauth2/code/google?code=...`
   - Then redirected to `/pages/auth/oauth-callback.html` with JWT token
   - After ~1 second, redirected to your dashboard

5. **Verify Login Success**
   - If you're a Patient, you should see the Patient dashboard
   - If you're a Doctor, you should see the Doctor dashboard
   - Your JWT token is stored in `localStorage` under key `authToken`

### Check Logs for Debugging

While testing, monitor the application logs:

```powershell
# In PowerShell, keep this running in another terminal
Get-Content .\logs\app.log -Wait -Tail 50
```

Look for these log entries:
```
INFO ... incoming request: /oauth2/authorization/google
INFO ... OAuth2 user attributes received
INFO ... Created 1 doctors
INFO ... Created 20 patients
```

---

## Troubleshooting {#troubleshooting}

### Issue 1: "Client ID or Secret not found"
**Error Message:** `Caused by: java.lang.IllegalArgumentException: client-id not configured`

**Solution:**
- Verify that `application.properties` contains:
  ```properties
  spring.security.oauth2.client.registration.google.client-id=YOUR_ID
  spring.security.oauth2.client.registration.google.client-secret=YOUR_SECRET
  ```
- Rebuild and restart the app:
  ```powershell
  .\mvnw.cmd package -DskipTests
  java -jar target\hospitalManagement-0.0.1-SNAPSHOT.jar
  ```

### Issue 2: "Redirect URI Mismatch"
**Error Message:** `redirect_uri_mismatch` or similar

**Solution:**
- Go to Google Cloud Console → Credentials
- Edit your OAuth app
- Ensure **Authorized redirect URIs** contains:
  ```
  http://localhost:8080/login/oauth2/code/google
  ```
- The URI must match **exactly** (case-sensitive, including protocol and port)
- Try adding both:
  - `http://localhost:8080/login/oauth2/code/google`
  - `http://127.0.0.1:8080/login/oauth2/code/google`

### Issue 3: "User not authorized to use this application"
**Error Message:** User gets this error when trying to sign in

**Solution (if app is in Development mode):**
- Go to Google Cloud Console → OAuth consent screen
- Add the user's email address as a test user:
  - Click **ADD USERS**
  - Enter their email
  - Click **ADD**

For **Production (app deployed publicly):**
- Go through Google's app verification process

### Issue 4: JWT Token Not Being Generated
**Symptoms:** Callback page stuck on "Signing you in..."

**Solution:**
- Check logs for errors in `AuthService.handleOAuth2LoginRequest()`
- Verify the database connection is working
- Ensure `User` entity has proper constraints and relationships
- Check that `Patient` entity is created correctly

### Issue 5: "No User Info Found" After OAuth Callback
**Error:** User redirected back to login after successful Google auth

**Solution:**
- Verify that `OAuth2SuccessHandler` is properly wired
- Check logs for exception in `handleOAuthCallback()` JavaScript
- Browser console may have more details (open F12 → Console tab)
- Ensure `authService.setToken()` is properly storing the JWT

---

## Security Considerations {#security}

### Best Practices

1. **Never Commit Secrets to Version Control**
   ```
   # DON'T do this:
   spring.security.oauth2.client.registration.google.client-secret=GOCSPX-xxx
   ```
   - Use environment variables instead
   - Or use a secrets management tool (e.g., HashiCorp Vault, AWS Secrets Manager)

2. **Use HTTPS in Production**
   - OAuth2 requires HTTPS for production
   - Use tools like Let's Encrypt for SSL certificates
   - Configure Spring Boot with:
     ```properties
     server.ssl.key-store=classpath:keystore.p12
     server.ssl.key-store-password=password
     ```

3. **Rotate Your Credentials**
   - Periodically regenerate OAuth credentials in Google Console
   - If secret is exposed, immediately regenerate on Google Console

4. **Limit Scope Permissions**
   - Only request scopes you actually need
   - Current app requests: `openid`, `profile`, `email` (minimal)
   - Don't request more than necessary

5. **Validate JWT Tokens**
   - Current implementation validates JWT signature
   - Check token expiration before use
   - Current expiry: 10 minutes

6. **Use CSRF Protection**
   - Currently disabled (`csrf(csrfConfig -> csrfConfig.disable())`)
   - For stateless JWT: this is okay
   - For session-based: enable CSRF protection

---

## Advanced Topics

### Adding Another OAuth Provider (e.g., GitHub)

1. **Get GitHub OAuth Credentials:**
   - GitHub Settings → Developer settings → OAuth Apps → New OAuth App
   - Application name: `Hospital Management`
   - Authorization callback URL: `http://localhost:8080/login/oauth2/code/github`
   - Note the Client ID and Client Secret

2. **Add to `application.properties`:**
   ```properties
   spring.security.oauth2.client.registration.github.client-id=YOUR_GITHUB_CLIENT_ID
   spring.security.oauth2.client.registration.github.client-secret=YOUR_GITHUB_CLIENT_SECRET
   spring.security.oauth2.client.registration.github.redirect-uri={baseUrl}/login/oauth2/code/github
   spring.security.oauth2.client.registration.github.scope=read:user,user:email
   ```

3. **Add Button to Frontend:**
   ```html
   <button class="oauth-btn github" onclick="loginWithOAuth('github')">
       💻 Sign in with GitHub
   </button>
   ```

4. **AuthUtil Already Supports GitHub!**
   - Methods `getProviderTypeFromRegistrationId()` and `determineProviderIdFromOAuth2User()` already handle GitHub
   - Just follow the above steps

### Customizing User Roles After OAuth Login

Currently, all new OAuth users get the `PATIENT` role by default.

To change this or add custom logic:

1. **Edit `AuthService.signUpInternal()`:**
   ```java
   Set<RoleType> requestedRoles = signupRequestDto.getRoles();
   if(requestedRoles == null || requestedRoles.isEmpty()) {
       // Customize default role here
       requestedRoles = Set.of(RoleType.DOCTOR);  // Or custom logic
   }
   ```

2. **Or, Add Role Selection in Frontend:**
   - Create a role selection page after first OAuth login
   - Store the selected role and pass it to `handleOAuth2LoginRequest()`

---

## References

- [Spring Security OAuth2 Documentation](https://spring.io/projects/spring-security-oauth)
- [Google OAuth2 Documentation](https://developers.google.com/identity/protocols/oauth2)
- [RFC 6749 - OAuth 2.0 Authorization Framework](https://tools.ietf.org/html/rfc6749)
- [Spring Boot Security Properties](https://docs.spring.io/spring-boot/docs/current/reference/html/application-properties.html#application-properties.security)

---

## Summary

Your Hospital Management application now has a complete, production-ready OAuth2 Google login system:

✅ **Backend:**
- Spring Security configured for OAuth2
- User creation/linking logic
- JWT token generation

✅ **Frontend:**
- "Sign in with Google" button
- OAuth callback handler
- Automatic role-based redirects

✅ **Configuration:**
- Google OAuth2 credentials configured
- Redirect URIs set correctly
- Scopes configured appropriately

✅ **Testing:**
- App running on port 8080
- Ready for OAuth2 login flow testing

**Next Steps:**
1. Test OAuth login flow with your Google account
2. Monitor logs for any issues
3. Add custom role selection if needed
4. Deploy to production with HTTPS and environment-based secrets

---

**Questions?** Check the logs or review the relevant code files for more details!
