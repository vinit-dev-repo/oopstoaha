"""Workflow: a new learner's first session, from the account to the streak.

Order taken from the code: the sign-up page calls register, which signs the learner in and sends
the verification code; the web app sends a learner who has not answered the onboarding questions
to onboarding, then to the roadmap; the lesson opens once the one before it is complete; section
reads are timed on the server; completing the lesson pays XP once; the streak moves only when the
day's minutes reach the daily goal.
"""
from scene import Scene

c = Scene("workflow-first-session", 1240, 590, "A learner's first session, from account to streak")

W, H = 245, 128
X = [20, 338, 656, 974]
TOP, LOW = 80, 290
MID_TOP, MID_LOW = TOP + H / 2, LOW + H / 2

# Top row, left to right.
c.node(X[0], TOP, W, H, "Create an account", ["Name, email and password", "Terms and privacy recorded"],
       "person")
c.node(X[1], TOP, W, H, "Onboarding", ["Goal, role, experience, pace", "Daily goal: 5, 10 or 20 min"],
       "process", "action")
c.node(X[2], TOP, W, H, "Personal roadmap", ["Foundations first, then Core", "and Specialization"],
       "module", "action")
c.node(X[3], TOP, W, H, "First lesson", ["Opens once the one before", "is complete"], "file", "action")

# Bottom row, right to left, so the path reads as one loop.
c.node(X[3], LOW, W, H, "Read the sections", ["Time counted by the server,", "at most a section's minutes"],
       "process", "action")
c.node(X[2], LOW, W, H, "Finish the lesson", ["Every section must be read", "10 XP, first completion only"],
       "file", "data")
c.node(X[1], LOW, W, H, "Daily goal", ["Minutes fill the daily goal.", "Met: streak +1, once per day"],
       "process", "action")
c.node(X[0], LOW, W, H, "Home", ["XP, level and streak shown,", "and a daily chest when met"],
       "browser", "data")

for i, label, n in [(0, "account", 1), (1, "saved", 2), (2, "opened", 3)]:
    c.link([(X[i] + W, MID_TOP), (X[i + 1], MID_TOP)], label, (X[i] + W + 36, MID_TOP - 12), None)
    c.step(X[i] + W + 36, MID_TOP + 24, n)

# First lesson down to the reading row, then left along the bottom.
c.link([(X[3] + W / 2, TOP + H), (X[3] + W / 2, LOW)], "reads", (X[3] + W / 2 + 44, 252), None)
c.step(X[3] + W / 2 - 24, 248, 4)
for n, (i, label) in enumerate([(3, "finished"), (2, "counted"), (1, "streak")], start=5):
    c.link([(X[i], MID_LOW), (X[i - 1] + W, MID_LOW)], label, (X[i] - 36, MID_LOW - 12), None)
    c.step(X[i] - 36, MID_LOW + 24, n)

c.note(20, 458, 1200, 112, [
    "Verification is optional: the learner can skip the code. Until an email provider is chosen, codes go to the API log.",
    "A lesson stays locked until the one before it is complete, and completion is refused while a section is unread.",
    "Reading pays no XP, and the streak moves only when the day's minutes reach the goal, once per day.",
], title="Where the first session stops, by design")

c.finish("A new learner creates an account, answers the onboarding questions, sees a three-phase roadmap and "
         "opens the first lesson. Section reads are timed on the server. Finishing the lesson pays 10 XP the first "
         "time. The streak moves by one, once a day, when the day's reading minutes reach the daily goal. Email "
         "verification is optional at this stage.")
