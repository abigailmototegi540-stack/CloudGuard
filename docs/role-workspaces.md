# Role-specific workspaces — 2026-12-11
## Decision log
- 8c3ad70: expose admin dashboard using existing monitoring controller, avoiding duplicate operational queries.
- c19e393: client metrics and recent files scoped to authenticated owner.
- 28c1638: role-specific routes and file access; keep OTP gate and CSRF.
- fee4cae: verified admin redirects to admin dashboard; client verification requests redirect to client workspace.
- 131c6a2: responsive navy admin and light client styling.
- 36987c4: client upload, metrics and version links.
- 788a2c6: admin navigation, monitoring, backup/recovery and audit sections.
- 883c5c0: allow stylesheet access.
- Added tests for dashboard rendering and cross-role denial.
## Verification gate
Render build must pass Maven tests. Browser test both roles, OTP, direct cross-role URLs (403), upload, versions, logout, mobile layout and backup controls. Do not merge before verification.
## Remaining
User management, quotas, account settings, file search/folders, infrastructure CPU/memory metrics, security alerting and persistent/off-site backup configuration remain future work. Existing monitoring is recorded database metrics, not proof of recoverability. Staging storage is disposable. No production credentials or data.
