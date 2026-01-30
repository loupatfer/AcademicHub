<div align="center">

# AcademicHub

### AI-Powered Academic Publication Management Platform

[![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Jakarta EE](https://img.shields.io/badge/Jakarta_EE-9.1-blue?style=for-the-badge&logo=eclipseide&logoColor=white)](https://jakarta.ee/)
[![Nuxt.js](https://img.shields.io/badge/Nuxt-4.1-00DC82?style=for-the-badge&logo=nuxtdotjs&logoColor=white)](https://nuxt.com/)
[![Vue.js](https://img.shields.io/badge/Vue-3.5-4FC08D?style=for-the-badge&logo=vuedotjs&logoColor=white)](https://vuejs.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-336791?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://docs.docker.com/compose/)
[![Ollama](https://img.shields.io/badge/Ollama-LLM-black?style=for-the-badge&logo=ollama&logoColor=white)](https://ollama.ai/)

**A production-ready, full-stack web application for managing academic publications with integrated AI-powered document summarization, real-time analytics dashboards, and enterprise-grade security.**


</div>

---

## Project Highlights

> **Built to demonstrate proficiency in enterprise Java development, modern frontend frameworks, AI/ML integration, and cloud-native deployment strategies.**

| Metric                    | Value                   |
| ------------------------- | ----------------------- |
| **Backend Lines of Code** | ~15,000+                |
| **Frontend Components**   | 31 reusable components  |
| **REST API Endpoints**    | 50+ endpoints           |
| **Database Entities**     | 12 JPA entities         |
| **EJB Services**          | 16 business logic beans |

---

## Key Features

### AI-Powered Document Processing

- **Automatic PDF Summarization** — Leverages **Ollama LLM (Llama 3.2)** to generate intelligent summaries of uploaded academic documents
- **AI Statistics Insights** — Real-time AI-generated actionable insights from platform analytics
- **PDF Text Extraction** — Apache PDFBox integration for content analysis

### Advanced Analytics Dashboard

- **Real-Time Activity Feed** — Live platform activity monitoring with WebSocket-like updates
- **Interactive Charts** — ApexCharts-powered visualizations (timelines, distributions, leaderboards)
- **Custom Date Ranges** — 7-day, 30-day, 12-month, or custom period analytics
- **Publication Leaderboards** — Top-rated publications, most active users, trending tags

### Enterprise Security

- **JWT Authentication** — Stateless token-based authentication with secure token issuance
- **Role-Based Access Control (RBAC)** — Administrator, Responsible, and Collaborator roles
- **Custom Security Filters** — `@Authenticated` annotation-driven endpoint protection
- **Password Hashing** — PBKDF2 with SHA-256 secure password storage

### Publication Management

- **Multi-Author Support** — Collaborative document ownership with original uploader tracking
- **Visibility Controls** — Public/private/confidential publication settings
- **Rich Metadata** — Tags, scientific areas, ratings, comments, and engagement metrics
- **File Versioning** — Publication version tracking and history

### Social Features

- **Threaded Comments** — Nested comment system with visibility controls
- **5-Star Ratings** — Community-driven publication quality assessment
- **Tag Subscriptions** — Follow topics and receive notifications
- **Activity History** — Complete user activity audit trail

### Notification System

- **Email Notifications** — Jakarta Mail integration for user notifications
- **Tag-Based Alerts** — Automatic notifications for new publications in subscribed topics
- **Audit Logging** — Comprehensive action logging with admin visibility

---

## Architecture

```mermaid
graph TB
    subgraph Frontend["Frontend (Nuxt.js 4)"]
        UI[Vue 3 Components]
        Pinia[Pinia Store]
        Services[API Services]
    end

    subgraph Backend["Backend (Jakarta EE 9.1)"]
        REST[JAX-RS REST API]
        EJB[EJB Business Logic]
        JPA[Hibernate ORM]
        Security[JWT Security Layer]
    end

    subgraph AI["AI Services"]
        Ollama[Ollama LLM]
        PDFBox[Apache PDFBox]
    end

    subgraph Data["Data Layer"]
        PostgreSQL[(PostgreSQL)]
        FileStorage[File Storage]
    end

    subgraph External["External Services"]
        SMTP[SMTP Server]
    end

    UI --> Services
    Services --> REST
    REST --> Security
    Security --> EJB
    EJB --> JPA
    EJB --> Ollama
    EJB --> PDFBox
    JPA --> PostgreSQL
    EJB --> FileStorage
    EJB --> SMTP
```

### Backend Architecture Patterns

| Pattern                  | Implementation                                      |
| ------------------------ | --------------------------------------------------- |
| **Layered Architecture** | REST Services → EJBs → JPA Entities                 |
| **DTO Pattern**          | 27 Data Transfer Objects for API responses          |
| **Repository Pattern**   | Stateless EJBs with EntityManager injection         |
| **Filter Chain**         | Authentication → Authorization → Request Processing |
| **Singleton Pattern**    | OllamaClient for AI service connection pooling      |

---

## Tech Stack

### Backend

| Technology              | Purpose                                                        |
| ----------------------- | -------------------------------------------------------------- |
| **Java 17**             | Core language with modern features (records, pattern matching) |
| **Jakarta EE 9.1**      | Enterprise Java specification (JAX-RS, EJB, JPA)               |
| **WildFly 27**          | Application server with RESTEasy                               |
| **Hibernate 6.1**       | ORM with advanced query optimization                           |
| **JJWT 0.13**           | JWT token generation and validation                            |
| **Apache PDFBox 3.0**   | PDF text extraction for AI processing                          |
| **Hibernate Validator** | Bean validation with custom constraints                        |

### Frontend

| Technology        | Purpose                                |
| ----------------- | -------------------------------------- |
| **Nuxt.js 4.1**   | Vue.js meta-framework with SSR support |
| **Vue 3.5**       | Composition API with `<script setup>`  |
| **Pinia**         | Type-safe state management             |
| **TailwindCSS 4** | Utility-first CSS framework            |
| **ApexCharts**    | Interactive data visualization         |
| **jsPDF**         | Client-side PDF report generation      |

### Infrastructure

| Technology         | Purpose                              |
| ------------------ | ------------------------------------ |
| **Docker Compose** | Multi-container orchestration        |
| **PostgreSQL**     | Production-grade relational database |
| **Ollama**         | Local LLM inference with GPU support |
| **FakeSMTP**       | Development email testing            |

---

## Quick Start

### Prerequisites

- Docker & Docker Compose
- Java 17+ (for local development)
- Node.js 18+ (for frontend development)
- NVIDIA GPU (optional, for accelerated AI inference)

### 1. Clone & Configure

```bash
git clone https://github.com/yourusername/academics.git
cd academics

# Copy environment template
cp academics/.env.example academics/.env
```

### 2. Start with Docker Compose

```bash
cd academics
docker-compose up -d
```

This launches:

- **PostgreSQL** on port `5432`
- **SMTP Server** on port `2525`
- **Ollama AI** on port `11434`
- **WildFly Server** on port `8080`

### 3. Load AI Model

```bash
# Pull the LLM model (one-time setup)
docker exec -it academics-ollama-1 ollama pull llama3.2:1b
```

### 4. Start Frontend

```bash
cd frontend/academics-client
npm install
npm run dev
```

Access the application at **http://localhost:3000**

---

## API Reference

### Authentication

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john.doe",
  "password": "securePassword123"
}
```

**Response:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "username": "john.doe",
    "name": "John Doe",
    "email": "john@example.com",
    "role": "Collaborator"
  }
}
```

### Publications

| Method   | Endpoint                          | Description             | Auth     |
| -------- | --------------------------------- | ----------------------- | -------- |
| `GET`    | `/api/publications`               | List all publications   | Optional |
| `GET`    | `/api/publications/{id}`          | Get publication details | Optional |
| `POST`   | `/api/publications/upload`        | Upload new publication  | Required |
| `PUT`    | `/api/publications/{id}`          | Update publication      | Required |
| `DELETE` | `/api/publications/{id}`          | Delete publication      | Required |
| `GET`    | `/api/publications/{id}/download` | Download PDF file       | Optional |
| `POST`   | `/api/publications/{id}/comments` | Add comment             | Required |
| `POST`   | `/api/publications/{id}/ratings`  | Rate publication        | Required |

### AI Endpoints

| Method | Endpoint                         | Description                         |
| ------ | -------------------------------- | ----------------------------------- |
| `GET`  | `/api/ai/available`              | Check AI service status             |
| `POST` | `/api/publications/{id}/summary` | Generate AI summary                 |
| `GET`  | `/api/admin/statistics/insights` | Get AI-generated analytics insights |

### Admin Statistics

```http
GET /api/admin/statistics/extended
Authorization: Bearer <token>
```

**Response includes:**

- Total users, publications, comments, ratings
- Activity timelines (7d/30d/12m)
- Publication distribution by scientific area
- Rating distribution analysis
- Leaderboards (top publications, users, tags)
- Live activity feed

---

## Project Structure

```
academics/
├── src/main/java/pt/.../academics/
│   ├── ai/                     # AI Integration
│   │   ├── OllamaClient.java   # LLM API client
│   │   └── PDFTextExtractor.java
│   ├── dtos/                   # Data Transfer Objects (27 DTOs)
│   ├── ejbs/                   # Business Logic (16 EJBs)
│   │   ├── PublicationBean.java
│   │   ├── StatisticsBean.java
│   │   ├── SummaryAIBean.java
│   │   └── ...
│   ├── entities/               # JPA Entities (12 entities)
│   │   ├── Publication.java
│   │   ├── User.java
│   │   ├── Comment.java
│   │   └── ...
│   ├── security/               # Security Layer
│   │   ├── AuthenticationFilter.java
│   │   ├── AuthorizationFilter.java
│   │   ├── TokenIssuer.java
│   │   └── Hasher.java
│   └── ws/                     # REST Services (7 services)
│       ├── PublicationService.java
│       ├── AdministratorService.java
│       └── ...
├── docker-compose.yaml
├── Dockerfile
└── pom.xml

frontend/academics-client/
├── app/
│   ├── components/             # Vue Components (31 components)
│   │   ├── ui/                 # Reusable UI components
│   │   ├── publications/       # Publication-specific
│   │   └── admin/              # Admin dashboard
│   ├── composables/            # Vue Composables (6)
│   ├── middleware/             # Route guards (4)
│   ├── pages/                  # Nuxt pages (19 routes)
│   ├── services/               # API services (9)
│   └── stores/                 # Pinia stores
├── nuxt.config.ts
└── package.json
```

---

## Security Implementation

### Authentication Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant F as AuthFilter
    participant T as TokenIssuer
    participant U as UserBean
    participant D as Database

    C->>F: POST /api/auth/login
    F->>U: authenticate(username, password)
    U->>D: Find user
    D-->>U: User entity
    U->>U: Verify password (PBKDF2)
    U-->>F: User authenticated
    F->>T: issueToken(username)
    T-->>F: JWT token
    F-->>C: { token, user }

    Note over C,D: Subsequent Requests

    C->>F: GET /api/protected (Bearer token)
    F->>T: Validate JWT
    T->>U: Find user
    F->>F: Set SecurityContext
    F-->>C: Protected resource
```

### Role Hierarchy

```
Administrator
├── Full system access
├── User management (CRUD)
├── Publication moderation
├── Statistics & audit logs
└── Tag management

Responsible
├── Publication approval
├── Comment moderation
└── Tag creation

Collaborator
├── Upload publications
├── Comment & rate
├── Manage own publications
└── Subscribe to tags
```

---

## Performance Optimizations

- **Named Queries** — Precompiled JPQL for common operations
- **Entity Graphs** — Optimized fetching strategies to prevent N+1 queries
- **Connection Pooling** — WildFly-managed database connection pool
- **Lazy Loading** — Strategic lazy fetching for collections
- **Singleton AI Client** — Single HttpClient instance for Ollama requests
- **Content Truncation** — AI prompts limited to prevent token overflow

---

## Testing

```bash
# Backend unit tests
cd academics
mvn test

# Frontend type checking
cd frontend/academics-client
npm run typecheck
```

---

## Docker Configuration

### Services Overview

| Service     | Image                | Ports      | Purpose       |
| ----------- | -------------------- | ---------- | ------------- |
| `db`        | `bitnami/postgresql` | 5432       | Database      |
| `smtp`      | `ghusta/fakesmtp`    | 2525       | Email testing |
| `ollama`    | `ollama/ollama`      | 11434      | AI inference  |
| `webserver` | Custom build         | 8080, 9990 | Application   |

### GPU Acceleration (Optional)

```yaml
# docker-compose.yaml
ollama:
  deploy:
    resources:
      reservations:
        devices:
          - driver: nvidia
            count: all
            capabilities: [gpu]
```

---

## Learning Outcomes

This project demonstrates proficiency in:

- **Enterprise Java Development** — Jakarta EE, EJB, JPA, JAX-RS
- **Modern Frontend Development** — Vue 3 Composition API, Nuxt.js, JavaScript
- **AI/ML Integration** — LLM API integration, prompt engineering, async processing
- **Database Design** — Relational modeling, query optimization, transactions
- **Security Engineering** — JWT, RBAC, secure password hashing, filter chains
- **DevOps Practices** — Docker, Docker Compose, environment configuration
- **API Design** — RESTful principles, DTO patterns, error handling
- **Clean Architecture** — Separation of concerns, dependency injection

---

## License

This project is licensed under the MIT License - see the [LICENSE](academics/LICENSE) file for details.
