# The production access application

Draft answers for the Play Console production-access form, built from what the
closed test actually produced. Numbers and quotes are yours to adjust — the
shape and the evidence are what matter to the reviewer.

Context: 13 testers, which clears the 12 required with one spare. Google counts
testers **opted in continuously**, so the spare is what protects you if someone
drops out mid-review.

## What testers asked for, and where each change is

Four requests came back, and all four shipped to the closed track during the
test. That is the strongest thing this application has: every request was not
only addressed but released and used by the people who made it.

| Tester request | What was done | Status |
| --- | --- | --- |
| Support more supermarket chains | Costco added, after checking its layout generalises across branches | **Live** |
| Animation jank when switching stores | Replaced the two-list reorder with a fade over the swap; store row also snaps back to the start | **Live** |
| Add a bounce at the ends of list scrolling | Rubber-band overscroll on the list; a delayed-bounce bug found during the work was fixed with it | **Live** |
| Add an animation to the starting screen | Basket and wordmark drop in and settle on a cold start | **Live** |

Shipped alongside them, not requested: a pinned store/search/progress bar with
a collapsing header, and sharper launcher and Play icons.

Also from testers, earlier: Galaxy Z Flip owners wanted to shop from the cover
display, which produced a purpose-built cover-screen UI rather than the phone
layout scaled down.

Only one change is still unreleased — solid backgrounds for the menu and
sheets, which were picking up a grey from Material's defaults. It is cosmetic
and nothing in this application depends on it.

## Part 1 — About your closed test

**How easy was it to recruit testers?**

> Straightforward. 13 testers came from my own network, and a grocery list app
> needs no explanation to get someone to try it. The harder part was not
> recruiting but retention: Google counts testers continuously, so I recruited
> above the minimum deliberately so that one person changing phones or Google
> accounts would not reset the count for everyone.

**Did testers use all of your app's features?**

> Yes, and the feedback shows which: the list screen and its scrolling, the
> store selector and per-store ordering, the welcome screen, and the catalogue
> when adding items. Testers shopped with it in real supermarkets, which is the
> only way to judge whether the aisle ordering actually matches a shop — the
> thing the app exists to do and the one thing I cannot test alone.

**Did their usage match what you expect from real users?**

> Largely, with two surprises. First, Galaxy Z Flip owners wanted to use the app
> on the cover display while pushing a trolley, which I had not anticipated at
> all and which became a separate purpose-built screen. Second, testers were
> more vocal about motion and polish — jank when switching stores, the absence
> of a bounce at the end of a list, a static welcome screen — than about
> features. That told me the core list flow was already doing its job, and that
> the app felt unfinished in ways I had stopped noticing.

**What feedback did you receive, and how did you collect it?**

> Directly from testers, by message, plus Play Console's testing feedback
> channel. Four substantive requests came back: support more supermarket
> chains; fix the animation jank when switching stores and while scrolling; add
> a bounce at the ends of list scrolling; and animate the starting screen,
> which testers found flat compared with the rest of the app.

## Part 2 — About your app

Reuse the answers already drafted in `docs/play-store-testing.md`: target
audience, value proposition, and install estimate. They do not depend on the
test and have not changed.

## Part 3 — About your production readiness

**What did you change as a result of the closed test?**

> Every request that came back was addressed and released to testers during the
> test, so each change was used by the people who asked for it.
>
> Costco was added after a request for wider store coverage, once I had checked
> that its layout is consistent enough across branches to be worth shipping as a
> single ordering. The reported jank when switching stores was traced to two
> lists reordering at once; it is now hidden behind a brief fade, and the store
> row returns to the start so the current selection stays visible. A rubber-band
> bounce was added at the ends of the list, which surfaced a further bug where
> the bounce fired about a second late after a fling, fixed in the same release.
> The starting screen, which testers found flat beside the rest of the app, now
> has the basket and wordmark drop in and settle when the app cold-starts.
>
> Earlier in the test, Galaxy Z Flip owners asked to shop from the cover
> display, so that is now its own design rather than the phone layout scaled
> down.

**How did you decide your app was ready for production?**

> Every issue testers raised is resolved, released, and has since been used by
> the testers who raised it without further complaint. No tester reported a
> crash or a broken screen, and the feature the app exists for — aisle ordering matching the real
> shop — was confirmed in actual supermarkets by people who were not me. The
> app collects no data, requests no permissions and has no network access, so
> the usual production risks around privacy and backend reliability do not
> apply: there is no account to lose and no server to go down.

## Before you submit

- Confirm in Console that it reports the 14-day requirement as **met**. Count
  opted-in testers, not invited ones.
- Leave the closed test running and do not remove testers while review is in
  progress.
- Re-read the policy checks at the end of `docs/play-store-testing.md`.
- Read the pre-launch report on the current release first. It runs the app on
  real devices, and it is the one place a crash would show up that your testers
  might not have hit.

Nothing needs shipping before you apply. The one unreleased change is cosmetic,
and a new closed-testing release does not reset the 14-day clock anyway — that
counts tester opt-in, not builds — so it can go out whenever it suits, before or
after. Smoke-test it on a real phone first, per the R8 checklist in
`docs/play-store-release.md`: it has only ever been typechecked.
