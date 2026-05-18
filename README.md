# Employee Payroll Management System

A Java-based console application for managing employee records and processing monthly salary payments using MySQL database connectivity (JDBC).

![Java](https://img.shields.io/badge/Java-17+-orange)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue)
![JDBC](https://img.shields.io/badge/JDBC-Latest-green)
![License](https://img.shields.io/badge/License-MIT-yellow)

## 📋 Table of Contents
- [Features](#features)
- [Technologies Used](#technologies-used)
- [System Requirements](#system-requirements)
- [Installation](#installation)
- [Database Setup](#database-setup)
- [How to Run](#how-to-run)
- [Usage Guide](#usage-guide)
- [Project Structure](#project-structure)
- [Screenshots](#screenshots)
- [Contributing](#contributing)
- [License](#license)
- [Contact](#contact)

---

## ✨ Features

### Core Functionality
- ✅ **Auto-Generated Employee IDs** - Professional format (EMP12345)
- ✅ **Add Employee** - Create new employee records with validation
- ✅ **View All Employees** - Display formatted employee list
- ✅ **Update Employee** - Modify employee information
- ✅ **Delete Employee** - Remove employees with confirmation
- ✅ **Process Salary** - Calculate and record monthly payments
- ✅ **View Salary History** - Complete payment audit trail
- ✅ **Search by ID** - Quick employee lookup

### Security & Data Integrity
- 🔒 SQL Injection Prevention (PreparedStatement)
- 🔗 Foreign Key Relationships with CASCADE DELETE
- ✓ Input Validation and Sanitization
- 🛡️ Comprehensive Exception Handling

### User Experience
- 🎨 Professional console UI with formatted tables
- ✓ Visual indicators (✓ and ✗ symbols)
- 📊 Real-time salary calculations
- 💼 Complete audit trail for compliance

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 8+ | Core programming language |
| **MySQL** | 8.0+ | Database management system |
| **JDBC** | Latest | Database connectivity |
| **Git** | Latest | Version control |

---

## 💻 System Requirements

### Software Requirements
- **Java Development Kit (JDK)**: Version 8 or higher
- **MySQL Server**: Version 8.0 or higher
- **MySQL Connector/J**: Latest version
- **IDE/Editor**: VS Code, IntelliJ IDEA, Eclipse, or any text editor

### Hardware Requirements
- Minimum 4GB RAM
- 100MB free disk space
- Any modern processor

---

## 📥 Installation

### Step 1: Clone the Repository
```bash
git clone https://github.com/YOUR_USERNAME/employee-payroll-system.git
cd employee-payroll-system
```

### Step 2: Download MySQL Connector
1. Go to [MySQL Connector/J Download Page](https://dev.mysql.com/downloads/connector/j/)
2. Download **Platform Independent** ZIP
3. Extract and copy the `.jar` file to `lib/` folder
4. The file should be named something like `mysql-connector-java-8.0.33.jar`

### Step 3: Verify Project Structure