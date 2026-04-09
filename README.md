# 💊 Pharmacy Inventory Management System

A full-stack **Pharmacy Inventory Management System** built using **Spring Boot, React, and MySQL** to manage medicines, sales, and inventory efficiently.

---

## 🚀 Features

* 👥 Role-based access (Admin, Pharmacist, Manager)
* 💊 Medicine inventory management (Add, Update, Delete)
* 📦 Stock tracking and management
* 🔔 Low-stock alert system using scheduled tasks
* 💰 Sales management
* 🔎 Search and filter medicines
* 🌐 RESTful APIs for all operations
* 🔐 Basic JWT-based authentication (token-based login)

---

## 🛠️ Tech Stack

### Backend:

* Java
* Spring Boot
* Spring Data JPA
* Spring Security
* JWT (JSON Web Token)
* MySQL

### Frontend:

* React.js
* Axios
* CSS / Bootstrap

### Tools:

* Git & GitHub
* Postman

---

## 📁 Project Structure

```
Pharmacy-Inventory-Management-System/
│
├── backend/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── security/
│
├── frontend/
│   ├── src/
│   ├── components/
│   └── pages/
│
└── README.md
```

---

## ⚙️ Setup Instructions

### 1. Clone Repository

```bash
git clone https://github.com/your-username/Pharmacy-Inventory-Management-System.git
cd Pharmacy-Inventory-Management-System
```

---

### 2. Backend Setup

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pharmacy_inventory
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Run backend:

```bash
cd backend
mvn spring-boot:run
```

Backend runs on:

```
http://localhost:8080
```

---

### 3. Frontend Setup

```bash
cd frontend
npm install
npm start
```

Frontend runs on:

```
http://localhost:3000
```

---

## 🔐 Authentication

* Users log in with credentials
* Backend generates a JWT token
* Token is used in API requests

Example header:

```
Authorization: Bearer <token>
```

---

## 👥 User Roles

| Role       | Description                |
| ---------- | -------------------------- |
| ADMIN      | Full access to system      |
| PHARMACIST | Manage medicines and sales |
| MANAGER    | View inventory and reports |

---

## 🔔 Alert System

* Periodically checks medicine stock
* Identifies low-stock items
* Helps maintain inventory availability

---

## 📡 API Example

### Login

```
POST /api/auth/login
```

Response:

```json
{
  "token": "your_jwt_token"
}
```


