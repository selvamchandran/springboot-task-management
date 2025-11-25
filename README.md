**🧠 Task Management API**

A secure, full-featured **Task Management REST API** built with **Spring Boot 3**, **JWT Authentication**, and **MySQL**, **Dockerized deployment**, and comprehensive **Unit & Integration Testing** using **JUnit 5** and **Testcontainers**.

**🚀 Features**

✅ User Registration, Login, and Token Refresh (JWT-based)  
✅ Manage Tasks with Create, Read, Update, Delete (CRUD)  
✅ Categorize Tasks (Custom Categories per User)  
✅ Auto Audit Fields (createdAt, updatedAt)  
✅ Search, Pagination, and Filter by Status/Due Date  
✅ Comprehensive Error Handling with Custom Exceptions  
✅ Swagger UI Documentation  
✅ Dockerized for easy deployment  
✅ Unit Tests & Integration Tests with Testcontainers

**🧰 Tech Stack**

| **Layer** | **Technology** |
| --- | --- |
| **Backend** | Spring Boot 3, Spring Security, Spring Data JPA |
| **Database** | MySQL (local/dev), Testcontainers (tests) |
| **Authentication** | JWT (Access + Refresh Tokens) |
| **Documentation** | Springdoc OpenAPI (Swagger UI) |
| **Testing** | JUnit 5, Mockito, Testcontainers |
| **Build Tool** | Maven |
| **Containerization** | Docker, Docker Compose |
| **Language** | Java 21 |

**📂 Project Structure**

src/

├─ main/

│ ├─ java/com/taskmanagement/

│ │ ├─ controller/

│ │ ├─ dto/

│ │ ├─ entity/

│ │ ├─ enums/

│ │ ├─ exceptions/

│ │ ├─ repository/

│ │ ├─ security/

│ │ └─ service/

│ └─ resources/

│ ├─ application.properties

│ ├─ application-dev.properties

│ ├─ application-prod.properties

│ ├─ application-test.properties

│ └─ application-test-old.properties

├─ test/

│ ├─ unit/

│ │ └─ service/

│ ├─ integration/

│ │ └─ controller/

**🧑‍💻 Getting Started**

**1️⃣ Clone the Repository**

git clone <https://github.com/selvamchandran/springboot-task-management.git>

cd springboot-task-management

**2️⃣ Set Up Environment Variables**

Create a .env file (used by Docker Compose):

DB_URL=jdbc:mysql://db:3306/taskmgmt_db

DB_USERNAME=root

DB_PASSWORD=yourpassword

JWT_SECRET=EAcTa0h97sGc/ze5K+RmOj6FApWYzGpiDb2my7uHKgSoPTMX5ytoahgmTTdZismP6n5i9sb48O5Z+zooGBKvDA==

JWT_ACCESS_EXPIRATION=900000

JWT_REFRESH_EXPIRATION=604800000

**🐳 Run with Docker Compose**

Build and run both MySQL and the Spring Boot app:

docker-compose up --build

Your app will be available at:  
👉 [**http://localhost:8080**](http://localhost:8080)

Swagger UI:  
👉 [**http://localhost:8080/swagger-ui/index.html**](http://localhost:8080/swagger-ui/index.html)

**🧪 Running Tests**

**Run All Unit Tests**

mvn test -Punit

**Run Integration Tests (with Testcontainers)**

mvn verify -Pintegration

**Generate Reports**

mvn surefire-report:report

mvn failsafe:report

**🧾 API Endpoints**

| **Method** | **Endpoint**            | **Description** |
| --- |-------------------------| --- |
| **POST** | /api/v1/auth/register   | Register new user |
| **POST** | /api/v1/auth/login      | Login and get tokens |
| **POST** | /api/v1/auth/refresh    | Refresh access token |
| **GET** | /api/v1/tasks           | Get all tasks (paginated) |
| **POST** | /api/v1/tasks           | Create new task |
| **PUT** | /api/v1/tasks/{id}      | Update task |
| **DELETE** | /api/v1/tasks/{id}      | Delete task |
| **GET** | /api/v1/categories      | List all categories |
| **POST** | /api/v1/categories      | Create category |
| **DELETE** | /api/v1/categories/{id} | Delete category |

**🔐 Authentication Flow**

- **Register** → Create account
- **Login** → Receive accessToken + refreshToken
- **Use Access Token** → For all secured endpoints
- **Refresh Token** → Obtain new accessToken when expired

**🧩 Profiles**

| **Profile** | **Description** |
| --- | --- |
| **dev** | Local development (MySQL, debug logs) |
| **test** | Integration tests with Testcontainers |
| **prod** | Production / Docker (env-based secrets) |

Activate profile:

spring.profiles.active=dev

**🧱 Dockerfile (simplified)**

FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY target/taskmanagement.jar app.jar

EXPOSE 8080

ENTRYPOINT \["java", "-jar", "app.jar"\]

**🧩 docker-compose.yml (sample)**

version: '3.8'

services:

db:

image: mysql:8

container_name: mysql-db

environment:

MYSQL_ROOT_PASSWORD: \${DB_PASSWORD}

MYSQL_DATABASE: taskmgmt_db

ports:

\- "3307:3306"

volumes:

\- db_data:/var/lib/mysql

app:

build: .

depends_on:

\- db

environment:

DB_URL: jdbc:mysql://db:3306/taskmgmt_db

DB_USERNAME: root

DB_PASSWORD: \${DB_PASSWORD}

JWT_SECRET: \${JWT_SECRET}

ports:

\- "8080:8080"

volumes:

db_data:

**🧠 Future Enhancements**

- ✅ Add role-based authorization (Admin/User)
- ✅ Add task reminders via email/FCM
- ✅ Build React/Angular front-end
- ✅ CI/CD pipeline with GitHub Actions

**🏆 Author**

👤 **Your Name**  
📧 \[<selvam.v.chandran@gmail.com>\]  
🔗 LinkedIn Profile  
💻 GitHub Profile