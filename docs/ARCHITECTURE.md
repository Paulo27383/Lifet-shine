# LifeT Shine — Initial Architecture

## Repository strategy

LifeT Shine uses a monorepo so the client, API, shared contracts, documentation, and deployment configuration can evolve together without mixing responsibilities.

- `apps/web`: browser-facing social network.
- `apps/api`: authentication, business rules, and data access.
- `packages/shared`: reusable schemas, types, and validation.
- `infra`: deployment and environment configuration.
- `docs`: product and engineering documentation.

## High-level request flow

```text
User device
    |
    v
Web client (apps/web)
    |
    | HTTPS / JSON
    v
Backend API (apps/api)
    |
    +---- Authentication and authorization
    +---- Application services
    +---- Data layer
             +---- Relational database
             +---- Object storage for media
```

The client must never connect directly to a production database or contain privileged secrets.

## Core domain areas

- Identity: users, credentials, sessions, account recovery.
- Profiles: public information, avatar, privacy preferences.
- Social graph: follows, blocks, relationship state.
- Publishing: posts, media metadata, visibility.
- Engagement: likes, comments, shares.
- Messaging: conversations and message delivery.
- Notifications: user-visible events and preferences.
- Trust and safety: reports, moderation actions, audit history.

## Security baseline

- Hash passwords with a modern password-hashing algorithm; never store plaintext passwords.
- Enforce authorization on the server for every private or write operation.
- Validate untrusted input on the server.
- Use HTTPS in deployed environments.
- Store secrets in environment variables or a secret manager, never in Git.
- Apply rate limits to authentication, messaging, and abuse-prone endpoints.
- Restrict media type and size; do not trust file extensions.
- Provide account blocking, reporting, and moderation mechanisms.
- Minimize personal data collection and define retention rules before launch.

## Data and privacy principles

- Private content must not be exposed through public endpoints.
- Users need clear controls over profile and post visibility.
- Avoid collecting sensitive information unless a feature requires it.
- Define deletion, export, and retention behavior before public release.
- Use synthetic data only in tests and label demonstrations clearly.

## Delivery approach

Implementation proceeds in verifiable milestones: foundation, identity, profiles, publishing, social interactions, messaging, moderation, and deployment. Each milestone must include tests and documentation.

Technology choices for the frontend framework, backend framework, database, media storage, and hosting will be recorded here before production implementation begins.
