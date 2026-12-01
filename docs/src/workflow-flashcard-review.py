"""Workflow: how one flashcard review is checked, scheduled and rewarded.

Order taken from the code: Flashcards.session lists the due cards, then the new ones; Flashcards.rate
locks the card's review row, refuses a card that is not due, computes the next gap from the current
one (Flashcards.next), stores the new due time, and records the answer with the reward engine. Again
pays nothing; the reward key is the card and its review count, so one review is paid once.
"""
from scene import Scene

c = Scene("workflow-flashcard-review", 1240, 590, "One flashcard review: checked, scheduled, rewarded")

W, H = 245, 128
X = [20, 338, 656, 974]
TOP, LOW = 80, 290
MID_TOP, MID_LOW = TOP + H / 2, LOW + H / 2

# Top row, left to right: the learner's side, then the server's check.
c.node(X[0], TOP, W, H, "Open the deck", ["Opens at the checkpoint", "A locked deck is refused"],
       "file")
c.node(X[1], TOP, W, H, "Due cards first", ["Overdue first, then new", "30 cards at most per session"],
       "process")
c.node(X[2], TOP, W, H, "Flip and rate", ["Self-marked: Again, Hard,", "Good or Easy"], "person", "action")
c.node(X[3], TOP, W, H, "Server check", ["Not due yet: refused, nothing", "is written"], "shield", "action")

# Bottom row, right to left: schedule, store, reward, and the card's next appearance.
c.node(X[3], LOW, W, H, "Next gap", ["New card: Hard 10 min,", "Good 1 day, Easy 4 days", "Older card: gap x 1.2, 2.5, 4"],
       "process", "action")
c.store(X[2], LOW, W, H, "card_review", ["Due time, gap, reps", "and lapses, per learner"])
c.node(X[1], LOW, W, H, "Reward engine", ["Hard 1, Good 2, Easy 3 XP", "Again: no XP, not counted", "Cap 60 XP a day from cards"],
       "module", "action")
c.node(X[0], LOW, W, H, "Card comes back", ["Shown again when it is due", "Gap of 21 days: counted known"],
       "browser", "data")

for i, label, n in [(0, "opened", 1), (1, "shown", 2), (2, "rated", 3)]:
    c.link([(X[i] + W, MID_TOP), (X[i + 1], MID_TOP)], label, (X[i] + W + 36, MID_TOP - 12), None)
    c.step(X[i] + W + 36, MID_TOP + 24, n)

c.link([(X[3] + W / 2, TOP + H), (X[3] + W / 2, LOW)], "answer", (X[3] + W / 2 + 44, 252), None)
c.step(X[3] + W / 2 - 24, 248, 4)
for n, (i, label) in enumerate([(3, "stored"), (2, "paid"), (1, "scheduled")], start=5):
    c.link([(X[i], MID_LOW), (X[i - 1] + W, MID_LOW)], label, (X[i] - 36, MID_LOW - 12), None)
    c.step(X[i] - 36, MID_LOW + 24, n)

c.note(20, 458, 1200, 112, [
    "A locked deck is refused: it opens only when the unit's checkpoint has been reached.",
    "A card that is not due is refused, so the schedule cannot be skipped. Two tabs rating one card count it once.",
    "Each answer is paid once: the reward key is the card and its review count. Browsing a deck earns nothing.",
], title="Where a review stops, by design")

c.finish("The learner opens a deck that has reached its checkpoint and reviews the due cards, then the new ones. "
         "After flipping a card they rate it Again, Hard, Good or Easy. The server refuses a card that is not due, "
         "computes the next gap from the card's current gap, stores the new due time, and pays the answer through "
         "the reward engine. Again pays nothing; Hard, Good and Easy pay 1, 2 and 3 XP, capped at 60 XP a day from "
         "cards. The card comes back when it is due.")
