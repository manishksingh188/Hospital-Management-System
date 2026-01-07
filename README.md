# spring-boot-data-jpa-hospital-management-system
Spring Boot Project to teach Spring Boot Data JPA with real-world Project (Hospital Management System)

---

## Security & Secrets (HIGH PRIORITY) 🔐

**HIGH PRIORITY:** If any secrets (e.g., Google OAuth client secrets) were ever exposed, you must rotate them immediately.

- **How to rotate Google OAuth credentials:**
  - Go to Google Cloud Console → APIs & Services → Credentials.
  - Find the OAuth 2.0 Client ID used by this project and **Reset** or **Recreate** the client secret; revoke the old secret.
  - Update all environments with the new values (local dev, CI/CD secrets, deployed environments) and redeploy.

- **Required environment variables (do NOT commit real values):**
  - `GOOGLE_CLIENT_ID`
  - `GOOGLE_CLIENT_SECRET`
  - `DB_PASSWORD`
  - `JWT_SECRET`

- **Secrets must never be committed to the repository.** Use environment variables or a secrets manager (Vault, AWS Secrets Manager, Azure Key Vault, etc.).

- **Automated scanning:** This repository includes a GitHub Actions workflow that runs Gitleaks on `push` and `pull_request`. Administrators should enable the workflow as a required status check (Settings → Branches → Protect branch `main` → Require status checks) so that PRs with leaks are blocked.

---

For detailed incident steps and optional developer-local scanning tools, see `SECURITY.md` and `OAUTH2_SETUP_README.md`.
