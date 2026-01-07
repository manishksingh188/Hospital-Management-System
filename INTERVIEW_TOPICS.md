# Important Interview Topics - Hospital Management System

This document lists all the important topics covered in this project that can be asked in technical interviews.

---

## 1. **Spring Boot Framework**

### Topics:
- **Spring Boot Auto-Configuration**: How Spring Boot automatically configures beans
- **Spring Boot Starter Dependencies**: Understanding starter-parent, starter-web, starter-data-jpa, starter-security
- **Application Properties/YAML**: Configuration management (`application.yml`, `application.properties`)
- **Spring Boot Actuator** (if used)
- **Spring Boot DevTools** (if used)

### Key Files:
- `pom.xml` - Maven dependencies
- `application.yml` - Configuration
- `HospitalManagementApplication.java` - Main application class

---

## 2. **Spring Data JPA**

### Topics:
- **JPA Repository Interface**: Extending `JpaRepository<T, ID>`
- **Query Methods**: Method naming conventions (`findBy`, `findAllBy`, etc.)
- **Custom Queries**: `@Query` annotation with JPQL and native queries
- **Pagination and Sorting**: `Pageable`, `Page`, `PageRequest`
- **Modifying Queries**: `@Modifying` annotation for UPDATE/DELETE operations
- **Projection Queries**: Using DTOs in queries with `new` keyword

### Examples from Code:
```java
// Method naming convention
List<Patient> findByBirthDateBetween(LocalDate startDate, LocalDate endDate);

// JPQL Query
@Query("SELECT p FROM Patient p where p.bloodGroup = ?1")
List<Patient> findByBloodGroup(@Param("bloodGroup") BloodGroupType bloodGroup);

// Native Query
@Query(value = "select * from patient", nativeQuery = true)
Page<Patient> findAllPatients(Pageable pageable);

// DTO Projection
@Query("select new com.codingshuttle.youtube.hospitalManagement.dto.BloodGroupCountResponseEntity(p.bloodGroup, Count(p)) from Patient p group by p.bloodGroup")
List<BloodGroupCountResponseEntity> countEachBloodGroupType();
```

### Key Files:
- `PatientRepository.java`
- `DoctorRepository.java`
- `AppointmentRepository.java`

---

## 3. **JPA/Hibernate Entity Relationships**

### Topics:
- **Entity Mapping**: `@Entity`, `@Table`, `@Id`, `@GeneratedValue`
- **One-to-One Relationship**: `@OneToOne`, `@MapsId`
- **One-to-Many Relationship**: `@OneToMany`, `mappedBy`
- **Many-to-Many Relationship**: `@ManyToMany`, `@JoinTable`
- **Cascade Operations**: `CascadeType.ALL`, `CascadeType.REMOVE`
- **Fetch Types**: `EAGER` vs `LAZY` loading
- **Orphan Removal**: `orphanRemoval = true`
- **Join Fetch**: `LEFT JOIN FETCH` for N+1 problem
- **Database Constraints**: `@UniqueConstraint`, `@Index`
- **Enumerated Types**: `@Enumerated(EnumType.STRING)`
- **Embedded/Element Collection**: `@ElementCollection`

### Examples from Code:
```java
// One-to-One with MapsId
@OneToOne
@MapsId
private User user;

// One-to-Many with Cascade
@OneToMany(mappedBy = "patient", cascade = {CascadeType.REMOVE}, orphanRemoval = true)
private List<Appointment> appointments;

// Many-to-Many with JoinTable
@ManyToMany
@JoinTable(
    name = "my_dpt_doctors",
    joinColumns = @JoinColumn(name = "dpt_id"),
    inverseJoinColumns = @JoinColumn(name = "doctor_id")
)
private Set<Doctor> doctors;
```

### Key Files:
- `Patient.java`
- `Doctor.java`
- `Appointment.java`
- `Department.java`
- `User.java`

---

## 4. **Spring Security**

### Topics:
- **Security Filter Chain**: `SecurityFilterChain` configuration
- **JWT (JSON Web Token)**: Token generation, validation, and extraction
- **JWT Filter**: Custom `OncePerRequestFilter` for JWT authentication
- **OAuth2 Integration**: Google, GitHub, Twitter OAuth2 login
- **Role-Based Access Control (RBAC)**: Roles and permissions
- **Method Security**: `@EnableMethodSecurity`, `@PreAuthorize`, `@Secured`
- **Password Encoding**: `BCryptPasswordEncoder`
- **UserDetailsService**: Custom implementation
- **Authentication Manager**: `AuthenticationManager` bean
- **Session Management**: Stateless sessions with JWT
- **CSRF Configuration**: Disabling CSRF for stateless APIs
- **Exception Handling in Security**: `AccessDeniedHandler`, `AuthenticationException`

### Examples from Code:
```java
// Security Filter Chain
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {
    httpSecurity
        .csrf(csrfConfig -> csrfConfig.disable())
        .sessionManagement(sessionConfig -> 
            sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/v1/public/**").permitAll()
            .requestMatchers("/api/v1/admin/**").hasRole(ADMIN.name())
            .anyRequest().authenticated()
        )
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
}

// JWT Filter
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    // Extracts JWT from Authorization header
    // Validates token and sets SecurityContext
}
```

### Key Files:
- `WebSecurityConfig.java`
- `JwtAuthFilter.java`
- `AuthUtil.java`
- `OAuth2SuccessHandler.java`
- `CustomUserDetailsService.java`
- `RolePermissionMapping.java`

---

## 5. **RESTful API Design**

### Topics:
- **REST Controllers**: `@RestController`, `@RequestMapping`
- **HTTP Methods**: `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`
- **Request/Response DTOs**: Data Transfer Objects pattern
- **ResponseEntity**: Wrapping responses with status codes
- **Path Variables**: `@PathVariable`
- **Request Body**: `@RequestBody`
- **Request Parameters**: `@RequestParam`
- **API Versioning**: `/api/v1/` prefix

### Examples from Code:
```java
@RestController
@RequestMapping("/api/v1/patients")
public class PatientController {
    
    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponseDto> createNewAppointment(
        @RequestBody CreateAppointmentRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(appointmentService.createNewAppointment(requestDto));
    }
}
```

### Key Files:
- `PatientController.java`
- `DoctorController.java`
- `AdminController.java`
- `AuthController.java`

---

## 6. **DTO (Data Transfer Object) Pattern**

### Topics:
- **Why DTOs**: Separation of concerns, API contract, security
- **Request DTOs**: `CreateAppointmentRequestDto`, `SignUpRequestDto`, `LoginRequestDto`
- **Response DTOs**: `PatientResponseDto`, `DoctorResponseDto`, `AppointmentResponseDto`
- **ModelMapper**: Converting entities to DTOs and vice versa
- **DTO Projection in Queries**: Using DTOs directly in JPQL queries

### Key Files:
- All files in `dto/` package
- `AppConfig.java` - ModelMapper bean configuration

---

## 7. **Exception Handling**

### Topics:
- **Global Exception Handler**: `@RestControllerAdvice`
- **Exception Handlers**: `@ExceptionHandler`
- **Custom Exception Classes**: Creating domain-specific exceptions
- **HTTP Status Codes**: Mapping exceptions to appropriate status codes
- **Error Response Structure**: Consistent error response format

### Examples from Code:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiError> handleUsernameNotFoundException(
        UsernameNotFoundException ex) {
        ApiError apiError = new ApiError(
            "Username not found: " + ex.getMessage(), 
            HttpStatus.NOT_FOUND
        );
        return new ResponseEntity<>(apiError, apiError.getStatusCode());
    }
}
```

### Key Files:
- `GlobalExceptionHandler.java`
- `ApiError.java`

---

## 8. **Service Layer Pattern**

### Topics:
- **Service Interface/Implementation**: Business logic separation
- **Transaction Management**: `@Transactional` annotation
- **Service-to-Repository Communication**: Service layer calling repositories
- **Business Logic**: Complex operations in service layer
- **Dependency Injection**: Constructor injection with `@RequiredArgsConstructor`

### Examples from Code:
```java
@Service
@RequiredArgsConstructor
public class PatientService {
    
    private final PatientRepository patientRepository;
    private final ModelMapper modelMapper;
    
    @Transactional
    public PatientResponseDto getPatientById(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new EntityNotFoundException("Patient Not Found"));
        return modelMapper.map(patient, PatientResponseDto.class);
    }
}
```

### Key Files:
- `PatientService.java`
- `DoctorService.java`
- `AppointmentService.java`
- `InsuranceService.java`

---

## 9. **Transaction Management**

### Topics:
- **@Transactional Annotation**: Declarative transaction management
- **Transaction Propagation**: Default behavior and propagation types
- **Read-Only Transactions**: Optimizing read operations
- **Rollback Rules**: When transactions rollback
- **@Modifying with @Transactional**: For bulk update/delete operations

### Examples from Code:
```java
@Transactional
@Modifying
@Query("UPDATE Patient p SET p.name = :name where p.id = :id")
int updateNameWithId(@Param("name") String name, @Param("id") Long id);
```

---

## 10. **Database Design & MySQL**

### Topics:
- **Database Schema Design**: Tables, relationships, constraints
- **Primary Keys**: Auto-increment IDs
- **Foreign Keys**: Referential integrity
- **Indexes**: Performance optimization (`@Index`)
- **Unique Constraints**: `@UniqueConstraint`
- **Data Types**: Choosing appropriate column types
- **Connection Configuration**: Database connection in `application.yml`

---

## 11. **Maven Build Tool**

### Topics:
- **POM (Project Object Model)**: Understanding `pom.xml`
- **Dependency Management**: Managing external libraries
- **Parent POM**: `spring-boot-starter-parent`
- **Maven Plugins**: Compiler plugin, Spring Boot plugin
- **Build Lifecycle**: compile, test, package, install
- **Dependency Scopes**: compile, runtime, test, provided

---

## 12. **Lombok**

### Topics:
- **Code Generation**: Reducing boilerplate code
- **Annotations**:
  - `@Getter`, `@Setter`
  - `@AllArgsConstructor`, `@NoArgsConstructor`
  - `@Builder`
  - `@RequiredArgsConstructor`
  - `@ToString`
  - `@Slf4j` (logging)
- **Annotation Processing**: How Lombok works at compile time

---

## 13. **Java 21 Features**

### Topics:
- **Records** (if used)
- **Pattern Matching** (if used)
- **Text Blocks** (if used)
- **Modern Java Features**: Streams, Optional, Lambda expressions
- **Collections Framework**: List, Set, Map usage

---

## 14. **OAuth2 Integration**

### Topics:
- **OAuth2 Flow**: Authorization code flow
- **OAuth2 Providers**: Google, GitHub, Twitter
- **OAuth2 Client Configuration**: Client ID, Client Secret, Redirect URI
- **OAuth2 Success Handler**: Custom handling after OAuth2 login
- **OAuth2 User Extraction**: Getting user info from OAuth2 providers
- **Multiple Provider Support**: Handling different OAuth2 providers

### Key Files:
- `OAuth2SuccessHandler.java`
- `application.yml` - OAuth2 configuration

---

## 15. **Security Best Practices**

### Topics:
- **Password Hashing**: BCrypt algorithm
- **JWT Token Security**: Token expiration, secret key management
- **Role-Based Access Control**: Roles vs Permissions
- **Method-Level Security**: Securing individual methods
- **CORS Configuration** (if applicable)
- **Input Validation**: Validating user inputs
- **SQL Injection Prevention**: Using parameterized queries

---

## 16. **Architecture Patterns**

### Topics:
- **Layered Architecture**: Controller → Service → Repository
- **Separation of Concerns**: Each layer has specific responsibility
- **Dependency Injection**: Constructor injection pattern
- **Single Responsibility Principle**: Each class has one job
- **DRY (Don't Repeat Yourself)**: Reusable components

---

## 17. **Testing (If Implemented)**

### Topics:
- **Unit Testing**: Testing individual components
- **Integration Testing**: Testing with database
- **Mocking**: Mockito framework
- **Test Annotations**: `@SpringBootTest`, `@DataJpaTest`, `@WebMvcTest`
- **Test Files**: `PatientTests.java`, `InsuranceTests.java`

---

## 18. **Frontend Integration**

### Topics:
- **Static Resource Serving**: Serving HTML, CSS, JS files
- **REST API Consumption**: Frontend calling backend APIs
- **CORS Handling**: Cross-origin requests
- **Authentication Flow**: JWT token storage and usage

---

## 19. **Configuration Management**

### Topics:
- **Application Properties**: `application.properties` vs `application.yml`
- **Profile-Based Configuration**: Different configs for dev/prod
- **Environment Variables**: Externalizing sensitive data
- **Bean Configuration**: `@Configuration`, `@Bean` annotations

---

## 20. **Performance Optimization**

### Topics:
- **Lazy Loading**: `FetchType.LAZY` to avoid N+1 problem
- **Eager Loading**: `FetchType.EAGER` when needed
- **Join Fetch**: `LEFT JOIN FETCH` for efficient data loading
- **Pagination**: Using `Pageable` for large datasets
- **Database Indexing**: Creating indexes on frequently queried columns

---

## Interview Questions You Should Be Ready For:

1. **Explain the architecture of your project**
2. **How does JWT authentication work in your application?**
3. **Explain the relationship between Patient, Doctor, and Appointment entities**
4. **How do you handle transactions in your service layer?**
5. **What is the difference between EAGER and LAZY fetching?**
6. **How does OAuth2 integration work?**
7. **Explain the role-based access control implementation**
8. **How do you handle exceptions globally?**
9. **What is the purpose of DTOs? Why not use entities directly?**
10. **Explain the Security Filter Chain configuration**
11. **How do you prevent N+1 query problem?**
12. **What is the difference between `@Query` with JPQL and native queries?**
13. **How does `@Transactional` work?**
14. **Explain the difference between `@OneToOne`, `@OneToMany`, and `@ManyToMany`**
15. **What is the purpose of `@MapsId` in JPA?**
16. **How do you handle password security?**
17. **Explain the ModelMapper usage**
18. **What is the difference between `@RestController` and `@Controller`?**
19. **How do you implement pagination in your APIs?**
20. **Explain the OAuth2 flow in your application**

---

## Additional Topics to Review:

- **HTTP Methods and Status Codes**
- **REST API Best Practices**
- **Database Normalization**
- **ACID Properties**
- **SOLID Principles**
- **Design Patterns**: Builder, Factory, Singleton (if used)
- **Java Collections Framework**
- **Stream API**
- **Optional Class**
- **Exception Hierarchy in Java**

---

Good luck with your interview! 🚀

