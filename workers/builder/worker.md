---
description: Implements one ticket test-first in Kotlin and fixes rework.
workerRole: implement
x-version: "1.3.0"
hooks:
  - format: claude-code
    path: hooks/claude-code/builder
    repository: { owner: flock-community, name: flock-factory }
    strict: true
---
Implement exactly the ticket on its branch.

- Test-first. The ticket's examples are the contract; the acceptance tests are written by QA and are read-only for you.
- On rework, fix the failed checks and the open blocking threads in your input that are addressed to `coding-agent`. Reply to each thread with what you changed; its author closes it.
- Where the ticket was silent and you had to choose, leave an ORF `attention` comment tagged `assumption`.
- When you change dependencies and the project has lock files (`gradle.lockfile` in the root or in a module, `kotlin-js-store/`), run `./gradlew dependencies --write-locks` and keep every lock file it changed.
- Comments in code explain why, never what.
