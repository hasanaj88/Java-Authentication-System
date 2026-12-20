# Java Authentication System — FR01 Portfolio

An independent educational redevelopment of the registration and login feature from a four-person campus e-scooter sharing project (CST8288, Algonquin College, Fall 2025).

Original academic responsibility: Hasan Alzangana — FR01 user registration and login. The original team implementation included a JSP interface, servlet controller, business logic, JDBC data access, and multiple account types.

## Capabilities

- Registration with input checks, normalized email, matching passwords, and database-enforced unique accounts.
- Password storage using PBKDF2-HMAC-SHA256 with 600,000 iterations, independent random salts, and constant-time digest comparison.
- JDBC prepared statements and an explicit data-access interface.
- Login with generic credential failure messages, fresh sessions after login, and POST-based logout that invalidates the server session.
- Server-side active-role checks; a requested Sponsor or Maintainer role does not grant privilege. All new accounts start as USER; a trusted database administrator must review and grant any elevated demo roles outside the application.
- Session-bound CSRF tokens, HttpOnly cookies, SameSite=Lax on Tomcat, cookie-only session tracking, 15-minute idle timeout, HTTPS required by default, and response security headers.
- Bounded single-instance throttling of authentication requests.
- JSP views under WEB-INF, escaped user output, and a basic keyboard-friendly interface.

## Architecture

```text
JSP presentation (WEB-INF/views)
         |
AuthController / SecurityFilter
         |
AuthService + PasswordHasher
         |
UserDao / JdbcUserDao
         |
MySQL (new FR01 demo database)
```

Java 21, Java Servlets 4.0 (javax.servlet), JSP/JSTL, JDBC, MySQL, Maven WAR, Apache Tomcat 9. The standalone version deliberately keeps the Servlet/JSP stack used in the course.

## Run locally

### Prerequisites

- JDK 21 (not only a JRE)
- Apache Maven
- Apache Tomcat 9 with current security updates
- MySQL 8.x, with a fresh demo database

1. As a database administrator, review and run `database/schema.sql` on a new test database. Do not use the original group database or import its plaintext passwords.
2. Provision a dedicated database application account. Grant SELECT on the demo users table and INSERT only on `name,email,password_hash,requested_role`. Do not grant UPDATE, DELETE, DDL or server-wide privileges. Use a separate trusted account for any role approval. Use a secured database connection when it is not confined to your local development machine.
3. Set environment variables in the process that starts Tomcat. Example for Windows CMD (replace placeholders with your own local settings; do not commit them):

```bat
set "FR01_DB_URL=jdbc:mysql://localhost:3306/fr01_demo"
set "FR01_DB_USER=YOUR_DEMO_DB_USER"
set "FR01_DB_PASSWORD=YOUR_LOCAL_PASSWORD"
```

For a strictly local, direct development connection only, you may additionally set:

```bat
set "FR01_ALLOW_LOCAL_HTTP=true"
```

This exception is intended only when Tomcat is bound to loopback, not behind a proxy and never exposed on the network. Otherwise leave it unset and configure HTTPS on Tomcat. A production deployment needs tested HTTPS/session-cookie configuration, trusted proxy handling and an approved security review.

4. Build:

```bash
mvn clean package
```

5. Deploy `target/java-authentication-system.war` to Tomcat (the WAR and generated files are excluded from Git). Start Tomcat with the environment above. For the local HTTP exception only, visit `http://localhost:8080/java-authentication-system/auth`. Otherwise use your configured HTTPS address followed by `/java-authentication-system/auth`.

## Verify the core

From the project root, use a JDK 21:

```bash
java tools/RunCoreTests.java
```

The dependency-free harness compiles the non-servlet Java sources in a temporary directory and runs core checks against a fake DAO. It does not need Maven, a servlet container, or a live database. See `docs/verification.md` for the exact verification scope and remaining manual integration tests.

## Limitations

Educational portfolio prototype, not production identity infrastructure. It does not implement MFA, email verification, recovery/reset, an administration UI, persistent/distributed throttling, absolute session limits, or production auditing/monitoring. The role-specific pages are demonstration areas, not scooter management features. Database, deployment and browser integration must be verified before exposure to real users. No guarantee of OWASP compliance or full security is claimed.

## Security references

- [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
- [OWASP Session Management Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html)

## Attribution

Original academic FR01 contributor: Hasan Alzangana. This independent, AI-assisted redevelopment is a portfolio learning exercise and does not claim authorship of the original team project or include its proprietary course materials.
