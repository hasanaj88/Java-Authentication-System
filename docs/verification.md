# Verification and security review

## Original issues addressed in the independent version

| Finding in the academic copy | Replacement |
| --- | --- |
| Password field stored and compared as plaintext | PBKDF2 with unique salt and constant-time comparison |
| Role chosen at registration became the active role | Requested role stored separately; active role defaults to USER |
| Session DTO included password hash field | Session stores only the user ID and form token |
| Login reused existing session | Existing session invalidated and new session created |
| Logout link existed but controller lacked logout action | POST logout validates CSRF and invalidates session |
| Role-specific navigation was not equivalent to server authorization | Guard role-specific servlet routes and reload current role from database |
| User-provided values rendered without explicit escaping | JSTL c:out for dynamic rendered content |
| XML build descriptor malformed | New XML POM for Java 21/Tomcat 9 |
| Connection settings distributed with source | Environment variables; no actual configuration committed |

## Executed

The core harness ran on Java 21 and compiled the non-web classes. 23 assertions passed:
- Different salt and hash for identical passwords.
- No plaintext in encoded password, correct verification, rejected wrong passwords, rejected legacy plaintext and unexpected iteration counts.
- Registration with an elevated role request retained USER privileges.
- Duplicate account rejection and successful/failed login.
- Unknown-account rejection, invalid roles, short password and confirmation mismatch.
- Correct, wrong and missing CSRF token checks.
- Per-client and global in-memory throttle checks.

The data-access layer compiled but fake DAO tests did not exercise MySQL or SQL permissions. The servlet/filter/JSP runtime, WAR packaging and browser flows were not exercised here because Maven, Tomcat and MySQL were unavailable. A code review cannot substitute for integration tests or a complete vulnerability assessment.

## Pending integration checklist

Use only an isolated test environment and synthetic accounts.

1. Run Maven packaging and deploy under Tomcat 9; confirm JSP compilation and all page navigation.
2. Enforce HTTPS; inspect the session cookie for Secure under HTTPS, HttpOnly and SameSite. Confirm no cookies are sent over external HTTP.
3. Register synthetic accounts for all requested roles; verify stored passwords are hashes and database active roles remain USER. Duplicate email must not create a second row, even in concurrent submissions.
4. Verify the pre-login session ID is unusable after successful login; test POST logout, timeout and revisit of protected URLs. Confirm GET logout is rejected.
5. Attempt direct access to protected URLs anonymously and with insufficient roles. Approve a synthetic role externally; verify permissions are re-read from the database.
6. Submit absent and invalid CSRF tokens to login, registration and logout. Expect rejection without state change.
7. Check untrusted names are escaped in rendered output. Verify generic login failures and throttle responses.
8. Confirm the application DB account cannot change roles or schema; verify database connectivity and TLS settings.
9. Test browser usability with keyboard and screen reader; check output against actual deployment. Review dependencies and run a security assessment before any public service deployment.
