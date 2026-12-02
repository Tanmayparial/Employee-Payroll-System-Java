import java.util.Scanner;

/**
 * Entry point. Shows the menu, reads user input and calls PayrollSystem.
 */
public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static PayrollSystem payroll = new PayrollSystem();
    private static PdfExporter pdfExporter = new PdfExporter();

    public static void main(String[] args) {
        // First run only: no data file yet, so add a few sample employees
        if (!payroll.hasSavedData()) {
            addSampleData();
            System.out.println("First run: sample employees added.");
        } else {
            System.out.println("Loaded " + payroll.getEmployeeCount() + " employee(s) from file.");
        }

        int choice;
        do {
            showMenu();
            choice = readInt("Enter your choice: ");
            System.out.println();

            switch (choice) {
                case 1 -> addEmployee();
                case 2 -> payroll.displayAll();
                case 3 -> searchEmployee();
                case 4 -> updateEmployee();
                case 5 -> removeEmployee();
                case 6 -> generatePayslip();
                case 7 -> sortEmployees();
                case 8 -> showTotalPayroll();
                case 0 -> System.out.println("Data saved. Thank you for using the Payroll System. Goodbye!");
                default -> System.out.println("Invalid choice. Please enter a number from 0 to 8.");
            }
        } while (choice != 0);

        scanner.close();
    }

    private static void showMenu() {
        System.out.println();
        System.out.println("===== EMPLOYEE PAYROLL SYSTEM =====");
        System.out.println("1. Add Employee");
        System.out.println("2. View All Employees");
        System.out.println("3. Search Employee by ID");
        System.out.println("4. Update Employee");
        System.out.println("5. Remove Employee");
        System.out.println("6. Generate Payslip (with PDF export)");
        System.out.println("7. Sort Employees");
        System.out.println("8. Show Total Payroll");
        System.out.println("0. Exit");
    }

    // ===================== Menu actions =====================

    private static void addEmployee() {
        System.out.println("Select employee type:");
        System.out.println("1. Full-Time  (monthly salary + 5% bonus)");
        System.out.println("2. Part-Time  (hours x hourly rate)");
        System.out.println("3. Contract   (fixed amount, flat 10% TDS)");
        System.out.println("4. Intern     (stipend, no tax)");
        int type = readInt("Enter type: ");
        if (type < 1 || type > 4) {
            System.out.println("Invalid type. Going back to main menu.");
            return;
        }

        int id = readNewId();
        String name = readText("Enter name: ");
        String department = readText("Enter department: ");

        Employee employee;
        switch (type) {
            case 1 -> employee = new FullTimeEmployee(id, name, department,
                    readPositiveDouble("Enter monthly salary: "));
            case 2 -> employee = new PartTimeEmployee(id, name, department,
                    readPositiveInt("Enter hours worked: "),
                    readPositiveDouble("Enter hourly rate: "));
            case 3 -> employee = new ContractEmployee(id, name, department,
                    readPositiveDouble("Enter monthly contract amount: "));
            default -> employee = new Intern(id, name, department,
                    readPositiveDouble("Enter monthly stipend: "));
        }

        payroll.addEmployee(employee);
        System.out.println(employee.getType() + " employee added and saved successfully.");
    }

    private static void searchEmployee() {
        int id = readInt("Enter employee ID to search: ");
        Employee employee = payroll.findById(id);
        if (employee == null) {
            System.out.println("Employee with ID " + id + " not found.");
        } else {
            System.out.println("Employee found:");
            System.out.printf("%-6s %-18s %-14s %-10s %12s%n", "ID", "Name", "Department", "Type", "Net Salary");
            System.out.println(employee);
        }
    }

    private static void updateEmployee() {
        int id = readInt("Enter employee ID to update: ");
        Employee employee = payroll.findById(id);
        if (employee == null) {
            System.out.println("Employee with ID " + id + " not found.");
            return;
        }

        System.out.println("Updating " + employee.getName() + " (" + employee.getType() + ")");
        employee.setName(readText("Enter new name: "));
        employee.setDepartment(readText("Enter new department: "));

        // instanceof tells us the real type, so we know which fields to update
        if (employee instanceof FullTimeEmployee fullTime) {
            fullTime.setMonthlySalary(readPositiveDouble("Enter new monthly salary: "));
        } else if (employee instanceof PartTimeEmployee partTime) {
            partTime.setHoursWorked(readPositiveInt("Enter new hours worked: "));
            partTime.setHourlyRate(readPositiveDouble("Enter new hourly rate: "));
        } else if (employee instanceof ContractEmployee contract) {
            contract.setContractAmount(readPositiveDouble("Enter new contract amount: "));
        } else if (employee instanceof Intern intern) {
            intern.setStipend(readPositiveDouble("Enter new stipend: "));
        }

        payroll.saveData();
        System.out.println("Employee updated and saved successfully.");
    }

    private static void removeEmployee() {
        int id = readInt("Enter employee ID to remove: ");
        if (payroll.removeEmployee(id)) {
            System.out.println("Employee with ID " + id + " removed.");
        } else {
            System.out.println("Employee with ID " + id + " not found.");
        }
    }

    private static void generatePayslip() {
        int id = readInt("Enter employee ID: ");
        Employee employee = payroll.findById(id);
        if (employee == null) {
            System.out.println("Employee with ID " + id + " not found.");
        } else {
            employee.printPayslip();

            if (readYesNo("Export this payslip to PDF? (y/n): ")) {
                String filePath = pdfExporter.exportPayslip(employee);
                if (filePath != null) {
                    System.out.println("PDF saved: " + filePath);
                }
            }
        }
    }

    private static void sortEmployees() {
        System.out.println("Sort by:");
        System.out.println("1. Name (A to Z)");
        System.out.println("2. Net Salary (highest first)");
        int option = readInt("Enter option: ");
        System.out.println();

        switch (option) {
            case 1 -> payroll.displaySortedByName();
            case 2 -> payroll.displaySortedBySalary();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void showTotalPayroll() {
        System.out.println("Total employees     : " + payroll.getEmployeeCount());
        System.out.printf("Total payroll (net) : %.2f%n", payroll.getTotalPayroll());
    }

    /** A few employees so the app is not empty on the very first run. */
    private static void addSampleData() {
        payroll.addEmployee(new FullTimeEmployee(101, "Rahul Sharma", "IT", 60000));
        payroll.addEmployee(new FullTimeEmployee(102, "Priya Verma", "HR", 40000));
        payroll.addEmployee(new PartTimeEmployee(103, "Amit Das", "Support", 80, 250));
        payroll.addEmployee(new ContractEmployee(104, "Karan Mehta", "IT", 45000));
        payroll.addEmployee(new Intern(105, "Sneha Roy", "Marketing", 15000));
    }

    // ===================== Input helpers (validation) =====================

    /** Keeps asking until the user types a whole number. */
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static int readPositiveInt(String message) {
        while (true) {
            int value = readInt(message);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than 0.");
        }
    }

    /** Keeps asking until the user types a number greater than 0. */
    private static double readPositiveDouble(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value > 0) {
                    return value;
                }
                System.out.println("Value must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Keeps asking until the user types non-empty text.
     * Commas are not allowed because the data file uses commas to separate values.
     */
    private static String readText(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("This field cannot be empty.");
            } else if (input.contains(",")) {
                System.out.println("Commas are not allowed.");
            } else {
                return input;
            }
        }
    }

    /** Keeps asking until the user types y or n. */
    private static boolean readYesNo(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter y or n.");
        }
    }

    /** Reads an ID that is positive and not already used. */
    private static int readNewId() {
        while (true) {
            int id = readPositiveInt("Enter employee ID: ");
            if (payroll.findById(id) == null) {
                return id;
            }
            System.out.println("ID " + id + " already exists. Please use a different ID.");
        }
    }
}
