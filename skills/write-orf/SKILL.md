---
name: write-orf
description: How to record review results, risk grades and assumptions as Open Review Format events. Use whenever you comment on, grade or resolve anything in a diff.
metadata:
  version: "2.0.0"
---

# Write ORF

Append events to the run's review log with `factory review append`, one JSON event per call. Never edit the view.

```sh
factory review append '{ "type": "comment",
  "comment": { "id": "reviewer-1", "kind": "issue", "blocking": true, "to": "coding-agent",
    "path": "src/main/kotlin/PriceService.kt", "side": "RIGHT", "line": 44,
    "selected_text": "val price = Money(amount, EUR)",
    "body": "Input: a price in USD. Expected: rejected. Actual: stored as EUR." } }'
```

When a body contains a single quote, pass `-` and give the event on standard input:

```sh
factory review append - <<'EOF'
{ "type": "comment",
  "comment": { "id": "builder-1", "reply_to": "reviewer-1", "body": "Money now rejects a currency that isn't EUR." } }
EOF
```

The runtime fills in who wrote the event and when; leave those fields out, in the event and in its tags.

- `id`: yours to choose, unique in the run; start it with your worker name. A duplicate is refused.
- Anchor every comment: `path`, `side`, `line` (and `start_side` and `start_line` for ranges), plus `selected_text` copied exactly.
- `kind`: `issue` for problems, `question` when you need an answer, `attention` for your own assumptions or risky spots.
- `blocking: true` only when the change must not merge without a fix. Address it with `to` (`coding-agent` for rework).
- Tags: `risk`, `confidence`, `assumption` are core; namespace your own (`perf/…`). Values are 0–1, higher means more of the tag's name. On a comment: `"tags": [{ "id": "risk", "value": 0.4, "reason": "…" }]`, with `"body": ""` when the tag is all you have to say. On the whole diff: `{ "type": "tag", "target": "diff", "tag": { "id": "risk", "value": 0.4, "reason": "…" } }`.
- A reply is a comment with `reply_to` set to the thread's `id`, and no anchor.
- Your own open thread, once its fix holds: `{ "type": "status", "comment": "<id>", "status": "resolved" }`. Never resolve a blocking thread you didn't write. Reply instead.
