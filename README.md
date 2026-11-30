# CloudGuard BW
Educational secure backup and disaster recovery prototype.
## Stack
Java 21, Spring Boot, Maven, Thymeleaf, MySQL, AWS S3.
## Local setup
Install JDK 21, Maven and MySQL. Create database cloudguard and dedicated application user. Set CLOUDGUARD_DB_USER, CLOUDGUARD_DB_PASSWORD and optionally CLOUDGUARD_DB_URL. Generate a random 32-byte Base64 key and set CLOUDGUARD_STORAGE_KEY (never commit it). Run mvn test then mvn spring-boot:run. Visit http://localhost:8080/register.
## Cloud mode
Configure private S3 bucket, versioning, least privilege credentials and billing alerts. Set CLOUDGUARD_S3_BUCKET and CLOUDGUARD_AWS_REGION. See docs/phase-3-offsite.md for database dump setup. Enable scheduling explicitly using CLOUDGUARD_SCHEDULE_ENABLED=true.
## Recovery
See docs/phase-4-recovery.md and docs/phase-5-hardening.md. Use only dummy data and isolated recovery databases.
## Documentation
- docs/phase-1.md
- docs/phase-1-authentication.md
- docs/phase-2-storage.md
- docs/phase-3-offsite.md
- docs/phase-3-monitoring.md
- docs/phase-4-recovery.md
- docs/phase-5-hardening.md
- docs/phase-6-interface.md
## Status
Unverified development prototype. No runtime tests executed yet. MFA, SMTP delivery verification, coordinated recovery, key rotation and production deployment remain pending. Do not use confidential data.

## Architecture and acceptance testing
- [System architecture](docs/architecture.md)
- [Acceptance test plan](docs/test-plan.md)
- LoginThrottleTest checks the eleventh login POST is rejected within a minute. Tests have not been executed.
