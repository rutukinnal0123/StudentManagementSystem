# Testing & Verification Report

## 1. Automated Build & Unit / Integration Tests
Executed with **Apache Maven 3.9.16**, **JDK 21** compiling with `--release 17` (`target/StudentManagementSystem.war`).

| Test Suite | Tests Run | Passed | Errors / Failures | Coverage |
|------------|-----------|--------|-------------------|----------|
| `SpringContextAndDaoTest` | 4 | 4 | 0 | Loads real `applicationContext.xml` (all 7 Spring Core beans wired via constructor DI), BCrypt salting & shipped admin hash verification, SQL injection payloads rejected, full CRUD lifecycle (register, duplicate checks, login, student contact-only update, admin edit preserving/resetting password, dashboard stats, search, delete). Uses H2 `MODE=MySQL` in `test` scope ONLY (never packaged in WAR). |
| `ServiceAndValidationTest` | 3 | 3 | 0 | All `ValidationUtil` rules (name, age, gender, email, mobile, course, address, username, password strength, confirm password, contact update). |
| `SecurityAndServletTest` | 7 | 7 | 0 | `SecurityHeadersFilter` (`no-store`, `X-Frame-Options`, `nosniff`, static asset caching), `CsrfFilter` (403 on missing/wrong token, pass on valid token), `AuthenticationFilter` (unauth redirect, cross-role 403), `LoginServlet` (session invalidation/regeneration, CSRF rotation, no password in session), `RegisterServlet` (PRG + Student ID flash), `LogoutServlet` (POST-only invalidation + `JSESSIONID` cookie expiry, GET ignored), `HomeServlet`. |
| `ControllerMvcTest` | 4 | 4 | 0 | Spring `MockMvc` tests for `AdminController` and `StudentController`: student profile ignores `?id=999`, profile update ignores tampered restricted fields (`studentName`, `course`, `email`, `age`, `gender`, `username`, `studentId`), missing student returns 404, cross-role access returns 403. |
| **Total** | **18** | **18** | **0** | **All Passed** |

### Issues Found & Fixed During Testing
1. **Missing `hamcrest` test dependency**: Spring `MockMvc` references `org.hamcrest.Matcher`. Added `org.hamcrest:hamcrest:2.2` in `<scope>test</scope>` only.
2. **`GeneratedKeyHolder` returning multiple keys**: Updated `JdbcStudentDao.insert(...)` to request `new String[]{"student_id"}` and safely extract `student_id` even if a JDBC driver returns multiple generated columns.
3. **Numeric search assertion**: `search("1", "")` matched both student ID `#1` and another student whose mobile/address contained `"1"`. Updated test to verify ID inclusion plus exact mobile-prefix search (`"987650"`).
4. **UI polish from live browser inspection**: Fixed `.form-select` right padding (`2.35rem`) and `appearance: none`, shortened the password placeholder to `"Min 8 chars (e.g. Pass@123)"` to prevent clipping, and brightened branding subtitles (`#bfdbfe`) for crisp contrast on the navy panel.

---

## 2. Live Apache Tomcat 9.0.125 Deployment Verification
Deployed the packaged `target/StudentManagementSystem.war` onto **Apache Tomcat 9.0.125** (`http://localhost:8080/StudentManagementSystem/`):
- WAR deployed cleanly in **15.3 seconds** with zero exceptions or warnings.
- Spring Core `ContextLoaderListener` initialized `Root WebApplicationContext` in **1.9 seconds**.
- Spring MVC `DispatcherServlet` (`springMvcDispatcher`) initialized in **3.6 seconds**.
- Verified live HTTP responses:
  - `GET /` → `302` redirect to `/StudentManagementSystem/login`
  - `GET /login` → `200` (`Cache-Control: no-store, no-cache, must-revalidate, max-age=0`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`)
  - `GET /register` → `200` (same security headers)
  - `GET /app/admin/dashboard` (unauthenticated) → `302` to `/StudentManagementSystem/login?auth=required`
  - `GET /app/student/profile` (unauthenticated) → `302` to `/StudentManagementSystem/login?auth=required`
  - `POST /login` (missing CSRF token) → `403 Forbidden` (`Invalid Security Token`)
  - `POST /login` (valid 256-bit CSRF token, before MySQL password configured) → `200` with safe friendly error message (*"Unable to connect to the database right now..."*); zero stack trace or credential leakage.
  - Static assets (`bootstrap.min.css`, `bootstrap.bundle.min.js`, `style.css`, `app.js`, `logo.svg`) → all `200 OK` (no `no-store`).
  - `GET /does-not-exist` → `404` custom error page.
- Verified packaged `WEB-INF/lib`: contains zero `jakarta.servlet` JARs and zero test JARs (`junit`, `mockito`, `h2`, `spring-test`, `hamcrest`).

---

## 3. Screenshots (Actual Running Application on Tomcat 9)

### Login Page
![Login Page](screenshots/login-page.png)

### Admin Dashboard (Live MySQL 8 + Tomcat 9)
![Admin Dashboard](screenshots/admin-dashboard.png)

### Student Registration Page
![Student Registration Page](screenshots/register-page.png)

*(Note: In the Chromium 152 embedded WebView screenshot above, the native `<select>` dropdown displays a small secondary `▼` below the text. In standard desktop Chrome, Edge, and Firefox, Bootstrap 5's `.form-select` renders a single right-aligned chevron at uniform 44px height.)*

---

## 4. Live MySQL 8.0.46 + Apache Tomcat 9.0.125 End-to-End Verification
A project-local isolated **MySQL Community Server 8.0.46** instance was initialized in `mysql-local/` on `127.0.0.1:3307` (leaving the system `MySQL81` service on port `3306` untouched), `database/student_management.sql` was imported, and `src/main/resources/jdbc.properties` was configured with a least-privilege `sms_app` user (`SELECT, INSERT, UPDATE, DELETE` on `student_management.*`).

All 18 live HTTP + MySQL 8 verification checks passed:
1. Admin invalid login rejected with generic safe error.
2. Admin SQL injection (`' OR '1'='1`) blocked.
3. Admin valid login (`admin` / `Admin@123`) → `302 /app/admin/dashboard`.
4. Admin Dashboard returned `200 OK` with title and live stats.
5. Student registration via `POST /register` persisted a real row in MySQL 8 (`302 /login?registered=true&type=student`).
6. Duplicate email registration rejected.
7. Direct MySQL 8 query confirmed `password_hash` starts with `$2a$10$` (never plaintext).
8. Student login → `302 /app/student/dashboard`.
9. Student accessing `/app/admin/dashboard` returned `403 Forbidden`.
10. Student viewing `/app/student/profile?id=999` ignored `?id=999` and showed only own profile.
11. Tampered `POST /app/student/profile/update` (adding `studentName`, `course`, `email`) updated **only** `mobile` and `address`.
12. Verified in MySQL 8 that `student_name`, `course`, and `email` stayed completely unchanged.
13. Admin student list displayed the registered student.
14. Admin edit (`POST /app/admin/students/edit` with blank password) succeeded.
15. Verified updated `age` and `course` directly in MySQL 8.
16. Admin delete (`POST /app/admin/students/delete`) removed the test record.
17. Verified `students` table is back to `0` rows (no fake/test student data left behind).
18. Admin `POST /logout` invalidated the session; revisiting `/app/admin/dashboard` redirected to `/login?auth=required`.

*(To test against a different MySQL 8 server such as `MySQL81`, update `db.url`, `db.username`, and `db.password` in `src/main/resources/jdbc.properties` and run `.\run.bat`.)*
