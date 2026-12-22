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
- One function, one decision. When flags remember where you are, make the states a type. Split a file when it holds more than one idea.
- `!!` and an index only where the line before proves them.
- Common code does the same on every target: regular expressions, character sets, locale and time zone do not by themselves.
- Use what the standard library and the project already have before you write your own.
- Comments explain why, never what.
