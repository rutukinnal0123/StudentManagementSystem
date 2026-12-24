# Student Management System (Java Web Application)

A complete, layered, secure **Student Management System** built for Apache Tomcat 9 and MySQL 8 using **Java 17**, **Maven**, **Java Servlets**, **JSP/JSTL**, **JDBC (`JdbcTemplate` + `PreparedStatement`)**, **Spring Core (XML IoC / Constructor DI)**, **Spring MVC**, **HttpSession**, **BCrypt**, and **Bootstrap 5**.

> All UI assets (Bootstrap 5.3.3 CSS/JS, custom stylesheet, JavaScript, and SVG logo) are bundled locally — the application works completely offline in a college lab or viva demo.

---

## Key Features

### Administrator Module
- **Admin Login & Logout**: Credentials verified against MySQL `admins` using BCrypt hashes; session regenerated on login to prevent session fixation; CSRF-protected `POST /logout`.
- **Admin Dashboard**: Live statistics pulled from MySQL (total registered students, active courses, gender breakdown, course distribution bars, and recent registrations).
- **View & Search Students**: Responsive table showing Student ID, Name, Age, Gender, Email, Mobile, Course, and Address with keyword search and course filter.
- **Add Student**: Auto-generated Student ID, server-side validation, duplicate username/email protection, and BCrypt password hashing.
- **Edit Student**: Loads existing record before editing; password field is optional on edit (blank keeps the existing hash).
- **Delete Student**: Bootstrap 5 confirmation modal submitting a CSRF-protected `POST` request.

### Student Module
- **Student Registration**: Public form collecting Name, Age, Gender, Email, Mobile, Course, Address, Username, and Password with duplicate username/email checks, BCrypt hashing, and auto-generated Student ID.
- **Student Login & Logout**: Role-separated authentication with regenerated `HttpSession`.
- **Student Dashboard**: Personalized welcome banner and quick navigation cards.
- **View Profile**: Always loaded strictly from the authenticated `HttpSession` student ID (URL query parameters such as `?id=2` are completely ignored).
- **Update Profile**: Students may update **only** `Mobile Number` and `Address`. Protected fields (`Student ID`, `Name`, `Age`, `Gender`, `Email`, `Course`, `Username`) are read-only in the UI, omitted from `StudentProfileUpdateForm`, and excluded from the SQL `UPDATE` statement.

---

## Security Controls Implemented
- **BCrypt password hashing** (`org.mindrot:jbcrypt`, cost factor 10) — zero plaintext passwords.
- **SQL injection prevention** via parameterized `PreparedStatement` queries (`JdbcTemplate` + `PreparedStatementCreator`).
- **CSRF protection** (`CsrfFilter`) using cryptographically random 256-bit tokens validated in constant time on all state-changing requests.
- **Session fixation prevention** via invalidation & recreation of `HttpSession` after login.
- **HttpOnly session cookie** + cookie-only tracking + 30-minute session timeout (`web.xml`).
- **Role-based access control** (`AuthenticationFilter` + controller-level checks).
- **No-cache & security headers** (`SecurityHeadersFilter`: `Cache-Control: no-store`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Content-Security-Policy`).
- **XSS escaping** via JSTL `<c:out>` across all JSP views; zero Java scriptlets.
- **Mass-assignment defense** via dedicated `StudentProfileUpdateForm` DTO (`mobile` and `address` only).
- **Error hygiene** via custom 403/404/500 pages and `GlobalExceptionHandler` (no stack traces leaked).

---

## Technology Stack

| Layer | Technology | Version |
|-------|------------|---------|
| Language | Java (compiled with `--release 17`) | 17 |
| Build Tool | Apache Maven | 3.9+ |
| Web Container | Apache Tomcat | 9.0.x (`javax.servlet`) |
| Servlet API | `javax.servlet-api` | 4.0.1 |
| JSP / JSTL | `javax.servlet.jsp-api` / `jstl` | 2.3.3 / 1.2 |
| Spring Core & MVC | Spring Framework (`spring-context`, `spring-jdbc`, `spring-web`, `spring-webmvc`) | 5.3.39 |
| Database | MySQL Server | 8.0+ |
| JDBC Driver & Pool | `mysql-connector-j` / `commons-dbcp2` | 8.4.0 / 2.12.0 |
| Password Hashing | jBCrypt | 0.4 |
| UI Framework | Bootstrap 5 (bundled locally) | 5.3.3 |

---

## Setup & Installation Guide

### 1. Configure MySQL 8
1. Ensure MySQL Server 8 is running on port `3306`.
2. Open **MySQL Workbench** or a terminal and run [`database/student_management.sql`](database/student_management.sql):
   ```powershell
   mysql -u root -p < database/student_management.sql
   ```
   This creates:
   - Database: `student_management` (`utf8mb4`)
   - Table `admins` (`admin_id`, `username`, `password_hash`)
   - Table `students` (`student_id`, `student_name`, `age`, `gender`, `email`, `mobile`, `course`, `address`, `username`, `password_hash`, `created_at`)
   - One initial administrator account (zero fake student records are inserted).

   > **Default development Admin login:**
   > - Username: `admin`
   > - Password: `Admin@123`
   >
   > **Important:** Change this password before any real/public deployment. You can generate a new BCrypt hash using `com.sms.util.AdminPasswordHashGenerator`.

### 2. Configure Database Credentials
Edit [`src/main/resources/jdbc.properties`](src/main/resources/jdbc.properties) and replace `CHANGE_ME` with your MySQL root (or dedicated app user) password:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/student_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

Alternatively, you can pass credentials via JVM system properties on Tomcat startup (`-Ddb.username=... -Ddb.password=...`) because `applicationContext.xml` uses `system-properties-mode="OVERRIDE"`.

### 3. Open the Project in Visual Studio Code
1. In VS Code, choose **File → Open Folder…** and select `StudentManagementSystem/`.
2. Install the recommended extensions (VS Code prompts automatically from `.vscode/extensions.json`):
   - **Extension Pack for Java** (`vscjava.vscode-java-pack`)
   - **Maven for Java** (`vscjava.vscode-maven`)
   - **Community Server Connectors / Tomcat for Java** (`adashen.vscode-tomcat`)

### 4. Build the WAR File Using Maven
From the project root directory (`StudentManagementSystem/`):

```powershell
mvn clean package
```

This runs all automated JUnit 5 tests and produces:
```
target/StudentManagementSystem.war
```

### 5. Deploy to Apache Tomcat 9
1. Download and extract **Apache Tomcat 9.0.x** (zip/tar.gz) — do **not** use Tomcat 10 or 11 because Tomcat 9 uses `javax.servlet`.
2. Copy the built WAR into Tomcat's `webapps` folder:
   ```powershell
   Copy-Item target\StudentManagementSystem.war C:\path\to\apache-tomcat-9.x\webapps\
   ```
3. Start Tomcat 9:
   ```powershell
   C:\path\to\apache-tomcat-9.x\bin\startup.bat
   ```
4. Wait a few seconds for WAR extraction and context startup, then open:
   ```
   http://localhost:8080/StudentManagementSystem/
   ```

*(Optional HTTPS Production Note: In `src/main/webapp/WEB-INF/web.xml`, add `<secure>true</secure>` inside `<cookie-config>` when serving behind HTTPS.)*

### 6. Using the Application
- **Admin Login**: Switch to the **Admin Login** tab on `/login`, enter `admin` / `Admin@123`, and click **Sign In**. You are redirected to `/app/admin/dashboard`.
- **Student Registration**: On `/login`, click **Create a student account →** (`/register`), complete all fields (password needs 8+ chars with uppercase, lowercase, digit, and special character), and submit. Note your auto-generated Student ID!
- **Student Login**: Switch to **Student Login** on `/login`, enter your registered username and password, and access `/app/student/dashboard`, `/app/student/profile`, and `/app/student/profile/edit`.

---

## URL Route Map

| Route | Handler | Access | Purpose |
|-------|---------|--------|---------|
| `/` or `/home` | `HomeServlet` | Public | Redirects based on session role |
| `GET / POST /login` | `LoginServlet` | Public | Admin & Student login |
| `GET / POST /register` | `RegisterServlet` | Public | Student self-registration |
| `POST /logout` | `LogoutServlet` | Authenticated | CSRF-protected session invalidation |
| `GET /app/admin/dashboard` | `AdminController` | `ADMIN` | Statistics & recent students |
| `GET /app/admin/students` | `AdminController` | `ADMIN` | List, search & filter students |
| `GET /app/admin/students/view?id=` | `AdminController` | `ADMIN` | View single student details |
| `GET / POST /app/admin/students/add` | `AdminController` | `ADMIN` | Add new student |
| `GET / POST /app/admin/students/edit` | `AdminController` | `ADMIN` | Edit existing student |
| `POST /app/admin/students/delete` | `AdminController` | `ADMIN` | Delete student (confirmation modal) |
| `GET /app/student/dashboard` | `StudentController` | `STUDENT` | Student welcome dashboard |
| `GET /app/student/profile` | `StudentController` | `STUDENT` | View own profile (session ID only) |
| `GET /app/student/profile/edit` | `StudentController` | `STUDENT` | Edit Mobile & Address form |
| `POST /app/student/profile/update` | `StudentController` | `STUDENT` | Update Mobile & Address only |

---

## Generating a New Admin BCrypt Hash
After running `mvn package`, execute:

```powershell
java -cp "target/StudentManagementSystem/WEB-INF/classes;target/StudentManagementSystem/WEB-INF/lib/*" `
     com.sms.util.AdminPasswordHashGenerator "NewStrongPassword!1"
```

Insert or update the hash in MySQL:
```sql
UPDATE admins SET password_hash = '<generated-hash>' WHERE username = 'admin';
```

---

## Documentation & Diagrams
- [`documentation/PROJECT_DOCUMENTATION.md`](documentation/PROJECT_DOCUMENTATION.md) — Architecture, security design, module breakdown, and viva Q&A.
- [`documentation/UML_DIAGRAMS.md`](documentation/UML_DIAGRAMS.md) — Use Case, Class, ER, MVC Architecture, and Login/Registration Sequence diagrams (Mermaid).
- [`documentation/TESTING_REPORT.md`](documentation/TESTING_REPORT.md) — Automated test coverage and live verification status.

---

## Troubleshooting
- **`Access denied for user 'root'@'localhost'`**: Update `db.password` in `src/main/resources/jdbc.properties`, rebuild with `mvn clean package`, and redeploy the WAR.
- **`ClassNotFoundException: javax.servlet.*` on Tomcat**: You are likely running Tomcat 10 or 11. Install **Apache Tomcat 9.0.x**.
- **HTTP 403 Invalid Security Token**: Refresh the login/form page so a fresh CSRF token is placed in your session (ensure browser cookies are enabled for `localhost`).
- **Port 8080 already in use**: Edit `conf/server.xml` in Tomcat 9 and change `<Connector port="8080" .../>` to another port such as `8081`.
