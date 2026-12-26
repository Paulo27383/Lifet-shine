# LifeT Shine — Roadmap

This roadmap tracks planned work. A milestone is complete only when its implementation has been tested.

## Milestone 0 — Repository foundation
- [x] Create root repository documentation.
- [x] Define monorepo layout and security baseline.
- [ ] Select application stack and hosting approach.
- [ ] Add formatting, linting, and test automation.

## Milestone 1 — Application shell
- [ ] Build responsive, mobile-first application shell.
- [ ] Add navigation and accessible loading, empty, and error states.
- [ ] Establish design tokens and reusable UI components.

## Milestone 2 — Identity and profiles
- [ ] Registration and login.
- [ ] Secure sessions and account recovery.
- [ ] Profile editing and privacy settings.
- [ ] Account deletion workflow.

## Milestone 3 — Social publishing
- [x] Define initial API contract, data entities, and authorization rules (`docs/SOCIAL_API_CONTRACT.md`).
- [ ] Connect composer to authenticated API and persistent storage.
- [ ] Create, edit, and delete posts.
- [ ] Upload and validate image attachments.
- [ ] Feed with visibility enforcement.
- [ ] Likes and comments.

## Milestone 4 — Social graph and discovery
- [x] Define initial API contract for search, friend requests, blocks, reports, and notifications (`docs/SOCIAL_API_CONTRACT.md`).
- [ ] Connect discovery and relationship screens to server-backed data.
- [ ] Follow and unfollow.
- [ ] Block and report users.
- [ ] Search people and public posts.
- [ ] Notifications and preferences.

## Milestone 5 — Communication and moderation
- [ ] Private conversations and messages.
- [ ] Abuse prevention and rate limits.
- [ ] Moderation queue and audit trail.

## Milestone 6 — Release readiness
- [ ] Automated tests and security review.
- [ ] Backups, monitoring, and recovery procedures.
- [ ] Privacy policy and terms of service.
- [ ] Production deployment and smoke tests.

## Current implementation note

The Android client has an in-session post composer and prepared Friends/Search screens. These are client-side prototypes only; they do not create server-visible accounts, posts, relationships, or notifications. Do not mark milestones complete until backend persistence and authorization are implemented and verified.

## Release rule

Do not describe planned, mocked, or partially implemented capabilities as live features.
