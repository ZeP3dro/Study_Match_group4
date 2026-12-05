# Performance Report — Apache JMeter

Sprint 3, section 8 of the brief. Test plan: [tests/StudyMatch.jmx](tests/StudyMatch.jmx). Raw summary of the runs: [tests/evidence/jmeter-results.txt](tests/evidence/jmeter-results.txt).

The results below were measured on 1 December 2026 with the packaged backend (`studymatch-backend-1.0.0.jar`) and **MySQL 8.0 in Docker**, the configuration of the README. Section 4 also shows the same experiments with the H2 in-memory database of the tests, to see how much of the time is the database.

## 1. Operation tested

**`GET /api/grouping-contexts/{id}/groups`** — the teacher opens the generated groups of a context.

Why this operation:

- It is the result of the main feature of Sprint 3 (automatic group formation), and it is the request made every time the teacher opens, reviews or publishes the groups.
- It is the heaviest read of the new feature: for one context it loads every group, every member and every student (23 students in the demo dataset), and calculates the class average, the average of each group and the explanation.
- It is a read, so it can be repeated many times with the same result. Group generation itself changes data and needs a confirmation to run twice on the same context, so it is a worse candidate for a repeated load test.

The sign-in of each virtual user is measured separately (label "Sign in as teacher") and is not the operation under test. It is slow on purpose: passwords are hashed with BCrypt (strength 12).

## 2. Test plan

| Element | What it does |
|---|---|
| HTTP Request Defaults | `localhost:8080`, can be changed with `-Jhost` and `-Jport`. |
| HTTP Cookie Manager | Keeps the session cookie of each virtual user. |
| Setup thread group (1 user, not measured) | Signs in as the default teacher (23456), creates a grouping context for "Engenharia de Software" (EI202) and generates its groups. The context id is shared with the other thread group. |
| Thread group "Teachers opening the generated groups" | Each virtual user signs in once (CSRF token + login) and then repeats `GET …/groups`. |
| Assertions | Status 200 and the answer contains groups. A failed assertion counts as an error. |
| Aggregate Report | Average, median, 95% line, throughput and error %. |

## 3. Experiments

| | Baseline | Load |
|---|---|---|
| Virtual users | 1 | 50 |
| Ramp-up | 1 s | 5 s |
| Iterations per user | 100 | 200 |
| Requests of the operation | 100 | 10 000 |
| Users active at the same time (average during the test) | 1 | 47 |
| Command | `jmeter -n -t docs/tests/StudyMatch.jmx -Jusers=1 -Jrampup=1 -Jloops=100 -l baseline.jtl` | `jmeter -n -t docs/tests/StudyMatch.jmx -Jusers=50 -Jrampup=5 -Jloops=200 -l load.jtl` |

In the JMeter window the same values are in Test Plan → User Defined Variables (`USERS`, `RAMP_UP`, `LOOPS`).

The backend was restarted before each experiment, so both started in the same conditions. Each experiment was run once.

A first load attempt with 50 users, 10 s of ramp-up and only 20 iterations was discarded: each user finished its 20 requests in about 0.3 s, before the next users had started, so there were never more than 2 or 3 users at the same time. It was not a load test. The lesson is that the iterations must be enough for the users to overlap.

Environment: AMD Ryzen 5 5600G, 16 GB of memory, Windows 11, Java 21.0.7, backend 1.0.0 with the demo dataset (23 students in the context), MySQL 8.0 in a Docker container (Docker 29 inside WSL 2, port 3308), Apache JMeter 5.6.3 in non-GUI mode. JMeter, the backend and the database ran on the same machine, so they shared the processor.

## 4. Results

Row **"Get generated groups"**, with MySQL.

| Metric | Baseline (1 user) | Load (50 users) | Change |
|---|---|---|---|
| Samples | 100 | 10 000 | |
| Average response time | 35.4 ms | 202.2 ms | × 5.7 |
| Median response time | 34 ms | 184 ms | × 5.4 |
| p95 response time | 47 ms | 383 ms | × 8.1 |
| Maximum response time | 50 ms | 820 ms | × 16.4 |
| Throughput | 27.7 requests/s | 218.5 requests/s | × 7.9 |
| Error rate | 0 % | 0 % | no change |

Sign-in (row "Sign in as teacher"), for reference: 269 ms in the baseline; average 1332 ms and p95 1954 ms under load. Generating the groups of the 23 students (setup step, one request): 266 ms.

The same experiments with the H2 in-memory database, for comparison:

| Metric | H2 baseline | H2 load | MySQL baseline | MySQL load |
|---|---|---|---|---|
| Average | 20.4 ms | 81.4 ms | 35.4 ms | 202.2 ms |
| Median | 20 ms | 77 ms | 34 ms | 184 ms |
| p95 | 26 ms | 151 ms | 47 ms | 383 ms |
| Throughput | 47.3 /s | 498.8 /s | 27.7 /s | 218.5 /s |
| Error rate | 0 % | 0 % | 0 % | 0 % |

## 5. Interpretation

**What changed between the baseline and the load test.** With 50 users the server answered about 8 times more requests per second (28 → 219), but each request took almost 6 times longer (35 ms → 202 ms on average).

**The server reached its limit.** If the server had capacity to spare, 50 users would give close to 50 times the baseline throughput with the same response time. It gave 7.9 times. The other requests were waiting: the response time grew because requests queue for a database connection and for the processor, not because one request does more work. About 220 requests per second is the capacity of this operation on this machine, with JMeter and MySQL running on the same processor.

**The database is the main cost.** The only difference between the H2 and the MySQL runs is the database, and the capacity fell from about 500 to about 220 requests per second. With H2 the queries run inside the same process; with MySQL each query is a round trip to another process. One request runs several queries (the context, its groups, the members of each group, and the account of the user in `CurrentUserService.isSessionValid`), and the connection pool has 10 connections for 50 users, so under load the requests wait for a free connection.

**The response times stay regular, with a longer tail than in the baseline.** The median (184 ms) is close to the average (202 ms), so the average is not pulled by a few very slow requests. The p95 (383 ms) is about twice the median and the slowest request took 820 ms: there is a queue, but no request got stuck or timed out.

**There were no errors.** All 10 000 requests answered 200 with the groups. Under load the application got slower but stayed correct, which is the behaviour we want.

**The baseline includes the warm-up of the Java virtual machine.** It is the first thing that runs after a restart, so the first requests are slower than the later ones (minimum 27 ms, and 18 ms under load once the server was warm).

**Sign-in is the slowest step, on purpose.** BCrypt takes about 270 ms of processor for each password. When 50 users sign in within 5 seconds they compete for the processor and the average goes to 1.3 s. This is the price of storing passwords safely, and each user pays it once per session.

**Is it acceptable?** Yes. A class has one teacher and a few dozen students. 50 users repeating the request without pause is far more than the real use, and even then 95 % of the requests were answered in less than 0.4 s.

## 6. Conclusions and follow-up

- The operation is fast enough for the expected use and stays correct under a load much higher than expected. No change was made because of these results.
- The limit comes from the database access, not from the matching logic: the averages and the explanation are calculated in memory with 23 numbers.
- If the response time has to improve, the first things to try are loading the groups and their members with a single query, and checking the session without reading the account on every request. Run both experiments again after any such change and add a "before / after" table here.
