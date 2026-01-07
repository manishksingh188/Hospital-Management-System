# Security & Secret Handling (High Priority)

**HIGH PRIORITY:** If any OAuth client secrets (or other credentials) were ever exposed, rotate them immediately.

## 1) Rotate exposed Google OAuth client secrets (High priority)
- Go to Google Cloud Console → APIs & Services → Credentials.
- Locate the OAuth 2.0 Client ID used by this project, click the client, then **Reset** or **Recreate** the client secret.
- **Revoke** the old secret if possible.
- Update all environments with the new values (local and deployed) and redeploy.
  - Local (PowerShell):
    - `powershell`  
      `$env:GOOGLE_CLIENT_ID="<NEW_CLIENT_ID>"`  
      `$env:GOOGLE_CLIENT_SECRET="<NEW_CLIENT_SECRET>"`
  - Local (bash):
    - `export GOOGLE_CLIENT_ID="<NEW_CLIENT_ID>"`  
      `export GOOGLE_CLIENT_SECRET="<NEW_CLIENT_SECRET>"`
  - GitHub Actions / CI: update repository or organization `Secrets` (Settings → Secrets and variables → Actions).
  - Docker: pass as environment variables (`docker run -e GOOGLE_CLIENT_ID=... -e GOOGLE_CLIENT_SECRET=...`).
  - Kubernetes: store in `Secret` and mount or inject into the deployment.

> Note: Also rotate any other secrets that may have been exposed (DB passwords, JWT signing keys, API keys, etc.).

## 2) CI pre-merge guard (Gitleaks)
- This repository includes a GitHub Actions workflow `.github/workflows/gitleaks.yml` that runs Gitleaks on `push` and `pull_request`.
- **Administrators should require this workflow** as a required status check for the protected branch (e.g., `main`):
  - Repository Settings → Branches → Branch protection rules → Add rule for `main` → Require status checks to pass → add `Gitleaks scan`.
- The workflow fails the job when secrets are detected and uploads a report artifact for investigation.

## 3) Optional local pre-commit secret scanning (recommended, not enforced)
- Local tools you can use (optional):
  - `detect-secrets` (Yelp)
    - Install: `pip install detect-secrets`  
    - Scan: `detect-secrets scan > .secrets.baseline`  
    - Update baseline when you intentionally add an allowed secret placeholder: `detect-secrets audit .secrets.baseline` or `detect-secrets scan --update .secrets.baseline`
    - Use with `pre-commit` to block secrets from being committed.
  - `gitleaks` (local scan)
    - Run via binary or Docker: `gitleaks detect --source . --report-path gitleaks-report.json`
- These are optional developer safeguards — do **not** require contributors to install anything, but we recommend maintaining a baseline and local scans when working with secrets.

## 4) Review & tighten `.gitleaks.toml` rules (project-specific guidance)
- The repository includes `.gitleaks.toml` to reduce false positives for documented placeholders and redaction files.
- Recommended best practice: scope allowlists to specific files only (e.g., `.env.example`, `replace-secrets.txt`, specific README/OAuth docs) and match explicit placeholder patterns (e.g., `GOOGLE_CLIENT_ID=`) rather than generic token fragments.
- Do **not** add allowlist rules that could inadvertently ignore real secret patterns (avoid broad regex like `REDACTED|REPLACED` without path scoping).

## 5) Post-rotation checklist (for incident response)
- Rotate exposed secret(s) and revoke old ones.
- Update secrets in all environments (local dev, CI, production, staging).
- Trigger an application redeploy to pick up new values.
- Run a secrets scan (Gitleaks/detect-secrets) and confirm no secrets remain in the repo history for tracked files.

## 6) Contact
- If you need help rotating credentials or locking down CI, contact the repository admin or security team.

---

This file documents high-priority steps and best practices for secret hygiene. Do not commit real secrets anywhere in the repository.