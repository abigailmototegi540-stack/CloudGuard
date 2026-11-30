# Recovery and authentication checkpoint
- VersionController and versions.html: owner-scoped immutable revision uploads and downloads. Original file is unchanged. Revisions use configured backup destination and UUIDs. No automatic promotion, migration or retention yet; failed metadata insert may leave orphan object.
- RecoveryController: administrator-only CSRF-protected POST downloads authenticated decrypted SQL dump from S3 by object key. Never automatically executes SQL or overwrites a live database. Use monitoring history to find object key. For complete disaster with app/database unavailable, use independent AWS CLI and offline decrypt procedure (not yet supplied).
- FileStorageService: extract authenticated decrypt method for database recovery.
- LoginAudit: records authentication success/failure without passwords. Audit availability failures logged generically; logs are not tamper-proof.
- schema.sql: adds revision metadata and foreign key.
- monitoring.html and files.html: navigation and recovery form.
- Recovery test: create test database backup, retrieve SQL, inspect and import only into an isolated disposable MySQL instance (dump contains original database name). Never use real data. SQL download is sensitive plaintext; secure it and delete after use.
- Pending: rate limiting, MFA, email, independent recovery utility, version migration, security review and runtime tests. No production certification.
