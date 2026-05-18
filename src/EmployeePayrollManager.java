import java.sql.*;
import java.util.Random;
import java.util.Scanner;

public class EmployeePayrollManager {
    
    // Database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/payroll_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Habees.66";
    
    private static Connection conn = null;
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Connected to database successfully!");
            
            // Create table if not exists
            createTable();
            
            // Main menu loop
            boolean exit = false;
            while (!exit) {
                System.out.println("\n=== Employee Payroll Management System ===");
                System.out.println("1. Add Employee");
                System.out.println("2. View All Employees");
                System.out.println("3. Update Employee");
                System.out.println("4. Delete Employee");
                System.out.println("5. Process Salary Payment");
                System.out.println("6. View Salary History");
                System.out.println("7. Search Employee by ID");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");
                
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                
                switch (choice) {
                    case 1:
                        addEmployee();
                        break;
                    case 2:
                        viewAllEmployees();
                        break;
                    case 3:
                        updateEmployee();
                        break;
                    case 4:
                        deleteEmployee();
                        break;
                    case 5:
                        processSalary();
                        break;
                    case 6:
                        viewSalaryHistory();
                        break;
                    case 7:
                        searchEmployeeById();
                        break;
                    case 8:
                        exit = true;
                        System.out.println("Exiting... Thank you!");
                        break;
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                    System.out.println("Database connection closed.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // Create tables
    private static void createTable() throws SQLException {
        String employeeTable = "CREATE TABLE IF NOT EXISTS employees (" +
                "emp_id VARCHAR(10) PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "designation VARCHAR(100), " +
                "department VARCHAR(100), " +
                "base_salary DECIMAL(10,2) NOT NULL, " +
                "hire_date DATE, " +
                "email VARCHAR(100), " +
                "phone VARCHAR(15))";
        
        String salaryTable = "CREATE TABLE IF NOT EXISTS salary_payments (" +
                "payment_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "emp_id VARCHAR(10), " +
                "payment_date DATE, " +
                "base_amount DECIMAL(10,2), " +
                "bonus DECIMAL(10,2) DEFAULT 0, " +
                "deductions DECIMAL(10,2) DEFAULT 0, " +
                "net_salary DECIMAL(10,2), " +
                "payment_month VARCHAR(20), " +
                "FOREIGN KEY (emp_id) REFERENCES employees(emp_id) ON DELETE CASCADE)";
        
        Statement stmt = conn.createStatement();
        stmt.execute(employeeTable);
        stmt.execute(salaryTable);
        stmt.close();
        System.out.println("Tables created/verified successfully!");
    }
    
    // Generate unique employee ID
    private static String generateEmployeeId() throws SQLException {
        String empId;
        Random random = new Random();
        
        // Keep generating until we find a unique ID
        do {
            // Format: EMP + 5 random digits (e.g., EMP12345)
            int randomNum = 10000 + random.nextInt(90000); // generates 5-digit number
            empId = "EMP" + randomNum;
        } while (isEmployeeIdExists(empId));
        
        return empId;
    }
    
    // Check if employee ID already exists
    private static boolean isEmployeeIdExists(String empId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM employees WHERE emp_id = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, empId);
        ResultSet rs = pstmt.executeQuery();
        
        rs.next();
        int count = rs.getInt(1);
        
        rs.close();
        pstmt.close();
        
        return count > 0;
    }
    
    // Add new employee
    private static void addEmployee() throws SQLException {
        System.out.println("\n--- Add New Employee ---");
        
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter Designation: ");
        String designation = scanner.nextLine();
        
        System.out.print("Enter Department: ");
        String department = scanner.nextLine();
        
        System.out.print("Enter Base Salary: ");
        double salary = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter Hire Date (YYYY-MM-DD): ");
        String hireDate = scanner.nextLine();
        
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();
        
        // Generate unique employee ID
        String empId = generateEmployeeId();
        
        String sql = "INSERT INTO employees (emp_id, name, designation, department, base_salary, hire_date, email, phone) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, empId);
        pstmt.setString(2, name);
        pstmt.setString(3, designation);
        pstmt.setString(4, department);
        pstmt.setDouble(5, salary);
        pstmt.setDate(6, Date.valueOf(hireDate));
        pstmt.setString(7, email);
        pstmt.setString(8, phone);
        
        int rows = pstmt.executeUpdate();
        if (rows > 0) {
            System.out.println("\n✓ Employee added successfully!");
            System.out.println("╔════════════════════════════════════╗");
            System.out.println("║  Assigned Employee ID: " + empId + "  ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.println("NOTE: Please save this Employee ID for future reference.");
        }
        pstmt.close();
    }
    
    // View all employees
    private static void viewAllEmployees() throws SQLException {
        System.out.println("\n--- All Employees ---");
        
        String sql = "SELECT * FROM employees ORDER BY emp_id";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        System.out.printf("%-12s %-20s %-20s %-15s %-12s %-12s %-25s %-15s%n",
                "Emp ID", "Name", "Designation", "Department", "Salary", "Hire Date", "Email", "Phone");
        System.out.println("=".repeat(145));
        
        boolean hasRecords = false;
        while (rs.next()) {
            hasRecords = true;
            System.out.printf("%-12s %-20s %-20s %-15s %-12.2f %-12s %-25s %-15s%n",
                    rs.getString("emp_id"),
                    rs.getString("name"),
                    rs.getString("designation"),
                    rs.getString("department"),
                    rs.getDouble("base_salary"),
                    rs.getDate("hire_date"),
                    rs.getString("email"),
                    rs.getString("phone"));
        }
        
        if (!hasRecords) {
            System.out.println("No employees found in the system.");
        }
        
        rs.close();
        stmt.close();
    }
    
    // Search employee by ID
    private static void searchEmployeeById() throws SQLException {
        System.out.println("\n--- Search Employee by ID ---");
        
        System.out.print("Enter Employee ID (e.g., EMP12345): ");
        String empId = scanner.nextLine().trim().toUpperCase();
        
        String sql = "SELECT * FROM employees WHERE emp_id = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, empId);
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            System.out.println("\n╔═══════════════════════════════════════════════╗");
            System.out.println("║           EMPLOYEE DETAILS                    ║");
            System.out.println("╚═══════════════════════════════════════════════╝");
            System.out.println("Employee ID    : " + rs.getString("emp_id"));
            System.out.println("Name           : " + rs.getString("name"));
            System.out.println("Designation    : " + rs.getString("designation"));
            System.out.println("Department     : " + rs.getString("department"));
            System.out.println("Base Salary    : " + String.format("%.2f", rs.getDouble("base_salary")));
            System.out.println("Hire Date      : " + rs.getDate("hire_date"));
            System.out.println("Email          : " + rs.getString("email"));
            System.out.println("Phone          : " + rs.getString("phone"));
            System.out.println("═".repeat(51));
        } else {
            System.out.println("✗ Employee not found with ID: " + empId);
        }
        
        rs.close();
        pstmt.close();
    }
    
    // Update employee
    private static void updateEmployee() throws SQLException {
        System.out.println("\n--- Update Employee ---");
        
        System.out.print("Enter Employee ID (e.g., EMP12345): ");
        String empId = scanner.nextLine().trim().toUpperCase();
        
        // First check if employee exists
        if (!isEmployeeIdExists(empId)) {
            System.out.println("✗ Employee not found with ID: " + empId);
            return;
        }
        
        System.out.println("\nWhat do you want to update?");
        System.out.println("1. Name");
        System.out.println("2. Designation");
        System.out.println("3. Department");
        System.out.println("4. Base Salary");
        System.out.println("5. Email");
        System.out.println("6. Phone");
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        String sql = "";
        String value = "";
        
        switch (choice) {
            case 1:
                System.out.print("Enter new Name: ");
                value = scanner.nextLine();
                sql = "UPDATE employees SET name = ? WHERE emp_id = ?";
                break;
            case 2:
                System.out.print("Enter new Designation: ");
                value = scanner.nextLine();
                sql = "UPDATE employees SET designation = ? WHERE emp_id = ?";
                break;
            case 3:
                System.out.print("Enter new Department: ");
                value = scanner.nextLine();
                sql = "UPDATE employees SET department = ? WHERE emp_id = ?";
                break;
            case 4:
                System.out.print("Enter new Base Salary: ");
                value = scanner.nextLine();
                sql = "UPDATE employees SET base_salary = ? WHERE emp_id = ?";
                break;
            case 5:
                System.out.print("Enter new Email: ");
                value = scanner.nextLine();
                sql = "UPDATE employees SET email = ? WHERE emp_id = ?";
                break;
            case 6:
                System.out.print("Enter new Phone: ");
                value = scanner.nextLine();
                sql = "UPDATE employees SET phone = ? WHERE emp_id = ?";
                break;
            default:
                System.out.println("Invalid choice!");
                return;
        }
        
        PreparedStatement pstmt = conn.prepareStatement(sql);
        if (choice == 4) {
            pstmt.setDouble(1, Double.parseDouble(value));
        } else {
            pstmt.setString(1, value);
        }
        pstmt.setString(2, empId);
        
        int rows = pstmt.executeUpdate();
        if (rows > 0) {
            System.out.println("✓ Employee updated successfully!");
        }
        pstmt.close();
    }
    
    // Delete employee
    private static void deleteEmployee() throws SQLException {
        System.out.println("\n--- Delete Employee ---");
        
        System.out.print("Enter Employee ID (e.g., EMP12345): ");
        String empId = scanner.nextLine().trim().toUpperCase();
        
        // First check if employee exists
        if (!isEmployeeIdExists(empId)) {
            System.out.println("✗ Employee not found with ID: " + empId);
            return;
        }
        
        // Display employee details before deletion
        String checkSql = "SELECT name, designation FROM employees WHERE emp_id = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setString(1, empId);
        ResultSet rs = checkStmt.executeQuery();
        
        if (rs.next()) {
            System.out.println("\nEmployee Details:");
            System.out.println("Name: " + rs.getString("name"));
            System.out.println("Designation: " + rs.getString("designation"));
        }
        rs.close();
        checkStmt.close();
        
        System.out.print("\nAre you sure you want to delete this employee? (yes/no): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("yes")) {
            String sql = "DELETE FROM employees WHERE emp_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, empId);
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✓ Employee deleted successfully!");
                System.out.println("  (All associated salary records have been removed)");
            }
            pstmt.close();
        } else {
            System.out.println("Deletion cancelled.");
        }
    }
    
    // Process salary payment
    private static void processSalary() throws SQLException {
        System.out.println("\n--- Process Salary Payment ---");
        
        System.out.print("Enter Employee ID (e.g., EMP12345): ");
        String empId = scanner.nextLine().trim().toUpperCase();
        
        // Get employee base salary
        String checkSql = "SELECT name, base_salary FROM employees WHERE emp_id = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setString(1, empId);
        ResultSet rs = checkStmt.executeQuery();
        
        if (!rs.next()) {
            System.out.println("✗ Employee not found with ID: " + empId);
            rs.close();
            checkStmt.close();
            return;
        }
        
        String empName = rs.getString("name");
        double baseSalary = rs.getDouble("base_salary");
        rs.close();
        checkStmt.close();
        
        System.out.println("\n╔═══════════════════════════════════════╗");
        System.out.println("║     SALARY PAYMENT PROCESSING         ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println("Employee ID   : " + empId);
        System.out.println("Employee Name : " + empName);
        System.out.println("Base Salary   : " + String.format("%.2f", baseSalary));
        System.out.println("─".repeat(43));
        
        System.out.print("Enter Bonus Amount: ");
        double bonus = scanner.nextDouble();
        
        System.out.print("Enter Deductions: ");
        double deductions = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter Payment Month (e.g., Dec-2024): ");
        String paymentMonth = scanner.nextLine();
        
        double netSalary = baseSalary + bonus - deductions;
        
        String sql = "INSERT INTO salary_payments (emp_id, payment_date, base_amount, bonus, deductions, net_salary, payment_month) " +
                     "VALUES (?, CURDATE(), ?, ?, ?, ?, ?)";
        
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, empId);
        pstmt.setDouble(2, baseSalary);
        pstmt.setDouble(3, bonus);
        pstmt.setDouble(4, deductions);
        pstmt.setDouble(5, netSalary);
        pstmt.setString(6, paymentMonth);
        
        int rows = pstmt.executeUpdate();
        if (rows > 0) {
            System.out.println("\n✓ Salary processed successfully!");
            System.out.println("╔═══════════════════════════════════════╗");
            System.out.println("║       PAYMENT SUMMARY                 ║");
            System.out.println("╠═══════════════════════════════════════╣");
            System.out.println("  Base Salary    : " + String.format("%10.2f", baseSalary));
            System.out.println("  Bonus          : " + String.format("%10.2f", bonus));
            System.out.println("  Deductions     : " + String.format("%10.2f", deductions));
            System.out.println("  ─────────────────────────────");
            System.out.println("  NET SALARY     : " + String.format("%10.2f", netSalary));
            System.out.println("╚═══════════════════════════════════════╝");
        }
        pstmt.close();
    }
    
    // View salary history
    private static void viewSalaryHistory() throws SQLException {
        System.out.println("\n--- Salary Payment History ---");
        
        System.out.print("Enter Employee ID (or press Enter for all employees): ");
        String empIdInput = scanner.nextLine().trim().toUpperCase();
        
        String sql;
        PreparedStatement pstmt;
        
        if (empIdInput.isEmpty()) {
            sql = "SELECT sp.*, e.name FROM salary_payments sp " +
                  "JOIN employees e ON sp.emp_id = e.emp_id " +
                  "ORDER BY sp.payment_date DESC";
            pstmt = conn.prepareStatement(sql);
        } else {
            // Check if employee exists
            if (!isEmployeeIdExists(empIdInput)) {
                System.out.println("✗ Employee not found with ID: " + empIdInput);
                return;
            }
            
            sql = "SELECT sp.*, e.name FROM salary_payments sp " +
                  "JOIN employees e ON sp.emp_id = e.emp_id " +
                  "WHERE sp.emp_id = ? ORDER BY sp.payment_date DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, empIdInput);
        }
        
        ResultSet rs = pstmt.executeQuery();
        
        System.out.printf("%-8s %-12s %-20s %-15s %-12s %-10s %-12s %-12s %-15s%n",
                "Pay ID", "Emp ID", "Employee", "Month", "Date", "Base", "Bonus", "Deductions", "Net Salary");
        System.out.println("=".repeat(130));
        
        boolean hasRecords = false;
        double totalPaid = 0;
        
        while (rs.next()) {
            hasRecords = true;
            double netSalary = rs.getDouble("net_salary");
            totalPaid += netSalary;
            
            System.out.printf("%-8d %-12s %-20s %-15s %-12s %-10.2f %-12.2f %-12.2f %-15.2f%n",
                    rs.getInt("payment_id"),
                    rs.getString("emp_id"),
                    rs.getString("name"),
                    rs.getString("payment_month"),
                    rs.getDate("payment_date"),
                    rs.getDouble("base_amount"),
                    rs.getDouble("bonus"),
                    rs.getDouble("deductions"),
                    netSalary);
        }
        
        if (!hasRecords) {
            System.out.println("No payment records found.");
        } else {
            System.out.println("=".repeat(130));
            System.out.printf("%85s Total Paid: %-15.2f%n", "", totalPaid);
        }
        
        rs.close();
        pstmt.close();
    }
}