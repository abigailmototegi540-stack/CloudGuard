# Acceptance test plan (not executed)
Use dummy data only. JDK 21, Maven, MySQL; first run mvn test. Record expected/actual result and evidence for each case.
1. Register two clients, reject duplicate email and short password; login/logout.
2. Verify anonymous redirects and client forbidden from admin endpoints.
3. Upload small file, compare downloaded SHA-256, reject empty and oversized uploads.
4. Attempt cross-owner download, backup, restore and version access; expect 404.
5. Back up file, stop server, remove only test primary ciphertext, restart, restore and compare hash.
6. Tamper with test ciphertext; expect failure without plaintext delivery.
7. Upload revision, retrieve it and verify original unchanged.
8. Configure private S3 test bucket; verify encrypted object and restore after local deletion; verify failure on denied credentials.
9. Dump test database, recover with standalone tool, import into isolated MySQL; compare records.
10. Enable scheduler temporarily; verify success/failure events and optional SMTP report.
11. Verify 11th login POST within minute returns 429; check secure cookies and TLS under production profile.
12. Time full recovery drill; record measured RTO and latest recoverable data timestamp (actual RPO).
Do not merge until critical failures are resolved. MFA and key rotation remain outstanding.
