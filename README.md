# E-Commerce Full Stack Project

A beginner-friendly full-stack e-commerce application built with:

- Java 21
- Spring Boot 4.0.7
- Spring Data JPA / Hibernate
- Spring Security
- MySQL (or the default in-memory H2 database)
- HTML, CSS, JavaScript
- REST APIs

## Features

### Customer
- View products
- Search products
- Add products to cart
- Update cart quantity
- Remove cart items
- Checkout and view orders
- Register, login, and reset a forgotten password by email

### Admin
- Add products
- Update products
- Delete products
- View all orders
- Update order status

## Project structure

```text
ecommerce
├── pom.xml
├── README.md
└── src
    └── main
        ├── java/com/ecommerce
        │   ├── config
        │   ├── controller
        │   ├── dto
        │   ├── entity
        │   ├── exception
        │   ├── repository
        │   └── service
        └── resources
            ├── application.properties
            └── static
                ├── index.html
                ├── login.html
                ├── register.html
                ├── forgot-password.html
                ├── cart.html
                ├── orders.html
                ├── admin.html
                ├── css/style.css
                └── js/app.js
```

## Run the application

```bash
mvn spring-boot:run
```

Then open `http://localhost:8080`.

The default database is an in-memory H2 database, so the app starts without requiring a database server. For persistent MySQL, configure `DATABASE_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `DB_DRIVER` in the environment.

## Configure password-reset email

The forgot-password page sends a one-time reset link by email. Set SMTP settings in the deployment environment before requesting a reset:

- `SMTP_HOST`
- `SMTP_PORT` (defaults to `587`)
- `SMTP_USERNAME`
- `SMTP_PASSWORD`
- `MAIL_FROM` (optional)
- `APP_BASE_URL` (the public application URL; defaults to `http://localhost:8080`)

Reset links expire after 30 minutes and are single-use. The API returns the same response whether or not the submitted email exists. Without a working SMTP configuration, reset emails cannot be delivered.

## Important learning flow

```text
Browser
   ↓
JavaScript fetch()
   ↓
REST Controller
   ↓
Service
   ↓
Repository
   ↓
Database
```
