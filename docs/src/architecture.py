"""Architecture: the parts of OopsToAha, what talks to what, and where the secrets live.

Taken from the code: the web app forwards /api to the API (web/next.config.ts); the API is one Spring
Boot service with five modules and a shared kernel, and its database is PostgreSQL with Flyway
migrations; sessions, rate limits and pairing codes are in Redis; the VS Code extension calls
/api/v1/vscode with its own token and runs code on the learner's computer; lessons are imported from
the author's tutorial folder when the API starts.
"""
from scene import Scene

c = Scene("architecture", 1240, 640, "The parts of OopsToAha and what talks to what")

# Top row: the browser, the API and the author's tutorial folder.
c.node(20, 84, 245, 128, "Learner's browser", ["Next.js 16 web app", "Calls /api on its own origin"],
       "browser", "input")
c.node(400, 84, 300, 180, "API", ["Spring Boot 4 on Java 21", "Five modules and a shared kernel:",
                                  "identity, roadmap, gamification,", "content, notifications"],
       "module", "action")
c.node(780, 84, 245, 128, "Tutorial folder", ["Author's notes, outside", "this repository",
                                              "Imported at API start-up"], "file", "ghost")

# Bottom row: the extension on the learner's computer, the database and the session store.
c.node(20, 330, 245, 128, "VS Code extension", ["Runs a slide's Python file", "on the learner's computer",
                                                "Token held by VS Code"], "terminal", "input")
c.store(400, 330, 300, 128, "PostgreSQL 16", ["Accounts, progress, XP ledger,", "card reviews, paired devices"])
c.store(780, 330, 245, 128, "Redis 7", ["Sessions, rate limits,", "pairing codes for 10 min"])

c.link([(265, 148), (400, 148)], "/api", (332, 136), None)
c.step(332, 164, 1)
c.link([(780, 148), (700, 148)], "read", (740, 136), None)
c.link([(265, 394), (330, 394), (330, 220), (400, 220)], None, None, None)
c.label(340, 290, "/api/v1/vscode", 13, anchor="start")
c.step(330, 350, 2)
c.link([(550, 264), (550, 330)], None, None, None)
c.label(566, 302, "SQL", 13, anchor="start")
c.link([(700, 240), (860, 240), (860, 330)], None, None, None)
c.label(850, 262, "sessions, limits", 13, anchor="end")

c.note(20, 488, 1200, 112, [
    "Passwords are hashed with Argon2id. The database password and the narration key come from environment variables.",
    "The session cookie is HttpOnly and SameSite=Lax, and the session itself is held in Redis. The VS Code token is "
    "kept only as a SHA-256 hash.",
    "Email is written to the API log until a provider is chosen. Narration calls ElevenLabs only when a key is set.",
], title="Where the secrets live")

c.finish("The learner's browser calls the web app's /api path, which forwards to one Spring Boot API. The API stores "
         "accounts, progress and reward ledgers in PostgreSQL and keeps sessions and rate limits in Redis. The VS Code "
         "extension calls the API with its own token and runs lesson code on the learner's computer. The tutorial "
         "folder is read when the API starts. Passwords are hashed, the session cookie is HttpOnly, and the VS Code "
         "token is stored only as a hash.")
