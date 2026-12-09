# FreshMart – Online Supermarket

FreshMart is a full-stack online supermarket application developed using **Angular, Java Spring Boot, and PostgreSQL**. It provides customers with a platform to browse groceries, manage shopping carts, and place orders, while administrators can manage groceries, inventory, customer orders, and sales analytics.

## Features

### Customer Features
- User registration and login.
- JWT-based authentication.
- Browse available groceries and categories.
- View grocery details and prices.
- Add groceries to the shopping cart.
- Update item quantities and remove items.
- View cart total and refresh prices.
- Checkout and generate bills.
- View previous orders and billing details.

### Admin Features
- Admin authentication and role-based access.
- Admin dashboard with an overview of supermarket operations.
- Add, update, view, and delete groceries.
- Manage grocery stock and warehouse locations.
- Adjust stock quantities.
- View customer orders and billing details.
- View sales analytics and reports.
- Monitor low-stock items.
- View best-selling groceries and inventory valuation.
- Export supported reports as CSV files.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | Angular, TypeScript, HTML, Tailwind CSS |
| Backend | Java 21, Spring Boot |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| API | REST APIs |
| Build Tools | Maven, Angular CLI |
| Version Control | Git, GitHub |

## Application Architecture

The application follows a layered architecture:

1. **Angular Frontend:** Provides the customer and administrator interfaces.
2. **Spring Boot Backend:** Handles REST API requests and business logic.
3. **Spring Security:** Handles authentication, JWT validation, and role-based authorization.
4. **Spring Data JPA:** Handles database operations.
5. **PostgreSQL:** Stores user, grocery, stock, cart, and billing information.

### Request Flow

Angular Frontend → REST API → Spring Boot Controller → Service Layer → Repository Layer → PostgreSQL Database

## User Roles

### Admin
Administrators can manage groceries, stock, customer orders, billing information, and analytics.

### Customer
Customers can browse groceries, manage their carts, complete checkout, and view their billing history.

## Key Business Logic

- Each authenticated customer has an independent shopping cart.
- Adding an existing grocery to the cart updates its quantity.
- Available stock is validated before adding or updating cart items.
- Cart items retain a snapshot of the grocery price.
- Checkout validates price consistency and stock availability.
- Stock is deducted during successful checkout.
- Billing records are generated for completed purchases.
- Role-based authorization restricts administrative operations.

## Project Structure

### Backend
```text
supermarket-backend/
└── src/
    └── main/
        ├── java/com/supermarket/supermarket_backend/
        │   ├── config/
        │   ├── controller/
        │   ├── dto/
        │   ├── entity/
        │   ├── exception/
        │   ├── repository/
        │   ├── security/
        │   └── service/
        └── resources/
            └── application.properties
```

### Frontend
```text
supermarket-frontend/
└── src/
    └── app/
        ├── core/
        │   ├── guards/
        │   ├── interceptors/
        │   └── services/
        ├── pages/
        └── shared/
            └── models/
```

## Prerequisites

Install the following before running the application:

- Java 21
- Maven
- Node.js and npm
- Angular CLI
- PostgreSQL
- Git

## Setup and Installation

### 1. Clone the repository

```bash
git clone https://github.com/haranya135/online-supermarket.git
cd online-supermarket
```

### 2. Configure PostgreSQL

Create a PostgreSQL database for the application.

Update the database connection details in the backend's `application.properties` file.

Configure the database URL, username, and password according to your local PostgreSQL setup.

Do not commit database passwords, JWT secrets, or other sensitive configuration values.

### 3. Run the Spring Boot Backend

```bash
cd supermarket-backend
mvn clean install
mvn spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### 4. Run the Angular Frontend

Open another terminal:

```bash
cd supermarket-frontend
npm install
ng serve
```

The frontend runs at:

```text
http://localhost:4200
```

Open the application in your browser:

```text
http://localhost:4200
```

## API Modules

The backend exposes REST API modules for:

- Authentication and user management
- Grocery management
- Stock management
- Cart operations
- Checkout and billing
- Admin analytics and reporting

## Future Enhancements

- Online payment gateway integration.
- Delivery address and order tracking.
- Grocery product images and improved product presentation.
- Additional sales charts and reporting.
- Automated testing and cloud deployment.

## Author

Developed as a full-stack web application project using Angular, Spring Boot, and PostgreSQL.
