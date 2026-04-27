# Customer Management System (CMS)

A robust, full-stack Customer Management System built with Java 8, Spring Boot, and React. This system is designed to handle complex customer data, including multiple phone numbers, multiple addresses, and bidirectional family relationships, while maintaining strict data integrity and high performance.

## 🚀 Features

*   **Full CRUD Operations**: Create, Read, Update, and Delete customers with ease.
*   **Complex Relationships**:
    *   Support for multiple phone numbers per customer.
    *   Support for multiple addresses (Line 1, Line 2, City, Country).
    *   **Bidirectional Family Linking**: Link customers by NIC; if A is a family member of B, B is automatically shown as a family member of A.
*   **Smart Validation**:
    *   Strict NIC validation (New: 12 digits, Old: 9 digits + V/X).
    *   Strict 10-digit phone number validation.
*   **Bulk Import**: Upload `.xlsx` Excel files to create or update thousands of customers at once.
*   **Master Data Management**: Automatically manages City and Country tables in the background.
*   **Modern UI**: Sleek, glassmorphic dashboard built with React and Vanilla CSS.

## 🛠️ Technology Stack

*   **Backend**: Java 8, Spring Boot 2.7.x, Spring Data JPA, Maven.
*   **Frontend**: React JS, Axios, React Toastify, Lucide Icons.
*   **Database**: MariaDB.
*   **Testing**: JUnit 5, Mockito.

## 📂 Project Structure

*   `/backend`: Spring Boot application containing REST APIs and business logic.
*   `/frontend`: React application for the user interface.

## 📖 How to Run

### Backend
1. Ensure MariaDB is running and a database named `customer_management_db` is created.
2. Update `src/main/resources/application.properties` with your DB credentials.
3. Run `.\mvnw.cmd spring-boot:run`.

### Frontend
1. Navigate to `/frontend`.
2. Run `npm install`.
3. Run `npm start`.

## 📊 Excel Import Format
The bulk import expects an `.xlsx` file with the following columns:
A: Name, B: DOB (yyyy-MM-dd), C: NIC, D: Phones (comma-sep), E: Addr1, F: Addr2, G: City, H: Country, I: Family NICs (comma-sep).
