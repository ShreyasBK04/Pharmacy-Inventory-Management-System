# 💊 Pharmacy Inventory Management System

A full-stack **Pharmacy Inventory Management System** built using **Spring Boot, React, and MySQL** to manage medicines, inventory, sales, and stock alerts efficiently.

---

## 🚀 Features

* 👥 Role-based access control (Admin, Pharmacist, Manager)
* 🔐 JWT-based authentication for secure API access
* 💊 Medicine management (Add, Update, Delete, View)
* 📦 Inventory tracking with reorder level support
* 🔔 Low-stock alert system using scheduled tasks
* 💰 Sales management and tracking
* 📊 Sales reporting (daily/monthly insights)
* 🔎 Search and filter functionality
* 🌐 RESTful APIs for all modules

---

## 🛠️ Tech Stack

### Backend:

* Java
* Spring Boot
* Spring Security
* JWT (JSON Web Token)
* Spring Data JPA
* MySQL
* Scheduler (for alerts)

### Frontend:

* React.js
* Axios
* CSS / Bootstrap

### Tools:

* Git & GitHub
* Postman (API Testing)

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
│   └── scheduler/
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

### 1️⃣ Clone Repository

```bash
git clone https://github.com/your-username/Pharmacy-Inventory-Management-System.git
cd Pharmacy-Inventory-Management-System
```

---

### 2️⃣ Backend Setup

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

### 3️⃣ Frontend Setup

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

## 🔐 Authentication (JWT)

* User logs in with credentials
* Backend generates a JWT token
* Token is sent to frontend
* All protected APIs require:

```
Authorization: Bearer <token>
```

---

## 👥 User Roles

| Role       | Access                     |
| ---------- | -------------------------- |
| ADMIN      | Full system access         |
| PHARMACIST | Manage medicines and sales |
| MANAGER    | View reports and inventory |

---

## 🔔 Alert System

* System monitors medicine stock levels
* Uses scheduled tasks to check inventory
* Generates alerts when stock falls below reorder level

---

## 📊 Reporting

* Sales reports available
* Supports tracking of sales data for analysis

---

## 📡 API Testing

* All APIs tested using Postman
* Covers authentication, inventory, alerts, and sales modules



