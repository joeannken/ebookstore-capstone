# Development Log

How the project was built, with the Git history and the order of work. The commit hashes, dates and messages come from `git log`. Dates for 2026-12-16 come from file creation times. The exact prompts are in [`PROMPTS.md`](PROMPTS.md).

## Git commit history

| Commit | Date | Message | What changed |
|--------|------|---------|--------------|
| `9ef8389` | 2026-12-17 13:14 | Initial commit: E-Bookstore full-stack capstone | Full Spring Boot backend, front end, database scripts, docs and first README |
| `627d4df` | 2026-12-17 13:38 | Fix seed password hash and reset identity counters so register/login work | Changed [`data.sql`](../backend/src/main/resources/data.sql) and `database/postgresql-seed.sql` |
| `e7e6274` | 2026-12-17 15:54 | Add design docs, sample code and new README | Added [`Architecture.md`](../Architecture.md), [`DatabaseDesign.md`](../DatabaseDesign.md), [`ApiDesign.md`](../ApiDesign.md) and [`SampleCode.md`](../SampleCode.md), and rewrote the README |
| `3b1d685` | 2026-12-17 18:55 | Add working-demo evidence, design traceability and best-practice docs | Added [`simple-bookstore/`](../simple-bookstore/), [`api-tests.ps1`](api-tests.ps1), the test and traceability reports, and fixed 5 defects in `SampleCode.md` |

Later commits are listed by `git log`.

## Sequence of work

| Date | Step | What Bob did | Result |
|------|------|--------------|--------|
| 2026-12-16 | Full implementation | Wrote the first README, [`ARCHITECTURE.md`](ARCHITECTURE.md) and [`STEP_BY_STEP_GUIDE.md`](STEP_BY_STEP_GUIDE.md), and built the backend, front end and database scripts | Committed as `9ef8389` |
| 2026-12-17 | Live testing | Ran the server and found two bugs the unit tests missed: a wrong password hash for seeded users, and new IDs clashing with seeded IDs | Fixed in `627d4df` |
| 2026-12-17 | Simplified design | Wrote the architecture, database design, API design and sample code, then compiled the code and ran the full purchase journey | Committed as `e7e6274` |
| 2026-12-17 | Reviewer feedback | Ran 7 unit tests and 40 API tests on `backend/`. Built `simple-bookstore/` from `SampleCode.md` and ran 81 design-traceability checks. The first run scored 59 of 71, found 5 defects, and all were fixed | Committed as `3b1d685` |
| 2026-12-17 | Repository cleanup | Checked every tracked file, moved the long README sections into `docs/`, corrected claims in the best-practices text, and added a prompts log | See `git log` |
