# Starter for a Kotlin product

A command line app that greets, in one Gradle module, with everything flock-factory asks of a Kotlin product:
lint, types, warnings as errors, an architecture rule, coverage, locked dependencies, and unit and acceptance
tests, all in `./gradlew check`. Copy it, and let the factory build your product in it.

You need JDK 21 and `factory`; `factory doctor` names the other tools it misses.

1. Copy this folder to `my-app`, and run `git init -b main` in the copy.
2. Rename: `my-app` in `settings.gradle.kts`, the package `com.example.app` (`git grep --untracked -l com.example.app`
   finds the files; move the three source folders too), and the ticket prefix `APP` in `AGENTS.md`.
3. Fill in the lines in angle brackets in `GLOSSARY.md` and `docs/product-brief.md`, and replace
   `<your-github-name>` by `@name` everywhere in `.github/CODEOWNERS`. Replace this README by your own.
4. Run `./gradlew check` and `factory sync <path to flock-factory>`, and commit everything.
5. Push it to GitHub and protect `main`: require the status check `check`, and dismiss approvals on a new push.
   GitHub doesn't offer this for a private repository on a free plan; `factory doctor --offline` skips that item.
6. Run `factory doctor`. Every line must say `ok`.
