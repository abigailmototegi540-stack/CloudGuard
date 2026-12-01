# Phase 1 — Authentication checkpoint
## Decisions
- Maven: add JDBC, MySQL driver, Spring Security, Thymeleaf and H2/security test dependencies to support persistence, secure sessions, CSRF and isolated tests.
- schema.sql: create users with unique email (username), BCrypt hash, enabled flag and CLIENT default. This supersedes the proposed users column names in database-design.md; other entities remain proposals.
- SecurityConfig: protect all routes except registration/login/CSS; retain CSRF; restrict admin routes; use framework login/logout.
- UserConfig: load users and roles using parameterized SQL.
- RegistrationController: validate email/password, hash password, reject duplicates; public registration cannot choose administrator role.
- AdminController: minimal role verification endpoint, not an admin dashboard.
- register.html: server-rendered form with CSRF token via Thymeleaf.
- application.properties: use environment variables, no committed credentials; localhost only.
- Test configuration: H2 in MySQL compatibility mode for isolated tests; not a substitute for MySQL integration testing.
- StatusControllerTest: verify anonymous redirect and authenticated access.
- index.html: add logout link (Spring Security confirmation page).
## Local setup
In MySQL Workbench run CREATE DATABASE cloudguard; create a dedicated local database user with privileges on cloudguard only. Set CLOUDGUARD_DB_USER and CLOUDGUARD_DB_PASSWORD in IntelliJ run configuration. Optional CLOUDGUARD_DB_URL defaults to jdbc:mysql://localhost:3306/cloudguard. Run mvn test and mvn spring-boot:run. Open http://localhost:8080/register, register with a test email, sign in and verify dashboard. For local role testing only, an authorized database administrator can run UPDATE users SET role='ADMIN' WHERE username='your-test-email'; sign out and back in, then visit /admin/status. Clients should receive 403.
## Limitations
No email verification, password reset, rate limiting, MFA, production TLS, backup storage or tenant isolation yet. Local demo only; never use real confidential data. Tests not executed in this environment. AI-assisted code requires review.
