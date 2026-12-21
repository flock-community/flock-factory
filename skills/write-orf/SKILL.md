---
name: write-orf
description: How to record review results, risk grades and assumptions as Open Review Format events. Use whenever you comment on, grade or resolve anything in a diff.
metadata:
  version: "2.2.0"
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

Keep the whole event inside one pair of single quotes. Write an apostrophe inside a body as `\u0027` (`it\u0027s`): a bare one ends the shell's quote. A here-document (`<<EOF`) is denied.

The runtime fills in who wrote the event and when; leave those fields out, in the event and in its tags.

- `id`: yours to choose, unique in the run; start it with your worker name. A duplicate is refused.
- Anchor every comment: `path`, `side`, `line` (and `start_side` and `start_line` for ranges), plus `selected_text` copied exactly from those lines; text that is not in them is refused. Any line of the file may be anchored, also outside the changed lines.
- `kind`: `issue` for problems, `question` when you need an answer, `attention` for your own assumptions or risky spots.
- `blocking: true` only when the change must not merge without a fix. Address it with `to` (`coding-agent` for rework).
- Tags: `risk`, `confidence`, `assumption` and `unexamined` are defined by the factory: never write a `define_tag` for them. Namespace your own (`perf/…`). Values are 0–1, higher means more of the tag's name. On a comment: `"tags": [{ "id": "risk", "value": 0.4, "reason": "…" }]`. On the whole diff: `{ "type": "tag", "target": "diff", "tag": { "id": "risk", "value": 0.4, "reason": "…" } }`.
- An annotation says something about a place without starting a thread: a comment with `"body": ""`, no `kind`, an anchor and its tags, and nothing else. What you have to say goes in the tag's `reason`. It cannot be replied to or resolved, and it stops counting once the change has a new version. Anything a person must answer or fix is a thread with a `kind` and a body.
- What you did not look at, though your stage covers it: tag `unexamined` with the `reason`, on an annotation there or on the whole diff. Silence reads as "nothing found".
- A tag you gave by mistake: `{ "type": "untag", "target": "diff", "tag": { "id": "risk" } }`, or on a comment with `"target": "comment:<id>"`.
- A reply is a comment with `reply_to` set to the thread's `id`, and nothing else but `id`, `kind` and `body`: no anchor, no `blocking`.
- Only when your input asks for your review: end with a verdict, after your comments: `{ "type": "review", "review": { "id": "<your worker name>-r1", "verdict": "APPROVE", "body": "…" } }`. `REJECT` only with an open blocking thread of yours; `APPROVE` otherwise. A finding that is only in your last message is lost.
- Your own open thread, once its fix holds: `{ "type": "status", "comment": "<id>", "status": "resolved" }`. Never resolve a blocking thread you didn't write. Reply instead.
