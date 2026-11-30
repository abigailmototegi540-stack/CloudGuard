# Monitoring and scheduled backup checkpoint
- BackupScheduler: opt-in daily backup at 02:00 Africa/Gaborone; configurable cron (weekly possible). Iterates files, verifies hashes, copies to configured destination, records outcomes, then attempts database dump. Database backup requires S3 and dump credentials. Single-instance scheduler only; no distributed locking or retries.
- AuditService and audit_events: parameterized append operations; records successful manual file actions and scheduled outcomes, plus manual database backup outcomes. Logs are not immutable or comprehensive security logs.
- MonitoringController and monitoring.html: administrator-only counts and latest 100 events; counts reflect recorded metadata, not live remote verification. Database backup button returns JSON.
- Application entry point enables scheduling; properties keep scheduling disabled by default to avoid unexpected cloud charges.
- FileController and DatabaseBackupController record audit events. Database backup errors return generic messages.
- Review: configure CLOUDGUARD_SCHEDULE_ENABLED=true and optionally CLOUDGUARD_SCHEDULE_CRON; verify both successful and failed jobs in /admin/monitoring. Tests not run. Audit writes and file writes are not atomic. No version history, database restore, MFA, rate limiting or notifications in this checkpoint.
