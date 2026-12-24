# Roadmap

What is planned for this factory, in order. Nothing here is in the blueprint until a `CHANGELOG.md` entry says so.

1. **Tools first.** Done: worker isolation and hook `strict` (flock-factory-tools `DESIGN.md`, section 8).
2. **The eval.** Built (section 7); the first report for this version on `core` is in `CHANGELOG.md`.
3. **The gate before the reviewers** (section 11; profile sections 12 to 14).
4. **Diff analysis before review**: on hold. Its first part, the prober, was tried and left out: see 13.1.0 in `CHANGELOG.md`.

**How a change is tested**, cheapest first: `factory validate` and `factory doctor` (no model); one stage of a real run again, `factory run again <run> <stage>` (minutes, about a dollar); the next real ticket; the eval, only before a release to `main`, in the background when no ticket is being built.

The rule between 3 and 4: **no reviewer's prompt, review stage or new reviewer changes while the last eval's checkable share is 0.3 or more over 10 or more fixed findings.** The checks the retro proposed go into the product first. Counted by hand on the first five runs the share was 0.1 (1 of 10), and 0 of 4 in the eval of 13.0.0, so today the rule does not hold step 4 back.

## The gate before the reviewers

A finding a checker could have raised is a reason to add the check, not to change a reviewer. Three parts, each a version of its own, in this order.

**a. What a Kotlin product's check must contain** (`x-stacks`, read by `factory doctor`; no model). In `factory.yaml` since 10.0.0. Stack `kotlin-gradle`, for a repository with a `gradlew`:

| Kind | The product's `./gradlew check` must | Shown by |
|---|---|---|
| lint | run detekt for every module with Kotlin sources, with the rules on mistakes, on complexity, Flock's on idiom and ktlint's on layout | a break of each, planted in every module, that is reported there |
| static-analysis | run detekt with types for every module with a JVM target; fail on a compiler warning | a `!!` planted in every such module; a planted call to a deprecated function that fails it |
| architecture-test | run at least one rule about dependencies: byterails' check or a test that uses Konsist | the tasks `check` would run, and the test sources |
| coverage | write a coverage report (Kover, XML) | the tasks `check` would run |
| dependencies | not needed in `check`: the doctor scans the lock files itself | osv-scanner, with its database fetched, so the list of dependencies stays here |

storm-review held one of the four at first, by the doctor's own run. Closing the rest was tickets in storm-review (tier 1), delivered by this factory: SR-4 added the coverage report; SR-5 put detekt in every project and made warnings fail the build. Since then it holds all four. The planted violation went into one project until 14.0.0, which is how detekt could run in every module without being strict in every module.

**b. Coverage of changed lines, as a check.** In the blueprint since 12.0.0. The `risk` stage gets an analyser at its front: code reads the coverage report and writes `untested` on every hunk. A hunk where no test ran half or more of its new production lines fails the stage before the grader starts, and the run goes back to `build` with those lines. The benchmark's tasks move to starting commits that have the report (the old commit plus the commit that adds it), or no trial could pass.

**c. Which check could have caught it.** In the blueprint since 13.0.0 (`x-classify`, profile section 14). A stage `retro` between the last review and `handover`, worker `retro`:

- It is given every finding the run raised and fixed, and tags each with what would have caught it first: a lint rule, static analysis, an architecture test, coverage, a test with the right input, or only a reviewer. For the first four it names the rule and the file in the product.
- It writes nothing else. The runtime lists the proposed checks in the pull request's description; a person or a ticket adds them.
- The worker's prompt was rewritten for this and it moved to the foreman's model. The pinned `engineering/retro` skill went: it is closed to the model and wants a person to present to.
- The automation `retro-after-merge` went. Nothing fired it under the tools, and what it asked (a pull request on this repository per lesson) is what the lesson rule forbids a worker.
- The eval's report has the fixed findings by catcher and the checkable share.

**Each part goes in when** the eval on `core` shows no task passing less often than with the version before it. None of them is expected to raise a pass rate: of the 21 bugs found after this factory approved, none was a checker's.

## Diff analysis before review

**On hold since 13.1.0.** The prober was tried first, on the whole diff before every full review, because it needs nothing from the tools and the step's worth rests on it. On `sr-2-paths` no run with it passed, and the known bug was still in the second run's last code. The rest is not built until something else raises that pass rate. What follows is the design as approved.

After the build and the QA run, one stage tags every hunk of the diff in the review log; code then gives each review stage its hunks. It goes in as one major version, because the blueprint changes:

- **Stage `analysis`** replaces `risk` and `regrade`, and takes over the coverage check of 3b. Before its worker starts, analysers (code) write facts on every hunk: what it touches (`change/area/*`), what is proven mechanical (`change/mechanical/*`), size, how often the file changes, and `untested`.
- **Worker `analyst`** replaces `risk`, on the same model. Given the facts, it adds concerns from a closed list (`change/concern/outside-input`, `api`, `stored-data`, `concurrency`, `security`; none is a valid answer) and a `risk` grade per hunk. After a fix it is asked only about hunks that changed.
- **Stage `review-input`, worker `prober`** (new): gets the hunks tagged `change/concern/outside-input` and tries to break them with real tool output and variations of it. It has QA's rights to write scratch files and run the product. This is where the count by hand points: 12 of the 21 bugs found after approval needed a test with the right input, 7 of them real tool output.
- **`review-full`** gets the hunks with `risk` at or above 0.3, **`review-light`** the rest. Order: `qa-run` → `analysis` → `review-input` → `review-full` → `review-light` → `retro` → `handover`, or `verify-findings` when a blocking finding is open; after a verifier that changed code, `analysis` again.
- **Check `every-hunk-reviewed`** before `handover`: no hunk was skipped.
- **Handover:** the runtime writes how many findings the run raised and fixed and in which files; the foreman's prompt stops counting them.
- **The pinned `engineering/code-review` skill** went in 13.2.0: no reviewer ever opened it.

**It goes in when** a real run lets a bug through that this step catches when the run's review is done again with it, and the eval shows no task passing less often. The two tasks that were to decide it left the suite in 15.0.1: their tickets are too big.

Seen in use, on the gate, for a person to decide (`factory.yaml` is under `humanOnly`): the gate's `static-analysis` finds a JVM target by the task names `compileKotlin` and `compileKotlinJvm`. A multiplatform module whose JVM target has another name, such as `desktop`, is passed without a planted `!!`; `starters/kotlin-multiplatform` names its target `jvm` for that reason. Listing the targets from the build would close it.

Seen in use: a reviewer who wants to know how a library behaves cannot read it (SR-10 passed with a line that held on the JVM only). Give a worker the sources of the libraries a product uses, read only, when a second ticket shows the same.

Left for later: purpose tags (feature, fix, refactor), path rules per product, review stages side by side.
