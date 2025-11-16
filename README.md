# ☕ CueClub — Café Management System (Java Swing + MySQL)

A desktop application for managing a café: **employees, customers, table/slot bookings, orders, and payments**.  
Built with **Java Swing** for the UI and **MySQL** for persistent storage.

---

## ✨ Features

- 👤 **Admin / Manager login**
- 👥 Employee & Customer management (add / edit / delete)
- 🪑 **Bookings**: tables/slots, date & time
- 🍔 **Food Orders**: itemized billing
- 💳 **Payments**: calculate totals, taxes/discounts
- 🧾 Simple reports (daily sales, orders overview)
- 🔐 Create new admin/manager users from the login screen

> The UI classes are Swing forms (e.g., `AdminLoginForm`, `MainMenu`, `BookingForm`, `FoodOrderForm`, `PaymentForm`).

---

## 🧰 Tech Stack

- **Java 8+**
- **Swing** (desktop UI)
- **MySQL** (or MariaDB)
- **JDBC**
- (Optional) Build with **IntelliJ IDEA** / **Eclipse** / **NetBeans**

---

## 📂 Project Structure

    project/
    │
    ├── AdminLoginForm.java # Login + Create User dialog
    ├── BookingForm.java # Booking management UI
    ├── CustomerForm.java # Customer CRUD UI
    ├── EmployeeForm.java # Employee CRUD UI
    ├── FoodOrderForm.java # Food ordering & bill
    ├── PaymentForm.java # Payment & invoice
    ├── MainMenu.java # App home / navigation
    │
    ├── database_setup.sql # MySQL schema + sample data
    └── db/
    └── DBConnection.java # JDBC connection (configure here)


## 🗄️ Database Setup (MySQL)

    1) Create the database and tables:
    
    
    -- Run this or open database_setup.sql
    CREATE DATABASE IF NOT EXISTS cueclub_db;
    USE cueclub_db;
    
    -- Employees: managers and staff
    CREATE TABLE IF NOT EXISTS Employees (
      id INT AUTO_INCREMENT PRIMARY KEY,
      name VARCHAR(100) NOT NULL,
      password VARCHAR(100) NOT NULL,
      role ENUM('manager','staff') NOT NULL DEFAULT 'staff'
    );
    
    -- Customers
    CREATE TABLE IF NOT EXISTS Customers (
      id INT AUTO_INCREMENT PRIMARY KEY,
      name VARCHAR(120) NOT NULL,
      phone VARCHAR(20),
      email VARCHAR(120)
    );
    
    -- Bookings (table/slot booking)
    CREATE TABLE IF NOT EXISTS Bookings (
      id INT AUTO_INCREMENT PRIMARY KEY,
      customer_id INT,
      table_no INT,
      booking_time DATETIME,
      notes VARCHAR(255),
      FOREIGN KEY (customer_id) REFERENCES Customers(id)
    );
    
    -- Menu items (example)
    CREATE TABLE IF NOT EXISTS MenuItems (
      id INT AUTO_INCREMENT PRIMARY KEY,
      item_name VARCHAR(120) NOT NULL,
      price DECIMAL(10,2) NOT NULL
    );
    
    -- Orders + OrderItems
    CREATE TABLE IF NOT EXISTS Orders (
      id INT AUTO_INCREMENT PRIMARY KEY,
      customer_id INT,
      order_time DATETIME DEFAULT CURRENT_TIMESTAMP,
      total DECIMAL(10,2) DEFAULT 0,
      FOREIGN KEY (customer_id) REFERENCES Customers(id)
    );
    
    CREATE TABLE IF NOT EXISTS OrderItems (
      id INT AUTO_INCREMENT PRIMARY KEY,
      order_id INT,
      item_id INT,
      quantity INT DEFAULT 1,
      line_total DECIMAL(10,2),
      FOREIGN KEY (order_id) REFERENCES Orders(id),
      FOREIGN KEY (item_id) REFERENCES MenuItems(id)
    );
    
    -- Payments
    CREATE TABLE IF NOT EXISTS Payments (
      id INT AUTO_INCREMENT PRIMARY KEY,
      order_id INT,
      amount DECIMAL(10,2),
      method ENUM('cash','card','upi') DEFAULT 'cash',
      paid_at DATETIME DEFAULT CURRENT_TIMESTAMP,
      FOREIGN KEY (order_id) REFERENCES Orders(id)
    );
    
    -- Seed a manager account (change password after first login)
    INSERT INTO Employees (name,password,role)
    VALUES ('admin','admin123','manager');
  
 Update db/DBConnection.java with your DB credentials:
    
    
    private static final String URL  = "jdbc:mysql://localhost:3306/cueclub_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "your_password";
    Make sure the MySQL JDBC driver (mysql-connector-j) is on your classpath.

▶️ Run the App

    Option A — IDE (IntelliJ/Eclipse/NetBeans)
    Open the project.
    
    Add MySQL Connector/J to project dependencies.
    
    Ensure db/DBConnection.java has correct credentials.
    
    Run MainMenu.java (or start with AdminLoginForm.java).

Option B — Command Line

    Copy code
    # Compile
     javac -cp ".;lib/mysql-connector-j.jar" db/DBConnection.java *.java

# Run (start from login)
    java -cp ".;lib/mysql-connector-j.jar" ui.AdminLoginForm
    On macOS/Linux replace ; with : in the classpath.

🔐 Login

Default Manager:

Username: admin

Password: admin123

Use “Create New User” in the login window to add additional managers/staff.


🧪 Notes

Passwords are stored in plain text for demo simplicity — use hashing (e.g., BCrypt) in production.

Add constraints/validations where needed (e.g., unique phone/email).

Consider DAO/service layers for cleaner separation of concerns.

🧑‍💻 Author

CueClub – Gamers Café

Built by Dhyan BK as a Java desktop app for café management.

Portfolio: https://dhyanbk-porfolio.netlify.app/

