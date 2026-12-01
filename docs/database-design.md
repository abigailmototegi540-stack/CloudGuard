# Proposed database design
MySQL 8 is planned, not connected in this checkpoint.
- users: id, email (unique), password_hash, role, created_at.
- stored_files: id, owner_id (FK users), original_name, created_at.
- file_versions: id, file_id (FK stored_files), storage_key, sha256, size_bytes, created_at.
- backup_jobs: id, version_id (FK file_versions), status, started_at, completed_at.
- audit_events: id, actor_id (FK users, nullable for system events), action, occurred_at.
One user owns many files; one file has many versions; one version can have many backup jobs.
Store file contents outside the relational database. Store only metadata and opaque storage keys. Passwords must be hashed, never stored in plaintext. Tenant isolation, encryption key management and retention rules require further design before real data is accepted.
