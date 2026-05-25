# CodEval Service — High-Level Architecture Design (v2.0)

**Major Changes from v1.0:**
- ✅ **CodevalService Only** — Single monolithic service (no individual microservices)
- ✅ **External Microservices** — QuestionGenerationService & ExecutionEngineService only
- ✅ **Feign Client** — Uses Spring Cloud OpenFeign for inter-service REST calls
- ✅ **No Audit Logs** — Removed completely (CloudWatch logs instead)
- ✅ **No Elasticsearch** —CloudWatch for logs & Prometheus for metrics
- ✅ **JWT RSA** — Replaces HS256 with RSA public/private key signing

---

## 1. System Overview

**CodEval Service** is the core monolithic application for assessment and code evaluation. It serves two primary user types:
- **Admins**: Manage users, questions, assessments, statistics
- **Users**: Take assessments, write code, submit for execution, track performance

### Core Objectives
- **Scalability**: Handle concurrent assessments via horizontal scaling (multiple instances)
- **Reliability**: Persistent session tracking, auto-submit on timer expiry
- **Security**: JWT authentication with RSA-256 signing, RBAC, EPAM domain restrictions
- **Performance**: API response times < 500ms (p99)
- **Availability**: 99.5% uptime SLA

---

## 2. High-Level Architecture (3-Service Pattern)

### Architecture Overview

```
┌──────────────────────────────────────────────────────────────────┐
│                         CLIENT TIER                              │
│                    (Web/Desktop Application)                     │
└────────────────────────────┬─────────────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────────────┐
│            LOAD BALANCER / API GATEWAY                           │
│        (Route 53, Rate Limiting, SSL/TLS Termination)           │
└────────────┬─────────────────────┬──────────────────────┬────────┘
             │                     │                      │
      ┌──────▼──────┐      ┌──────▼──────┐      ┌───────▼──────┐
      │  CODEVAL     │      │  QUESTION   │      │  EXECUTION   │
      │  SERVICE     │      │  GEN        │      │  ENGINE      │
      │  (Monolithic)│      │  SERVICE    │      │  SERVICE     │
      │              │      │ (Microserv) │      │ (Microserv)  │
      │ Spring Boot  │      │             │      │  (Docker)    │
      │ 3.3.4        │      │ Spring Boot │      │   Executor   │
      │              │      │ 3.3.4       │      │              │
      └──────┬───────┘      └──────┬──────┘      └───────┬──────┘
             │                     │                     │
      ┌──────▼──────┐      ┌──────▼──────┐      ┌───────▼──────┐
      │   MySQL DB  │      │   MySQL DB  │      │   MySQL DB   │
      │ (CodeEval)  │      │  (Questions)│      │ (Execution)  │
      └─────────────┘      └─────────────┘      └──────────────┘
             │
      ┌──────▼──────┐
      │  Redis      │
      │  (Sessions) │
      └─────────────┘
```

### Key Characteristics

| Aspect | Details |
|--------|---------|
| **Primary Service** | CodevalService - single Spring Boot JAR (monolithic) |
| **External Services** | QuestionGenerationService, ExecutionEngineService (independent microservices) |
| **Communication** | REST over HTTP with Spring Cloud OpenFeign (declarative client) |
| **Database Strategy** | Separate MySQL DB per service; eventual consistency |
| **Session Management** | Redis shared across all CodevalService instances |
| **Authentication** | JWT signed with RSA-256 private key; verified with public key |
| **Scaling** | CodevalService: horizontal (load balancer); ExternalServices: independent |
| **Deployment** | Separate Docker containers + Kubernetes orchestration |
| **Logging** | CloudWatch Logs; no Elasticsearch or audit logs |
| **Metrics** | Prometheus; CloudWatch; no Elasticsearch analytics |

---

## 3. Service Architecture

### 3.1 CodevalService (Monolithic)

**Responsibility**: Core assessment platform operations
- User authentication (JWT-RSA)
- Admin operations (users, groups, assessments)
- Question CRUD (calls QuestionGenerationService for AI generation)
- Assessment lifecycle & timer management
- Submission tracking (calls ExecutionEngineService for execution)
- User dashboard & notifications
- Statistics & reporting

**Technology Stack**:
- Spring Boot 3.3.4
- Spring Data JPA
- Spring Security with JWT (RSA)
- Spring Cloud OpenFeign for external service calls
- Redis for sessions & caching
- MySQL 8.0+ database
- Maven build system

**Modules** (all within single Spring context):
```
codeval-service/
├── auth/          → JWT-RSA generation, RBAC, login/signup
├── admin/         → User/group/assessment management
├── question/      → Question CRUD (calls QuestionGenService for AI)
├── assessment/    → Assessment lifecycle, timers, invitations
├── submission/    → Code submission tracking (calls ExecutionEngine)
├── user/          → Dashboard, profile, history
├── notification/  → Email sending, notifications
└── statistics/    → Analytics, reporting
```

**Scaling Strategy**:
- Multiple instances behind load balancer
- Shared Redis for session state (no instance affinity needed)
- Shared MySQL database
- Stateless design (except session in Redis)

---

### 3.2 QuestionGenerationService (Microservice)

**Responsibility**: AI-powered question generation
- Generates coding questions using LLM APIs (OpenAI, Claude, Gemini)
- Caches generated questions
- Stores questions in own MySQL database
- Exposes REST API for CodevalService

**Technology Stack**:
- Spring Boot 3.3.4
- Spring Data JPA
- External LLM APIs (OpenAI/Claude/Gemini)
- Redis for caching (shared or local)
- MySQL 8.0+ database
- Maven

**Key Endpoints**:
- `POST /api/v1/questions/generate` → Generate questions (async)
- `GET /api/v1/questions/{jobId}` → Check generation status
- `GET /api/v1/questions/{questionId}` → Retrieve generated question

**Scaling Strategy**:
- Independent horizontal scaling
- Async job processing (queue-based)
- LLM API rate limiting handled internally

---

### 3.3 ExecutionEngineService (Microservice)

**Responsibility**: Sandboxed code execution
- Runs code in isolated Docker containers
- Validates against test cases
- Computes execution metrics (time, memory)
- Calculates score based on test results
- Returns execution result to CodevalService

**Technology Stack**:
- Spring Boot 3.3.4
- Docker API access
- Kubernetes for orchestration (optional)
- Code interpreters (Java, Python, etc.)
- MySQL 8.0+ for storing execution history
- Maven

**Key Endpoints**:
- `POST /api/v1/execute` → Submit code for execution
- `GET /api/v1/execute/{executionId}` → Get execution result
- `GET /api/v1/execute/{executionId}/status` → Get execution status

**Execution Flow**:
1. CodevalService calls ExecutionEngineService with code + question + language
2. Service creates isolated Docker container
3. Runs code with resource limits (CPU, memory, timeout)
4. Validates output against test cases
5. Returns score + metrics
6. Docker container destroyed

**Scaling Strategy**:
- Worker pool pattern (multiple executor instances)
- Kubernetes auto-scaling based on pending jobs
- Independent from CodevalService scaling

---

## 4. Detailed Request Flows

### 4.1 User Login (CodevalService)

```
1. Client
   └─> POST /api/v1/auth/login (email, password)

2. Load Balancer
   └─> Routes to CodevalService instance

3. AuthService (CodevalService)
   ├─> Validate email (EPAM domain)
   ├─> Query UserRepository (MySQL)
   ├─> Verify password (bcrypt)
   ├─> Generate JWT token (RSA private key)
   ├─> Store session in Redis
   └─> Return token + metadata

4. Client
   └─< JWT token (RSA signed), refreshToken, expiresIn=3600
```

**JWT Payload (RSA)**:
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "user@epam.com",
  "role": "USER",
  "permissions": ["VIEW_ASSESSMENTS", "SUBMIT_CODE"],
  "iat": 1705760400,
  "exp": 1705764000,
  "iss": "codeval-service"
}
```

---

### 4.2 Create Assessment (CodevalService)

```
1. Admin Client
   └─> POST /api/v1/assessments (with JWT-RSA token)

2. AssessmentService
   ├─> Query QuestionRepository (MySQL)
   └─> Create Assessment entity

3. Database
   └─> Insert to assessments table (MySQL)

4. Response
   └─< AssessmentId, questions count, timer duration
```

---

### 4.3 Submit Code (CodevalService → ExecutionEngineService)

```
1. User Client
   └─> POST /api/v1/editor/submit (assessmentId, code, language)

2. CodevalService (SubmissionService)
   ├─> Check timer status (Redis)
   ├─> Query assessment (MySQL)
   ├─> Call ExecutionEngineService REST API
   │
4. ExecutionEngineService
   ├─> Create Docker container
   ├─> Run code (30s timeout, 512MB memory limit)
   ├─> Validate against test cases
   ├─> Calculate score
   ├─> Store execution record (MySQL)
   └─> Return ExecutionResult

5. CodevalService (SubmissionService)
   ├─> Receive execution result
   ├─> Save to SubmissionRepository (MySQL)
   ├─> Update assessment session (Redis)
   └─> Async: Queue email notification

6. Client
   └─< Score, test results, execution metrics
```

---

### 4.4 Generate Questions via AI (CodevalService → QuestionGenerationService)

```
1. Admin Client
   └─> POST /api/v1/questions/generate (topic, difficulty, count)

2. CodevalService (QuestionService)
   ├─> Call QuestionGenerationService REST API
   │   └─> POST /api/v1/questions/generate
   │
3. QuestionGenerationService
   ├─> Queue job (async)
   ├─> Return jobId
   │
4. Response (Async)
   └─< jobId, status=PROCESSING

5. User Poll
   └─> GET /api/v1/questions/generate/{jobId}

6. Backend (QuestionGenerationService)
   ├─> Check job status
   ├─> If complete: fetch questions from MySQL
   └─> Return QuestionDTOs

7. CodevalService stores to QuestionRepository (optional caching)
```

---

## 5. Component Design

### 5.1 Auth Module (CodevalService)

**Responsibility**: JWT-RSA authentication, authorization, RBAC

**Key Components**:
- `JwtTokenProvider` — Generates JWT with RSA private key; validates with public key
- `AuthService` — Login, signup, token refresh
- `JwtAuthenticationFilter` — Validates RSA-signed JWT on each request
- `SecurityConfig` — Spring Security configuration
- `CustomUserDetailsService` — Load user roles & permissions

**JWT Generation (RSA)**:
```java
@Component
public class JwtTokenProvider {
  @Value("${jwt.private-key}")  // RSA private key (PEM format)
  private String privateKey;
  
  @Value("${jwt.public-key}")   // RSA public key (PEM format)
  private String publicKey;
  
  public String generateToken(String userId, String role) {
    Key key = getPrivateKey();
    return Jwts.builder()
      .subject(userId)
      .claim("role", role)
      .issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis() + 3600000))
      .signWith(key, SignatureAlgorithm.RS256)
      .compact();
  }
  
  public Claims validateToken(String token) {
    Key key = getPublicKey();
    return Jwts.parserBuilder()
      .setSigningKey(key)
      .build()
      .parseClaimsJws(token)
      .getBody();
  }
}
```

**API Endpoints**:
- `POST /api/v1/auth/login` → Authenticate user
- `POST /api/v1/auth/signup` → Register new user
- `POST /api/v1/auth/refresh` → Refresh JWT token

---

### 5.2 Question Module (CodevalService)

**Responsibility**: Question CRUD + AI generation coordination

**Key Components**:
- `QuestionService` — CRUD operations; calls QuestionGenerationService for AI
- `QuestionRepository` — Spring Data JPA repository
- `QuestionDTO` — Question transfer object
- `Question` (Entity) — JPA entity with MySQL mapping

**Feign Client for QuestionGenerationService**:
```java
@FeignClient(name = "question-gen-service", url = "${feign.client.config.question-gen-service.url}")
public interface QuestionGenerationClient {
  
  @PostMapping("/api/v1/questions/generate")
  QuestionGenResponse generateQuestions(@RequestBody QuestionGenRequest request);
  
  @GetMapping("/api/v1/questions/generate/{jobId}")
  QuestionGenStatus getGenerationStatus(@PathVariable String jobId);
  
  @GetMapping("/api/v1/questions/{questionId}")
  QuestionDTO getQuestion(@PathVariable Long questionId);
}

@Service
public class QuestionService {
  @Autowired
  private QuestionGenerationClient questionGenClient;  // Feign auto-wired
  
  public void generateQuestionsAsync(String topic, String difficulty, int count) {
    try {
      // Synchronous call with Feign (simple)
      QuestionGenRequest request = new QuestionGenRequest(topic, difficulty, count);
      QuestionGenResponse response = questionGenClient.generateQuestions(request);
      
      String jobId = response.getJobId();
      // Poll for completion later...
    } catch (FeignException e) {
      log.error("Failed to call QuestionGenerationService", e);
      // Handle error
    }
  }
}
```

**API Endpoints**:
- `GET /api/v1/questions` → List questions
- `POST /api/v1/questions` → Create question (admin only)
- `PATCH /api/v1/questions/{id}` → Update question
- `DELETE /api/v1/questions/{id}` → Delete question
- `GET /api/v1/questions/generate/{jobId}` → Check generation status

---

### 5.3 Assessment Module (CodevalService)

**Responsibility**: Assessment lifecycle, timer management, session tracking

**Key Components**:
- `AssessmentService` — CRUD, timer, auto-submit logic
- `AssessmentRepository` — Database access
- `Assessment` (Entity) — Assessment definition
- `AssessmentSession` — Current session state (Redis)

**Real-Time Timer (Redis)**:
```java
@Service
public class AssessmentService {
  @Autowired
  private RedisTemplate<String, String> redisTemplate;
  
  public void startAssessment(Long assessmentId, Long userId) {
    Long endTime = System.currentTimeMillis() + (durationMinutes * 60 * 1000);
    
    String sessionKey = "assessment:" + assessmentId + ":user:" + userId;
    redisTemplate.opsForHash().put(sessionKey, "endTime", endTime.toString());
    redisTemplate.opsForHash().put(sessionKey, "status", "IN_PROGRESS");
    
    // Set TTL for auto-cleanup
    redisTemplate.expire(sessionKey, Duration.ofMinutes(durationMinutes + 5));
  }
  
  @Scheduled(fixedRate = 60000)  // Check every minute
  public void processExpiredTimers() {
    // Find all expired assessments in Redis
    // Auto-submit code
    // Notify users
  }
}
```

**API Endpoints**:
- `POST /api/v1/assessments` → Create assessment (admin)
- `GET /api/v1/assessments` → List assessments
- `POST /api/v1/assessments/{id}/start` → Start assessment with token
- `POST /api/v1/assessments/{id}/invite` → Send invitations (admin)
- `GET /api/v1/assessments/{id}/results` → Get results (admin)

---

### 5.4 Submission Module (CodevalService)

**Responsibility**: Track code submissions; orchestrate ExecutionEngineService calls

**Key Components**:
- `SubmissionService` — Call ExecutionEngineService, save results
- `ExecutionEngineClient` — Feign Client for ExecutionEngineService calls
- `SubmissionRepository` — Database access
- `Submission` (Entity) — Submission record

**Feign Client for ExecutionEngineService**:
```java
@FeignClient(name = "execution-engine-service", url = "${feign.client.config.execution-engine-service.url}")
public interface ExecutionEngineClient {
  
  @PostMapping("/api/v1/execute")
  ExecutionResult executeCode(@RequestBody ExecutionRequest request);
  
  @GetMapping("/api/v1/execute/{executionId}")
  ExecutionResult getExecutionResult(@PathVariable String executionId);
  
  @GetMapping("/api/v1/execute/{executionId}/status")
  ExecutionStatus getExecutionStatus(@PathVariable String executionId);
}

@Service
public class SubmissionService {
  @Autowired
  private ExecutionEngineClient executionEngineClient;  // Feign auto-wired
  
  @Autowired
  private SubmissionRepository submissionRepository;
  
  public ExecutionResult submitCode(String code, Long questionId, String language) {
    try {
      ExecutionRequest request = new ExecutionRequest(code, questionId, language);
      
      // Feign call (declarative, simple)
      ExecutionResult result = executionEngineClient.executeCode(request);
      
      // Save submission to MySQL
      Submission submission = new Submission();
      submission.setCode(code);
      submission.setScore(result.getScore());
      submission.setExecutionTime(result.getExecutionTime());
      submissionRepository.save(submission);
      
      return result;
    } catch (FeignException e) {
      log.error("Execution engine service error", e);
      throw new ExecutionEngineException("Failed to execute code", e);
    }
  }
}
```

**API Endpoints**:
- `POST /api/v1/editor/run` → Run code (test only)
- `POST /api/v1/editor/submit` → Submit code for grading
- `GET /api/v1/submissions/{id}` → Get submission result
- `GET /api/v1/submissions` → List user submissions

---

## 6. Database Schema

### CodevalService (MySQL)

**Users Table**:
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  first_name VARCHAR(100),
  last_name VARCHAR(100),
  role ENUM('ADMIN', 'USER') DEFAULT 'USER',
  status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_email (email),
  INDEX idx_role (role),
  INDEX idx_created_at (created_at)
);
```

**Questions Table**:
```sql
CREATE TABLE questions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  description LONGTEXT NOT NULL,
  difficulty ENUM('EASY', 'MEDIUM', 'HARD') DEFAULT 'MEDIUM',
  language VARCHAR(50),
  sample_code LONGTEXT,
  created_by BIGINT NOT NULL,
  status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') DEFAULT 'DRAFT',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_difficulty (difficulty),
  INDEX idx_status (status),
  INDEX idx_created_by (created_by),
  FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
);
```

**Assessments Table**:
```sql
CREATE TABLE assessments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  description LONGTEXT,
  questions_ids VARCHAR(1000),  -- Comma-separated question IDs
  duration_minutes INT DEFAULT 60,
  passing_score INT DEFAULT 70,
  created_by BIGINT NOT NULL,
  status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') DEFAULT 'DRAFT',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_status (status),
  INDEX idx_created_by (created_by),
  FOREIGN KEY (created_by) REFERENCES users(id)
);
```

**Submissions Table**:
```sql
CREATE TABLE submissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  assessment_id BIGINT NOT NULL,
  question_id BIGINT NOT NULL,
  code LONGTEXT NOT NULL,
  score DECIMAL(5, 2),
  execution_time_ms INT,
  memory_used_mb INT,
  status ENUM('PENDING', 'RUNNING', 'COMPLETED', 'FAILED') DEFAULT 'PENDING',
  feedback LONGTEXT,
  submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_assessment_id (assessment_id),
  INDEX idx_status (status),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (assessment_id) REFERENCES assessments(id) ON DELETE CASCADE,
  FOREIGN KEY (question_id) REFERENCES questions(id)
);
```

### QuestionGenerationService (MySQL)

**Generation Jobs Table**:
```sql
CREATE TABLE generation_jobs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  job_id VARCHAR(100) UNIQUE NOT NULL,
  topic VARCHAR(255),
  difficulty ENUM('EASY', 'MEDIUM', 'HARD'),
  count INT,
  status ENUM('QUEUED', 'PROCESSING', 'COMPLETED', 'FAILED') DEFAULT 'QUEUED',
  result_questions_ids VARCHAR(1000),  -- Comma-separated IDs of generated questions
  error_message LONGTEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  completed_at TIMESTAMP,
  INDEX idx_status (status),
  INDEX idx_created_at (created_at)
);
```

**Generated Questions Table**:
```sql
CREATE TABLE generated_questions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  description LONGTEXT NOT NULL,
  difficulty VARCHAR(50),
  language VARCHAR(50),
  sample_code LONGTEXT,
  test_cases JSON,  -- Stored as JSON array
  generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_difficulty (difficulty)
);
```

### ExecutionEngineService (MySQL)

**Execution Records Table**:
```sql
CREATE TABLE execution_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  execution_id VARCHAR(100) UNIQUE NOT NULL,
  question_id BIGINT NOT NULL,
  code LONGTEXT NOT NULL,
  language VARCHAR(50),
  status ENUM('PENDING', 'RUNNING', 'PASSED', 'FAILED', 'TIMEOUT') DEFAULT 'PENDING',
  score DECIMAL(5, 2),
  execution_time_ms INT,
  memory_used_mb INT,
  test_results JSON,  -- Detailed per-test-case results
  error_message LONGTEXT,
  executed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_status (status),
  INDEX idx_executed_at (executed_at)
);
```

---

## 6.1 Feign Client Configuration (CodevalService)

### Maven Dependencies (pom.xml)

Add Spring Cloud OpenFeign to CodevalService `pom.xml`:

```xml
<properties>
    <spring-cloud.version>2023.0.0</spring-cloud.version>
</properties>

<dependencies>
    <!-- Existing dependencies... -->
    
    <!-- Spring Cloud OpenFeign -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-openfeign</artifactId>
    </dependency>

    <!-- Resilience4j for circuit breaker -->
    <dependency>
        <groupId>io.github.resilience4j</groupId>
        <artifactId>resilience4j-spring-boot3</artifactId>
        <version>2.1.0</version>
    </dependency>

    <dependency>
        <groupId>io.github.resilience4j</groupId>
        <artifactId>resilience4j-feign</artifactId>
        <version>2.1.0</version>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### Enable Feign Client (Main Application)

```java
@SpringBootApplication
@EnableFeignClients
@EnableCircuitBreaker
public class CodevalServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(CodevalServiceApplication.class, args);
  }
}
```

### Feign Client Configuration (application.yml)

```yaml
spring:
  cloud:
    openfeign:
      client:
        config:
          default:
            # Global configuration
            connectTimeout: 5000
            readTimeout: 10000
            loggerLevel: FULL
            errorDecoder: com.epam.codevalservice.client.FeignErrorDecoder
            retryer: com.epam.codevalservice.client.CustomRetryer

          question-gen-service:
            # Service-specific config
            url: http://question-gen-service:8082
            connectTimeout: 5000
            readTimeout: 15000

          execution-engine-service:
            # Service-specific config
            url: http://execution-engine-service:8083
            connectTimeout: 5000
            readTimeout: 30000  # Longer for code execution

# Resilience4j Circuit Breaker
resilience4j:
  circuitbreaker:
    instances:
      question-gen-service:
        sliding-window-size: 10
        failure-rate-threshold: 50
        wait-duration-in-open-state: 10000
        permitted-number-of-calls-in-half-open-state: 3
      
      execution-engine-service:
        sliding-window-size: 20
        failure-rate-threshold: 50
        wait-duration-in-open-state: 15000
        permitted-number-of-calls-in-half-open-state: 5

  retry:
    instances:
      question-gen-service:
        max-attempts: 3
        wait-duration: 1000
        retry-exceptions:
          - java.net.SocketTimeoutException
          - java.io.IOException
      
      execution-engine-service:
        max-attempts: 2
        wait-duration: 2000
        retry-exceptions:
          - java.net.SocketTimeoutException
```

### Feign Error Decoder (Custom Exception Handling)

```java
@Component
public class FeignErrorDecoder implements ErrorDecoder {
  private static final Logger log = LoggerFactory.getLogger(FeignErrorDecoder.class);

  @Override
  public Exception decode(String methodKey, Response response) {
    if (response.status() == 404) {
      log.error("Resource not found for method: {}", methodKey);
      return new ResourceNotFoundException("Resource not found: " + methodKey);
    }
    
    if (response.status() == 400) {
      log.error("Bad request for method: {}", methodKey);
      return new BadRequestException("Invalid request parameters");
    }
    
    if (response.status() == 503) {
      log.error("Service unavailable for method: {}", methodKey);
      return new ServiceUnavailableException("Service temporarily unavailable");
    }
    
    if (response.status() >= 500) {
      log.error("Server error ({}) for method: {}", response.status(), methodKey);
      return new InternalServerException("Service error");
    }
    
    return FeignException.errorStatus(methodKey, response);
  }
}
```

### Feign Fallback (Graceful Degradation)

```java
@Component
public class QuestionGenerationClientFallback implements QuestionGenerationClient {
  private static final Logger log = LoggerFactory.getLogger(
    QuestionGenerationClientFallback.class
  );
  
  @Override
  public QuestionGenResponse generateQuestions(QuestionGenRequest request) {
    log.warn("Question generation service unavailable, returning default response");
    return new QuestionGenResponse("fallback-job-id", "FAILED");
  }
  
  @Override
  public QuestionGenStatus getGenerationStatus(String jobId) {
    log.warn("Question generation service unavailable");
    return new QuestionGenStatus("FAILED", null);
  }
  
  @Override
  public QuestionDTO getQuestion(Long questionId) {
    log.warn("Question service unavailable, check cache");
    return null;  // Or return from cache
  }
}

@Component
public class ExecutionEngineClientFallback implements ExecutionEngineClient {
  private static final Logger log = LoggerFactory.getLogger(
    ExecutionEngineClientFallback.class
  );
  
  @Override
  public ExecutionResult executeCode(ExecutionRequest request) {
    log.warn("Execution engine service unavailable");
    ExecutionResult result = new ExecutionResult();
    result.setStatus("SERVICE_UNAVAILABLE");
    result.setScore(0);
    return result;
  }
  
  @Override
  public ExecutionResult getExecutionResult(String executionId) {
    log.warn("Execution engine service unavailable");
    return null;
  }
  
  @Override
  public ExecutionStatus getExecutionStatus(String executionId) {
    log.warn("Execution engine service unavailable");
    return null;
  }
}
```

### Update Feign Client Interfaces with Fallback

```java
@FeignClient(
  name = "question-gen-service",
  url = "${feign.client.config.question-gen-service.url}",
  fallback = QuestionGenerationClientFallback.class
)
public interface QuestionGenerationClient {
  @PostMapping("/api/v1/questions/generate")
  QuestionGenResponse generateQuestions(@RequestBody QuestionGenRequest request);
  
  @GetMapping("/api/v1/questions/generate/{jobId}")
  QuestionGenStatus getGenerationStatus(@PathVariable String jobId);
  
  @GetMapping("/api/v1/questions/{questionId}")
  QuestionDTO getQuestion(@PathVariable Long questionId);
}

@FeignClient(
  name = "execution-engine-service",
  url = "${feign.client.config.execution-engine-service.url}",
  fallback = ExecutionEngineClientFallback.class
)
public interface ExecutionEngineClient {
  @PostMapping("/api/v1/execute")
  ExecutionResult executeCode(@RequestBody ExecutionRequest request);
  
  @GetMapping("/api/v1/execute/{executionId}")
  ExecutionResult getExecutionResult(@PathVariable String executionId);
  
  @GetMapping("/api/v1/execute/{executionId}/status")
  ExecutionStatus getExecutionStatus(@PathVariable String executionId);
}
```

### Custom Retryer

```java
@Component
public class CustomRetryer implements Retryer {
  private static final int MAX_ATTEMPTS = 3;
  private static final long INITIAL_INTERVAL = 1000;
  private int attempt = 1;
  private long sleptForMs = 0;

  public CustomRetryer() {}

  private CustomRetryer(int attempt, long sleptForMs) {
    this.attempt = attempt;
    this.sleptForMs = sleptForMs;
  }

  @Override
  public void continueOrPropagate(RetryableException e) {
    if (attempt++ >= MAX_ATTEMPTS) {
      throw e;
    }
    
    long interval = (long) (INITIAL_INTERVAL * Math.pow(1.5, attempt - 2));
    if (sleptForMs + interval > 10000) {
      throw e;
    }
    
    try {
      Thread.sleep(interval);
    } catch (InterruptedException ignored) {}
    
    sleptForMs += interval;
  }

  @Override
  public Retryer clone() {
    return new CustomRetryer(1, 0);
  }
}
```

---

## 7. Deployment Architecture

### Kubernetes Deployment

```yaml
---
# CodevalService Deployment
apiVersion: apps/v1
kind: Deployment
metadata:
  name: codeval-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: codeval-service
  template:
    metadata:
      labels:
        app: codeval-service
    spec:
      containers:
      - name: codeval-service
        image: codeval/codeval-service:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: DB_URL
          value: jdbc:mysql://mysql-codeval:3306/codeval_db
        - name: DB_USERNAME
          valueFrom:
            secretKeyRef:
              name: db-secrets
              key: username
        - name: DB_PASSWORD
          valueFrom:
            secretKeyRef:
              name: db-secrets
              key: password
        - name: REDIS_HOST
          value: redis-service
        - name: JWT_PRIVATE_KEY
          valueFrom:
            secretKeyRef:
              name: jwt-secrets
              key: private-key
        - name: JWT_PUBLIC_KEY
          valueFrom:
            secretKeyRef:
              name: jwt-secrets
              key: public-key
        - name: QUESTION_GEN_SERVICE_URL
          value: http://question-gen-service:8082
        - name: EXECUTION_ENGINE_SERVICE_URL
          value: http://execution-engine-service:8083
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 20
          periodSeconds: 5
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"

---
# QuestionGenerationService Deployment
apiVersion: apps/v1
kind: Deployment
metadata:
  name: question-gen-service
spec:
  replicas: 2
  selector:
    matchLabels:
      app: question-gen-service
  template:
    metadata:
      labels:
        app: question-gen-service
    spec:
      containers:
      - name: question-gen-service
        image: codeval/question-gen-service:1.0.0
        ports:
        - containerPort: 8082
        env:
        - name: DB_URL
          value: jdbc:mysql://mysql-question-gen:3306/question_gen_db
        - name: OPENAI_API_KEY
          valueFrom:
            secretKeyRef:
              name: llm-secrets
              key: openai-key
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"

---
# ExecutionEngineService Deployment
apiVersion: apps/v1
kind: Deployment
metadata:
  name: execution-engine-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: execution-engine-service
  template:
    metadata:
      labels:
        app: execution-engine-service
    spec:
      containers:
      - name: execution-engine-service
        image: codeval/execution-engine-service:1.0.0
        ports:
        - containerPort: 8083
        env:
        - name: DB_URL
          value: jdbc:mysql://mysql-execution:3306/execution_db
        - name: DOCKER_HOST
          value: unix:///var/run/docker.sock
        volumeMounts:
        - name: docker-socket
          mountPath: /var/run/docker.sock
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "1000m"
      volumes:
      - name: docker-socket
        hostPath:
          path: /var/run/docker.sock

---
# Service Definitions
apiVersion: v1
kind: Service
metadata:
  name: codeval-service
spec:
  selector:
    app: codeval-service
  ports:
  - port: 8080
    targetPort: 8080
  type: LoadBalancer

---
apiVersion: v1
kind: Service
metadata:
  name: question-gen-service
spec:
  selector:
    app: question-gen-service
  ports:
  - port: 8082
    targetPort: 8082
  type: ClusterIP

---
apiVersion: v1
kind: Service
metadata:
  name: execution-engine-service
spec:
  selector:
    app: execution-engine-service
  ports:
  - port: 8083
    targetPort: 8083
  type: ClusterIP
```

---

## 8. Security Design

### 8.1 JWT Authentication with RSA

**RSA Key Generation**:
```bash
# Generate private key
openssl genrsa -out private_key.pem 2048

# Extract public key
openssl rsa -in private_key.pem -pubout -out public_key.pem
```

**Spring Security Configuration**:
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
  
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
      .csrf().disable()
      .authorizeRequests()
        .requestMatchers("/api/v1/auth/**").permitAll()
        .requestMatchers("/actuator/health").permitAll()
        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
        .requestMatchers("/api/v1/**").authenticated()
        .anyRequest().authenticated()
      .and()
      .addFilterBefore(
        new JwtAuthenticationFilter(jwtTokenProvider),
        UsernamePasswordAuthenticationFilter.class
      )
      .sessionManagement()
        .sessionCreationPolicy(SessionCreationPolicy.STATELESS);
    
    return http.build();
  }
}
```

### 8.2 API Key Security

- No hardcoded secrets
- All secrets in AWS Secrets Manager / Kubernetes Secrets
- Rotation every 90 days
- Audit logging for secret access

### 8.3 Code Execution Safety

- Docker containers with resource limits (512MB, 1 CPU, 30s timeout)
- Read-only file system except /tmp
- No internet access
- No privilege escalation

### 8.4 Rate Limiting

- 100 requests/minute per user
- 1000 requests/minute per IP
- 5 code submissions/minute per assessment

---

## 9. What Should Be Done ✅

- ✅ Single CodevalService (monolithic, in-process communication)
- ✅ Two external microservices (QuestionGeneration, ExecutionEngine)
- ✅ JWT authentication with RSA (asymmetric, secure)
- ✅ Feign Client for inter-service REST calls (Spring Cloud OpenFeign)
- ✅ CloudWatch logs (no Elasticsearch)
- ✅ Redis for session management (shared across instances)
- ✅ Separate databases per service
- ✅ Kubernetes for orchestration
- ✅ Health checks & readiness probes
- ✅ Horizontal scaling for CodevalService

---

## 10. What Should Be Avoided ❌

- ❌ Audit logs (removed; use CloudWatch instead)
- ❌ Elasticsearch (use CloudWatch + Prometheus)
- ❌ Direct HTTP calls without Feign abstraction (use declarative Feign clients)
- ❌ Microservices for each module (CodevalService is monolithic)
- ❌ Shared database across services (each service owns its data)
- ❌ JWT HS256 (use RSA asymmetric)
- ❌ Synchronous code execution in-process (ExecutionEngineService handles it)
- ❌ Direct code execution without sandboxing
- ❌ Storing secrets in code (use Secrets Manager)
- ❌ Processing-intensive work on main thread (use @Async, Kubernetes jobs)

---

## 11. API Design

### Authentication APIs

#### POST /api/v1/auth/login
```json
Request:
{
  "email": "user@epam.com",
  "password": "secure_password"
}

Response (200 OK):
{
  "token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "refresh_token_string",
  "expiresIn": 3600,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "role": "ADMIN",
  "email": "user@epam.com"
}

Status Codes:
- 200 OK: Login successful
- 401 Unauthorized: Invalid credentials
- 403 Forbidden: Non-EPAM email
```

#### POST /api/v1/auth/signup
```json
Request:
{
  "email": "newuser@epam.com",
  "password": "secure_password",
  "firstName": "John",
  "lastName": "Doe"
}

Response (201 Created):
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "newuser@epam.com",
  "role": "USER"
}

Status Codes:
- 201 Created: Account created
- 400 Bad Request: Invalid input
- 409 Conflict: Email already exists
```

### Assessment APIs

#### POST /api/v1/assessments
```json
Request:
{
  "title": "Java Fundamentals Assessment",
  "questionsIds": ["q1-uuid", "q2-uuid", "q3-uuid"],
  "durationMinutes": 120,
  "passingScore": 70
}

Response (201 Created):
{
  "assessmentId": "a1-uuid",
  "title": "Java Fundamentals Assessment",
  "status": "DRAFT"
}

Status Codes:
- 201 Created: Assessment created
- 401 Unauthorized: Invalid token
- 403 Forbidden: Non-admin user
```

#### POST /api/v1/assessments/{assessmentId}/start
```json
Request:
{
  "assessmentToken": "single-use-token"
}

Response (200 OK):
{
  "sessionId": "session-uuid",
  "assessmentId": "a1-uuid",
  "startTime": "2025-01-20T14:00:00Z",
  "endTime": "2025-01-20T16:00:00Z",
  "timeRemaining": 7200,
  "questions": [ ... ]
}

Status Codes:
- 200 OK: Assessment started
- 401 Unauthorized: Invalid token
- 409 Conflict: Already started
```

### Code Execution APIs

#### POST /api/v1/editor/run
```json
Request:
{
  "code": "public class Solution { ... }",
  "questionId": "q1-uuid",
  "language": "Java"
}

Response (200 OK):
{
  "executionId": "exec-uuid",
  "status": "PASSED",
  "score": 100,
  "testResults": [
    { "testCaseId": "tc1", "status": "PASSED", "input": "...", "expected": "...", "actual": "..." }
  ],
  "executionTime": 234.5,
  "memory": 12.5
}

Status Codes:
- 200 OK: Execution completed
- 408 Request Timeout: Timeout (30s max)
- 500 Internal Server Error: Execution error
```

---

## 12. Deployment & Scaling Strategy

### Local Development (Docker Compose)

```yaml
version: '3.8'

services:
  mysql-codeval:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: codeval_db
    ports:
      - "3306:3306"
  
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
  
  codeval-service:
    build: ./codeval-service
    ports:
      - "8080:8080"
    depends_on:
      - mysql-codeval
      - redis
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql-codeval:3306/codeval_db
      SPRING_REDIS_HOST: redis

  question-gen-service:
    build: ./question-gen-service
    ports:
      - "8082:8082"
    depends_on:
      - mysql-codeval
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql-codeval:3306/question_gen_db

  execution-engine-service:
    build: ./execution-engine-service
    ports:
      - "8083:8083"
    depends_on:
      - mysql-codeval
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql-codeval:3306/execution_db
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock
```

### Production (AWS)

- **Compute**: ECS Fargate (CodevalService: min 3 tasks; ExternalServices: auto-scaling)
- **Database**: RDS MySQL (Multi-AZ, automated backups)
- **Cache**: ElastiCache Redis (Cluster mode, auto-failover)
- **Logging**: CloudWatch Logs
- **Metrics**: CloudWatch + Prometheus
- **Container Registry**: ECR
- **Load Balancing**: ALB with SSL/TLS
- **Monitoring**: CloudWatch Alarms, SNS notifications

---

## 13. Next Steps

Your **3-Service Architecture** is now complete:

✅ **CodevalService** (monolithic, 8 modules)
✅ **QuestionGenerationService** (external microservice)
✅ **ExecutionEngineService** (external microservice)
✅ **Feign Client** (Spring Cloud OpenFeign for service calls)
✅ **No Audit Logs** (CloudWatch + Prometheus)
✅ **No Elasticsearch** (CloudWatch logs)
✅ **JWT RSA** (replaces HS256)

### To proceed:

1. **Code Generation** → Use Backend Implementation Agent
2. **Build Docker Images**  → Separate images for each service
3. **Deploy to Kubernetes** → Use provided YAML manifests
4. **Setup CI/CD** → GitHub Actions / Jenkins pipelines
5. **Testing** → Unit + Integration tests per service

