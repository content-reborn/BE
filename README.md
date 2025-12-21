# Content Reborn API

API quản lý bài viết mạng xã hội và báo chí.

## Yêu cầu

- Java 21
- PostgreSQL
- Maven

## Cấu hình

Sửa file `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/content_reborn
spring.datasource.username=postgres
spring.datasource.password=your_password
```

## Chạy ứng dụng

```bash
mvn spring-boot:run
```

## Chạy với Docker

```bash
docker build -t content-reborn .
docker run -p 8080:8080 content-reborn
```

## API Endpoints

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/posts` | Lấy danh sách posts |
| GET | `/api/posts/{docId}` | Lấy chi tiết post |
| POST | `/api/posts/import` | Import dữ liệu |
| GET | `/api/posts/filters` | Lấy filter options |

## Swagger UI

Truy cập: http://localhost:8080/swagger-ui.html

