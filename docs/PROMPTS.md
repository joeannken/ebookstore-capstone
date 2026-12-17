# Prompts Log

A record of the prompts used with IBM Bob (Agent mode) and what came of each one, so the project history can be followed later.

- Prompts are copied **exactly as typed**, including typos.
- Times are UTC, taken from the session metadata.
- "Commands" lists the main tools and commands Bob ran. It is a summary, not a full transcript.
- To add an entry, copy the template at the end of this file.

**Not recorded here:** the prompts from the sessions that built the original project (wireframes to code, 16 to 17 December, before this conversation). Bob's local chat store (`~/.bob/db/bob.db`) could not be read on this machine. Those sessions are only known from [`DEVELOPMENT_LOG.md`](DEVELOPMENT_LOG.md), [`STEP_BY_STEP_GUIDE.md`](STEP_BY_STEP_GUIDE.md) and the Git history. If you paste them in, or export them from the Bob history panel, add them above entry 1.

---

## Summary

| # | Prompt (short) | Outcome |
|---|----------------|---------|
| 1 | List the 5 md files | Listed the Markdown files |
| 2 | Explain Agentic IDE usage and core deliverables | Explanation from README, ApiDesign.md and the guide. No edits. |
| 3 | Show history of executions | Summary of this chat and the earlier project work |
| 4 | History of chat and commands | Git history read. Bob's chat store could not be opened. |
| 5 | Add "Development log" to README | README section added |
| 6 | Best practices followed | README section "Best Practices Followed" added, with known gaps |
| 7 | Reviewer feedback: demo, API tests, best practices | Ran tests (7 and 40 passing), wrote test script and two reports |
| 8 | Explain the feedback in simple terms | Plain explanation and the remaining gap (documents vs app) |
| 9 | Why `localhost:8080` is not running | Server had been stopped. Restarted. |
| 10 | How to show the API and database designs match the app | Explained the 3-way check. Found the live app did not match the documents. |
| 11 | "go" | Built `simple-bookstore/` from `SampleCode.md`, 81 of 81 checks pass, 5 defects fixed |
| 12 | Commit and push | Commit `3b1d685` pushed to `main` |
| 13 | Explain what was done and how to demo | Short summary and demo steps |
| 14 | H2 "Connection is broken" error | Cause: default JDBC URL. Fix: `jdbc:h2:mem:ebookstoredb` |
| 15 | `localhost` refused to connect (H2 login link) | Servers were up. Browser is probably on a different machine. |
| 16 | `127.0.0.1` refused to connect | Same finding. Asked where the browser runs. |
| 17 | Keep a prompts file | This file |
| 18 | H2 login page is empty (`127.0.0.1`) | Cause: `X-Frame-Options: DENY`. Fixed in `SecurityConfig.java`. |
| 19 | Organize the repository, professional README, remove unneeded files | Audit, then cleanup (see entry 19) |
| 20 | "Keep `frontend/` as a standalone copy" | Decision on the duplicate folder. Cleanup carried out. |

---

## 1. List the md files

> list the 5 md files created

- **Time:** 2026-12-17 10:51
- **Commands:** `glob **/*.md`, then `Get-ChildItem -Recurse -Filter *.md | Sort-Object CreationTime`
- **Result:** 7 Markdown files found. Listed the 5 in the repository root (`README.md`, `Architecture.md`, `DatabaseDesign.md`, `ApiDesign.md`, `SampleCode.md`) and noted the 2 in `docs/`.

## 2. Agentic IDE usage and core deliverables

> Provide a more detailed explanation of the Agentic IDE usage and core deliverables. Include more specific examples of the API design and implementation. - got this feedback  - whats the detailed explanation of agentic ide usage and core deliverables?

- **Time:** 2026-12-17 11:23
- **Commands:** `read_file` on `README.md`, `ApiDesign.md`, `docs/STEP_BY_STEP_GUIDE.md`
- **Result:** Explanation of how Bob was used, the deliverables table, API examples, and gaps that may have caused the feedback. No files changed.

## 3. History of executions

> can you show your history in a gist of your executions

- **Time:** 2026-12-17 11:25
- **Commands:** none
- **Result:** Table of this conversation's commands, plus a summary of the earlier project work taken from the README and guide.

## 4. History of chat and commands

> can i get history of chat and commands used

- **Time:** 2026-12-17 11:27
- **Commands:** `git log` (failed: Git not on PATH), `Get-ChildItem ~\.bob`, `Test-Path .git`, `git log --stat` using the full path `C:\Program Files\Git\cmd\git.exe`, a Python `sqlite3` attempt on `bob.db` (failed: Python not installed)
- **Result:** Three commits found (`9ef8389`, `627d4df`, `e7e6274`). The chat store could not be read.

## 5. Development log in the README

> "Development log" section to the README buil

- **Time:** 2026-12-17 11:29
- **Commands:** `insert_content` into `README.md`
- **Result:** Development Log section added (Git commit table and a sequence-of-work table).

## 6. Best practices

> provide sufficient information on best practices followed during development.

- **Time:** 2026-12-17 12:19
- **Commands:** `grep` and `read_file` on `SampleCode.md`, `DatabaseDesign.md`, `application.properties`, `JwtUtils.java`, `SecurityConfig.java`, `.gitignore`; `insert_content` and `apply_diff` on `README.md`
- **Result:** README section 7, "Best Practices Followed", with six tables and a Known gaps table (hardcoded JWT secret, H2 console and Swagger on, empty database password, few tests). The Development Log was renumbered to section 8.

## 7. Reviewer feedback: working demo, API tests, best practices

> Strengths: The submission demonstrates the usage of IBM Bob, an agentic AI development tool, in designing and developing an eCommerce bookstore application. It showcases the generation of various artifacts such as functional requirements, backend architecture, database design, API specification, and sample code.
>
> Gaps or risks: The submission lacks a clear demonstration of the application's working functionality. Although it mentions using Swagger for API design, there's no clear evidence that the application is fully functional or that the APIs are properly tested. Additionally, the submission does not provide sufficient information on best practices followed during development.
>
> Clear next-step improvement suggestions: Provide a working demo of the application to showcase its functionality. Include test cases for the APIs to ensure they are working as expected. Document the best practices followed during development, such as coding standards and design principles.
>
> Overall Result: The submission partially demonstrates the usage of agentic tools for designing and developing an eCommerce site but lacks evidence of the application's working functionality and adherence to best practices.

- **Time:** 2026-12-17 12:22
- **Commands:** `mvn -B test` (7 tests, 0 failures); `mvn spring-boot:run` on `backend/`; live probes with `Invoke-WebRequest`; wrote and ran [`api-tests.ps1`](api-tests.ps1)
- **Result:** 40 of 40 API tests passed. Created [`api-tests.ps1`](api-tests.ps1), [`API_TEST_RESULTS.txt`](API_TEST_RESULTS.txt) and [`API_TEST_REPORT.md`](API_TEST_REPORT.md). README gained "Test Evidence and Working Demo" and "Coding standards and design principles".
- **Found while testing:** order, cart and address endpoints work with no login token (falls back to user 1), and an `X-User-Id` header lets a caller act as any user. Documented, **not fixed**.
- **Corrected:** `PaymentService` that declines cards ending `0000` exists only in `SampleCode.md`. In `backend/`, payment is always approved.

## 8. Explain the feedback simply

> To improve the submission, the Applied AI Specialist should demonstrate the actual working application, showcasing the integration of the generated artifacts, such as the API design and database schema. Additionally, providing test cases or results would help validate the functionality.- explain in simple terms

- **Time:** 2026-12-17 12:36
- **Commands:** none
- **Result:** Plain-language explanation. Pointed out the remaining gap: the tested app (`backend/`, 10 tables, about 20 endpoints) is not the one the documents describe (5 tables, 11 endpoints).

## 9. Server not running

> http://localhost:8080/#  why this not running

- **Time:** 2026-12-17 12:45
- **Commands:** `Get-NetTCPConnection -LocalPort 8080`, then `mvn spring-boot:run` in the background
- **Result:** The server had been stopped at the end of the earlier task. Restarted and confirmed HTTP 200.

## 10. How to show the documents match the app

> The API design and the database design should match the app. The app should use the same tables and endpoints the documents describe. how do u show this

- **Time:** 2026-12-17 12:48
- **Commands:** `glob`, `grep` on `SampleCode.md` and `schema.sql`, live calls to `/api/products`, `/api/carts`
- **Result:** Explained the three-way check (document, code, running app). The live `backend/` app returned HTTP 500 for the documented endpoints and has 10 tables, not 5. Proposed building the simplified design as a real app.

## 11. Build and verify the simplified design

> go

- **Time:** 2026-12-17 12:50
- **Commands:** [`extract-from-samplecode.ps1`](../simple-bookstore/extract-from-samplecode.ps1) (28 files), `mvn -DskipTests package`, `java -jar target/bookstore-1.0.0.jar --server.port=8081`, [`traceability-tests.ps1`](../simple-bookstore/traceability-tests.ps1) through the H2 console and HTTP
- **Result:** Created `simple-bookstore/` and [`DESIGN_TRACEABILITY.md`](DESIGN_TRACEABILITY.md). Run history: 59 of 71, then 80 of 81, then **81 of 81**. A clean rebuild from `SampleCode.md` also gave 81 of 81, and the 40 backend tests still passed.
- **Fixed in `SampleCode.md`:** missing CHECK constraints, missing column defaults, missing `ON DELETE CASCADE`, `description` too short (`VARCHAR(1000)` instead of `TEXT`), server error 500 on a payment with missing fields.
- **Not established:** why the first run showed 6 books instead of 5 (`P01`). Recorded as uninvestigated.

## 12. Commit and push

> commit an dpush all the upfdated files

- **Time:** 2026-12-17 13:24
- **Commands:** `git add` (named files only), `git commit -F`, `git push origin main`
- **Result:** Commit `3b1d685` pushed to `main` (37 files). The first commit attempt failed silently because error output was hidden. Retried with the message in a file. Re-saved the two `*_RESULTS.txt` files from UTF-16 to UTF-8 so Git stores them as text.
- **Left out on purpose:** `docs/E-Bookstore_Project_Summary.pptx` and its `~$` lock file (not created by Bob).

## 13. Summary and demo steps

> explain in few lines what you have done and how do i demo database api and ui together

- **Time:** 2026-12-17 13:28
- **Commands:** `grep` on `frontend/js`, `Invoke-WebRequest` on the UI, Swagger and H2 console URLs
- **Result:** Short summary and a five-step demo (UI, API calls in DevTools, Swagger, H2 console, test script). Warned that the UI falls back to local sample data if the API is off, and that its badge says "PostgreSQL" while the app runs on H2.

## 14. H2 console connection error

> Connection is broken: "java.net.ConnectException: Connection refused: getsockopt: localhost" [90067-224] 90067/90067 (Help)

- **Time:** 2026-12-17 13:30
- **Commands:** reproduced the error and the fix through the H2 login form
- **Result:** Cause: the H2 login page pre-fills `jdbc:h2:tcp://localhost/~/test`, which needs a separate H2 TCP server. Fix: set JDBC URL to `jdbc:h2:mem:ebookstoredb` (port 8080 app) or `jdbc:h2:mem:bookstoredb` (port 8081 app), user `sa`, empty password.

## 15. Browser: localhost refused to connect

> http://localhost:8080/h2-console/login.do?jsessionid=7d9a66c0cc99730eb63017420525ebd8  getting local host refused to connect

- **Time:** 2026-12-17 13:31
- **Commands:** `Get-NetTCPConnection`, `Invoke-WebRequest` on `localhost` and `127.0.0.1`, process list
- **Result:** Both servers were listening and returned 200. Advised opening `http://localhost:8080/h2-console/` fresh instead of the stale `login.do?jsessionid=...` link, and listed the other likely causes.

## 16. Browser: 127.0.0.1 refused to connect

> 127.0.0.1 refused to connect.

- **Time:** 2026-12-17 13:33
- **Commands:** `Get-NetTCPConnection`, `Invoke-WebRequest` on `127.0.0.1`, hostname and session check
- **Result:** Servers answered 200 on `127.0.0.1:8080` and `127.0.0.1:8081` from the machine that runs Bob (a local console session). A refusal in the browser means it is probably on a different machine or network context. **Still open:** where the browser runs was not confirmed.

## 17. This file

> one important thing pls note what ever promts used in a prompts file so that we remmber what we did

- **Time:** 2026-12-17 13:35
- **Commands:** `write_file` to create `docs/PROMPTS.md`
- **Result:** This file.

---

## 18. H2 console page is empty

> http://127.0.0.1:8080/h2-console/login.do?jsessionid=f23840e13fb6c6a3714e3af406ee9dde  why this is empty

- **Time:** 2026-12-17 13:38
- **Commands:** `Invoke-WebRequest` on the login URL and on each frame page (`header.jsp`, `tables.do`, `query.jsp`) for both servers; read `SecurityConfig.java`; edited it; restarted `backend/`; reran `api-tests.ps1` and `mvn test`
- **Cause:** The H2 console is built from HTML frames. `backend/` sends `X-Frame-Options: DENY` (the Spring Security default), so the browser refuses to show the frames and the page is blank. The simplified app on port 8081 sends no such header, so its console works. The server itself was fine, which is why my earlier checks all returned 200.
- **Fix:** [`SecurityConfig.java`](../backend/src/main/java/com/ebookstore/config/SecurityConfig.java) now sets `frameOptions(sameOrigin)`. The header is `SAMEORIGIN` on all three frame pages, and `SELECT COUNT(*) FROM BOOKS` returns 10.
- **Checked after the change:** 40 of 40 API tests and 7 of 7 unit tests still pass.
- **Not checked:** I cannot see a browser from here. The fix is confirmed from the response headers, not from a screenshot. Entries 15 and 16 ("refused to connect") may have a different cause, since a blank page and a refused connection are different errors.
- **Correction to my earlier answer:** I called the process on port 8080 "Bob-managed". I had started it myself.

---

## 19. Organize the repository

> ensure the GitHub repository is well-organized, and include a professional README file. can you remove unnecessary files from git hub and have only whats needed

- **Time:** 2026-12-17, before 14:33
- **Commands:** `git ls-files`, `git grep`, byte comparison of `frontend/` with `backend/src/main/resources/static/`, diff of `database/` with the backend SQL, link checker
- **Audit result (121 tracked files):** no build output, logs, IDE files or env files are tracked. One real duplicate: `frontend/` is a copy of the backend's `static/` folder (4 of 5 files identical, `js/api.js` differs only in the API base URL). `database/` differs from the backend SQL and is used by [`STEP_BY_STEP_GUIDE.md`](STEP_BY_STEP_GUIDE.md) for PostgreSQL setup. Untracked and not mine: `docs/E-Bookstore_Project_Summary.pptx` and its `~$` lock file.
- **Asked you:** whether to remove `frontend/`. The question was cancelled and you asked me to continue.

## 20. Decision on `frontend/`

> Keep `frontend/` as a standalone copy, and explain it clearly in the README.

- **Time:** 2026-12-17 14:33
- **Commands:** `apply_diff` and `write_file` on `.gitignore`, `README.md`, `docs/`, `simple-bookstore/README.md`; `git grep` to check each best-practice claim; link checker
- **Result:**
  - `frontend/` and `database/` kept. The README explains `frontend/` in "Stand-alone front end" and in the layout tree.
  - `.gitignore` now also ignores `~$*`, `*.tmp`, `*.log`, `.env`, `.env.*` and `docs/*.pptx`.
  - [`README.md`](../README.md) rewritten as a front page with a contents list, a two-apps table, quick start, test evidence, traceability, layout and a documentation index.
  - Long sections moved to [`BEST_PRACTICES.md`](BEST_PRACTICES.md) and [`DEVELOPMENT_LOG.md`](DEVELOPMENT_LOG.md).
  - Added [`simple-bookstore/README.md`](../simple-bookstore/README.md).
  - Fixed 6 broken links in [`STEP_BY_STEP_GUIDE.md`](STEP_BY_STEP_GUIDE.md). The link checker now reports 137 links and 0 problems.
  - Removed the hostname from entry 16.
- **Corrections to claims in the old README "Best Practices" section.** It had been written mostly from the simple app. In the new [`BEST_PRACTICES.md`](BEST_PRACTICES.md) each practice says which app it applies to. Examples: `record` DTOs, `@Transactional(readOnly = true)` and `CHECK` rules exist only in the simple app; `FetchType.LAZY`, `BCrypt`, JWT, `@Tag` and `ddl-auto=none` only in the full app. One correction went the other way: my audit notes said `GiftPointsService.POINTS_RATE` did not exist, but it does (`GiftPointsService.java` line 24), so that old README claim was right and is kept. The old "about 20 endpoints" is now 22.
- **Not done or still open:** `docs/E-Bookstore_Project_Summary.pptx` is ignored, not committed. `frontend/` and `backend/.../static/` must be kept in step by hand.

---

## State at the end of entry 20

| Item | State |
|------|-------|
| Last pushed commit | `3b1d685` on `main` |
| Not yet committed | Cleanup changes (listed in entry 20), `docs/PROMPTS.md`, `SecurityConfig.java` (frame fix) |
| Tests | `backend/`: 7 unit and 40 API tests pass. `simple-bookstore/`: 81 checks pass. |
| Known open issues in `backend/` | No login enforced on cart, address, order and gift-point endpoints. `X-User-Id` header accepted. Hardcoded JWT secret. See [`BEST_PRACTICES.md`](BEST_PRACTICES.md#known-gaps). |
| Servers | Running on ports 8080 (`backend/`) and 8081 (`simple-bookstore/`) |

---

## Template for new entries

```markdown
## N. Short title

> the prompt, copied exactly as typed

- **Time:** YYYY-MM-DD HH:MM
- **Commands:** the main tools and commands run
- **Result:** what changed, which files, which numbers
- **Not done or still open:** anything left unfinished or unverified
```
