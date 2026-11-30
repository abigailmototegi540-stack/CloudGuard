# Phase 2 — Local encrypted storage checkpoint
## Changes and rationale
- FileStorageService: AES-256-GCM authenticated encryption with random 96-bit nonce per write, SHA-256 plaintext verification, UUID storage paths and atomic replacement. Avoid original filenames as paths.
- FileController: owner-scoped SQL on every operation, bounded uploads (10 MiB), attachment downloads, manual backup and restore. CSRF remains enabled.
- files.html: authenticated file management UI, escaped filenames, POST forms for mutations.
- schema.sql: stored_files metadata and owner foreign key; original contents stay outside MySQL.
- application.properties: configurable storage root and multipart limits.
- index.html: navigation to file management and updated limitations.
- FileStorageServiceTest: verifies round trip, recovery after deletion and tamper rejection.
- .gitignore: exclude runtime storage and local secrets.
## Setup
Generate a random 32-byte key and Base64 encode it (PowerShell: $k = New-Object byte[] 32; $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create(); $rng.GetBytes($k); [Convert]::ToBase64String($k)). Set CLOUDGUARD_STORAGE_KEY in IntelliJ environment variables. Keep the key securely outside Git; losing it makes files unrecoverable. Set database variables as described in phase-1-authentication.md. Run mvn test and mvn spring-boot:run.
## Review tests
Register two test users. Upload a small dummy file as A; download and compare contents. Back it up, stop the app, remove only its primary encrypted copy, restart and restore. Verify B cannot access A's UUID. Verify oversized files are rejected and tampered ciphertext fails.
## Limitations
Local primary and backup directories share a disk; not real offsite disaster recovery. No scheduled jobs, versioning, quotas, malware scanning, key rotation, audit log or database backup yet. File and DB updates are not a single transaction; crashes can leave orphan files or stale backup flags. Small files are buffered in memory. No production deployment or real confidential data. Tests supplied but not executed. AI-assisted implementation for review.
