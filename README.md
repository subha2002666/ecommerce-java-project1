🛒 Shoppy - Multi-Vendor E-Commerce Platform

A full-stack, multi-vendor e-commerce application built using Java 21 and Spring Boot 4. Shoppy provides a centralized shopping platform where customers can discover products, sellers can manage their own product listings, and a Head Administrator can monitor and control the entire marketplace.

The application supports customer registration, seller approval, product management, shopping carts, order management, administrator dashboards, and password-reset functionality.

---

📌 Table of Contents

- "Project Overview" (#-project-overview)
- "Live Demo" (#-live-demo)
- "Key Features" (#-key-features)
- "User Roles" (#-user-roles)
- "Technology Stack" (#-technology-stack)
- "Version Information" (#-version-information)
- "System Architecture" (#-system-architecture)
- "Application Workflow" (#-application-workflow)
- "Database Architecture" (#-database-architecture)
- "Project Structure" (#-project-structure)
- "Installation and Setup" (#-installation-and-setup)
- "Environment Configuration" (#-environment-configuration)
- "Database Configuration" (#-database-configuration)
- "Running the Application" (#-running-the-application)
- "Docker Configuration" (#-docker-configuration)
- "Deployment" (#-deployment)
- "Security" (#-security)
- "Email Configuration" (#-email-configuration)
- "Current Limitations" (#-current-limitations)
- "Future Improvements" (#-future-improvements)
- "Author" (#-author)

---

🚀 Project Overview

Shoppy is a multi-vendor e-commerce platform designed to simplify online shopping and marketplace management.

Unlike a traditional single-vendor shopping application, Shoppy allows multiple sellers to register and manage their individual product inventories.

A centralized Head Administrator oversees seller approvals, customer activity, products, orders, and marketplace performance.

Project Objectives

- Build a scalable multi-vendor marketplace.
- Implement role-based access control.
- Provide independent seller product management.
- Enable customers to browse and purchase products.
- Maintain centralized marketplace administration.
- Implement persistent database support.
- Deploy the application using Docker and Render.

---

🌐 Live Demo

Live Application: https://ecommerce-java-project1.onrender.com

GitHub Repository: https://github.com/subha2002666/ecommerce-java-project1

«Note: The Render free service may take some time to wake up after inactivity.»

---

✨ Key Features

👤 Customer Features

- Customer registration and login.
- Secure account authentication.
- Browse available products.
- Search and explore products.
- Add products to shopping cart.
- Place orders.
- View personal order history.
- Request password reset through email.

🏪 Seller Features

- Register as a customer and request seller approval.
- Seller activation through Head Administrator approval.
- Dedicated seller login.
- Add new products.
- Update existing products.
- Delete seller-owned products.
- Manage individual product inventory listings.
- View products associated with the seller.

👑 Head Administrator Features

- Dedicated Head Administrator access.
- Centralized administration dashboard.
- View total registered customers.
- View approved sellers.
- Monitor total products.
- Monitor total orders.
- View recorded order revenue.
- Filter and inspect daily orders.
- View customer and seller information associated with orders.
- Approve seller accounts.
- Block or manage seller access.
- Monitor the overall marketplace.

🔐 Authentication and Security

- Spring Security integration.
- Session-based authentication.
- Role-based authorization.
- Backend validation of seller and administrator operations.
- Password-reset functionality.
- Single-use password-reset tokens.
- Password-reset tokens expire after 30 minutes.

📧 Email Functionality

- SMTP-based email configuration.
- Password-reset email delivery.
- Configurable email sender.
- Configurable application base URL.

📦 Order Management

- Customer order placement.
- Order records.
- Seller association with order items.
- Daily order monitoring.
- Recorded order revenue calculation.

---

👥 User Roles

The application contains three primary roles.

Role| Responsibilities
CUSTOMER| Browse products, manage cart, place orders and view personal orders
SELLER| Manage products owned by the seller
HEAD ADMIN| Control the marketplace, approve sellers and monitor overall activity

Role Workflow

1. A customer registers on the platform.
2. A customer can request seller access.
3. The Head Administrator reviews the request.
4. The Head Administrator approves the seller.
5. The approved seller accesses seller functionality.
6. The seller adds and manages products.
7. Products become available in the public marketplace.
8. Customers purchase products.
9. The Head Administrator monitors marketplace activity.

---

🧰 Technology Stack

Backend

- Java 21
- Spring Boot 4.0.7
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Boot Validation
- Spring Boot Starter Mail
- Hibernate / JPA

Frontend

- HTML5
- CSS3
- JavaScript

Database

- H2 Database (default development database)
- MySQL 8 (supported persistent database)
- JDBC
- Hibernate ORM

Build and Development Tools

- Apache Maven
- Git
- GitHub
- Postman
- Visual Studio Code / Eclipse / IntelliJ IDEA

Deployment and Infrastructure

- Docker
- Render
- Eclipse Temurin Java Runtime
- Maven Docker Build Image

---

📌 Version Information

Technology| Version
Java| 21
Spring Boot| 4.0.7
Maven build image| 3.9
Docker Java runtime| Eclipse Temurin 21 JRE
MySQL| 8.x compatible driver
H2 Database| Spring Boot managed version
Spring Data JPA| Spring Boot managed version
Spring Security| Spring Boot managed version
Hibernate| Spring Boot managed version
Application version| 1.0.0

Important: Dependency versions managed by Spring Boot are inherited from the Spring Boot parent in "pom.xml". They are not individually pinned in the project.

---

🏗️ System Architecture

The application follows a layered architecture.

flowchart TD
    A[Users]
    A --> B[Frontend]
    B --> C[Spring Boot Application]

    C --> D[Controller Layer]
    D --> E[Service Layer]
    E --> F[Repository Layer]

    F --> G[Spring Data JPA]
    G --> H[(H2 / MySQL Database)]

    C --> I[Spring Security]
    C --> J[Email Service]
    J --> K[SMTP Server]

    C --> L[Render Deployment]

Architecture Explanation

1. Frontend Layer

The frontend provides the user interface through HTML, CSS and JavaScript.

2. Controller Layer

Handles incoming HTTP requests and provides application endpoints.

3. Service Layer

Contains application business logic, user operations, product management and order processing.

4. Repository Layer

Communicates with the database using Spring Data JPA.

5. Database Layer

Stores application data through H2 or a configured persistent MySQL database.

6. Security Layer

Controls authentication, user sessions and role-based authorization.

7. Email Layer

Handles password-reset email functionality using SMTP.

---

🔄 Application Workflow

flowchart TD
    A[Open Shoppy]
    A --> B{Registered User?}

    B -->|No| C[Register Account]
    B -->|Yes| D[Login]

    C --> D
    D --> E{User Role}

    E -->|Customer| F[Browse Products]
    F --> G[Add to Cart]
    G --> H[Place Order]
    H --> I[View Order History]

    E -->|Seller| J[Manage Own Products]

    E -->|Head Admin| K[Admin Dashboard]
    K --> L[Approve or Manage Sellers]
    K --> M[Monitor Products and Orders]
    K --> N[View Marketplace Statistics]

---

🗄️ Database Architecture

Shoppy supports two database configurations.

1. H2 Database

H2 is the default database configuration for development and demonstration.

- Automatically configured for the default application setup.
- Stores data in memory.
- Does not require a separate database server.
- Database contents are lost when the application process restarts.

2. MySQL Database

MySQL is supported for persistent database storage.

- Uses the MySQL JDBC connector.
- Integrates with Spring Data JPA.
- Uses Hibernate for ORM operations.
- Database connection is configured through environment variables.
- Data remains stored in the configured MySQL database independently of application restarts.

Database Storage Flow

flowchart TD
    A[Spring Boot Application]
    A --> B[Spring Data JPA]
    B --> C[Hibernate ORM]
    C --> D{Database Configuration}

    D -->|Default| E[(H2 In-Memory)]
    D -->|Configured| F[(MySQL Database)]

    E --> G[Application Runtime Storage]
    F --> H[Persistent Database Storage]

Where Is the Data Stored?

Database| Storage Location| Persistence
H2| Application memory| Temporary
MySQL| Configured MySQL server| Persistent

Important deployment note: The Render configuration currently defines the application web service, not a separate managed MySQL database. Persistent MySQL storage requires a configured external or separately hosted MySQL database.

The application does not automatically guarantee persistent storage just because it is deployed on Render.

---

📂 Project Structure

The repository contains the following main components:

ecommerce-java-project1/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── ecommerce/
│       │           ├── controller/
│       │           ├── service/
│       │           ├── repository/
│       │           ├── entity/
│       │           └── config/
│       │
│       └── resources/
│           ├── static/
│           │   ├── css/
│           │   ├── js/
│           │   └── html/
│           │
│           └── application.properties
│
├── Dockerfile
├── render.yaml
├── pom.xml
├── README.md
└── .gitignore

«This is a logical overview of the application layers. Actual package and static-resource names should be checked against the source tree before using this as an exact directory listing.»

---

⚙️ Installation and Setup

Prerequisites

Install the following tools before running the project:

- Java Development Kit (JDK) 21
- Apache Maven 3.9+
- Git
- MySQL 8 (only if using MySQL)
- IDE such as IntelliJ IDEA, Eclipse or VS Code

Step 1: Clone the Repository

git clone https://github.com/subha2002666/ecommerce-java-project1.git

Step 2: Open the Project

cd ecommerce-java-project1

Step 3: Verify Java

java -version

Expected Java version:

Java 21

Step 4: Verify Maven

mvn -version

Step 5: Configure Database

For default H2 development configuration, use the application's default settings.

For MySQL, create a database:

CREATE DATABASE shoppy_db;

Configure the required environment variables before starting the application.

Step 6: Run the Application

mvn spring-boot:run

Step 7: Open the Application

http://localhost:8080

---

🔑 Environment Configuration

The application supports environment-based configuration.

Never commit real passwords, SMTP credentials or other sensitive information to GitHub.

Database Variables

Variable| Purpose
DATABASE_URL| Database JDBC connection URL
DB_USERNAME| Database username
DB_PASSWORD| Database password
DB_DRIVER| Database JDBC driver class

For MySQL, the JDBC URL generally follows this format:

jdbc:mysql://HOST:3306/shoppy_db

Use the connection URL expected by the application's configuration.

Head Administrator Variables

Variable| Purpose
HEAD_ADMIN_EMAIL| Head Administrator email
HEAD_ADMIN_PASSWORD| Head Administrator password

The configured Head Administrator account is initialized and managed by the application.

Set a strong password through a secure environment variable.

Email Variables

Variable| Purpose
SMTP_HOST| SMTP server hostname
SMTP_PORT| SMTP server port
SMTP_USERNAME| SMTP account username
SMTP_PASSWORD| SMTP account password
MAIL_FROM| Sender email address
APP_BASE_URL| Application URL used in password-reset links

Default SMTP port: "587"

---

🐬 Database Configuration

MySQL Example

Create the database:

CREATE DATABASE shoppy_db;

Set the environment variables in your terminal.

Windows PowerShell:

$env:DATABASE_URL="jdbc:mysql://localhost:3306/shoppy_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_password"
$env:DB_DRIVER="com.mysql.cj.jdbc.Driver"

Start the application:

mvn spring-boot:run

The actual application database configuration must recognize these variables and map them to Spring's datasource settings.

---

🐳 Docker Configuration

The application includes a multi-stage Dockerfile.

Build Process

Stage 1: Build

- Uses Maven 3.9.
- Uses Eclipse Temurin Java 21.
- Compiles the Spring Boot application.
- Packages the application into a JAR file.

Stage 2: Runtime

- Uses Eclipse Temurin Java 21 JRE.
- Copies the packaged JAR.
- Exposes port 8080.
- Starts the Spring Boot application.

Build Docker Image

docker build -t shoppy .

Run Docker Container

docker run -p 8080:8080 shoppy

Open:

http://localhost:8080

Pass database and other configuration variables securely when running the container.

---

☁️ Deployment

The project is configured for deployment on Render using Docker.

Deployment Configuration

Configuration| Value
Platform| Render
Runtime| Docker
Region| Singapore
Plan| Free
Application Port| 8080
Health Check Path| /
Auto Deploy| Enabled
Dockerfile| ./Dockerfile

Deployment Steps

1. Push the latest project changes to GitHub.
2. Log in to Render.
3. Create a new Web Service.
4. Connect the GitHub repository.
5. Select Docker as the runtime.
6. Configure environment variables.
7. Deploy the application.
8. Check deployment logs.
9. Open the generated application URL.

Production recommendation: Configure an external persistent MySQL database and securely configure all application secrets before using the application for real customers.

---

🔐 Security

The project uses Spring Security to protect application operations.

Security-related functionality includes:

- User authentication.
- Session-based access.
- Role-based access control.
- Seller ownership restrictions.
- Head Administrator authorization.
- Password-reset token expiration.
- Single-use password-reset tokens.
- Server-side validation.

Seller accounts are restricted to managing their own products.

Customers cannot directly access seller and administrator operations through unauthorized backend requests.

---

📧 Email Configuration

Password-reset functionality uses SMTP.

Configure the following:

SMTP_HOST
SMTP_PORT
SMTP_USERNAME
SMTP_PASSWORD
MAIL_FROM
APP_BASE_URL

Password-reset tokens:

- Expire after 30 minutes.
- Are single-use.
- Are delivered through configured email infrastructure.

---

⚠️ Current Limitations

- The default H2 database is in-memory and does not retain data after application restart.
- Persistent MySQL requires separate database configuration.
- The current Render configuration does not provision a persistent MySQL database.
- The application records orders but does not process actual online payments.
- Revenue displayed in the dashboard represents recorded order totals, not verified payment settlements.
- Products created before seller ownership tracking are treated as seed inventory.
- Render's free service may sleep after inactivity.

---

🚀 Future Improvements

Potential enhancements for future releases:

- Payment gateway integration.
- Product image upload and cloud storage.
- Product categories and advanced filters.
- Product ratings and customer reviews.
- Seller analytics dashboard.
- Inventory and stock tracking.
- Order status tracking.
- Invoice generation.
- Delivery and shipment tracking.
- Notifications for customers and sellers.
- Wishlist functionality.
- Product pagination.
- Audit logs for administrator actions.
- Automated testing and CI/CD.
- Production database backups.
- Improved monitoring and logging.

---

👨‍💻 Author

Namaji Subhan

Java Developer | Backend & Full-Stack Development

- GitHub: https://github.com/subha2002666
- LinkedIn: https://linkedin.com/in/namaji-subhan-497980227

---

📜 License

This project is available for educational and portfolio purposes. Add an explicit open-source license if you intend to grant others permission to reuse, modify or distribute the code.

---

⭐ If you find this project interesting, consider giving the repository a star!

Built with Java, Spring Boot and a passion for backend development.