# UML & Architecture Diagrams — Student Management System

These diagrams use standard Mermaid syntax and render automatically in GitHub, VS Code (with Markdown Preview Mermaid Support), and documentation portals.

---

## 1. Use Case Diagram

```mermaid
flowchart LR
    Admin["Administrator"]
    Student["Student"]
    Guest["Guest / New Student"]

    subgraph SMS["Student Management System"]
        UC_Login(["Login (Admin / Student)"])
        UC_Logout(["Logout"])
        UC_Reg(["Register Account"])
        UC_AdminDash(["View Admin Dashboard & Stats"])
        UC_List(["View & Search All Students"])
        UC_Add(["Add New Student"])
        UC_Edit(["Update Student Record"])
        UC_Delete(["Delete Student Record"])
        UC_StuDash(["View Student Dashboard"])
        UC_ViewProf(["View Own Profile"])
        UC_EditProf(["Update Mobile & Address"])
    end

    Guest --> UC_Reg
    Guest --> UC_Login

    Admin --> UC_Login
    Admin --> UC_AdminDash
    Admin --> UC_List
    Admin --> UC_Add
    Admin --> UC_Edit
    Admin --> UC_Delete
    Admin --> UC_Logout

    Student --> UC_Login
    Student --> UC_StuDash
    Student --> UC_ViewProf
    Student --> UC_EditProf
    Student --> UC_Logout
```

---

## 2. Class Diagram

```mermaid
classDiagram
    class Admin {
        -int adminId
        -String username
        -String passwordHash
        +getAdminId() int
        +getUsername() String
        +getPasswordHash() String
    }

    class Student {
        -int studentId
        -String studentName
        -int age
        -String gender
        -String email
        -String mobile
        -String course
        -String address
        -String username
        -String passwordHash
        -Timestamp createdAt
        +getInitials() String
        +getFormattedCreatedAt() String
    }

    class StudentRegistrationForm {
        -String studentName
        -String age
        -String gender
        -String email
        -String mobile
        -String course
        -String address
        -String username
        -String password
        -String confirmPassword
        +clearPasswords()
    }

    class StudentAdminForm {
        -Integer studentId
        -String studentName
        -String age
        -String gender
        -String email
        -String mobile
        -String course
        -String address
        -String username
        -String password
        +fromStudent(Student) StudentAdminForm
        +clearPassword()
    }

    class StudentProfileUpdateForm {
        -String mobile
        -String address
    }

    class PasswordEncoder {
        -int costFactor
        +encode(String) String
        +matches(String, String) boolean
    }

    class AdminDao {
        <<interface>>
        +findByUsername(String) Optional~Admin~
        +findById(int) Optional~Admin~
        +countAdmins() int
    }

    class StudentDao {
        <<interface>>
        +insert(Student) int
        +findById(int) Optional~Student~
        +findByUsername(String) Optional~Student~
        +findAll() List~Student~
        +search(String, String) List~Student~
        +updateByAdmin(Student, boolean) boolean
        +updateContactInfo(int, String, String) boolean
        +deleteById(int) boolean
        +countAll() int
    }

    class JdbcAdminDao {
        -JdbcTemplate jdbcTemplate
    }

    class JdbcStudentDao {
        -JdbcTemplate jdbcTemplate
    }

    class AdminService {
        <<interface>>
        +authenticate(String, String) Optional~Admin~
        +getDashboardStats() DashboardStats
        +getAllStudents() List~Student~
        +addStudent(StudentAdminForm) int
        +updateStudent(StudentAdminForm)
        +deleteStudent(int)
    }

    class StudentService {
        <<interface>>
        +registerStudent(StudentRegistrationForm) int
        +authenticate(String, String) Optional~Student~
        +getProfileBySessionId(int) Optional~Student~
        +updateContactInfo(int, String, String)
    }

    class AdminServiceImpl
    class StudentServiceImpl

    class LoginServlet {
        -AdminService adminService
        -StudentService studentService
    }

    class RegisterServlet {
        -StudentService studentService
    }

    class LogoutServlet

    class AdminController {
        -AdminService adminService
    }

    class StudentController {
        -StudentService studentService
    }

    AdminDao <|.. JdbcAdminDao
    StudentDao <|.. JdbcStudentDao
    AdminService <|.. AdminServiceImpl
    StudentService <|.. StudentServiceImpl

    AdminServiceImpl --> AdminDao
    AdminServiceImpl --> StudentDao
    AdminServiceImpl --> PasswordEncoder
    StudentServiceImpl --> StudentDao
    StudentServiceImpl --> PasswordEncoder

    JdbcAdminDao ..> Admin
    JdbcStudentDao ..> Student

    LoginServlet --> AdminService
    LoginServlet --> StudentService
    RegisterServlet --> StudentService
    AdminController --> AdminService
    AdminController ..> StudentAdminForm
    StudentController --> StudentService
    StudentController ..> StudentProfileUpdateForm
```

---

## 3. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    ADMINS {
        int admin_id PK "AUTO_INCREMENT"
        varchar_50 username UK "NOT NULL"
        varchar_100 password_hash "NOT NULL (BCrypt)"
    }

    STUDENTS {
        int student_id PK "AUTO_INCREMENT"
        varchar_100 student_name "NOT NULL"
        int age "NOT NULL (15-100)"
        varchar_10 gender "NOT NULL (Male/Female/Other)"
        varchar_120 email UK "NOT NULL"
        varchar_20 mobile "NOT NULL"
        varchar_100 course "NOT NULL"
        varchar_500 address "NOT NULL"
        varchar_50 username UK "NOT NULL"
        varchar_100 password_hash "NOT NULL (BCrypt)"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
    }
```

> Note: `ADMINS` and `STUDENTS` are independent authentication entities separated by role (`ADMIN` vs `STUDENT`). Administrators manage `STUDENTS` rows through application-level authorization enforced by `AuthenticationFilter` and `AdminController`.

---

## 4. MVC Architecture Diagram

```mermaid
flowchart TD
    Browser["Client Browser (Bootstrap 5 + JS)"]

    subgraph Tomcat9["Apache Tomcat 9 Container"]
        subgraph Filters["Servlet Filter Chain"]
            F1["CharacterEncodingFilter (UTF-8)"]
            F2["SecurityHeadersFilter (CSP, no-store)"]
            F3["CsrfFilter (Token Check)"]
            F4["AuthenticationFilter (Session & Role)"]
        end

        subgraph WebLayer["Web Layer"]
            Servlets["Java Servlets\n(/home, /login, /register, /logout)"]
            Dispatcher["Spring MVC DispatcherServlet\n(/app/*)"]
            AdminCtrl["AdminController"]
            StuCtrl["StudentController"]
            JSP["JSP + JSTL Views\n(/WEB-INF/views/*.jsp)"]
        end

        subgraph SpringCore["Spring Core Root Context (applicationContext.xml)"]
            Services["AdminServiceImpl & StudentServiceImpl\n(+ ValidationUtil)"]
            Encoder["PasswordEncoder\n(BCrypt, cost 10)"]
            DAOs["JdbcAdminDao & JdbcStudentDao"]
            JdbcT["JdbcTemplate"]
            Pool["BasicDataSource\n(DBCP2 Pool)"]
        end
    end

    DB[("MySQL 8\nstudent_management")]

    Browser -->|HTTP Request| F1
    F1 --> F2 --> F3
    F3 -->|/login, /register, /logout| Servlets
    F3 -->|/app/*| F4 --> Dispatcher
    Dispatcher --> AdminCtrl
    Dispatcher --> StuCtrl
    Servlets --> Services
    AdminCtrl --> Services
    StuCtrl --> Services
    Services --> Encoder
    Services --> DAOs
    DAOs --> JdbcT --> Pool -->|JDBC PreparedStatement| DB
    Servlets --> JSP
    AdminCtrl --> JSP
    StuCtrl --> JSP
    JSP -->|Escaped HTML Response| Browser
```

---

## 5. Sequence Diagram — Login Flow

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant CsrfFilter
    participant LoginServlet
    participant Service as AdminService / StudentService
    participant DAO as JdbcAdminDao / JdbcStudentDao
    participant DB as MySQL 8
    participant BCrypt as PasswordEncoder
    participant Session as HttpSession

    User->>Browser: Open /login & choose role tab
    Browser->>CsrfFilter: GET /login
    CsrfFilter->>Session: Ensure session + CSRF token
    CsrfFilter->>LoginServlet: forward
    LoginServlet-->>Browser: login.jsp (with hidden _csrf)

    User->>Browser: Submit username, password, loginType
    Browser->>CsrfFilter: POST /login (_csrf + credentials)
    CsrfFilter->>CsrfFilter: Constant-time CSRF check
    CsrfFilter->>LoginServlet: doPost()
    LoginServlet->>Service: authenticate(username, rawPassword)
    Service->>DAO: findByUsername(username)
    DAO->>DB: SELECT ... WHERE LOWER(username) = LOWER(?)
    DB-->>DAO: Record with password_hash (or empty)
    DAO-->>Service: Optional<User>
    Service->>BCrypt: matches(rawPassword, passwordHash)
    BCrypt-->>Service: true / false

    alt Valid Credentials
        Service-->>LoginServlet: Optional.of(user)
        LoginServlet->>Session: Invalidate old session & create new HttpSession
        LoginServlet->>Session: Store userId, username, displayName, role, new csrfToken
        LoginServlet-->>Browser: 302 Redirect to /app/admin/dashboard or /app/student/dashboard
    else Invalid Credentials
        Service-->>LoginServlet: Optional.empty()
        LoginServlet-->>Browser: forward login.jsp with generic error message
    end
```

---

## 6. Sequence Diagram — Student Registration Flow

```mermaid
sequenceDiagram
    actor Guest as New Student
    participant Browser
    participant CsrfFilter
    participant RegisterServlet
    participant StudentService
    participant Validator as ValidationUtil
    participant Encoder as PasswordEncoder
    participant StudentDao as JdbcStudentDao
    participant DB as MySQL 8

    Guest->>Browser: Navigate to /register
    Browser->>CsrfFilter: GET /register
    CsrfFilter->>RegisterServlet: attach csrfToken & forward
    RegisterServlet-->>Browser: register.jsp

    Guest->>Browser: Fill form & click Register Account
    Browser->>CsrfFilter: POST /register (_csrf + form fields)
    CsrfFilter->>CsrfFilter: Verify _csrf token
    CsrfFilter->>RegisterServlet: doPost()
    RegisterServlet->>StudentService: registerStudent(form)
    StudentService->>Validator: Validate all fields + password strength + confirmPassword
    alt Validation Failed
        Validator-->>StudentService: fieldErrors
        StudentService-->>RegisterServlet: throw ValidationException
        RegisterServlet-->>Browser: forward register.jsp (passwords cleared, errors shown)
    else Validation Passed
        StudentService->>StudentDao: existsByUsername(username)
        StudentDao->>DB: SELECT COUNT(*) ...
        StudentService->>StudentDao: existsByEmail(email)
        StudentDao->>DB: SELECT COUNT(*) ...
        alt Duplicate Username or Email
            StudentService-->>RegisterServlet: throw DuplicateResourceException
            RegisterServlet-->>Browser: forward register.jsp with error message
        else Unique Record
            StudentService->>Encoder: encode(rawPassword)
            Encoder-->>StudentService: BCrypt hash ($2a$10$...)
            StudentService->>StudentDao: insert(student)
            StudentDao->>DB: INSERT INTO students (...) VALUES (?, ?, ...)
            DB-->>StudentDao: Auto-generated student_id
            StudentDao-->>StudentService: studentId
            StudentService-->>RegisterServlet: studentId
            RegisterServlet-->>Browser: 302 Redirect /login?registered=true&type=student (flash Student ID)
        end
    end
```
