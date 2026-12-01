---
name: android-feature-workflow
description: Use for end-to-end Android feature work involving Kotlin, Jetpack Compose, API integration, or tests.
---

# Android Feature Workflow

## 1. Understand the feature
- Read the request and identify the expected behavior.
- Read the repository root `AGENTS.md` and follow its architecture and dependency requirements.
- Map the work to presentation, domain, and data layers before implementation. Keep UI state in presentation, use cases and repository interfaces in domain, and DTOs, Room entities, mappings, and repository implementations in data.
- Use Hilt for dependency injection; add providers or bindings in Hilt modules rather than constructing dependencies in screens or ViewModels.
- Decide whether the feature needs Compose development, API integration, tests, or a combination.

## 2. Start the testing work
- Ask the Android Tester to review the acceptance criteria and prepare focused test cases.
- Have the Tester follow the project's existing testing patterns.
- If implementation details are not clear yet, ask for a test plan first.

## 3. Delegate implementation
- Ask the Android Developer to implement the feature.
- Include the acceptance criteria and the Tester’s test cases.
- Ask the Developer to use the Android Compose Development and Android API Integration skills when relevant.

## 4. Verify
- Ask the Android Tester to create or update the tests and run the relevant test tasks.
- If tests fail because of a production-code defect, return the findings to the Android Developer.
- After the fix, ask the Tester to rerun the relevant tests.

## 5. Report
- Summarize what changed, which tests ran, and whether they passed.
- Mention assumptions or work that could not be verified.
