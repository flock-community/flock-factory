# Starter for a Kotlin product with a server and apps

A server that greets and an app that shows a greeting, in four Gradle modules, with everything flock-factory
asks of a Kotlin product in `./gradlew check`: lint, types, warnings as errors, architecture rules, coverage,
locked dependencies, and unit and acceptance tests. Copy it, and let the factory build your product in it.

| Module | Is |
| --- | --- |
| `domain` | the rules, in Kotlin Multiplatform, for the JVM and the web |
| `contract` | what the server and the apps send each other |
| `server` | a Ktor server |
| `app` | a Compose Multiplatform app, for the desktop and the web |

For a command line tool or a single module, take `starters/kotlin-gradle`.

You need JDK 21 and `factory`; `factory doctor` names the other tools it misses.

1. Copy this folder to `my-app`, and run `git init -b main` in the copy.
2. Rename: `my-app` in `settings.gradle.kts`, the package `com.example.app` (`git grep --untracked -l com.example.app`
   finds the files; move the source folders too), and the ticket prefix `APP` in `AGENTS.md`.
3. Fill in the lines in angle brackets in `GLOSSARY.md` and `docs/product-brief.md`, and replace
   `<your-github-name>` by `@name` everywhere in `.github/CODEOWNERS`. Replace this README by your own.
4. Run `./gradlew check` and `factory sync <path to flock-factory>`, and commit everything.
5. Push it to GitHub and protect `main`: require the status check `check`, and dismiss approvals on a new push.
   GitHub doesn't offer this for a private repository on a free plan; `factory doctor --offline` skips that item.
6. Run `factory doctor`. Every line must say `ok`.

## What a multiplatform build needs that is easy to miss

Most of these stopped the build once, when this starter was made. They are in place here; keep them when you change the build.

- **byterails wants a source set called `main`**, and a multiplatform module has none. The root build file
  gives each such module one that holds what its JVM target compiles.
- **The JVM target is called `jvm`.** The factory's gate finds a JVM target by the task names `compileKotlinJvm`
  and `detektMainJvm`; under another name, such as `desktop`, it is not looked at.
- **Google's repository comes first, for `androidx` only.** Compose is built on libraries that only Google
  has, and a refusal by Maven Central (HTTP 429) for a library it never had ends the search.
- **The desktop app names every operating system it runs on**, so that the locked versions are the same on
  each machine.
- **The lint knows the test folders of a multiplatform module** (`commonTest`, `jvmTest`), and that a
  composable is named as the thing it draws.
- **Every package of the app may use `androidx.compose.runtime`**, also one that may not draw: the Compose
  compiler marks every class of the module with an annotation from there.
- **Screens are tested on the JVM only**, with `androidx.compose.ui.test.v2.runComposeUiTest`: a test for
  the web needs a browser, and the older function of that name is deprecated, which fails the build.

Not in it: Android and iOS. Android needs its SDK on every machine that runs the check; iOS cannot be
compiled on Linux, where the factory works.
