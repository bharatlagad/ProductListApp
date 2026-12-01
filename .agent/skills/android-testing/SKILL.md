---
name: android-testing
description: Use when creating or updating tests for Android Kotlin features, ViewModels, repositories, or API-driven UI state.
---

# Android Testing

## Before writing tests
- Inspect the project's existing test structure and libraries.
- Identify the behavior and edge cases that need coverage.
- Prefer focused tests that fit the existing patterns.

## Test cases
- Cover successful data loading.
- Cover empty results and error responses where relevant.
- Cover loading and failure state transitions where practical.
- Use fakes or mocks instead of real network calls in unit tests.

## Finish
- Run the narrowest relevant test task first.
- Report the command run, the result, and any tests that could not run.
- Report production-code failures to the Android Developer rather than changing production code.