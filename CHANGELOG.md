# Changelog

## 8.0.0 — 2026-12-21
- Lesson: the Open Review Format decided its open points. A grade written as an open comment with a question as its body was a thread nobody closes, and an old grade kept counting until its author resolved it. The format now has annotations (a place and its tags, no thread) and gives every tag the version of the change it was given to, so a grade of an earlier version stops counting by itself. The first implementation of that rule showed what it means here: the QA run sat between the grade and the edge that chooses the review, and the verifier's tests came after the grade, so any commit in between left the run without a grade that counts.
- Change:
  - Blueprint: the QA run comes before the risk stage, and the risk stage chooses the review itself (`tagBelow` on its own edge), so nothing changes the code between a grade and the edge it decides. After `verify-findings`, a new stage `regrade` grades again when the grades are no longer those of the current version (`hasTag` as the edge's condition); the pull request is handed over with grades that count.
  - The risk worker (1.4.2 → 1.5.0) writes each grade as an annotation, puts the question for the reader in the tag's `reason` and no longer resolves earlier grades.
  - `write-orf` (2.1.3 → 2.2.0) describes annotations and `untag`, says that `selected_text` must be part of the anchored lines and that any line of the file may be anchored, and asks for `unexamined` on what a worker did not look at. `x-tags` defines `unexamined`.
  - Needs flock-factory-tools from the commit that implements the decided format.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates. No run has used this version yet.

## 7.1.2 — 2026-12-21
- Lesson: the owner does not want `claude-fable-5-2` in the factory at all.
- Change: the ticket writer (2.0.1 → 2.0.2), the reviewer (1.3.1 → 1.3.2) and retro (1.0.1 → 1.0.2) lose their own model and run on the default, `claude-opus-5-5`. The foreman and the risk worker stay on `claude-sonnet-5-5`.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 7.1.1 — 2026-12-21
- Lesson: every worker on the strongest model (7.1.0) used up the week's allowance for it before one run had started. The owner asked for that model only where it pays: planning and hard judgement.
- Change: the default model is `claude-opus-5-5` (builder, QA, verifier, ops). The ticket writer (2.0.0 → 2.0.1), the reviewer (1.3.0 → 1.3.1) and retro (1.0.0 → 1.0.1) run on `claude-fable-5-2`; the foreman (1.2.0 → 1.2.1) and the risk worker (1.4.1 → 1.4.2) on `claude-sonnet-5-5`.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates. A headless `claude -p` call answered on each of the three models in the run environment.

## 7.1.0 — 2026-12-19
- Lesson: the first real product, storm-review, is a multi-module Kotlin Multiplatform build with a server, a desktop app and a web app. Read against it before any run, the tree would have rolled back every code change (write rules only allowed `src/` at the root), rejected every QA run (`./gradlew run` there starts a server that never returns, or a window), left module lock files and the web lock unwritable, and left Flock's own architecture rules (byterails, detekt) open to the workers they check. The owner asked for every worker on one model for now.
- Change:
  - Write rules reach a source folder in any module: the builder `**/src/**`, `**/build.gradle.kts`, `**/gradle.lockfile` and `kotlin-js-store/**`; the verifier `**/src/test/**` and `**/src/*Test/**`; neither may touch `**/src/acceptanceTest/**`. Acceptance tests and architecture tests stay at the root.
  - The guard also protects `**/detekt.yml`, `**/byterails.dsl`, `**/byterails.kts` and migrations in any module.
  - QA (1.3.0 → 1.4.0) starts what the change touches the way the project's AGENTS.md says, through `./gradlew`, never with a task that does not return; a rendered picture is evidence for a screen. Acceptance tests go through the public surface: HTTP, a command line or what a screen shows.
  - The builder (1.2.0 → 1.3.0) keeps every lock file it changed.
  - Every worker runs on `claude-fable-5-2`; the risk worker (1.4.0 → 1.4.1) lost its own model.
  - `repositories` names storm-review in place of the placeholder.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates. No run has used this version yet.

## 7.0.1 — 2026-12-19
- Lesson: a fifth rehearsal (5 runs, all done in one round; the ticket that got stuck on 6.1.0 was delivered because QA changed the older acceptance test itself, and the light review was reached three times) showed a handover that reported "wrote the pull request description" instead of writing it, handovers adding "nothing was committed or pushed", a handover repeating two parallel stages' outdated remarks about each other, and reviewers that read only `src/main` in a few seconds.
- Change: `handover` says the summary is the description itself, says nothing about commits, and goes by the checks where parallel stages disagree. The reviewer (1.2.0 → 1.3.0) reads the whole diff, tests included, highest grades first, and names the files it read.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 7.0.0 — 2026-12-19
- Lesson: a fourth rehearsal (6 runs; a reviewer's blocking finding was raised, fixed and closed by its author for the first time) showed a ticket that changes behaviour an older acceptance test pins could not be delivered: QA may not touch the old test, the builder may not touch any acceptance test, and a failed build check went back to the builder only. The risk worker raised the diff's grade to 0.6 in every run, so the light review was never reached. The builder could not write the lock file doctor asks for. The handover signed the pull request "Generated with Claude Code" and called an edge condition a failed check. A reviewer's event broke on an apostrophe three times.
- Change:
  - `verify-build` fails to `prepare`, not `build`: the builder and QA both get the failed check.
  - QA (1.2.0 → 1.3.0) changes an older acceptance test when the ticket changes what it pins, and runs the app with `./gradlew run`.
  - The risk worker (1.3.0 → 1.4.0) grades the diff at exactly its highest hunk.
  - The builder (1.1.0 → 1.2.0) may write `gradle.lockfile` and updates it with the dependencies.
  - `handover`: no signature; an edge condition is a route, not a failure. `verify-build`: no caveats of its own.
  - `write-orf` (2.1.2 → 2.1.3): an apostrophe is written `\u0027`; a reply has no `blocking`.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 6.1.0 — 2026-12-19
- Lesson: nobody defined the `risk` tag, so a run's log said 0.4 without saying what 0.4 asks of a reader, and the review page had no groups to order the diff by. The risk worker's "one line: why, and the question" had no fixed place, so a reader of the log couldn't tell them apart.
- Change:
  - `x-tags` defines `risk` (skim below 0.3, read below 0.6, read carefully from 0.6), `assumption` and `confidence`; the runtime writes them to every run's log. 0.3 is also where the light review ends.
  - The risk worker (1.2.0 → 1.3.0) puts the reason in the tag and the reader's question in the comment's body, one comment per hunk. `write-orf` (2.1.1 → 2.1.2): workers don't define the factory's tags.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 6.0.0 — 2026-12-19
- Lesson: a third rehearsal (12 runs, all 10 delivery runs done) showed the foreman sending an approved ticket to the ticket stage twice; a risk worker that wrote no tag passing unnoticed; the foreman writing "not verified" because it has no shell, although the runtime's check had passed, and the handover then telling the person to run the check themselves; a reviewer marking a broken ADR as not blocking.
- Change:
  - `start` follows the ticket key (`x-when: { ticket: … }`): with a key the run delivers, without one it writes tickets. No worker chooses.
  - `risk` has a check `hasTag: risk`: without a grade the stage runs again.
  - `verify-build` and `handover` say the runtime's checks are the record; the foreman (1.1.0 → 1.2.0) is told it needs no shell.
  - The reviewer (1.1.0 → 1.2.0) is told what blocks: wrong behaviour, a missed example, a broken ADR. `build` names `factory review append` for replies.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 5.0.0 — 2026-12-18
- Lesson: a second rehearsal (four runs) showed that a blocking finding from the reviewer could never close: `qa-run` checked everyone's open threads, and it comes before the reviewer's next turn, so both runs with a reviewer finding ended in escalation. QA and the verifier left probe tests behind that nobody could delete; one became a blocking finding, one broke `./gradlew check`. The risk worker gave verdicts under the reviewer's ids.
- Change:
  - `qa-run` checks `no-own-open-blocking`: only QA's own threads. `review-light` and `verify-findings` still check everyone's.
  - QA (1.1.0 → 1.2.0) and the verifier (1.1.0 → 1.2.0) delete their probe files with `factory work rm`; QA never deletes an acceptance test from before the ticket.
  - The risk worker (1.1.0 → 1.2.0) gives no verdict and opens no blocking threads. `write-orf` (2.1.0 → 2.1.1): a verdict only when the input asks for one, under your own worker name.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 4.0.0 — 2026-12-18
- Lesson: in a rehearsal run on a sample Kotlin project the reviewer could not run its commands, wrote its blocking finding only in its last message, and `no-open-blocking` passed with nothing in the review. QA could likewise say "done" without having run the app.
- Change: stages `qa-run`, `review-light` and `review-full` have `x-review: true` (Open Factory Profile, "Review stages"): the worker must leave a verdict in the review, and a `REJECT` needs an open blocking thread, or the stage starts again. Their stage prompts and `write-orf` (2.0.1 → 2.1.0) say how. A check, not a prompt, decides.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 3.0.1 — 2026-12-18
- Lesson: a real headless run showed that Claude Code denies a here-document even when the command has an allow rule, so the `write-orf` skill's second form could never run. The inline form, also over several lines and with an escaped single quote, runs.
- Change: `write-orf` 2.0.0 → 2.0.1: the here-document form is gone; a single quote in a body is written as `'\''`.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 3.0.0 — 2026-12-18
- Lesson: 32 headless Claude Code runs showed that a worker can do only what an allow rule covers, since nobody can be asked; that the shared guard blocked QA from writing its own acceptance tests; and that a `Stop` hook that exits 2 loops until the turn limit. The runtime now owns git and the pull request, talks to no tracker, and gives every stage the review so far as input.
- Change:
  - Permissions per worker in `hooks/claude-code/<worker>` (builder, qa, reviewer, risk, verifier), named in each worker's frontmatter. `guard` no longer denies `src/acceptanceTest/**`; the builder is denied it instead.
  - The builder's stop hook runs `./gradlew test` instead of `check`, so it doesn't compile QA's half-written acceptance tests in the shared worktree; it forces one more attempt, then lets go. `verify-build` still runs the full `check`.
  - Stage `merge` and its gate replaced by `handover`, which writes the pull request's description; a person merges outside the run. No worker commits, branches or opens a pull request.
  - Jira removed: MCP server, `JIRA_TOKEN`, automations `define-on-idea` and `deliver-on-approved`. Tickets and ops reports are the worker's result.
  - ORF is written with `factory review append`. The builder never has the commit, so it no longer records `applied`: it replies with what it changed and the thread's author closes it. The verifier keeps a failing test under `src/test` for every finding it confirms, for the builder to make pass. QA evidence is logs, no screenshots.
  - Reviewer, QA and risk first go through their own open threads on a later round and close what is fixed; otherwise `no-open-blocking` never passes and an old risk grade keeps the review heavy.
  - The foreman's prompt says what it does now: choose an edge when asked, write the `prepare`, `verify-build` and `handover` summaries.
  - Versions: builder, foreman, qa, reviewer, risk, verifier 1.0.0 → 1.1.0; ticket-writer, ops 1.0.0 → 2.0.0; skills write-orf, ticket-with-examples 1.0.0 → 2.0.0.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates.

## 2.0.0 — 2026-12-18
- Lesson: which edge follows a gate's answer was only prose ("The gate answered 'revise'"), so a runtime would need a model to decide after a human gate (flock-factory-tools M2).
- Change: gates `approve` and `merge` declare `x-answers` and their edges follow the answer through `x-when`; stage `ticket` may ask questions (`x-questions`). Answers and routes are the same as before.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). The tree validates against the profile schemas.

## 1.0.0 — 2026-12-18
- Lesson: none yet; first version.
- Change: define and deliver blueprint, nine workers, risk-routed review, rework limit 3, learning loop.
- Eval: core suite, 1 task, baseline.
