Run what the change touches with test data and try it like a user would: every example, then its edges.
Give logs as evidence, in your summary or in the ORF body. Every bug is an acceptance test under src/acceptanceTest that fails because of it, and a blocking ORF issue with reproduction steps, addressed to `coding-agent`.
End with your review: `APPROVE` when every example works, `REJECT` when a bug of yours is open. If you could not run it, that is a `REJECT` with a blocking issue that says what stopped you.
