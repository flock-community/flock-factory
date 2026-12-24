# AGENTS.md

How to work in this repository, for people and coding agents alike. Keep it short and concrete.

## Build and test

JDK 21 and the Gradle wrapper; nothing else to install. The web build downloads its own Node.

| What | Command |
| --- | --- |
| Everything a change must pass | `./gradlew check` |
| Unit tests of one module | `./gradlew :domain:allTests`, `:contract:allTests`, `:server:test`, `:app:jvmTest` |
| Acceptance tests | `./gradlew acceptanceTest` |
| Lint | `./gradlew detekt` (`--auto-correct` fixes the layout); one module: `./gradlew :server:detekt` |
| Architecture | `./gradlew byterailsCheck` |
| Coverage, to `build/reports/kover/report.xml` | `./gradlew koverXmlReport` (also part of `check`) |
| Refresh the dependency locks | `./gradlew dependencies domain:dependencies contract:dependencies server:dependencies app:dependencies --write-locks` |

`./gradlew :server:run` and `./gradlew :app:run` never return: a person uses them, a QA run does not.
To try the server, write a test under `src/acceptanceTest` that starts it with `Server.start()`; to try a
screen, a test under `app/src/jvmTest` that shows it with `runComposeUiTest`.

## Layout

Package `com.example.app`. A module may use the modules named after it, and nothing else of this product.

| Path | Holds | Uses |
| --- | --- | --- |
| `domain` | Pure rules: no library, file, network, clock or console. Runs on the server and in every app | |
| `contract` | What the server and the apps send each other, as serializable types | |
| `server` | The server. `….server` starts and connects the parts; `….server.http` is the only package that knows HTTP | `domain`, `contract` |
| `app` | The apps, in Compose Multiplatform: desktop (`jvmMain`) and web (`wasmJsMain`). `….app.ui` holds screens that draw what they are given | `domain` |
| `src/acceptanceTest` | Tests that start the server as its own process and speak HTTP to it | |

Each module's `byterails.dsl` says what its packages may use.

## Conventions

- A compiler warning fails the build. Versions live in `gradle/libs.versions.toml`; after a change to a dependency, refresh the locks.
- Rules go in `domain` with tests in `commonTest`, so the JVM and the web run them. A test that needs a file or a server goes in a JVM test folder; a test of a screen in `app/src/jvmTest`.
- Tickets are files: `docs/tickets/APP-<n>.md`, numbered upward. A decision is an ADR in `docs/adr/`.
- Only people change the rules a change is held to: `config/detekt/`, `**/byterails.dsl`, `.github/`, `.claude/`.
- Files that are only needed to try something go under `build/qa/`.

## Read first

- `docs/product-brief.md`: what the product is for.
- `GLOSSARY.md`: the words of the domain.
- `docs/adr/`: the decisions made so far.
