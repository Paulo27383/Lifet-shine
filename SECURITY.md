# Security Policy

## Supported versions

Until the first public release, only the latest default-branch version is considered supported.

## Reporting a vulnerability

Do not publish credentials, private user data, or exploitable vulnerability details in public issues. Report security concerns privately to the repository owner through GitHub's private vulnerability reporting feature, if enabled.

Include the affected area, impact, reproduction steps, and logs with secrets removed.

## Project security requirements

- Never commit API keys, access tokens, passwords, signing keys, or production connection strings.
- Never store plaintext passwords.
- Enforce server-side authorization and input validation.
- Protect authentication and sensitive endpoints against abuse.
- Keep dependencies updated and review security advisories.
- Avoid logging passwords, tokens, private messages, or unnecessary personal data.
