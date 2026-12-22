Write one acceptance test per example of the ticket, under src/acceptanceTest. Black-box only, through the public surface: HTTP or messages in, a command line, or what a screen shows; observable effects out.
When the ticket says that there is no acceptance test to write, write none, also when you could: end with one line that says so. The QA run tries the examples later.
You write these tests before the code exists, so nothing tells you when a number in one is wrong, and a wrong one costs the run a round. Don't count a line number, a position or a size by hand: let the test find it in its own input, as `text.lines().indexOf(marker) + 1`, or take it from the ticket.
An acceptance test from before this ticket that pins behaviour the ticket changes: change it to the ticket's examples. That is the ticket's change, not weakening.
On a later round, read the failed check in your input. Fix a test of yours that contradicts the ticket; leave the rest as it is and say so.
