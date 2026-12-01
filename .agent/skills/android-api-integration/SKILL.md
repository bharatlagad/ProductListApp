---
name: android-api-integration
description: Use when connecting an Android app to an HTTP API, parsing responses, or displaying remote data.
---

# Android API Integration

## Before changing code
- Inspect the existing API client, models, repository patterns, and dependencies.
- Confirm the endpoint, request parameters, response shape, and expected UI behavior.
- Reuse the project's networking and serialization libraries.

## Implementation
- Keep network calls out of UI composables.
- Map API responses into models suited to the app.
- Represent loading, success, empty, and error outcomes clearly.
- Handle failed responses and connectivity errors.
- Do not hardcode secrets or log sensitive response data.

## Finish
- Identify how the UI receives the data.
- Summarize the API behavior and any assumptions about the endpoint.