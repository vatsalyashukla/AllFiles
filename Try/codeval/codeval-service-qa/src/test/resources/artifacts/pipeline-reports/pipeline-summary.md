## BDD Pipeline Summary

| Field | Value |
|-------|-------|
| Module | codeval-service-qa |
| Jira Project Key | EPMICMPCOD |
| Epics Confirmed | 2 |
| User Stories Pulled | 5 — EPMICMPCOD-267, EPMICMPCOD-268, EPMICMPCOD-269, EPMICMPCOD-276, EPMICMPCOD-277 |
| Subtasks Generated | 28 |
| Feature Files Created | 3 (2 epic + 1 integration) |
| Integration Feature | Yes — 1 epic pair covered (4 cross-epic scenarios) |
| Epic Runners Created | 2 |
| Suite Runners | 5 (fixed) |
| TestNG Suite Files | 6 (fixed) |
| Execution Date | 2026-05-11T00:00:00Z |
| Status | SUCCESS |

### Story Classification
| Story ID | Title | Classification |
|----------|-------|---------------|
| EPMICMPCOD-269 | Issue JWT Tokens for EPAM Accounts | API |
| EPMICMPCOD-267 | Password Recovery and User Context Retrieval | API |
| EPMICMPCOD-268 | Enforce Route-Level Role Authorization | API |
| EPMICMPCOD-276 | Serve User Dashboard Assessment Summaries | API |
| EPMICMPCOD-277 | Return Profile and Authorized Assessment Details | API |

### Scenario Distribution
| Tag | Count |
|-----|-------|
| @smoke | 9 |
| @sanity | 16 |
| @regression | 28 |
| @integration | 4 |
| **Total** | **53** |

### AC/BR Coverage
| Story | ACs | BRs | Status |
|-------|-----|-----|--------|
| EPMICMPCOD-269 | 3/3 ✔ | 2/2 ✔ | Full |
| EPMICMPCOD-267 | 3/3 ✔ | 1/1 ✔ | Full |
| EPMICMPCOD-268 | 3/3 ✔ | 2/2 ✔ | Full |
| EPMICMPCOD-276 | 3/3 ✔ | 2/2 ✔ | Full |
| EPMICMPCOD-277 | 3/3 ✔ | 2/2 ✔ | Full |

### Artifacts
| Type | Path |
|------|------|
| User Stories | `artifacts/authentication-and-access-control/EPMICMPCOD-{267,268,269}/` |
| User Stories | `artifacts/user-assessment-delivery-and-results/EPMICMPCOD-{276,277}/` |
| Subtasks | `artifacts/<epic-name>/<story-id>/subtasks/` |
| Feature Files | `features/api/authentication-and-access-control/authentication-and-access-control.feature` |
| Feature Files | `features/api/user-assessment-delivery-and-results/user-assessment-delivery-and-results.feature` |
| Integration | `features/integration/integration_flows.feature` |
| Step Definitions | `src/test/java/com/epam/codevalservices/stepdefs/api/CommonApiSteps.java` |
| API Clients | `src/test/java/com/epam/codevalservices/api/clients/` (5 clients) |
| API Models | `src/test/java/com/epam/codevalservices/api/models/` (4 models) |
| Exceptions | `src/test/java/com/epam/codevalservices/exceptions/` (5 classes) |
| Runners | `src/test/java/com/epam/codevalservices/runner/` (7 runners) |
| Suite XMLs | `testng.xml`, `smoke-testng.xml`, `sanity-testng.xml`, `regression-testng.xml`, `integration-testng.xml`, `retest-testng.xml` |
| README | `codeval-service-qa/README.md` |

### Generated Files Inventory

#### Java (26 files)
| Package | File | Purpose |
|---------|------|---------|
| api.clients | AuthApiClient.java | Login, forgot/reset password, user context |
| api.clients | DashboardApiClient.java | Dashboard endpoint |
| api.clients | ProfileApiClient.java | Profile endpoint |
| api.clients | AssessmentApiClient.java | Assessment detail endpoint |
| api.clients | QuestionApiClient.java | Admin question/assessment endpoints |
| api.models | LoginRequest.java | Login request POJO |
| api.models | LoginResponse.java | Login response POJO |
| api.models | ForgotPasswordRequest.java | Forgot password request POJO |
| api.models | ResetPasswordRequest.java | Reset password request POJO |
| exceptions | ApiClientException.java | HTTP call failures |
| exceptions | ApiResponseValidationException.java | Response validation failures |
| exceptions | ConfigurationException.java | Missing config property |
| exceptions | ConfigFileNotFoundException.java | Config file not found |
| exceptions | ReportInitializationException.java | ExtentSparkReporter init failure |
| hooks | Hooks.java | Cucumber lifecycle + Extent integration |
| reporting | ReportManager.java | ExtentSparkReporter singleton |
| runner | AuthenticationAndAccessControlTestRunner.java | Epic runner |
| runner | UserAssessmentDeliveryAndResultsTestRunner.java | Epic runner |
| runner | SmokeTestRunner.java | Suite runner |
| runner | SanityTestRunner.java | Suite runner |
| runner | RegressionTestRunner.java | Suite runner |
| runner | IntegrationTestRunner.java | Suite runner |
| runner | RetestRunner.java | Suite runner |
| stepdefs.api | CommonApiSteps.java | Consolidated step definitions |
| utils | ConfigReader.java | Configuration loader |
| utils | ScenarioContext.java | Thread-safe scenario state |

#### Empty Folders (preserved)
| Folder | Status |
|--------|--------|
| base/ | Empty (.gitkeep) — reserved |
| driver/ | Empty (.gitkeep) — no UI stories |
| pages/ | Empty (.gitkeep) — no UI stories |
| stepdefs/ui/ | Empty (.gitkeep) — no UI stories |
| features/ui/ | Empty (.gitkeep) — no UI stories |
| features/mixed/ | Empty (.gitkeep) — no mixed stories |

### Jenkins Quick Reference
| Trigger | Command |
|---------|---------|
| Feature merged to `develop` | `mvn test -Dsurefire.suiteXmlFiles=smoke-testng.xml -Dheadless=true` |
| Smoke PASSES → Stage 2a | `mvn test -Dsurefire.suiteXmlFiles=sanity-testng.xml -Dheadless=true` |
| Sanity PASSES → Stage 2b | `mvn test -Dsurefire.suiteXmlFiles=regression-testng.xml -Dheadless=true` |
| Bug fix on `develop` | `mvn test -Dcucumber.filter.tags="@retest" -Dheadless=true` |
| ≥ 2 epics integrated | `mvn test -Dsurefire.suiteXmlFiles=integration-testng.xml -Dheadless=true` |
| Full suite (all stages) | `mvn test -Dsurefire.suiteXmlFiles=testng.xml -Dheadless=true` |
| Nightly / release branch | `mvn test -Dsurefire.suiteXmlFiles=testng.xml -Dheadless=true` |
| Post QA deploy | `mvn test -Dsurefire.suiteXmlFiles=sanity-testng.xml -Dheadless=true` |
| Specific epic all scenarios | `mvn test -Dcucumber.filter.tags="@AuthenticationAndAccessControl" -Dheadless=true` |
| Specific epic smoke only | `mvn test -Dcucumber.filter.tags="@AuthenticationAndAccessControl and @smoke" -Dheadless=true` |
| Specific epic regression only | `mvn test -Dcucumber.filter.tags="@AuthenticationAndAccessControl and @regression" -Dheadless=true` |

### Compilation Status
- **Maven test-compile**: ✅ SUCCESS (zero errors)
- **Java version**: 21
- **All 26 Java files compile cleanly**

