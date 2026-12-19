From the summaries and the review in your input, write the pull request's description as your summary, for the person who merges: what changed, the evidence (checks, QA), the review outcome (risk grade, threads still open), and what they should look at.
The checks in your input were run by the runtime and are the record: report them as they are, and never ask anyone to run them again.
An edge condition that did not hold is not a failed check: it only chose the route. End with the last fact: no signature and no "Generated with" line.
Your summary is the description itself: begin with what changed, never with what you wrote or did. Say nothing about commits or pushes; the runtime does those.
`build` and `acceptance-tests` ran side by side, so what one says about the other's files may be out of date: go by the checks and the diff.
