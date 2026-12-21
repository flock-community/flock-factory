# Roadmap

What is planned for this factory, in order. Nothing here is in the blueprint until a `CHANGELOG.md` entry says so.

1. **Tools first.** Worker isolation and hook `strict` (flock-factory-tools `DESIGN.md`, section 8).
2. **The eval.** `factory eval` and a first report for this version on `core` (section 7). Until then every changelog entry says "Eval: not run".
3. **Diff analysis before review** (section 9; keys in open-factory-profile `proposals/hunk-delegation.md`).

## Diff analysis before review

After the build and the QA run, one stage tags every hunk of the diff in the review log; code then gives each review stage its hunks. It goes in as one major version, because the blueprint changes:

- **Stage `analysis`** replaces `risk` and `regrade`. Before its worker starts, analysers (code) write facts on every hunk: what it touches (`change/area/*`), what is proven mechanical (`change/mechanical/*`), size, how often the file changes, and whether a test covers the lines (from Kover's report).
- **Worker `analyst`** replaces `risk`, on the same model. Given the facts, it adds concerns from a closed list (`change/concern/outside-input`, `api`, `stored-data`, `concurrency`, `security`; none is a valid answer) and a `risk` grade per hunk. After a fix it is asked only about hunks that changed.
- **Stage `review-input`, worker `prober`** (new): gets the hunks tagged `change/concern/outside-input` and tries to break them with real tool output and variations of it. It has QA's rights to write scratch files and run the product.
- **`review-full`** gets the hunks with `risk` at or above 0.3, **`review-light`** the rest. Order: `qa-run` → `analysis` → `review-input` → `review-full` → `review-light` → `handover`, or `verify-findings` when a blocking finding is open; after a verifier that changed code, `analysis` again.
- **Check `every-hunk-reviewed`** before `handover`: no hunk was skipped.
- **Handover:** the runtime writes how many findings the run raised and fixed and in which files; the foreman's prompt stops counting them.
- **The pinned `engineering/code-review` skill** is dropped or replaced. No reviewer session in the two runs looked at loaded it, and as written it needs sub-agents and a person to ask, which a headless reviewer does not have.

**It goes in when** the eval on `core` shows `sr-2-paths` passing more often than with this version (that task holds the bug a full review approved) and `sr-1c-real-output` passing no less often.

Left for later: purpose tags (feature, fix, refactor), path rules per product, review stages side by side.
