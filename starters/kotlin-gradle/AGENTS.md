# AGENTS.md

How to work in this repository, for people and coding agents alike. Keep it short and concrete.

## Build and test

JDK 21 and the Gradle wrapper; nothing else to install.

| What | Command |
| --- | --- |
| Everything a change must pass | `./gradlew check` |
| Unit tests | `./gradlew test` |
| Acceptance tests | `./gradlew acceptanceTest` |
| Lint | `./gradlew detekt` (`--auto-correct` fixes the layout) |
| Architecture | `./gradlew byterailsCheck` |
| Coverage, to `build/reports/kover/report.xml` | `./gradlew koverXmlReport` (also part of `check`) |
| Refresh the dependency locks | `./gradlew dependencies --write-locks` |
| Run the app | `./gradlew -q run --args="Ada"` |

When the app exits with another code than 0, `run` fails and names that code; its own exit code is 1.

## Layout

| Path | Holds |
| --- | --- |
| `src/main` | The app, package `com.example.app`: `Main.kt` reads the call, prints and exits |
| `src/main/…/domain` | Pure rules: no library, file, network or console, and nothing of the packages around it |
| `src/test` | Unit tests |
| `src/acceptanceTest` | Tests that run the app as its own process and look at its output and exit code |

## Conventions

- A compiler warning fails the build. Versions live in `gradle/libs.versions.toml`; after a change to a dependency, refresh the locks.
- Tickets are files: `docs/tickets/APP-<n>.md`, numbered upward. A decision is an ADR in `docs/adr/`.
- Only people change the rules a change is held to: `config/detekt/`, `byterails.dsl`, `.github/`, `.claude/`.
- Files that are only needed to try something go under `build/qa/`.

## Read first

- `docs/product-brief.md`: what the product is for.
- `GLOSSARY.md`: the words of the domain.
- `docs/adr/`: the decisions made so far.
