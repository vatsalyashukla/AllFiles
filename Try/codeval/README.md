# CodeVal Setup Guide

Follow these steps to clone and run the project.

> **Note:** For local development, use dummy/false values for email and AI service keys. The app will start and run — email sending will fail silently (logged as error) which is fine for dev. Replace with real credentials when deploying.

---

## Prerequisites

- Java 21
- Maven (or use the included `mvnw.cmd` wrapper)
- MySQL 8.x running on `localhost:3306`

---

## Step 1: Create MySQL database

Login to MySQL and create the database:

```sql
CREATE DATABASE codeval;
```

---

## Step 2: Set Environment Variables

### PowerShell (recommended)

```powershell
# Database (use your real MySQL credentials)
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"

# AI Service (use dummy value for local dev — app will start fine)
$env:AI_SERVICE_API_KEY="dummy-key-for-local-dev"

# Email / SMTP (use dummy values for local dev — email will fail silently)
$env:MAIL_USERNAME="noreply@epam.com"
$env:MAIL_PASSWORD="dummy-password"
```

### CMD

```cmd
set DB_USERNAME=root
set DB_PASSWORD=your_mysql_password
set AI_SERVICE_API_KEY=dummy-key-for-local-dev
set MAIL_USERNAME=noreply@epam.com
set MAIL_PASSWORD=dummy-password
```

### Optional: Save permanently (CMD)

```cmd
setx DB_USERNAME "root"
setx DB_PASSWORD "your_mysql_password"
setx AI_SERVICE_API_KEY "dummy-key-for-local-dev"
setx MAIL_USERNAME "noreply@epam.com"
setx MAIL_PASSWORD "dummy-password"
```

---

## Step 3: Clone and Run

```cmd
git clone <repository-url>
cd codeval\codeval-service
mvnw.cmd spring-boot:run
```

App starts on **http://localhost:8080**

---

## Environment Variables Reference

| Variable                  | Required | Description                  | Dummy Value for Dev                 |
| ------------------------- | -------- | ---------------------------- | ----------------------------------- |
| `DB_USERNAME`             | Yes      | MySQL username               | `root`                              |
| `DB_PASSWORD`             | Yes      | MySQL password               | your actual MySQL password          |
| `AI_SERVICE_API_KEY`      | Yes      | AI service API key           | `dummy-key-for-local-dev`           |
| `MAIL_USERNAME`           | Yes      | SMTP sender email (Outlook)  | `noreply@epam.com`                  |
| `MAIL_PASSWORD`           | Yes      | SMTP email password          | `dummy-password`                    |
| `PASSWORD_RESET_BASE_URL` | No       | Frontend URL for reset links | defaults to `http://localhost:3000` |
| `JWT_PRIVATE_KEY`         | No       | RSA private key (raw)        | falls back to classpath dev keys    |
| `JWT_PUBLIC_KEY`          | No       | RSA public key (raw)         | falls back to classpath dev keys    |

> **Important:** `DB_USERNAME` and `DB_PASSWORD` must be your real MySQL credentials. All other variables can use the dummy values shown above for local development. The app will start and all endpoints will work — only email sending will fail (logged, non-blocking).

---

## API Endpoints

### Public (no auth required)

- `POST /api/v1/auth/signup` — Register new user (201 Created)
- `POST /api/v1/auth/login` — Login, returns JWT token
- `POST /api/v1/auth/forgot-password` — Request password reset email
- `POST /api/v1/auth/reset-password` — Reset password with token

### Protected (JWT Bearer token required)

- `GET /api/v1/users/me` — Get current user context

### Swagger UI

- `http://localhost:8080/swagger-ui.html`
