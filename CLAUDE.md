# Working in flock-factory

This repo is configuration, not code: an Open Factory Spec v0.2.0 tree with the Open Factory Profile 0.1.

- Every change bumps versions: the worker's `x-version` when its prompt or frontmatter changes, a skill's `metadata.version` when it changes, and the factory's `x-version` always (major: blueprint or checks; minor: new worker, skill or stage; patch: wording).
- Every change adds a `CHANGELOG.md` entry: lesson, change, eval result.
- Never change paths in `x-learning.humanOnly` unless the person asked for exactly that change.
- Prefer a check over prose: a lesson that a lint rule, architecture test or failing test can enforce goes there, not into a prompt.
- Keep prompts short and concrete. Agents may add work, never skip it.
- Validate against the profile schemas before you commit.
