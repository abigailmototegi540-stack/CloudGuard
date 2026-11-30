# Phase 1 — Foundation checkpoint
## Changes and reasons
| File | Change and reason |
|---|---|
| pom.xml | Maven and Java 21 with Spring Boot 3.5.8; reproducible dependency management. |
| CloudGuardApplication.java | Application entry point and component discovery. |
| StatusController.java | Minimal REST endpoint to demonstrate browser/server communication. |
| application.properties | Localhost-only binding to avoid exposing an unauthenticated prototype. |
| index.html | Semantic, responsive overview with honest placeholders. |
| style.css | Separate presentation from markup. |
| app.js | Fetch live application status instead of inventing metrics. |
| StatusControllerTest.java | Automated checks for endpoint and homepage. |
| database-design.md | Proposed relational entities and security considerations before implementation. |
| phase-1.md | Record decisions, tests and limitations. |
## Run locally
Install JDK 21 and Maven, or import pom.xml in IntelliJ and use its Maven tooling. Run mvn test, then mvn spring-boot:run. Visit http://localhost:8080 and http://localhost:8080/api/status. Expected: overview and UP status.
## Review gate
Confirm the application starts, tests pass and the interface is acceptable. No authentication, database connection, backups, encryption or cloud deployment yet. The status endpoint checks only the application, not infrastructure. Tests are supplied but have not been executed by the assistant. This is an AI-assisted portfolio prototype; review and understand all code before presenting it.
