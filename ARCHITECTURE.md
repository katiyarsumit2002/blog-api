# Blog Application API - Architecture Diagrams

This document contains architecture diagrams for the Spring Boot Blog Application backend.

## 1) High-Level System Architecture

```mermaid
flowchart LR
    A[Client Apps<br/>Web / Mobile / Postman] --> B[Spring Boot REST API]
    B --> C[(H2 Database)]

    subgraph B [Spring Boot REST API]
      B1[Controllers]
      B2[Services]
      B3[Repositories]
      B4[Entities + DTOs]
      B1 --> B2 --> B3 --> C
      B2 --> B4
      B1 --> B4
    end
```

## 2) Layered Component Architecture

```mermaid
flowchart TB
    subgraph Presentation Layer
      UC[UserController]
      PC[PostController]
      CC[CommentController]
    end

    subgraph Business Layer
      US[UserService]
      PS[PostService]
      CS[CommentService]
    end

    subgraph Data Access Layer
      UR[UserRepository]
      PR[PostRepository]
      CR[CommentRepository]
    end

    subgraph Persistence Layer
      DB[(H2)]
    end

    UC --> US
    PC --> PS
    CC --> CS

    PS --> US
    CS --> US
    CS --> PS

    US --> UR
    PS --> PR
    CS --> CR

    UR --> DB
    PR --> DB
    CR --> DB
```

## 3) Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    USERS ||--o{ POSTS : writes
    USERS ||--o{ COMMENTS : makes
    POSTS ||--o{ COMMENTS : has

    USERS {
      BIGINT id PK
      VARCHAR name
      VARCHAR email UNIQUE
      VARCHAR password
    }

    POSTS {
      BIGINT id PK
      VARCHAR title
      TEXT content
      DATETIME created_at
      DATETIME updated_at
      BIGINT user_id FK
    }

    COMMENTS {
      BIGINT id PK
      TEXT content
      DATETIME created_at
      BIGINT post_id FK
      BIGINT user_id FK
    }
```

## 4) Request Flow - Create Comment

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Controller as CommentController
    participant Service as CommentService
    participant UserSvc as UserService
    participant PostSvc as PostService
    participant Repo as CommentRepository
    participant DB as H2

    Client->>Controller: POST /api/comments
    Controller->>Service: createComment(request)
    Service->>UserSvc: findById(userId)
    UserSvc->>DB: SELECT user
    DB-->>UserSvc: user row
    Service->>PostSvc: findById(postId)
    PostSvc->>DB: SELECT post
    DB-->>PostSvc: post row
    Service->>Repo: save(comment)
    Repo->>DB: INSERT comment
    DB-->>Repo: saved comment
    Repo-->>Service: comment entity
    Service-->>Controller: CommentResponse
    Controller-->>Client: 201 Created
```

## 5) Deployment View (Local)

```mermaid
flowchart LR
    Dev[Developer Machine]
    App[Spring Boot App :8080]
    Sql[(H2 in-memory)]

    Dev -->|HTTP| App
    App -->|JDBC| Sql
```
