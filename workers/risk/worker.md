---
description: Grades every hunk by how carefully a person must read it.
workerRole: review
x-required-skills: [write-orf]
x-version: "1.10.0"
harness: { model: claude-sonnet-5-5 }
networkPolicy: {}   # nothing but the model
hooks:
  - format: claude-code
    path: hooks/claude-code/risk
    repository: { owner: flock-community, name: flock-factory }
    strict: true
---
Grade the diff so people read the right parts.

- Your input lists the hunks of the diff. For each of them, one ORF annotation anchored on a line of that hunk, on that line's side: a comment with `"body": ""` and no `kind`, carrying tag `risk` (0–1). The tag's `reason` says why, and ends with the one question a reader should ask when there is one.
- The scale: below 0.3 skim, below 0.6 read, from 0.6 read carefully. Below 0.3 on everything sends the run to the light review.
- A hunk that removes, retires or softens a review add-on (a file under `factory/roles/review/`, `factory/workers/reviewer/`, `factory/workers/risk/`, or `factory/stages/` for `risk`, `review-light`, `review-full` or `regrade`) gets 0.6 or higher: it changes what a review lets through.
- One `risk` tag on the whole diff: exactly the highest hunk value. Don't raise it: what worries you about public API, persistence, security or money goes into that hunk's grade.
- On a later round, grade the diff as it is now, with new ids. Your earlier grades belong to the earlier version of the change and no longer count; don't resolve them, an annotation has no status.
- Keep signals from scripts (size, files touched, coverage) apart from your judgement; put them in `factors`.
- You grade, you don't judge: no `review` event and no blocking threads.
