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

Every free-text box in this section caps at **300 characters**, so these are
written to fit. Counts are in brackets; re-check them if you edit.

**How did you recruit users for your closed test?** [291]

> Friends and family who shop for groceries and use Android. I asked them
> directly, collected their Google account addresses, added them to the closed
> track and sent the opt-in link. No paid testing provider. 13 opted in, one
> above the 12 required so a single dropout wouldn't reset the count.

**How easy was it to recruit testers?**

> Easy

**Describe the engagement you received from testers** [283]

> They used it for real shopping trips, which covered the whole app: adding
> items by typing and by aisle, switching store layouts, checking off in the
> shop, and sharing lists. Usage matched real users because it was real use.
> One surprise: Z Flip owners shopped from the cover display.

**Provide a summary of the feedback that you received from testers** [283]

> Collected by direct message and Play Console's testing feedback. Four
> requests came back: support more supermarket chains; fix the animation jank
> when switching stores; add a bounce at the ends of list scrolling; animate
> the start screen. All four shipped to testers during the test.

The engagement box asks three things at once — whether testers used every
feature, whether their usage looked like real use, and where it differed. The
answer above covers all three in that order, because a box that silently drops
one of them reads as evasive.

## Part 2 — About your app

Also capped at **300 characters** per box. These do not depend on the closed
test, so they were answerable before it ran.

**Who is the intended audience of your app?** [284]

> Adults who do their own grocery shopping, particularly in large supermarkets
> where the walk between departments is long enough that doubling back wastes
> real time. Not directed at children. There is no account and no data
> collection, so nothing is personalised, targeted or age-gated.

**Describe how your app provides value to users** [293]

> A list comes out in the order you thought of things, not the order the shop
> is laid out in, so you criss-cross the store. GroceMaxxer groups items by
> department and orders those departments into one walk, adjusted per store. It
> runs entirely offline, so it still works in shops with no signal.

**How many installs do you expect in your first year?**

> 0 - 10K

Two things these answers are doing. The audience box ends on the absence of an
account and of data collection because this section is also read against the
Data Safety declaration and the target-audience settings, and it corroborates
both. The value box leads with the problem rather than the mechanism: "groups
items by aisle" describes the app, "you criss-cross the store" describes
something the reviewer recognises from their own shopping.

The install estimate is the lowest band on offer, which is the honest answer
for a free app with no marketing. It is not public and does not affect the
listing, but a bigger number would sit badly beside a 13-tester closed test.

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
