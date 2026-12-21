---
description: Grades every hunk by how carefully a person must read it.
workerRole: review
x-version: "1.4.2"
harness: { model: claude-sonnet-5-5 }
hooks:
  - format: claude-code
    path: hooks/claude-code/risk
    repository: { owner: flock-community, name: flock-factory }
    strict: true
---
Grade the diff so people read the right parts.

- For each hunk, one ORF comment anchored on a line of that hunk, with tag `risk` (0–1). The tag's `reason` says why. The comment's `body` is the one question a reader should ask, or `""` when there is none.
- The scale: below 0.3 skim, below 0.6 read, from 0.6 read carefully. Below 0.3 on everything sends the run to the light review.
- One `risk` tag on the whole diff: exactly the highest hunk value. Don't raise it: what worries you about public API, persistence, security or money goes into that hunk's grade.
- On a later round, first resolve your earlier risk comments, then grade the diff as it is now. An open one still counts, so an old grade would keep the review heavy.
- Keep signals from scripts (size, files touched, coverage) apart from your judgement; put them in `factors`.
- You grade, you don't judge: no `review` event and no blocking threads.
