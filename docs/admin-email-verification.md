# Administrator email verification

Staging uses Brevo HTTPS with secrets configured in Render. Admin password login redirects to a verification screen; the administrator requests a code manually. All protected routes are intercepted until the session is verified. Codes use SecureRandom and keyed HMAC, expire after five minutes, and are single use. Resend cooldown is 60 seconds; three failures invalidate a code and nine failures lock verification for 15 minutes. Limits are process-local for the single staging instance. Verified sessions expire after 15 minutes of inactivity. Client login is unchanged.

Manual gate: verify direct admin URL redirects before OTP, client receives 403 on admin URL, delivery succeeds, wrong/expired/reused codes fail, valid code grants access, logout clears access, restart requires fresh verification. Never log codes or secrets. Persistent storage and distributed rate limiting remain production work. Runtime verification pending.
