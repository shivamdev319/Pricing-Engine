# Pricing Engine

A Full Stack Pricing Engine application built with a Spring Boot backend and a separate frontend application.

## 🚀 Project Overview

Pricing Engine is a full-stack application designed to manage and process pricing-related operations. It uses Spring Boot for backend development and a separate frontend application for the user interface.

## 🛠️ Tech Stack

### Backend
- Java 17
- Spring Boot 4
- Spring Data JPA
- Hibernate
- Maven
- H2 Database
- REST APIs

### Frontend
- Frontend technology: To be specified

## 📁 Project Structure

```text
Pricing-Engine/
│
├── fd/                     # Frontend application
│
├── backend/                # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   │
│   └── pom.xml
│
├── .gitignore
└── README.md
```

## ⚙️ Prerequisites

Make sure you have installed:

- Java JDK 17 or later
- Maven
- Node.js and npm (if required by the frontend)
- Git
- IntelliJ IDEA
- Visual Studio Code

## ▶️ Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/shivamdev319/Pricing-Engine.git
```

### 2. Run the Backend

Navigate to the backend folder:

```bash
cd backend
```

Build the project:

```bash
mvn clean install
```

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

Backend URL:

```text
http://localhost:8081
```

### 3. Run the Frontend

Open another terminal:

```bash
cd fd
```

Install dependencies:

```bash
npm install
```

Start the frontend:

```bash
npm run dev
```

The frontend URL depends on your frontend development server configuration.

## 🗄️ Database

The backend uses the H2 in-memory database with Spring Data JPA for persistence.

## 👨‍💻 Author

**Shivam Kumar**

- GitHub: [@shivamdev319](https://github.com/shivamdev319)

---

⭐ If you find this project useful, feel free to explore the repository.
