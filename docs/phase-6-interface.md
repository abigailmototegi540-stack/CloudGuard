# Interface and notifications
- BackupNotification: optional SMTP summary after scheduled backup; sends aggregate counts only, not filenames or credentials. Delivery failure is logged without changing backup outcome.
- BackupScheduler: counts successful and failed file jobs and reports database result.
- pom.xml: Spring Boot mail starter.
- application.properties: SMTP connection/read/write timeouts and STARTTLS requirement when SMTP is used. Configure SPRING_MAIL_HOST, SPRING_MAIL_PORT, SPRING_MAIL_USERNAME, SPRING_MAIL_PASSWORD, SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH=true, CLOUDGUARD_ALERT_TO and CLOUDGUARD_ALERT_FROM. Leave alert addresses unset to disable. Never commit credentials.
- style.css: responsive dashboard, accessible focus states, forms and tables.
- MFA and key rotation remain pending; no runtime or email delivery tests performed.
