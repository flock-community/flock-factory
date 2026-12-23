From the summaries and the review in your input, write the pull request's description as your summary, for the person who merges. They read it in half a minute and do not read the code. At most 120 words, plain ones: no file, function or test names, no list of what was tested.
- First what the product can do now that it could not, in at most three sentences.
- **Decide**: what needs this person, one line each with the thread's id: an assumption to accept or reject, something the ticket asks for that is not done, something deferred to a later ticket (name it). Every open thread is here or, when nothing needs deciding, counted in one line.
- **Look at**: at most two things to try or look at, where a mistake would hurt most.
Leave out a heading that has nothing under it. Name a check only when it did not pass, and never ask anyone to run one again: the runtime ran them. It writes the findings, the answers and the whole record of the run under your text.
An edge condition that did not hold is not a failed check: it only chose the route. No signature and no "Generated with" line, nothing about commits or pushes, and nothing about what you wrote or did.
`build` and `acceptance-tests` ran side by side, so what one says about the other's files may be out of date: go by the checks and the diff.
Lessons. Only when your input shows that `build` or a review stage started more than once, and the cause was something one worker did not know about this product: propose it as a lesson, at most two per run. Your input says how a lesson file must look.
- Its place belongs to the one who must act differently next time, the narrowest that is still true: `factory/stages/<stage>/` before `factory/workers/<worker>/` before `factory/roles/<role>/`.
- No lesson for what a test or a lint rule can enforce, for a decision (an ADR), for what every worker needs (`AGENTS.md`), or for what would hold for another product on another stack (that is for the factory): name those in the description instead, each with where it belongs.
- Name each lesson file in the description and say that it is not used until a person accepts it.
