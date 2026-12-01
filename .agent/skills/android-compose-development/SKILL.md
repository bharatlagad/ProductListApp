---
name: android-compose-development
description: Use when building or changing Android app screens and features with Kotlin and Jetpack Compose.
---

# Android Compose Development

## Before changing code
- Inspect the app's modules, package structure, and existing screen patterns.
- Follow the architecture and state-management approach already used in the project.
- Confirm the requested behavior and identify the files likely to change.

## Implementation
- Keep composables focused and pass state and events clearly.
- Put business logic outside UI composables, following the project's existing pattern.
- Include loading, error, empty, and content states when the screen needs them.
- Add navigation only if the feature requires it.
- Avoid new dependencies and architectural layers unless they solve a clear need.

## Finish
- Run the relevant build or checks available in the project.
- Summarize the changes and any remaining gaps.