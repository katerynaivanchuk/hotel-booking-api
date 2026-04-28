# Hotel Booking API

## About the project

This is a backend application for managing hotel room bookings.
It allows users to register, authenticate, view rooms, and create bookings.

## Tech Stack

* Java
* Spring Boot
* Spring Security (JWT)
* Spring Data JPA
* PostgreSQL
* Redis (caching)

## Features

* User registration & login
* JWT authentication
* Role-based access (USER / ADMIN)
* Room management
* Booking system
* Filtering rooms by date
* Caching with Redis
* File upload via REST API

## ▶️ How to run the project

1. Clone the repository:

```
git clone <your-repo-link>
```

2. Set environment variables:

```
DB_URL=jdbc:postgresql://localhost:5432/hotel-booking
DB_USERNAME=your_username
DB_PASSWORD=your_password
REDIS_HOST=localhost
REDIS_PORT=6379
JWT_SECRET=your_secret
```

3. Run the application:

```
./gradlew bootRun
```

## 📡 API Documentation

Swagger is available at:

```
http://localhost:8080/swagger-ui.html
```
## 📸 API Preview

![Swagger UI](images/swagger.png)


## 🧠 Notes

This project was created as part of a university assignment and demonstrates backend development skills using Spring Boot.
