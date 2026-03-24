# Blog Application APIs (Spring Boot)

Backend APIs for a blog platform where users can create posts, add comments, and retrieve paginated feeds.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Data JPA + Hibernate
- H2 Database (in-memory)
- Maven

## Features

- User creation and retrieval
- Post creation and retrieval
- Comment creation and retrieval per post
- Feed API with pagination
- JPA entity relationships (`User -> Post -> Comment`)
- Global exception handling and request validation
- Architecture diagrams in `ARCHITECTURE.md`

## Project Structure

- `entity` - JPA entities and table mappings
- `repository` - Spring Data JPA repositories
- `service` - Business logic
- `controller` - REST APIs
- `dto` - Request/response payload models
- `exception` - Custom exceptions and global error handler

## API Endpoints

### Users

- `POST /api/users` - Create a user
- `GET /api/users/{id}` - Get user by id
- `GET /api/users?page=0&size=10` - Get users (paginated)

### Posts

- `POST /api/posts` - Create a post
- `GET /api/posts/{id}` - Get post by id
- `GET /api/posts?page=0&size=10` - Get all posts (paginated)
- `GET /api/posts/feed?page=0&size=10` - Get feed (latest posts)
- `GET /api/posts/user/{userId}?page=0&size=10` - Get posts by user

### Comments

- `POST /api/comments` - Create a comment
- `GET /api/comments/post/{postId}?page=0&size=10` - Get comments by post

## Sample Request Bodies

Create User:

```json
{
  "name": "Sumit",
  "email": "sumit@example.com",
  "password": "secret123"
}
```

Create Post:

```json
{
  "title": "My First Post",
  "content": "Hello world from Spring Boot!",
  "userId": 1
}
```

Create Comment:

```json
{
  "content": "Great post!",
  "userId": 1,
  "postId": 1
}
```

## Run Locally

1. Database setup:
   - Not required (H2 in-memory is auto-created)
2. Start the app:
   - `mvn spring-boot:run`
3. Optional: open H2 console:
   - `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:blog_app_db`
   - Username: `sa`
   - Password: *(empty)*

Server starts at: `http://localhost:8080`

## Run Tests

- `mvn test`

Tests use the H2 `test` profile and do not require external databases.
