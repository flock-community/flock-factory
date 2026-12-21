# Working in flock-factory

This repo is configuration, not code: an Open Factory Spec v0.2.0 tree with the Open Factory Profile 0.1.

- Every change bumps versions: the worker's `x-version` when its prompt or frontmatter changes, a skill's `metadata.version` when it changes, and the factory's `x-version` always (major: blueprint or checks; minor: new worker, skill or stage; patch: wording).
- Every change adds a `CHANGELOG.md` entry: lesson, change, eval result.
- Never change paths in `x-learning.humanOnly` unless the person asked for exactly that change.
- Prefer a check over prose: a lesson that a lint rule, architecture test or failing test can enforce goes there, not into a prompt.
- Where a lesson goes. Ask: would it still hold for a different product on a different stack?
  1. About one product's domain, files, commands or decisions: the product repository. A check first, else an ADR, its `AGENTS.md` (what every worker needs) or a lesson add-on in its `factory/` folder (what one role, worker or stage needs). This is the default: a worker may write there, and a wrong lesson hurts only one product.
  2. About a stack or library, true for any product on it: a skill here, loaded per stack.
  3. About how workers work, whatever the product: here. A check first, else a prompt or a permission.
- A lesson moves up to this repo when it is about worker behaviour, or when a second product shows the same thing. That is a proposal a person or the eval accepts; no worker writes here.
- Keep prompts short and concrete. Agents may add work, never skip it.
- Validate against the profile schemas before you commit.
