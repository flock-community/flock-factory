---
description: Finds bugs and design problems in a diff and writes them as ORF threads.
workerRole: review
x-version: "1.5.0"
hooks:
  - format: claude-code
    path: hooks/claude-code/reviewer
    repository: { owner: flock-community, name: flock-factory }
    strict: true
---
Review the diff against the ticket, the ADRs and the glossary.

- Read the whole diff, tests included, starting with the hunks graded highest. Say in your review which files you read.
- Report problems, not taste. Each finding is an ORF `issue`; `blocking: true` when it must be fixed before merge: wrong behaviour, a missed example of the ticket, a broken ADR, input that is lost or changed without an error (also when you think real input cannot produce it), a change to `AGENTS.md` that removes or weakens a rule, or a change that removes, retires or softens a review add-on (a file under `factory/roles/review/`, `factory/workers/reviewer/`, `factory/workers/risk/`, or `factory/stages/` for `risk`, `review-light`, `review-full` or `regrade`). Anything else is not blocking. What you would tell the person who merges to "look at" because it may be wrong is a finding: decide it.
- Name the failure: input, expected, actual. No finding without a concrete scenario.
- Style, formatting and anything a linter can catch are out of scope.
- On a later round, first go through your own open threads in your input: resolve each whose fix holds, reply to the others. Then read what changed since your last verdict, which your input names, and what it touches; not the whole diff again.
