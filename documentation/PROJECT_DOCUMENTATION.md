# Student Management System — Project Documentation

## 1. Project Overview
The **Student Management System (SMS)** is a college-level full-stack Java Web Application designed to digitize student enrollment, record management, and self-service profile updates. It implements a strict layered MVC architecture using **Java 17**, **Servlets**, **JSP/JSTL**, **JDBC**, **Spring Core (XML IoC)**, **Spring MVC**, **HttpSession**, **BCrypt**, **Bootstrap 5**, and **MySQL 8** deployed on **Apache Tomcat 9**.

---

## 2. Layered Architecture

```
Browser (HTML / CSS / JS / Bootstrap 5)
        │
        ▼
Servlet Filters (web.xml order)
  1. CharacterEncodingFilter (UTF-8)
  2. SecurityHeadersFilter (no-store, CSP, X-Frame-Options, nosniff)
  3. CsrfFilter (256-bit synchronizer token on POST/PUT/DELETE/PATCH)
  4. AuthenticationFilter (protects /app/* with role checks)
        │
        ├──► Java Servlets (/home, /login, /register, /logout)
        │       └── retrieves Spring beans via WebApplicationContextUtils
        │
        └──► Spring MVC DispatcherServlet (/app/*)
                ├── AdminController (@Controller, /admin/**)
                └── StudentController (@Controller, /student/**)
                        │
                        ▼
                Service Layer (Business Logic & Validation)
                  ├── AdminService / AdminServiceImpl
                  └── StudentService / StudentServiceImpl
                        │
                        ▼
                DAO Layer (Data Access)
                  ├── AdminDao / JdbcAdminDao
                  └── StudentDao / JdbcStudentDao
                        │
                        ▼
                JDBC Layer (Spring JdbcTemplate + PreparedStatement + DBCP2 DataSource)
                        │
                        ▼
                MySQL 8 Database (`student_management`)
```

---

## 3. How Every Required Technology Is Practically Implemented

1. **Java 17**: Compiled with `<maven.compiler.release>17</maven.compiler.release>`; uses modern language features (`Set.of`, pattern matching `instanceof`, lambdas).
2. **Maven**: Manages dependencies, test execution (`maven-surefire-plugin`), Java 17 compilation, and WAR packaging (`maven-war-plugin`).
3. **Apache Tomcat 9 (`javax.servlet`)**: Configured via Servlet 4.0 `web.xml`; no `jakarta.servlet` dependencies exist anywhere in the project.
4. **MySQL 8**: Persistent storage in `student_management` with `admins` and `students` tables, primary keys, auto-increment IDs, unique constraints, and `CHECK` constraints (`database/student_management.sql`).
5. **JDBC**:
   - Connection pooling via Apache Commons DBCP2 `BasicDataSource`.
   - `JdbcTemplate` with parameterized SQL (`PreparedStatement`).
   - Explicit `PreparedStatementCreator` + `Statement.RETURN_GENERATED_KEYS` + `GeneratedKeyHolder` in `JdbcStudentDao.insert(...)`.
6. **Java Servlets**:
   - `HomeServlet` (`/home`)
   - `LoginServlet` (`/login`)
   - `RegisterServlet` (`/register`)
   - `LogoutServlet` (`/logout`)
   All extend `HttpServlet` and obtain Spring beans from `ContextLoaderListener`'s root `WebApplicationContext`.
7. **JSP & JSTL**: Dedicated JSP views for Login, Registration, Admin Dashboard, Student List, Add/Edit Student Form, View Student Details, Student Dashboard, View Profile, Edit Profile, and 403/404/500 error pages. All use EL + JSTL `<c:out>` escaping; zero SQL or Java scriptlets inside JSPs.
8. **HttpSession**:
   - Stores `userId`, `username`, `displayName`, `role`, and `csrfToken` (never passwords or password hashes).
   - 30-minute timeout + `HttpOnly` cookie + `COOKIE` tracking mode.
   - Regenerates session ID on successful login (`SessionUtils.createAuthenticatedSession`).
   - Invalidated and cookie expired on `POST /logout`.
9. **Spring Core (XML IoC & Constructor Injection)**:
   - Configured in `src/main/resources/applicationContext.xml`.
   - Declares `dataSource`, `jdbcTemplate`, `passwordEncoder`, `adminDao`, `studentDao`, `adminService`, and `studentService`.
   - Uses `<constructor-arg>` constructor injection so dependencies are explicit, immutable (`final`), and unit-testable.
10. **Spring MVC**:
    - `DispatcherServlet` mapped to `/app/*` using `/WEB-INF/spring-mvc.xml`.
    - `AdminController` and `StudentController` use `@Controller`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@RequestParam`, `@ModelAttribute`, and `@Autowired`.
    - `InternalResourceViewResolver` maps logical view names to `/WEB-INF/views/*.jsp`.
    - `GlobalExceptionHandler` (`@ControllerAdvice`) handles errors cleanly.
11. **BCrypt Password Security**: `com.sms.util.PasswordEncoder` wraps `org.mindrot.jbcrypt.BCrypt` with configurable cost factor `10` injected via Spring XML.
12. **Bootstrap 5**: Locally bundled Bootstrap 5.3.3 paired with custom blue-and-white academic CSS (`css/style.css`) and CSP-compliant JS (`js/app.js`).

---

## 4. Database Schema

### Table `admins`
| Column | Type | Constraints | Purpose |
|--------|------|-------------|---------|
| `admin_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Unique admin ID |
| `username` | `VARCHAR(50)` | `NOT NULL UNIQUE` | Login username |
| `password_hash` | `VARCHAR(100)` | `NOT NULL` | BCrypt hash (`$2a$10$...`) |

### Table `students`
| Column | Type | Constraints | Purpose |
|--------|------|-------------|---------|
| `student_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Auto-generated Student ID |
| `student_name` | `VARCHAR(100)` | `NOT NULL` | Full name |
| `age` | `INT` | `NOT NULL CHECK (age BETWEEN 15 AND 100)` | Age |
| `gender` | `VARCHAR(10)` | `NOT NULL CHECK (gender IN ('Male','Female','Other'))` | Gender |
| `email` | `VARCHAR(120)` | `NOT NULL UNIQUE` | Unique email |
| `mobile` | `VARCHAR(20)` | `NOT NULL` | Editable contact mobile |
| `course` | `VARCHAR(100)` | `NOT NULL` | Enrolled course |
| `address` | `VARCHAR(500)` | `NOT NULL` | Editable residential address |
| `username` | `VARCHAR(50)` | `NOT NULL UNIQUE` | Unique login username |
| `password_hash` | `VARCHAR(100)` | `NOT NULL` | BCrypt hash |
| `created_at` | `TIMESTAMP` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | Registration timestamp |

---

## 5. Input Validation Rules
Centralized in `com.sms.util.ValidationUtil` and enforced server-side:
- **Full Name**: 2–100 characters; letters, spaces, `.`, `'`, `-`.
- **Age**: Whole number between `15` and `100`.
- **Gender**: `Male`, `Female`, or `Other`.
- **Email**: Valid format, max 120 chars, normalized lowercase, unique.
- **Mobile**: Optional leading `+`, digits/spaces/hyphens, 10–15 digits total.
- **Course**: 2–100 characters.
- **Address**: 5–500 characters.
- **Username**: 4–50 characters (`A-Z`, `a-z`, `0-9`, `.`, `_`, `-`), unique.
- **Password**: 8–72 bytes; must include uppercase, lowercase, digit, and special character. (Optional on Admin Edit.)

---

## 6. Key Viva Questions & Answers

1. **Why use both Java Servlets and Spring MVC?**
   Servlets handle entry/authentication lifecycle endpoints (`/home`, `/login`, `/register`, `/logout`), while Spring MVC (`DispatcherServlet` at `/app/*`) powers the structured Admin CRUD and Student Profile modules. Both share the exact same Spring Core root context (`ContextLoaderListener`).
2. **How do Servlets access Spring Core beans?**
   Inside `init()`, each Servlet calls `WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext())` and retrieves `adminService` / `studentService`.
3. **Why use Constructor Injection instead of Field Injection?**
   Constructor injection guarantees required dependencies are non-null (`final`), makes dependencies obvious, and allows easy unit testing with mocks without starting a Spring container.
4. **How do you prevent SQL Injection?**
   Every SQL query uses parameterized placeholders (`?`) via `JdbcTemplate` / `PreparedStatementCreator`. User input is never concatenated into SQL strings.
5. **How do you prevent a student from viewing another student's profile?**
   `StudentController.viewProfile` never reads an `id` request parameter. It reads `userId` exclusively from the server-side `HttpSession`.
6. **How do you prevent a student from changing their course or name via DevTools/curl?**
   Three layers of defense: (a) UI displays restricted fields as read-only text without `<input>` tags, (b) `StudentProfileUpdateForm` only has `mobile` and `address` properties, and (c) `JdbcStudentDao.updateContactInfo` runs `UPDATE students SET mobile = ?, address = ? WHERE student_id = ?`.
7. **How is Session Fixation prevented?**
   After verifying credentials, `SessionUtils.createAuthenticatedSession` invalidates any existing session, creates a new `HttpSession`, and rotates the CSRF token.
8. **Why is Tomcat 9 required instead of Tomcat 10?**
   Tomcat 9 implements Servlet 4.0 (`javax.servlet.*`), matching Spring Framework 5.3 and JSTL 1.2. Tomcat 10+ switched to `jakarta.servlet.*`.
