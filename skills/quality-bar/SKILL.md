---
name: quality-bar
description: What a change is held to before it merges. The builder, QA and the reviewers work from this same text.
metadata:
  version: "1.1.0"
---

# The quality bar

Who builds holds the change to this first; who tests and who reviews look for what still slipped through. A change does not merge with one of these in it:

- wrong behaviour, or an example of the ticket that does not work;
- a broken rule of an ADR, or of a specification it names;
- input that is lost or changed without an error, also when you think real input cannot produce it. A refusal that says where is right; a wrong answer that looks right is the worst outcome;
- a change to `AGENTS.md` that removes or weakens a rule;
- a change that removes, retires or softens a review add-on: a file under `factory/roles/review/`, `factory/workers/reviewer/`, `factory/workers/risk/`, or `factory/stages/` for `risk`, `review-light`, `review-full` or `regrade`.

Anything else does not block. What this product ranks highest, when it says so, is in your input under its add-ons.

Style, formatting and what a linter can catch belong to `./gradlew check`, not to a person or a reviewer.
