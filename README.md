
# ShopEase – Full-Stack E-Commerce Website

ShopEase is a full-stack fashion e-commerce application built using Java, Spring Boot, MySQL, and HTML, CSS and JavaScript.

## Technologies Used

- Java 21
- Spring Boot 4.2.0
- Spring Security
- Spring Data JPA and Hibernate
- MySQL
- HTML5, CSS3 and JavaScript
- Maven

## Main Features

### Customer Features
- Customer registration and login/logout.
- Responsive fashion storefront and product categories.
- Product details and shopping cart.
- Checkout and order confirmation.
- Customer order history.
- Order tracking using an order number.

### Admin Features
- Secure administrator login.
- Product management.
- Stock management.
- Order management.
- Order status updates.

### Security
- Role-based access for customers and administrators.
- Password hashing.
- Database and administrator credentials supplied through environment variables.

## Run Locally

### Prerequisites
- Java 21 or later
- MySQL Server
- IntelliJ IDEA or Eclipse

### 1. Create the database

Run this SQL command in MySQL Workbench:

```sql
CREATE DATABASE IF NOT EXISTS shopease_db;
```

### 2. Configure environment variables

Add the following variables to your IDE's Run Configuration:

| Variable | Value |
|---|---|
| DB_URL | jdbc:mysql://localhost:3306/shopease_db |
| DB_USERNAME | Your MySQL username |
| DB_PASSWORD | Your MySQL password |
| SHOPEASE_ADMIN_PASSWORD | A strong, unique administrator password |

Never put actual passwords in this repository.

### 3. Run the application

Run `ShopEaseApplication.java` as a Java application.

Alternatively, on Windows, use:

```bash
.\mvnw.cmd spring-boot:run
```

### 4. Open the website

Visit:

http://localhost:8081/

## Initial Administrator Account

The application creates an initial administrator account if one does not already exist.

- Email: `admin@shopease.com`
- Password: Supplied through `SHOPEASE_ADMIN_PASSWORD` when the administrator account is first created.

Existing administrator accounts are not automatically overwritten.

## Database Security

Database passwords, administrator passwords, access tokens and `.env` files must never be committed to GitHub.

For deployment, configure sensitive values through your hosting platform's environment-variable settings.
