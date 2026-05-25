# Test Execution Report — EPMICMPCOD-276

## Metadata
| Field | Value |
|-------|-------|
| **Story** | EPMICMPCOD-276 — Serve User Dashboard Assessment Summaries |
| **Endpoint** | `GET /api/v1/dashboard` |
| **Execution Date** | 2026-05-14T13:28:16+05:30 |
| **Environment** | `http://localhost:8080` |
| **Total Scenarios** | 7 |
| **Pass** | 7 |
| **Fail** | 0 |
| **Skipped** | 0 |
| **Build** | SUCCESS (4.5s) |

---

## ⚠️ IMPORTANT — Test Confidence Classification

Not all 7 passing scenarios carry equal weight. The dashboard currently returns `{"assessments": []}` for all users (no assessment assignments seeded in the DB). This means **some assertions validate real backend behavior** while **others pass vacuously** because they iterate over zero elements.

---

## ✅ GENUINELY CONFIRMED (3 scenarios — high confidence)

These tests made real round-trip API calls and validated actual backend responses with non-trivial assertions.

### TC-276-003 — Missing Authorization → 401 (AC-3)
| Aspect | Detail |
|--------|--------|
| **Tag** | `@smoke` |
| **What was sent** | `GET /api/v1/dashboard` with NO Authorization header |
| **Backend response** | `HTTP/1.1 401`, `Content-Length: 0` |
| **Assertion** | Status code = 401 ✅; No assessment data in body ✅ |
| **Confidence** | **HIGH** — Backend actively rejected the request before resolving data |
| **AC/BR** | AC-3 confirmed: missing token → rejected before data resolution |

### TC-276-004 — Expired JWT → 401 (AC-3)
| Aspect | Detail |
|--------|--------|
| **Tag** | `@sanity` |
| **What was sent** | `GET /api/v1/dashboard` with expired JWT (`exp: 1600000000`, year 2020) |
| **Backend response** | `HTTP/1.1 401`, `Content-Length: 0` |
| **Assertion** | Status code = 401 ✅; No assessment data in body ✅ |
| **Confidence** | **HIGH** — Backend validated JWT expiry and rejected the request |
| **AC/BR** | AC-3 confirmed: invalid (expired) token → rejected before data resolution |

### TC-276-007 — Profile endpoint regression
| Aspect | Detail |
|--------|--------|
| **Tag** | `@regression` |
| **What was sent** | `GET /api/v1/profile` with valid JWT |
| **Backend response** | `HTTP/1.1 200`, body: `{"id":1, "email":"testuser@epam.com", "role":"USER"}` |
| **Assertion** | Status 200 ✅; `id` non-null ✅; `email` non-null ✅; `role` non-null ✅ |
| **Confidence** | **HIGH** — Backend returned real, non-empty user data; all 3 fields validated |
| **AC/BR** | Regression confirmed: profile endpoint returns correct data from JWT identity |

---

## ⚠️ PARTIALLY CONFIRMED (1 scenario — medium confidence)

### TC-276-001 — Dashboard returns 200 with assessments structure (AC-1 partial)
| Aspect | Detail |
|--------|--------|
| **Tag** | `@smoke` |
| **What was sent** | `GET /api/v1/dashboard` with valid JWT |
| **Backend response** | `HTTP/1.1 200`, body: `{"assessments": []}`, `Content-Type: application/json` |
| **What IS confirmed** | Endpoint exists ✅; Returns 200 for valid JWT ✅; Response is JSON ✅; `assessments` key present ✅; Response schema structurally correct ✅ |
| **What is NOT confirmed** | Whether user's actual assigned assessments appear (array is empty); Whether `attemptCount` field exists per entry (0 entries → 0 checks) |
| **Confidence** | **MEDIUM** — Endpoint structure confirmed; data content unverifiable without seeded data |

---

## ❌ VACUOUSLY PASSING (3 scenarios — low confidence)

These scenarios pass only because `{"assessments": []}` trivially satisfies all assertions. They would pass against a broken backend too.

### TC-276-002 — canStart/canResume/canReview (AC-2)
| Aspect | Detail |
|--------|--------|
| **Tag** | `@sanity` |
| **Why vacuous** | Assertion iterates `for(i=0; i < assessments.size(); i++)` — size is 0, loop never executes, zero assertions run |
| **What WOULD need to happen** | Seed 3 assessments: one not-started, one in-progress, one completed. Then verify canStart/canResume/canReview booleans. |
| **AC/BR** | AC-2 **NOT confirmed** |

### TC-276-005 — Cross-user isolation (BR-1)
| Aspect | Detail |
|--------|--------|
| **Tag** | `@regression` |
| **Why vacuous** | Checks `body.contains("userId":"UserB")` on `{"assessments": []}`. Empty body trivially passes. |
| **What WOULD need to happen** | Seed different assessments for UserA and UserB. Hit dashboard with UserA JWT. Verify UserA's data present AND UserB's data absent. |
| **AC/BR** | BR-1 **NOT confirmed** |

### TC-276-006 — Admin field exclusion (BR-2)
| Aspect | Detail |
|--------|--------|
| **Tag** | `@regression` |
| **Why vacuous** | Checks `body.contains("questionAuthor")` etc. on `{"assessments": []}`. No objects = no fields = trivial pass. |
| **What WOULD need to happen** | Seed assessments that have admin fields in the DB. Hit dashboard. Verify those fields are stripped from the API response. |
| **AC/BR** | BR-2 **NOT confirmed** |

---

## Summary — What is genuinely confirmed for EPMICMPCOD-276

| AC / BR | Status | Evidence |
|---------|--------|----------|
| **AC-1** (user-scoped data) | ⚠️ PARTIAL | Endpoint returns 200 + correct JSON structure. Cannot confirm actual data scoping (no seeded data). |
| **AC-2** (canStart/canResume/canReview) | ❌ NOT TESTED | Zero assessment entries → zero assertions executed |
| **AC-3** (missing/invalid token → 401) | ✅ **CONFIRMED** | Missing auth → 401 ✅; Expired JWT → 401 ✅ |
| **BR-1** (user-scoped identity) | ❌ NOT TESTED | Both users have empty dashboards |
| **BR-2** (no admin fields) | ❌ NOT TESTED | Empty response trivially has no fields |

### Backend bugs found: **NONE** (for what was testable)
### Backend bugs possible but untestable: **UNKNOWN** (AC-1 data, AC-2 state, BR-1 isolation, BR-2 field exclusion — blocked by missing test data)

---

## Prerequisite for Full Coverage

To confirm AC-1, AC-2, BR-1, BR-2, seed the test database:

```sql
-- Seed assessments and assignments for testuser@epam.com
INSERT INTO assessments (id, title, difficulty, template, duration_minutes, max_attempts, passing_percentage)
VALUES 
  ('qa-seed-001', 'QA Seed - Not Started', 'BEGINNER', 'TIMED_INTERVIEW', 60, 3, 70.0),
  ('qa-seed-002', 'QA Seed - In Progress', 'INTERMEDIATE', 'MCQ', 45, 2, 60.0),
  ('qa-seed-003', 'QA Seed - Completed', 'ADVANCED', 'CODING', 90, 1, 80.0);

INSERT INTO assessment_assignments (user_id, assessment_id, status, assigned_at, due_at)
  SELECT u.id, 'qa-seed-001', 'ASSIGNED', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)
  FROM users u WHERE u.email = 'testuser@epam.com';

-- Seed a separate assessment for usera@epam.com only (for isolation test)
INSERT INTO assessment_assignments (user_id, assessment_id, status, assigned_at, due_at)
  SELECT u.id, 'qa-seed-002', 'ASSIGNED', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)
  FROM users u WHERE u.email = 'usera@epam.com';
```

After seeding, re-run to get full AC/BR coverage.

