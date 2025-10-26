
# 👕 Clothify POS System

Clothify Store POS (Point of Sale) is a modern desktop-based inventory and sales management application developed using **JavaFX**, **JFoenix**, and **Hibernate ORM**.  
It’s designed for clothing stores to efficiently manage sales, orders, suppliers, inventory, employees, and reports — all in a simple and intuitive interface.



## 💡 Overview

**Clothify Store POS** is developed as a coursework project for the **iCET - Software Engineering Diploma** program.  
It provides a complete back-office and front-desk solution for managing a clothing retail shop, featuring:

- Layered architecture for maintainability
- Hibernate ORM for database management
- JavaFX (with JFoenix) for an attractive UI
- MySQL as the main relational database
- Real-time dashboards, charts, and reports

---

## 🧰 Tech Stack

| Category | Technology |
|-----------|-------------|
| **Language** | Java 17 |
| **UI Framework** | JavaFX + JFoenix |
| **ORM / Database Layer** | Hibernate ORM |
| **Database** | MySQL |
| **Build Tool** | Maven |
| **IDE** | IntelliJ IDEA / NetBeans / Eclipse |
| **Version Control** | Git + GitHub |
| **Optional** | Docker (MySQL + App Container) |

---

## 🧱 System Architecture

The project follows a **Layered Architecture Pattern**:

```

┌─────────────────────┐
│   Presentation Layer│  → (JavaFX UI with JFoenix)
├─────────────────────┤
│   Business Layer    │  → (Services / Validation)
├─────────────────────┤
│   Persistence Layer │  → (Hibernate Entities & DAO)
├─────────────────────┤
│   Database Layer    │  → (MySQL)
└─────────────────────┘

```

This ensures scalability, testability, and easy maintenance.

---

## 🧩 ER Diagram

![ER](./src/main/resources/img/ER Diagram Shan Dahanayaka.jpg)

---

## 🎯 Use Case Diagram

![User Case](./src/main/resources/img/usercase Diagram Shan Dahanayaka.jpg)


---

## 🖼️ Screenshots


![login](./src/main/resources/img/login.png)
![dashbord](./src/main/resources/img/dashboard.png)
![user registation](./src/main/resources/img/registation.png)


---

## ⚙️ Setup Instructions

### 🔧 Prerequisites

- Java 17 or later  
- MySQL Server  
- Maven  
- (Optional) Docker Desktop  

---

### 🪜 Step 1: Clone the Repository

```bash
git clone https://github.com/smsdahanayaka/clothify_POS.git
cd clothify-pos
````

---

### 🪜 Step 2: Configure Database

1. Open MySQL and create a new database:

```sql
CREATE DATABASE clothfystore;
```

2. Update `hibernate.cfg.xml` (already configured):

```xml
<property name="connection.url">jdbc:mysql://localhost:3306/clothfystore?createDatabaseIfNotExist=true</property>
<property name="connection.username">root</property>
<property name="connection.password"></property>
```

---

### 🪜 Step 3: Run the Project

If using IntelliJ:

1. Open the project as a Maven project
2. Build → Run `Main.java`

If using command line:

```bash
mvn clean install
java -jar target/clothify-store-pos.jar
```


---

## 👨‍💻 Contributors

| Name                | Role      | Batch                |
| ------------------- | --------- | -------------------- |
| **Shan Madushanka** | Developer | iCET - Batch 101 |

---

## 📜 License

This project is created for academic purposes at iCET.
All rights reserved © 2025 **Shan Madushanka**.

---

## 🏁 Acknowledgements

* iCET Academy – Academic Guidance
* JavaFX & JFoenix Community
* Hibernate ORM Documentation
* MySQL Community

---

**🎉 Thank you for using Clothify Store POS!**

```
