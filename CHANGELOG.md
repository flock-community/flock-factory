# Changelog

## 19.2.0

- Lesson: the owner, on 2026-12-29: "version 5.6 (please use latest if possible as flag)".
- Change: `workerDefaults` names `opus` and the foreman (1.7.0), the retro (2.4.0) and the risk grader (1.11.0) name `sonnet`: Claude Code's own names for the latest of each. Seen on 2.1.358: `claude-opus-5-6` and `claude-sonnet-5-6`. No prompt, stage, check or gate changed.
- To know: the model can now change without a new version of this factory, when Claude Code or the provider moves the name. When rounds or time jump without a change here, look at that first; naming an id pins it again.
- `factory.yaml` is under `humanOnly`; changed on the owner's request above.
- Eval result: not run: the `core` suite takes hours. Checked: `factory validate` passes, and Claude Code answers a request with each name.

## 19.1.0

- Lesson: the owner, on 2026-12-29: "default in main can be opus and sonnet". Since 18.3.0 every worker ran on `claude-fable-5-2`, about twice the price per token. storm-review did not want that and stayed on a branch of its own, `storm-review-18.2`, so every change had to be made twice.
- Change: `workerDefaults` names `claude-opus-5-5` again, and the foreman (1.5.0 → 1.6.0), the retro (2.2.0 → 2.3.0) and the risk grader (1.9.0 → 1.10.0) `claude-sonnet-5-5`, as before 18.3.0. No prompt, stage, check or gate changed. The branch is no longer needed.
- `factory.yaml` is under `humanOnly`; changed on the owner's request above.
- Eval result: not run: these are the models storm-review's tickets were built with all along.

## 19.0.0

- Lesson: the owner, on 2026-12-29: "a normal agent can build a ticket in 5 min". Measured in storm-review, 30 starts of the builder over 14 tickets: a first build took 39 minutes, of which 14 were the model and 24 Gradle; a rework 15 minutes, of which 3 were the model and 12 Gradle. The builder ran the full check about 3 times per start, some 6 minutes each also after a one-line change, and `verify-build` then ran it again.
- Change: the builder runs the tests and the lint of what it touches, and the full check runs once, in `verify-build`. Its stop hook runs `detekt` and no longer `check`, on the owner's request (`hooks/**` is under `humanOnly`). The gate is the same: nothing reaches QA before `./gradlew check` passed.
- Change: a crash that loses nothing and needs a machine or a setting that no example names is a `note` of QA. SR-98 was sent back twice for a process without a UTF-8 locale. Lost input and wrong answers block as before.
- Change: the ticket writer orders tickets so that something can be seen or tried soonest. In storm-review's code graph, at least seven tickets came between the first and the first screen.
- To know: a failure outside the modules the builder thought of is now found by `verify-build`, and costs a round, for the builder and the test writer. `factory run times` shows whether that eats what this saves.
- Eval result: not run: the `core` suite takes hours. Checked: `factory validate` passes. The next tickets of storm-review are to be compared with the numbers above.

## 18.3.2

- Lesson: QA sent storm-review's SR-75 back three times because an open field moved when an event of someone else arrived. An ADR asks that, no example of SR-75 does, and SR-77, two tickets later, is about exactly that. Every example of SR-75 worked in round 1; the rest took more than an hour and an escalation.
- Change: before QA or the full review blocks on something the ticket's examples do not ask, it searches the other tickets for one that promises it. When one does and this change does not make it worse, it is a `note` that names that ticket.
- Eval result: `factory run again` on `qa-run`, round 1 of SR-75: approved, rejected before. Two notes, one for SR-76 and one for SR-87, each on the right ticket. The moving field was not named in it, so whether QA would now put that on SR-77 or just did not see it is not known. The line in `review-full` has not been tried yet.

## 18.3.1

- Lesson: in storm-review's SR-50 both browser test tasks failed once in the builder's first check and never again. The reviewer blocked on it, as 18.2.1 asks. Nobody could make it fail again, the report was overwritten by the next run, and "found and fixed in this diff" could not be met: two more rounds and an escalation, about 40 minutes, with no change to the code in the last of them. The likely cause was outside the change: the machine was out of memory in that same second.
- Change: the builder saves the report of such a failure before it runs anything again. A test that nobody can make fail a second time still blocks once; after a search that the builder writes down, the reviewer turns it into a question that does not block, and the person who merges decides.
- Eval result: `factory run again` on `review-full` of SR-50. Round 1: still blocking. Round 2: approved, with the question for the person; it was rejected before. The lines in `build` and `review-light` have not been tried yet.

## 18.3.0

- Lesson: the owner, on 2026-12-24, for Groupmind's first runs: "Use fable as llm model in the factory as well."
- Change: every worker runs on `claude-fable-5-2`. `workerDefaults` named `claude-opus-5-5`; the foreman (1.4.0 → 1.5.0), the retro (2.1.0 → 2.2.0) and the risk grader (1.8.0 → 1.9.0) named `claude-sonnet-5-5` themselves and now take the default. No prompt, stage, check or gate changed.
- To know: this model costs more per token than the ones it replaces (about twice the default, four times the three small workers), and `x-limits` sets a time and no amount. It needs an account that keeps data for 30 days; with zero data retention a worker's first request is refused. `factory run times` on the next tickets shows what it does to the time of a run.
- `factory.yaml` is under `humanOnly`; changed on the owner's request above.
- Eval result: not run: the `core` suite takes hours and an amount nobody set. Checked instead: `factory validate` passes on this tree, and Claude Code answers a request with `--model claude-fable-5-2` on the machine of Groupmind's first run. Whether rounds, findings and time get better is to be read from Groupmind's first tickets against storm-review's last ones.

## 18.2.1

- Lesson: the workers of storm-review's SR-48 saw two unsteady tests and wrote them down as not blocking, because they passed when run again: a crash inside Compose ("not found in RectList", seen by the test writer and twice by QA) and a limit of 100 ms that a busy machine breaks (283 ms once). The factory approved, and GitHub's check then failed on that crash. Both had a cause in the tests: they drew on another thread than the app does, and they timed one pass on a shared machine.
- Change: a test that fails and then passes on the same code is a bug. The builder, the test writer and QA find its cause; the reviewer blocks on one that is still open in the threads or the summaries, whatever it was called. The gates that send it back are the ones that were there.
- Considered: code that compares the test reports of one version of the code. The builder and the test writer work in one worktree at the same time, so an edit of one during the compile of the other looks the same as an unsteady test, and a false alarm costs a round.
- Eval result: `factory run again` on `review-full`. SR-48: 0 blocking findings before, 2 now. SR-47, which had no unsteady test: none about one; it raised another blocking finding, on a `risk` without a `head`. The other stages have not been tried yet.

## 18.2.0

- Lesson: Groupmind, the second product, is a server with Compose apps. The only starter is one module with a command line, so its build was made by hand. Five things stopped it before the doctor said `ok` on every line: byterails cannot be applied to a multiplatform module, which has no source set `main`; Maven Central's refusal (429) for an `androidx` library it never had ended the search before Google's repository was asked; the lint knew only `src/test` as a test folder and no composable; the Compose compiler marks every class of a module, so every package needs `androidx.compose.runtime`; and the screen test function most examples show is deprecated, which fails a build with warnings as errors. Two more were seen before they could: the gate does not look at a JVM target that is not called `jvm`, and the desktop app's libraries differ per operating system, as would its locks. And a ticket that adds a package to a module whose byterails rules name every package fails `byterailsCheck` on every round: the guard keeps `byterails.dsl` from all workers, the ticket writer included, and nothing told the person.
- Change:
  - `starters/kotlin-multiplatform`: four modules (`domain`, `contract`, `server` with Ktor, `app` with Compose for the desktop and the web) with the seven in place and named in its README, and acceptance tests that start the server as its own process. No Android and no iOS: the first needs its SDK wherever the check runs, the second cannot be compiled on Linux.
  - The ticket writer (2.5.1 → 2.6.0) says in a ticket, under **Before the build**, and in its summary what only a person may write: a package the architecture rules do not name yet, a lint setting, a migration. `stages/ticket.md` gives the summary a line for it.
  - `ROADMAP.md` notes the gate's blind spot for a JVM target with another name. Closing it is a change to `factory.yaml`, under `humanOnly`, so that is for a person.
- `factory.yaml` is under `humanOnly`; only its version changed, as every change asks.
- Eval result: not run. No stage of a delivery run, no check and no gate changed; the ticket stage is not in the `core` suite. Checked instead: `factory validate` passes on this tree; a filled-in copy of the new starter passes `./gradlew check` and every item of `factory doctor --offline` (tools decb000), the gate's five kinds on all four modules included; a planted reference in each strict package of Groupmind's rules fails `byterailsCheck`, and a package they do not name fails it as `UNDECLARED`. byterails itself should learn multiplatform modules; until then the starter's root build file gives each one a source set `main`.

## 18.1.2

- Lesson: the builder of storm-review's SR-46 ran `./gradlew check -x acceptanceTest` seven times and failed six times in a row, about 15 of its 45 minutes. Gradle stops at the first failed task, so the lint findings of one module hid those of the next.
- Change: the build stage runs the check with `--continue`. storm-review sets `org.gradle.continue=true` as well, which also covers the Stop hook and the gate.
- Eval result: none yet. Tried by hand with a lint finding in three modules: one run reported all three, against two before. SR-46 was the first ticket with 18.1.1 and its gate check found nothing in the acceptance tests.

## 18.1.1

- Lesson: two of the last fifteen tickets of storm-review (SR-39, SR-44) went back after `./gradlew check` for one to three lint findings, all in the acceptance tests. The builder's code is linted before it stops; the acceptance tests were not, and a round starts both workers again.
- Change: the acceptance-tests stage lints what it wrote before it stops. A check as the builder has it, in its Stop hook, would be stronger; `hooks/**` is under `humanOnly`, so that is for a person to decide when this is not enough.
- Eval result: none yet; to be read from the next tickets with `factory run times`, which counts what sent work back.

## 18.1.0

- Lesson: the tools stopped a worker at 5 USD and 100 turns, which nobody had asked for. Two builders of storm-review (SR-40, SR-41) were cut off with only lint findings left, and each cost a round. The owner: "it should be configurable in the factory configuration", unlimited by default, with a time limit of an hour for coding agents; "if time limit is hit, the story is too complicated and needs a split".
- Change: `x-limits` with `timeout: 3600`, and nothing on money. A ticket whose worker runs past it goes back to the ticket writer. Needs tools that know the key.
- `factory.yaml` is under `humanOnly`; changed on the owner's request above.
- Eval result: none; no stage, worker or skill changed. The tools' tests play a ticket that runs past the limit, is split and is built.

## 18.0.2

- Lesson: with the queue a person approves tickets in the chat, and had to read 450 words for two small ones: every answer told back, every file, every check.
- Change: the ticket writer (2.5.1) ends with at most 150 words: the tickets, and what the person could have wanted otherwise. A ticket made from one in a tracker names it.
- Eval result: none; the next ticket through the queue had a summary of about 120 words.

## 18.0.1

- Lesson: the owner: "a human will not read it and just ask a coding agent to fix it". That was about the doctor's report, and as true of every pull request: about 3,900 words.
- Change: the handover writes at most 120 plain words: what the product can do now, what to decide, what to look at. The tools fold the record of the run away under it.
- Eval result: none; shown with `factory run again` on SR-28, where the text went from 600 words to 100.

## 18.0.0

- Lesson: every agent had the whole internet, and with it a way to send out what it reads. None of them needs it: what a worker should know belongs in the repository or in a skill.
- Change: a `networkPolicy`. A build reaches package registries, and the five workers that run no build (`ticket-writer`, `foreman`, `risk`, `reviewer`, `retro`) reach only their model. github.com is not on the list, as anyone can post there. Needs tools that enforce it (`networkPolicy` in their DESIGN §8), and one build by a person before a product's first run.
- A worker that had to guess says which skill it needed; the pull request lists it. That is in the tools, so no prompt changed.
- Change: the architecture requirement of the Kotlin stack plants a dependency that the rules must refuse, in each module with a `byterails.dsl`. It only asked whether the rules run, and a file that forbids nothing passed.
- `factory.yaml` is under `humanOnly`; changed on the owner's request to limit internet access, and on the standing instruction that the doctor finds such gaps by itself.
- In use: the doctor holds with the network closed on storm-review (web and browser tests included) and on a small product made from the starter. SR-28 of storm-review: one build round, 20 minutes, 4.17 USD, no finding; the only hosts refused were Claude Code's own usage reports, which the tools now switch off, and Chrome's update check.
- Eval result: none; no stage or skill changed, and of the workers only what they may reach.

## 17.0.0

- Lesson: the owner wants to use the factory, and nobody but its maker had ever set it up. In an empty project the doctor gave seven failures, and passing it meant building the whole Kotlin gate by hand.
- Change: `starters/kotlin-gradle`, a small app that passes the doctor once its owner fills in the brief, the glossary and the owner's name. The guide to all of it is the site in flock-factory-tools.
- What building it showed, fixed here: the gate on compiler warnings found no source in a project whose code is in the root, the most common layout there is; the builder's rule named the folder `kotlin-js-store`, so every product had to have one, and is a rule on `yarn.lock` now; the builder could not write `settings-gradle.lockfile`, which `--write-locks` may change.
- `factory.yaml` and `hooks/**` are under `humanOnly`; changed on the owner's request to make the factory ready to use.
- Eval result: none; no prompt, stage or skill changed.

## 16.0.0

- Lesson: `quality-bar` and the reviewer's prompt leave layout to `./gradlew check`, and no check looked at it. SR-24 was approved with `named[arg] =args`; the reviewer saw it and could only mention it in passing. The doctor said all was well, because it asks for the lint rules it knows and nobody had asked for these.
- Change: the lint requirement of the Kotlin stack asks for ktlint's rules on layout too: `factory doctor` plants `val gateLayout =1` in every project and wants it reported. No prompt changed; what the prompts said is true now.
- Which layout rules a product turns on is its own choice. storm-review leaves out where a line breaks, import order and file names (its ADR 0017): with those off, the rules found one break in the whole repository, the slip of SR-24.
- `factory.yaml` is under `humanOnly`; changed on the owner's standing instruction that the doctor finds such gaps by itself.
- In use before this, on 15.0.2: SR-16 to SR-24, nine tickets, 48.8 USD. Six took one build round, SR-16 two and SR-17 three, each for a real bug. SR-19's second was for nothing: a machine that restarted ended its check halfway, and the runtime took that for a failure. Fixed in the tools.
- Eval result: none; no worker, stage or skill changed.

## 15.0.2

- Lesson: a ticket that says there is no acceptance test to write got one all the same, twice: 266 lines in SR-9 and 115 in SR-13, the second a copy of the unit test the ticket asked for. Each cost money and has to be kept up.
- Change: `stages/acceptance-tests.md` says to write none then. The QA run still tries every example.
- Shown with `factory run again` on real runs (1.00 USD, under 2 minutes): SR-9 and SR-13 get no test now, with the reason in one line, at 0.24 USD instead of 1.06 and 0.55; SR-12, which wants tests, gets the same five.
- Eval result, 13.1.0 against 15.0.2, suite `core`, one run per task: `no-regression` holds, 3 of 3 passed on both. 15.0.2 built each task in one round (13.1.0 took 3, 1 and 2), and took 12.53 USD and 42 minutes against 13.49 USD and 50. The run of 13.1.0 on `sr-1b-read-whole` is from an earlier eval. One run per task shows a clear step back and no small one: cost and time say little here. The three findings left open on 15.0.2 don't block; each is a question for a person, in the handover.
- Released to `main` on this and on the eight tickets built with 15.0.x (SR-3, SR-9 to SR-15). It brings everything since 13.1.0.
- The rest of the split, on 15.0.0 and 15.0.1: SR-12 (5 examples) 9 minutes and 2.52 USD, SR-13 (2 examples) 8 minutes and 2.48 USD, one build round each. So all four parts of the ticket that was too big were right the first time.
- In use on 15.0.2: SR-14 (8 examples, the build itself) one build round, 17 minutes and 4.27 USD, and approved with a bug: QA said it could not try two examples, because it may not change a build file, and nobody else tried them. The way that QA is allowed is a lesson in the product now. SR-15, the repair (5 examples), 25 minutes and 4.53 USD: QA used that lesson and tried every example. A person's repeat of all cases found nothing.
- SR-15 took a second round for nothing: QA put a slow check in the background, ended its turn to wait, had to hand in its result at once and rejected its own unfinished work. Fixed in the tools, not here: a worker has no background commands any more.

## 15.0.1

- Lesson: two of the three benchmark tasks were tickets this factory now refuses (13 and 25 examples), and all three were about one parser, so the eval measured a situation that no longer occurs and nothing else.
- Change (`benchmarks/**` is a person's; done on the owner's standing instruction): `sr-1c-real-output` and `sr-2-paths` go; `sr-3-known-lines` (9 examples, the parser) and `sr-10-text-unchanged` (4 examples, server and client) come. Each hidden test also holds a case that the ticket's goal covers and no example names. The roadmap says how a change is tested, and what now decides on the diff analysis.
- Shown: the hidden tests fail at the starting commit for the right reason (4 of 15 and 8 of 11) and pass on what the factory delivered (the second three times in a row).
- Eval result: none; no worker, stage or check changed. Results of before are for other tasks and compare with nothing here.

## 15.0.0 — 2026-12-22
- Lesson, from the owner: "a builder can finish it in one day" is nonsense, a model can't plan. The ticket writer was told so, and wrote SR-2 with 25 examples; that ticket passed 3 of 13 trials. The builder's work on SR-7, with 9 examples, took nine minutes.
- Change: `x-tickets` and the check `tickets: sized` on stage `ticket` (profile, section 16): code counts the examples. None, or more than 10, goes back to the writer before a person is asked to approve, and no run starts on such a ticket.
- Change: the ticket writer (2.3.0 → 2.4.0) is no longer told a duration. It is told to split by behaviour, and not to merge or drop examples to get under the limit.
- Lesson, from building SR-8 with 14.1.1: `check` passed, and the analyser `coverage` failed twice on the same commit. It made the coverage report again, which ran the acceptance tests again once QA had used the app in between; two that depend on timing failed there. Both pointed at something real, two loops that overwrite each other's state and an event dropped when a connection breaks, so the rounds were not wasted; but whether such a test fails must not depend on which stage happens to run it again.
- Change: the analyser reads the report that `check` wrote and makes one only when there is none. It also saves the 45 to 110 seconds that took in every run.
- Lesson, from the same run: one example of SR-8 said how instead of what, a request with exactly `after=2`. The builder met it with a second HTTP client and a parser of its own, 437 lines with their tests, while every event already arrived once and in order without them. Neither QA nor the reviewer called it too much. A person took it out again.
- Change: the ticket writer writes an example as what the user or the caller gets, not as how the code gets there. The builder says so in its summary when one example costs far more than the others, with what would do instead.
- 15.0.0 in use: SR-9, a rewrite of the diff parser that may change no answer, in one build round: 23 minutes, 7.08 USD, no blocking finding. The builder met no lint error after it stopped, and the coverage step took one second. A comparison of my own over 300,049 diffs found no difference between the old and the new parser.
- The limit in use: the ticket writer split SR-3 (14 examples, four more inside one of them) into four tickets of 9, 10, 5 and 2. 2.6 minutes, 1.11 USD, right first time. No example was lost, and the four that sat inside one now stand apart.
- SR-10 (two repairs): 30 minutes, 5.53 USD, two build rounds. The second was QA's doing: it found a way to store changed text that the ticket had not thought of. The retro named the lint rule that would have caught it. The rule is in the product now and catches both that fault and the one of SR-8 when planted: the first lesson of the retro that became a check.
- The first part of the split, SR-3 with 9 examples: one build round, 14 minutes, 3.80 USD, no finding. 56 answers compared with real git output and the real files: none wrong.
- The second part, SR-11 with 10 examples: one build round, 16 minutes, 4.32 USD, no finding.
- Two of the three benchmark tasks (13 and 25 examples) are over the limit, and all three are about one parser. They have to be replaced before the next full eval.
- 10 is a first number, on thin evidence: tickets with 9 to 13 examples went through, those with 20 and more gave trouble. Real tickets correct it.
- `factory.yaml` is under `humanOnly`; changed on the owner's word above.
- Eval: `factory eval` starts after the ticket and gives no ticket key, so it can't measure this.

## 14.1.1 — 2026-12-22
- Lesson, from building SR-7 with 14.1.0: the first `./gradlew check` failed on three detekt findings in the builder's own test. Its stop hook and `stages/build.md` ran `./gradlew test`, so lint, types and architecture were first seen a stage later, and the repair started both sides again: 6 of the run's 21 minutes.
- Change: the builder's stop hook and `stages/build.md` run `./gradlew check -x acceptanceTest`. Without the acceptance tests, as QA is writing those at that moment.
- Shown without a model on that run's commits: the hook's command fails on the first build with those three findings (35 seconds) and passes on the second (21 seconds). `hooks/**` is under `humanOnly`; changed on the owner's instruction that linters do their share before a review.
- 14.1.0 in use: SR-7 went from ticket to pull request in 21 minutes for 5.89 USD, with no blocking finding. A test of my own, not the factory's, cut the log at each of its 118 bytes: the new store recovers from all of them, the old one from 5.
- Eval: not run; the same holds as for 14.1.0.

## 14.1.0 — 2026-12-22
- Lesson: a worker that is told to read a document mostly doesn't. Over 418 sessions of the eval's trials nobody but one reviewer opened the glossary: 0 of 68 builders, 1 of 43 full reviews. The ORF specification was opened by 17 of 68 builders and 12 of 43 reviews. ADRs reached the builder only as `prepare` retold them, between 38 and 96 per cent word for word. In the two builds of 13.2.0 looked at, the builder did not open the product's review priorities, though told to.
- Change: `x-documents` (profile, section 15): the runtime puts the product's glossary, and the decisions and specifications the ticket links to, word for word in the context of every worker that builds, tests, grades or reviews. The run's record lists which documents each start had.
- Change: `x-addons.guides`: the builder and QA get the review priorities the reviewer gets.
- Change: QA requires `quality-bar` too (1.6.0 → 1.7.0); its own list of what blocks is gone from its prompt.
- Change: `prepare` no longer retells the ticket and the ADRs. The builder, the reviewer and `quality-bar` name what is in the input instead of what to open.
- Shown without a model on storm-review's tickets: SR-2, SR-3 and SR-9 bring ADR 0009 and the whole specification (52,000 to 54,000 characters with the glossary), SR-7 and SR-8 two short ADRs (10,000). Nothing was left out.
- Put right in passing: `README.md` had risk grading before the QA run and two benchmark tasks; it is after, and three.
- Needs flock-factory-tools with profile section 15. `factory.yaml` is under `humanOnly`; changed on the owner's instruction that what is required is forced into context.
- Eval: not run yet; this version stays off `main` until it has.

## 14.0.0 — 2026-12-22
- Lesson, from the owner, who asked which analysis is used: "the doctor should have found this". It had passed storm-review, because it asked whether detekt runs in every module and planted one empty `catch` in one of them. What it missed: the rules on complexity were off in seven of eight modules, on purpose, for one file; Flock's idiom rules had never run in any, as the plugin was there and no config named its rule set; no rule that needs types ran; and two dependencies had a known, high vulnerability.
- Change: requirement `lint` plants a mistake, a function that is too complex and a break of an idiom rule in every module, and names each module and rule that stays silent.
- Change: new requirement `static-analysis`: detekt with types, shown by a `!!` planted in every module with a JVM target.
- Change: new requirement of the new kind `dependencies` (profile, section 12): osv-scanner over the lock files. The database is fetched and the list of dependencies stays on the machine. What a person accepts is in the product's `osv-scanner.toml`, which no worker may edit.
- Shown on storm-review: on `main` of today the three fail with all of the above; with its strict detekt pull request one line is left, complexity in `core`, which ticket SR-9 is for.
- Not in the eval: `x-stacks` is read by the doctor and never by a run. The one line for workers is the deny rule on `osv-scanner.toml`.

## 13.2.0 — 2026-12-22
- Lesson, from the owner: the builder should have what it takes to deliver at the level it is reviewed at, and a review should be fresh eyes for blind spots. Over the 28 trials kept, QA and the reviewers sent 38 blocking findings back on `core`. None was about style. 36 refer to the ticket, an ADR or the specification, 19 of them in their first lines as the rule that was broken: text the builder could have read. The same ones come back trial after trial: a plain diff that loses its first folder stood in 5 of the 12 `sr-2-paths` trials. The builder was told to follow the ticket's examples; what blocks a review stood only in the reviewer's prompt, and the product's priorities only went to the review role.
- Lesson, from the owner: an agent is an agent because of its context. The builder had six skills on quality. In 100 builder sessions none was opened, nor the reviewers' `code-review` in 71 full reviews. A skill is opened when the worker thinks of it; only `write-orf`, which the prompts name, was. Two of them also said what is wrong here: confirm the tests with the user, commit your work.
- Change: a worker names the skills it cannot do without in `x-required-skills` (profile section 6), and the runtime puts their whole text in its context at every start. The builder, QA, the risk worker, the reviewer and the verifier require `write-orf`.
- Change: new skill `quality-bar`, required by the builder and the reviewer: what blocks a merge, moved from the reviewer's prompt, so that who builds and who reviews work from one text. New skill `kotlin-craft`, required by the builder. Its two rules on failing halfway come from an independent review of storm-review, which found that nobody had asked that of the store and the client.
- Change: the builder (1.4.0 → 2.0.0) is told how it works and that a finding is one case of a rule. This replaces `tdd`, `implement`, `diagnosing-bugs`, `verification-before-completion`, `systematic-debugging` and `receiving-code-review`, and takes from the first and the fourth what fits a worker without a person beside it. `stages/build.md` said to fix exactly the failures given, which kept it to one case a round.
- Change: skills nobody opened are gone: those six, `code-review`, and the ticket writer's `grill-with-docs`, `to-tickets` and `domain-modeling`. Its own `ticket-with-examples`, opened in 9 of 14 sessions, is now part of its prompt (2.2.0 → 2.3.0). One skill stays on offer, for what is needed now and then: JPA mapping.
- Not changed: what a reviewer blocks on, and the linters. detekt, warnings as errors and byterails run in `./gradlew check` before any review, and none of the findings was one they would have raised.
- Eval: not run yet; this version stays off `main` until it has. The Kotlin rules were written by someone who had read the findings of the three tasks, so these flatter it.

## 13.1.0 — 2026-12-22
- Lesson: in five of the seven `sr-2-paths` trials looked at (versions 9.1.4 to 13.0.0) the first `./gradlew check` failed on a number QA had worked out by hand in its own acceptance test, four times the line of a marker. The code was right each time. The repair starts both sides again, so the builder spent one of its three rounds saying so; all three runs that escalated at the round limit had lost a round this way.
- Change: `stages/acceptance-tests.md` tells QA not to count a line, a position or a size by hand but to let the test find it in its own input. Wording only.
- Lesson: in live runs the ticket writer asked 11 questions for one small command, most of them on what an ADR or the requirements already said, or what nearly everyone would settle the same way. One run missed a wish that came with an answer ("mention it in the README").
- Change: the ticket writer (2.1.0 → 2.2.0) settles what the documents settle, asks only for decisions that are a person's, gives each question a `suggested` answer, lists what it "Decided without asking" for the gate, and goes through every answer for wishes before it ends.
- Change: the builder may write the root `README.md`: no worker could, so that wish could only be handed back. `hooks/**` is under `humanOnly`; changed on the owner's standing instruction to improve the factory by using it.
- Change: a third benchmark task, `sr-1b-read-whole`, since whoever wrote the prober's prompt had read the bugs of the other two. The ticket SR-1b from its starting commit, with 17 hidden tests on what the ticket and ADR 0009 said then. Checked by builds: 10 fail at the start, the 2 on the escaped bug (an empty line between two plain files) fail on the result the factory approved, none on the two results merged after. Its limits: the same parser again, and SR-1c names the bug. No version of its own: a trial counts for the factory without `benchmarks/`.
- Tried and left out: a stage `review-input` with a worker `prober`, which makes input with the real tool, varies it and runs the product on it before every full review (it was 14.0.0 on the working branch, commit d5738f9, on top of the change to QA's wording above). `factory eval` on 2 trials a task: `sr-1c-real-output` 2 of 2, as before, at 4.66 USD and 16 minutes instead of 3.95 and 12; `sr-2-paths` 0 of 2 against 1 of 2, at 13.84 USD and 46 minutes instead of 9.37 and 32. Both hard runs stopped at the round limit with real bugs open, which is right: the last code of both fails hidden tests, so does that of 13.0.0's and 11.0.0's escalated runs, and only 9.1.4's passes them all. Its findings came one or two a round and went from what matters to a 1970 time zone, while the known bug was still there in the second. A pair of trials says little about a rate; the cost is certain and the gain did not show.
- Eval of the wording for QA: in the four trials of 14.0.0 the first `./gradlew check` passed; of the eight `sr-2-paths` trials before it, five failed. Tried on its own: QA wrote the tests for SR-2 with the new and the old wording, and they ran on a result that had passed the hidden tests. New: no miscount in 5 trials, and 0 or 1 line numbers by hand instead of 11 to 14; one test failed because the ticket leaves open which of two lines is meant. Old: no miscount in 3 trials either, so this trial does not show the gain; the runs of the next eval will.
- Eval of the ticket writer: `factory eval` starts after the ticket, so it can't measure this. Tried by hand on 13.0.0 with these changes: 2, 3 and 4 questions for the same idea, 4 for another, all with a suggestion. An extra wish was handled or named as not done in all four. With the README open to the builder, the one run on it put the wish in the ticket. Not tried: a builder that writes the README.
- Eval of this version against 13.0.0, 2 trials a task: `no-regression` holds. `sr-1b-read-whole` 2 of 2 and 2 of 2 (6.69 against 6.51 USD, 22 minutes both), `sr-1c-real-output` 2 of 2 and 2 of 2 (2.88 against 3.95 USD, 10 against 12 minutes), `sr-2-paths` 1 of 2 and 1 of 2 (10.13 against 9.37 USD, 32 minutes both). The first `./gradlew check` passed in both `sr-2-paths` trials, so in all four since QA's wording changed. That did not raise the pass rate: the run that stopped had three rounds of real findings.

## 13.0.0 — 2026-12-22
- Lesson: whether the product's checks or the reviewers need work first was counted by hand, once, over five runs. The retro worker that should show it had never run: no stage named it, and its automation asked for pull requests here, which the lesson rule forbids a worker.
- Change: part 3c of `ROADMAP.md`. New stage `retro` between the last review and `handover`, with `x-classify` (profile section 14): when the run has fixed findings, its worker tags each with the first thing that would have caught it: a checker's rule by name and file, a test with the right input, or only a reader. The runtime checks the tags, lists the proposed checks in the pull request and the eval reports the checkable share; no edge depends on a tag, and without a fixed finding no worker starts. The worker's prompt is new, it runs on the foreman's model with hooks of its own, and may change no file. Gone: the automation `retro-after-merge` and the pinned `engineering/retro` skill. `handover` no longer counts findings: the runtime does. Needs flock-factory-tools de189ed. `factory.yaml` and `hooks/**` are under `humanOnly`; the owner approved the roadmap this carries out.
- Eval: `no-regression` holds against 12.0.0 on `core`, 2 runs per task and version (tools de189ed, bubblewrap); fewer than the five `accept` asks for. `sr-1c-real-output`: both 2 of 2 (3.03 USD and 9.2 minutes a trial, now 3.95 and 11.9: one trial had a finding to fix). `sr-2-paths`: 0 of 2, now 1 of 2 (9.48 USD and 26.5 minutes, now 9.37 and 31.7). The stage starts after the last review, so that pass is chance and not its work. It was skipped in the run without a fixed finding and classified the 4 of the two others, all as a test with another input: checkable share 0 of 4, too few for the rule in `ROADMAP.md`. The other trial escalated at the limit of build rounds before the stage. The new stage was also tried on its own with real workers (0.1 USD and about 10 seconds a time). On the nine fixed findings of three storm-review runs its tags agree with the count by hand, twice over: eight need a test with another input, one a lint rule that forbids a call. On seven planted defects, four times over, 26 of 28 were right; the two misses called an untested function a matter for a test and not for coverage. The first prompt, which preferred a test when in doubt, named one of the five planted defects a checker catches: it would have kept the share near zero whatever the truth. One worker left out a rule, was sent back by the runtime and put only that right.

## 12.0.0 — 2026-12-21
- Lesson: nothing in a run asked whether the changed lines are tested. Every run graded and reviewed code without knowing it.
- Change: part 3b of `ROADMAP.md`. New analyser `coverage` (`x-analysers`, profile section 13): it writes the product's Kover report and has `factory analyse coverage` tag every hunk `untested`. The `risk` stage runs it first and goes back to `build` when no test ran half or more of a hunk's new production lines, before the grader starts (`x-analyse.require`). The builder's stage prompt says so in one sentence. The benchmark's tasks start from the branches `benchmark/<task>` in storm-review: the old starting commits plus SR-4's coverage report, without which no trial could pass. Needs flock-factory-tools c7c69ae. `factory.yaml` and `benchmarks/**` are under `humanOnly`; the owner approved the roadmap this carries out.
- Eval: `no-regression` holds against 11.0.0 on `core`, 2 runs per task and version (tools f4b5409, bubblewrap); fewer than the five `accept` asks for. The report for 9.1.4 is no baseline, as the tasks start elsewhere, so 11.0.0 ran again next to it. `sr-1c-real-output`: both 2 of 2, no restarts (2.87 USD and 8.9 minutes a trial, now 3.03 and 9.2). `sr-2-paths`: both 0 of 2 (5 restarts, 8.32 USD and 24.2 minutes, now 7, 9.48 and 26.5), so this task could not have shown a regression. Its three trials that finished all shipped the known bug, the file dropped from CRLF `diff -r` output; the fourth, 11.0.0's, escalated before the hidden tests ran. The coverage check ran six times and never sent a run back: the builders had tested their lines, and the bug needs the right input, not more lines run. Its sending back is therefore unseen in a real run. Tried by hand on storm-review at bb8f655 with one tested and one untested function: the first got 0, the second 1.0 ("no test ran lines 4-5"). Both starting commits pass `./gradlew check`. `factory validate` loads the tree: 12 stages, 9 workers.

## 11.0.0 — 2026-12-21
- Lesson: the `static-analysis` requirement of 10.0.0 could never hold. It planted an unused variable, and Kotlin 2.4.21 gives no warning for one by default, so a build with `allWarningsAsErrors` compiled it and the doctor would have failed a product that does everything right. 10.0.0 said its passing side was unseen; it was wrong. A requirement counts as tested only when it has been seen to fail and to hold.
- Change: the command plants a call to a deprecated function instead, and says so when it does not fail the build. A major version because a check changed. `ROADMAP.md` follows, and says where storm-review stands. No run changes. `factory.yaml` is under `humanOnly`; changed on the owner's standing instruction.
- Eval: not run; nothing a run reads changed but the version. Tried by hand on storm-review's `core` at b9df7f0: the planted call compiles with a warning today, fails with `allWarningsAsErrors` ("warnings found and -Werror specified"), and an empty file compiles with it. The `coverage` requirement has now been seen to hold too: `factory doctor` passes it on storm-review since SR-4. The passing side of `lint` is still unseen until SR-5. `factory validate` loads the tree: 12 stages, 9 workers.

## 10.0.0 — 2026-12-21
- Lesson: nothing said what a product's `./gradlew check` must contain, so nothing showed that storm-review's check lints one project of eight, lets every compiler warning through and writes no coverage report.
- Change: `factory.yaml` gets `x-stacks` (profile section 12) with the stack `kotlin-gradle`, for a repository with a `gradlew`. Four requirements, each a command `factory doctor` runs in a throwaway worktree of the product: detekt is in `check` for every Kotlin project and a planted empty `catch` fails it; a planted unused variable fails the compile; `check` runs byterails or a test uses Konsist; `check` runs a Kover XML report task. A major version because a check is added; no run changes: blueprint, workers, skills and run checks are as in 9.1.5. `ROADMAP.md` says part 3a is in. `factory.yaml` is under `humanOnly`; the owner approved the roadmap this carries out.
- Eval: not run for this version; nothing a run reads changed but the version, and the report for 9.1.4 stands (see 9.1.5). Checked by running `factory doctor` (tools 09ef068, bubblewrap) on storm-review at 2915757: architecture-test holds; lint fails ("check runs no detekt task for: :api :client :core :desktopApp :ui :webApp :(root)"), static-analysis fails (`:api` compiles with the planted variable), coverage fails (no `koverXmlReport` task). The repository was left clean. The lint command's second half was seen to work by hand: detekt failed on an empty `catch` planted in `server`, naming `EmptyCatchBlock`. The passing side of static-analysis and coverage is unseen until a product has them. `factory validate` loads the tree: 12 stages, 9 workers.

## 9.1.5 — 2026-12-21
- Lesson: before reviewers are tuned, it must be known how much of what they find a checker could have found. Counted by hand on storm-review and its five delivery runs: its gate is strong on architecture and weak on the rest (detekt on one module of eight, no compiler warning fails the build, no coverage report), and yet of 10 findings raised and fixed only 1 was a checker's, and of 21 bugs found after approval none: 12 needed a test with the right input, 9 a reviewer. The retro worker cannot run: no stage names it, the tools start nothing from an automation, it cannot read a finished run and may write nothing.
- Change: `ROADMAP.md`, approved by the owner as text, has a new step 3 before diff analysis, "the gate before the reviewers": what a Kotlin product's check must contain (`x-stacks`, read by the doctor), coverage of changed lines as a check at the front of the `risk` stage, and a `retro` stage that tags every fixed finding with what could have caught it, with the checkable share in the eval. No reviewer changes while that share is 0.3 or more over 10 or more fixed findings. Design only: no worker, skill, stage or check changed. The design is in flock-factory-tools `DESIGN.md` section 11 and open-factory-profile `proposals/quality-gate.md`.
- Eval: the first report, for 9.1.4 on `core` with 2 runs per task (tools f47b4d9, workers confined with bubblewrap); this version changes nothing a run reads, so it is this version's too. `sr-1c-real-output` passed 2 of 2 (no restarts, 2.91 USD and 8.3 minutes a trial). `sr-2-paths` passed 1 of 2 (8 restarts, 9.52 USD and 25.6 minutes a trial): one trial ended `done` with the hidden tests passing, the other escalated when a reviewer's blocking finding needed a fourth build round. In both, the first `./gradlew check` failed on QA's acceptance tests against the builder's code, which cost one of the three build rounds. Two runs are fewer than the five `accept` asks for. `factory validate` (tools f47b4d9) loads the tree: 12 stages, 9 workers.

## 9.1.4 — 2026-12-21
- Lesson: the plan for the review side existed only in conversation. Checked against the SR-2 and SR-2b runs: the per-hunk grades reach the reviewer as a list and one prompt line, and it read the diff folder by folder; threads closed in earlier rounds reach the pull request as a count only, and the handover of SR-2b left out the bug QA had found; no reviewer session loaded the pinned `engineering/code-review` skill.
- Change: new `ROADMAP.md`, approved by the owner as text: tools first (isolation, hook `strict`), then the eval, then diff analysis before review with delegation per hunk. Design only: no worker, skill, stage or check changed, and the step enters the blueprint only when the eval shows `sr-2-paths` passing more often and `sr-1c-real-output` no less often. The design is in flock-factory-tools `DESIGN.md` section 9 and open-factory-profile `proposals/hunk-delegation.md`. `README.md` lists the file.
- Eval: not run; the eval command is being built. `factory validate` (tools d3475b2) loads the tree: 12 stages, 9 workers.

## 9.1.3 — 2026-12-21
- Lesson: an audit of the tools against the specs found that this tree declared things no run used. It named the secret `ANTHROPIC_API_KEY`, while every worker so far signed in through Claude Code's own login in the driving environment; the doctor's new secrets item failed on it. The retro automation still filtered on the placeholder product `flock/price-service`.
- Change: `factory.yaml` no longer names `ANTHROPIC_API_KEY`; `workerDefaults.harness.auth` is `{ source: environment }`, which is what happens. `automations/retro-after-merge` filters on `flock-community/storm-review`. Both are paths the owner's standing instruction covers (`factory.yaml` is under `humanOnly`). No worker, skill, stage or check changed.
- Eval: not run; the eval command is not built yet. `factory validate` (tools d3475b2) loads the tree: 12 stages, 9 workers, and notes the 2 automations and 1 runner it does not run.

## 9.1.2 — 2026-12-21
- Lesson: six versions shipped with "Eval: not run", and the benchmark suite named a product that does not exist, with a commit that was a placeholder. Meanwhile three of three pull requests that got an independent review held a real bug the factory had approved. Nothing could show whether a change here helps. The owner asked to get the tools right first; a suite the eval can run is part of that, and it is why `benchmarks/**`, a path under `humanOnly`, changes here.
- Change: `benchmarks/core` holds two real tasks from storm-review's history instead of the placeholder. `sr-1c-real-output` starts where the SR-1c run started (small: that run took 9 minutes). `sr-2-paths` starts where the SR-2 run started; its hidden tests include the bug that run's result was approved with (a binary file dropped from CRLF `diff -r` output). Each task's prompt is its ticket as it was at that commit; the hidden tests run the launcher and assert only what that ticket and ADR 0009 said then. Checked by running them: all pass at the merged results (14 of 14, 22 of 22), most fail at the starting commits (8 of 14, 19 of 22), and exactly the dropped-file test fails at the approved SR-2 result. No worker, stage or check changed. `README.md` no longer names the placeholder product.
- Eval: not run; the eval command is being built (flock-factory-tools M7, groundwork at 4614a47). `factory validate` (tools 4614a47) loads the tree with both tasks: 12 stages, 9 workers.

## 9.1.1 — 2026-12-21
- Lesson: the first run with add-ons (storm-review, SR-2: 23 minutes, 292 turns, 8.95 USD, one rework round, a pull request). QA was given the product's lesson "run it on the real tool's output", tried to make that output, and was refused `mkdir -p build/qa/…` and `git init` in its scratch folder; it reported which real output was missing instead. Of the nine refused commands, five were `awk` or `grep` calls that only read a file. The foreman proposed no lesson: the rework came from two bugs, not from something a worker did not know about the product.
- Change: the `qa` hook allows `mkdir -p build/qa/…`, `diff` and `git diff --no-index`, so QA can make real `diff` and git output from files in its scratch folder without a repository of its own (`git init` and `git -C` stay refused). The `builder` hook allows `mkdir -p build/qa/…`. Paths under `humanOnly`, changed on the owner's standing instruction to improve the factory from these runs. The reading commands are handled in the runtime's shell rules (flock-factory-tools 92f0ffe), for every factory, not here.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). `factory validate` loads the tree.

## 9.1.0 — 2026-12-21
- Lesson: a lesson about one product had three homes (a check, an ADR, `AGENTS.md`) and none for what only one role, worker or stage must be told. SR-1b showed the gap: QA passed every hand-written example while real `diff -ru` output no longer parsed, and the only place to say "run it on the real tool's output" was `AGENTS.md`, which every worker reads, or the QA prompt here, which is about every product. The owner asked for product add-ons and approved the profile text (section 9); this entry is part of that ask, as are the changes to paths under `humanOnly`.
- Change:
  - `factory.yaml`: `x-addons: { path: factory }`. A product keeps add-ons (lessons, guides, examples) under `factory/roles/<workerRole>/`, `factory/workers/<worker>/` and `factory/stages/<stage>/`; the runtime gives the accepted ones to each start. New learning route `worker-missed-product-practice: addon`.
  - The foreman (1.2.1 → 1.3.0) may propose lessons at `handover`: at most two per run, only when `build` or a review stage started more than once, as new files with `status: proposed`. New write rule `hooks/claude-code/foreman/settings.json`: `Edit(factory/**/lesson-*.md)`, and nothing else. A person accepts a lesson; merging doesn't.
  - The reviewer (1.4.0 → 1.5.0) files a change that removes, retires or softens a review add-on as blocking; the risk worker (1.5.1 → 1.6.0) grades such a hunk 0.6 or higher, so the full review reads it.
  - `CLAUDE.md`: the product tier names the lesson add-on next to the ADR and `AGENTS.md`.
  - Needs flock-factory-tools with add-ons (loading, the folder rules, the check on proposed lessons). The runtime, not the prompt, tells a worker that may propose a lesson how the file must look.
  - Decided against: a separate lessons stage with the retro worker (one more start in every run, and no condition in code for "a stage started twice"); letting the builder or QA file lessons (they would write them about themselves before the review has spoken).
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). `factory validate` (tools df6df32) loads the tree: 12 stages, 9 workers. Not yet seen in a real run: a foreman writing a lesson file.

## 9.0.2 — 2026-12-21
- Lesson: the first two real runs produced lessons of three kinds (about the product, about its stack, about how workers work), and nothing said which of them belongs in this repo. The owner decided the rule and asked for this entry.
- Change: `CLAUDE.md` says where a lesson goes, next to "prefer a check over prose": the product repository by default (a check, else an ADR or `AGENTS.md`), a skill loaded per stack for a stack or library, this repo for worker behaviour (a check, else a prompt or a permission). Moving a lesson up is a proposal a person or the eval accepts; no worker writes here. The same rule is in the Open Factory Profile under Learning. No worker, skill or blueprint changed.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). `factory validate` loads the tree.

## 9.0.1 — 2026-12-21
- Lesson: in the second real run (storm-review, SR-1b) the grading worker was refused one `git diff` with `-U0`, wrote no grade, and reported that the shell had refused its `factory review append` calls; its transcript shows it never made one. `everyHunk` failed the stage and the second start graded every hunk in 14 seconds. The same `git diff` refusal was in the first run.
- Change: the `risk` and `reviewer` hooks allow `git diff`, `git log` and `git show`. A path under `humanOnly`, changed on the owner's instruction to improve the factory from these runs.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). `factory validate` loads the tree.

## 9.0.0 — 2026-12-21
- Lesson: the first real run on a product (storm-review, ticket SR-1: 23 minutes, 318 turns, 9.45 USD, three build rounds, a pull request). About 60% of the cost was rework, and both rework loops started from something the builder had written down itself as an assumption that relaxed a decision of the ADR. QA saw the second bug a round early and filed it as not blocking. The grading worker left one hunk without a grade and `hasTag` passed. Workers were refused 22 times, 15 of them for scratch files; the last QA run gave up on its own inputs after them. No worker could write `AGENTS.md`, which the ticket asked for, nor keep a regression test for a bug QA found. A verifier started with nothing to verify. The Define run before it left its tickets and ADR proposals only in the run's result, with four points "not settled" after the gate. A person's review of the pull request then found a silent loss of input the reviewer had only mentioned under "what to look at". The owner asked for the whole factory to be improved from this run, which is why paths under `humanOnly` change here.
- Change:
  - Blueprint: `risk` and `regrade` pass only when every hunk has a grade of the current version (`everyHunk`), and the same condition decides whether `verify-findings` hands over or grades again. `review-full` goes straight to `handover` when no blocking finding is open.
  - Write rules: the builder may edit `AGENTS.md`; the builder and QA have a scratch folder, `build/qa/`; the ticket writer (2.0.2 → 2.1.0) has its own rules and writes `docs/tickets/` and `docs/adr/`.
  - The ticket writer writes each ticket and each proposed ADR as a file, asks a builder only for what a builder may write, and asks instead of listing what is not settled. The gate reads the files.
  - The builder (1.3.0 → 1.4.0): an assumption fills a gap and never relaxes a ticket example or an ADR decision; it documents a new command in `AGENTS.md`.
  - QA (1.4.0 → 1.5.0): every bug gets an acceptance test that fails because of it; what is blocking is spelled out (a broken example or ADR decision, a crash, input lost or changed without an error); no reply without news; no second run of a suite the checks show as passed.
  - The reviewer (1.3.2 → 1.4.0): input lost without an error and a weakened `AGENTS.md` are blocking; what it would ask a person to look at is a finding to decide; on a later round it reads what changed since its verdict.
  - The risk worker (1.5.0 → 1.5.1) grades the hunks its input lists. The handover sorts open threads into not done, deferred and assumptions.
  - Needs flock-factory-tools with the `everyHunk` check.
- Eval: not run; the eval tool doesn't exist yet (flock-factory-tools M7). `factory validate` (tools 84c02b2) loads the tree: 12 stages, 9 workers. A stage without a worker was considered for `verify-build` and dropped: OFS v0.2.0 requires `worker` on a leaf stage.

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
