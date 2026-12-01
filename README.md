# OopsToAha

OopsToAha is a learning portal for people who are learning to program. The first course is Python.
A learner creates an account, answers a few questions about their goal and their time, and gets a
roadmap. Lessons open one at a time and are read section by section. Reading time counts toward a
daily goal, finished lessons and reviewed flashcards earn XP, and XP moves the learner through
levels, streaks and weekly leagues. A VS Code extension runs a lesson's Python file on the learner's
own computer and reports the result back.

> **This is the public showcase.** It holds the three diagrams and their sources, the diagram tools,
> the licence, and the source and tests of two sample modules. The full product is in a private
> repository, which is not published here. The requirements documents are not published either.

## What a learner gets

| Need | How it is met |
|---|---|
| Lessons in a sensible order | A lesson opens only when the one before it is complete. Finishing is refused while any section is unread. |
| Progress that cannot be inflated | Reading time is measured on the server between one section and the next, and capped at the section's own minutes. A lesson pays XP once, and each flashcard answer pays once. |
| Reviews that come back when they are due | Every answer except Again lengthens the gap before a card returns. A card cannot be rated before it is due, and a gap of 21 days counts the card as known. |
| Code that runs on the learner's computer | The site never runs code. The extension runs the lesson's own file. The browser names a slide, and the code is taken from the server's copy of the lesson. |
| Accounts that are safe by default | Passwords are hashed with Argon2id and must pass a length rule and a short deny-list. Sign-in and sign-up are rate-limited. The session cookie is HttpOnly, and the session is held in Redis. |
| The learner keeps control of their data | A data export is one JSON file that never includes password hashes or one-time tokens. Account deletion waits 14 days and can be cancelled before then. |

## How a first session works

![A learner's first session, from account to streak](docs/workflow-first-session.svg)

Follow the numbers. Signing up signs the learner in and sends a verification code. Verification is
optional at this stage and does not lock anything. Onboarding asks for the goal, the role, the
experience and the daily goal, then the roadmap shows three phases with Foundations first. The
first lesson opens. While a section is on screen, the page reports the time spent on it; the server
works out how much of that counts, and the section is recorded. Finishing the lesson pays 10 XP the
first time. The streak is a separate rule: it moves by one each day when that day's reading reaches
the learner's daily goal of 5, 10 or 20 minutes. XP alone does not move it.

The diagram marks where the first session stops by design: a lesson that is still locked, a lesson
that cannot be finished while a section is unread, and a streak that does not move on XP alone.

## How a flashcard review is scheduled and rewarded

![One flashcard review: checked, scheduled, rewarded](docs/workflow-flashcard-review.svg)

A deck opens when the learner reaches the checkpoint at the end of its unit. A session lists the due
cards, the longest overdue first, then the new ones, 30 at most. When the learner rates a card, the
server locks that card's row and refuses the rating if the card is not due. The next gap depends on
the card's current gap. A new card comes back after 10 minutes on Hard, a day on Good and four days
on Easy. A card that already has a day or more behind it multiplies its gap by 1.2, 2.5 or 4. Again
brings a card back within a minute and pays nothing.

Hard, Good and Easy pay 1, 2 and 3 XP through the same reward engine as every other activity, so the
flashcard XP is capped at 60 a day and every 10 cards add one unit of energy. Each payment is keyed
to the card and its review count, so one review is paid once, even if the request is sent twice.

## The parts and what talks to what

![The parts of OopsToAha and what talks to what](docs/architecture.svg)

The browser talks only to the web app's own origin. The web app forwards `/api` to the API, which
keeps the session cookie same-site and lets the content security policy stay strict. The API is one
Spring Boot service with five modules (identity, roadmap, gamification, content and notifications)
and a shared kernel. The modules use published interfaces to talk to each other, and a test fails
the build if one reaches into another's internals.

PostgreSQL holds accounts, progress, the XP ledger, card reviews and paired devices. Its schema is
kept by Flyway migrations. Redis holds sessions, rate limits and the pairing codes for the VS Code
extension, which expire after ten minutes. The extension is a separate client. It exchanges a
pairing code for a random token, the database keeps only a SHA-256 hash of that token, and every
later call to `/api/v1/vscode` carries it. The lesson text comes from the author's tutorial folder,
which the API reads when it starts. That folder is outside the repository.

Secrets are read from environment variables. The repository holds only local development defaults.
The diagram lists where each kind of secret lives.

## Stack

| Area | Choice |
|---|---|
| API | Java 21, Spring Boot 4.2, Spring Modulith 2.2 for the module boundaries, Maven |
| Web | Next.js 16, React 19, TypeScript 7, npm |
| Data | PostgreSQL 16 with Flyway migrations; Redis 7 for sessions and rate limits |
| Passwords | Argon2id, with Spring Security's recommended settings |
| Extension | VS Code extension, plain JavaScript, version 0.1.1 |

## What is built and what is not yet

Built: accounts (sign-up, sign-in and sign-out, email verification code, password reset, consent
records, account settings, data export and deletion); onboarding, a three-phase roadmap and the
home dashboard; XP, levels, tokens, energy, streaks with freezes, a daily chest, missions, leagues,
badges, titles and a store; the Python "01 - Orientation" unit, imported from the tutorial folder,
with a lesson reader, a course map, code blocks with a copy button, and XP on completion; a
flashcard deck per unit with spaced review, filters and a browse mode; and the web pages that go
with them.

Partly built: the VS Code extension runs a lesson slide's Python file and reports the result for
XP. It has been tested end to end against a stand-in for VS Code. Its first run in a real VS Code
installation is not yet confirmed. It handles Python code slides only, and it does not yet run
programs that ask for typed input.

Not built yet: the AI tutor, running code in the web app, labs, code puzzles, boss fights, payments,
the admin area, search, sign-in with Google or GitHub, and real email delivery. Until an email
provider is chosen, verification codes and reset links are written to a log file.

## What is in this repository

| Path | Contents |
|---|---|
| `docs/` | The three diagrams, and the Python scripts that draw them in `docs/src/` |
| `tools/diagrams/` | The renderer that draws every diagram from its script, and its house style |
| `LICENSE` | The evaluation licence |

The two sample modules are copied unchanged from the private repository, so their comments and tests
are the real ones. They are shown so that the reader can judge the code. This repository has no build
file: the samples compile and run inside the private repository.

| Sample | Files |
|---|---|
| Gamification rules | `backend/src/main/java/com/oopstoaha/gamification/internal/Levels.java`<br>`backend/src/main/java/com/oopstoaha/gamification/internal/Rules.java`<br>`backend/src/test/java/com/oopstoaha/gamification/internal/LevelsAndRulesTests.java` |
| Password policy | `backend/src/main/java/com/oopstoaha/identity/internal/PasswordPolicy.java`<br>`backend/src/test/java/com/oopstoaha/identity/internal/PasswordPolicyTests.java` |

The diagrams are rebuilt by `tools/diagrams/render.py`, and `render.py --check` fails if a picture no
longer matches its script.

## Licence

All rights reserved. This repository is published for evaluation only; see [LICENSE](LICENSE).
