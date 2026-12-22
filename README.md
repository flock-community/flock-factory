# flock-factory

Flock's software factory as code: agents, prompts, skills, gates and benchmarks, in [Open Factory Spec](https://github.com/warpdotdev/open-factory-spec) v0.2.0 with the [Open Factory Profile](https://github.com/flock-community/open-factory-profile) 0.1. Reviews are recorded in [Open Review Format](https://github.com/flock-community/open-review-format). It runs on [flock-factory-tools](https://github.com/flock-community/flock-factory-tools), which is still being built.

## The flow

- **Define:** an idea becomes tickets with Given/When/Then examples. You approve them.
- **Deliver**, one approved ticket per run: build and acceptance tests in parallel → `./gradlew check` → risk grading → QA run of what changed → light review (risk < 0.3), or a prober that tries to break the change with real input and then a full review with verifier → what could have caught each fixed finding → a pull request. The run ends there; you merge it. Every failed check or blocking finding goes back to build, at most 3 rounds, then you decide.
- **Learn:** a run proposes product lessons as add-ons, and the retro worker names the check that would have caught each fixed finding; both are listed in the pull request, and a person decides. A change to this repo merges only when the `core` benchmark shows no regression.

A run starts in the product repo, from the control room or a terminal: `factory run start <factory> --idea …` for Define, `factory run start <factory> --input <ticket file> --ticket <key>` for Deliver. The factory talks to no tracker; the key is only a label for tracing.

## Layout

| Path | What |
|---|---|
| `factory.yaml` | Repositories, defaults, downloaded skills (pinned), learning loop, blueprint |
| `workers/` | Ten agents: foreman, ticket-writer, builder, qa, risk, prober, reviewer, verifier, ops, retro |
| `stages/` | Stage prompts |
| `skills/`, `workers/*/skills/` | Our own skills (versioned) |
| `hooks/claude-code/` | `guard`: protected paths for every worker. One folder per worker: what it may change and run; the builder's stop hook |
| `automations/` | Production watch |
| `benchmarks/core/` | The eval set: past tickets with hidden tests |
| `CHANGELOG.md` | Every version: lesson, change, eval result |
| `ROADMAP.md` | What is planned, in order; nothing in it is in the blueprint yet |

## Changing the factory

Every change is a pull request with a version bump (see the profile, §7) and a `CHANGELOG.md` entry. Paths listed in `x-learning.humanOnly` are changed by people only. Validate with the schemas in the profile repo; editors pick them up from the `yaml-language-server` line.

## Before the first run

- Name the product repository in `factory.yaml` (`repositories`).
- Give the benchmark suite real past tickets of that repository, pinned to real commits, with hidden tests. `benchmarks/core` holds two of storm-review.

## License

Apache License 2.0, see [LICENSE](LICENSE).
