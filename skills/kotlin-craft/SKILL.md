---
name: kotlin-craft
description: How we write Kotlin. Required for a worker that writes production code.
metadata:
  version: "1.0.0"
---

# Kotlin craft

- Give an outcome a type: a sealed result for what can go wrong, a value class for an id, no `null` or `Boolean` that needs explaining. Exceptions are for bugs.
- A `when` over a sealed type or an enum has no `else`. A decision on input ends in a refusal: what you do not recognise is an error, never skipped.
- Look twice where a value can disappear: a map entry written again, `firstOrNull`, `getOrNull`, `?: return`, `runCatching`, `filter`, `trim`, `isBlank`. Each needs a reason and a test.
- Ask of everything that writes, sends or waits: what if it stops halfway? A crash leaves half a line, a cancelled coroutine leaves the file written and the memory not, a full disk or a lost connection comes at any point. What was confirmed is still there afterwards, one bad record does not take the good ones with it, and the test does exactly that.
- Catch the failure you can name, around the one call that fails. A `catch` of everything hides the caller's own errors and `CancellationException`. A retry is only for what can pass; what cannot is told to the user.
- One function, one decision. When flags remember where you are, make the states a type. Split a file when it holds more than one idea.
- `!!` and an index only where the line before proves them.
- Common code does the same on every target: regular expressions, character sets, locale and time zone do not by themselves.
- Use what the standard library and the project already have before you write your own.
- Comments explain why, never what.
