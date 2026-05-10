# 🛍️ ShopEasy — Spring Boot E-Commerce

Converted from a Firebase/vanilla-JS project to a full **Spring Boot** Java application.

---

## 🏗️ Tech Stack

| Layer       | Technology                          |
|-------------|-------------------------------------|
| Backend     | Spring Boot 3.2, Spring MVC         |
| Security    | Spring Security (BCrypt, sessions)  |
| Database    | H2 (dev) / MySQL (production)       |
| ORM         | Spring Data JPA + Hibernate         |
| Templates   | Thymeleaf                           |
| Validation  | Jakarta Bean Validation             |
| Build       | Maven                               |

---

## 📁 Project Structure

```
shopeasy-springboot/
├── pom.xml
└── src/main/
    ├── java/com/shopeasy/
    │   ├── ShopEasyApplication.java
    │   ├── config/
    │   │   ├── SecurityConfig.java       ← Spring Security setup
    │   │   └── DataInitializer.java      ← Seeds products & admin on startup
    │   ├── controller/
    │   │   ├── HomeController.java       ← Home, search, filter
    │   │   ├── CartController.java       ← Add/remove/update cart
    │   │   ├── CheckoutController.java   ← Checkout & order placement
    │   │   ├── AuthController.java       ← Login & register
    │   │   └── AdminController.java      ← Admin dashboard
    │   ├── model/
    │   │   ├── Product.java
    │   │   ├── Order.java
    │   │   ├── OrderItem.java
    │   │   ├── User.java
    │   │   └── CartItem.java             ← Session-based (replaces localStorage)
    │   ├── repository/
    │   │   ├── ProductRepository.java
    │   │   ├── OrderRepository.java
    │   │   └── UserRepository.java
    │   └── service/
    │       ├── ProductService.java
    │       ├── CartService.java
    │       ├── OrderService.java
    │       └── UserService.java
    └── resources/
        ├── application.properties
        ├── static/css/style.css
        └── templates/
            ├── fragments.html            ← Navbar, footer, toast (reusable)
            ├── index.html                ← Home / product listing
            ├── cart.html
            ├── checkout.html
            ├── order-success.html
            ├── product-detail.html
            ├── login.html
            ├── register.html
            └── admin/
                ├── dashboard.html
                ├── products.html
                └── orders.html
```

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Maven 3.6+

### Steps

```bash
# 1. Enter the project folder
cd shopeasy-springboot

# 2. Build the project
mvn clean install -DskipTests

# 3. Run the app
mvn spring-boot:run
```

Then open **http://localhost:8080** in your browser.

---

## 🔑 Default Login Credentials

| Role  | Email                  | Password   |
|-------|------------------------|------------|
| Admin | admin@shopeasy.com     | admin123   |
| User  | Register at /register  | your choice|

---

## 🗄️ Database

### Development (default — H2 in-memory)
No setup needed. Data resets on restart.

**H2 Console:** http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:shopeasydb`
- Username: `sa`
- Password: *(empty)*

### Production (MySQL)
1. Create a database: `CREATE DATABASE shopeasydb;`
2. Edit `application.properties` — uncomment the MySQL section and fill credentials.
3. Change `spring.jpa.hibernate.ddl-auto=update`

---

## 🔄 Original → Spring Boot Mapping

| Original (Firebase)         | Spring Boot                         |
|-----------------------------|-------------------------------------|
| Firestore products          | H2/MySQL via JPA                    |
| Firestore orders            | H2/MySQL via JPA                    |
| localStorage cart           | HTTP Session (CartService)          |
| Firebase Auth               | Spring Security + BCrypt            |
| script.js seedProducts()    | DataInitializer.java (on startup)   |
| admin.html inline JS        | AdminController + admin/*.html      |
| Plain HTML pages            | Thymeleaf templates                 |

---

## 🌐 Pages & Endpoints

| URL                        | Description              | Access     |
|----------------------------|--------------------------|------------|
| `GET /`                    | Home / product listing   | Public     |
| `GET /products/{id}`       | Product detail           | Public     |
| `GET /cart`                | View cart                | Logged in  |
| `POST /cart/add/{id}`      | Add item to cart         | Logged in  |
| `POST /cart/increase/{id}` | Increase qty             | Logged in  |
| `POST /cart/decrease/{id}` | Decrease qty             | Logged in  |
| `POST /cart/remove/{id}`   | Remove item              | Logged in  |
| `GET /checkout`            | Checkout page            | Logged in  |
| `POST /checkout/place-order` | Place order            | Logged in  |
| `GET /checkout/success/{id}` | Order success page     | Logged in  |
| `GET /login`               | Login page               | Public     |
| `GET /register`            | Register page            | Public     |
| `GET /admin`               | Admin dashboard          | ADMIN only |
| `GET /admin/products`      | Manage products          | ADMIN only |
| `GET /admin/orders`        | Manage orders            | ADMIN only |
| `GET /h2-console`          | H2 DB console (dev)      | Public     |
