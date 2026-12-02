import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Stores all employees and does the add / search / remove / sort / total work.
 * Every change is saved to the file automatically.
 * It does not read input; Main handles the menu and the Scanner.
 *
 * Polymorphism: the list holds Employee references, but each object is
 * really a FullTimeEmployee, PartTimeEmployee, ContractEmployee or Intern,
 * so the right salary method is called automatically.
 */
public class PayrollSystem {

    private static final String DATA_FILE = "employees.csv";

    private FileStorage storage = new FileStorage(DATA_FILE);
    private List<Employee> employees;

    public PayrollSystem() {
        employees = storage.load();   // load saved employees at startup
    }

    /** True if a data file already exists (i.e. the app has been used before). */
    public boolean hasSavedData() {
        return storage.fileExists();
    }

    /** Saves the current list to the file. Called after every change. */
    public void saveData() {
        storage.save(employees);
    }

    /** Adds an employee. Returns false if the ID already exists. */
    public boolean addEmployee(Employee employee) {
        if (findById(employee.getId()) != null) {
            return false;
        }
        employees.add(employee);
        saveData();
        return true;
    }

    /** Returns the employee with this ID, or null if not found. */
    public Employee findById(int id) {
        for (Employee employee : employees) {
            if (employee.getId() == id) {
                return employee;
            }
        }
        return null;
    }

    /** Removes an employee. Returns false if the ID was not found. */
    public boolean removeEmployee(int id) {
        Employee employee = findById(id);
        if (employee == null) {
            return false;
        }
        employees.remove(employee);
        saveData();
        return true;
    }

    public void displayAll() {
        printTable(employees);
    }

    /** Shows employees sorted by name (A to Z). The saved order is not changed. */
    public void displaySortedByName() {
        List<Employee> sorted = new ArrayList<>(employees);   // copy, so original stays the same
        sorted.sort(Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER));
        printTable(sorted);
    }

    /** Shows employees sorted by net salary (highest first). */
    public void displaySortedBySalary() {
        List<Employee> sorted = new ArrayList<>(employees);
        sorted.sort(Comparator.comparingDouble(Employee::getNetSalary).reversed());
        printTable(sorted);
    }

    private void printTable(List<Employee> list) {
        if (list.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.println("---------------------------------------------------------------------");
        System.out.printf("%-6s %-18s %-14s %-10s %12s%n", "ID", "Name", "Department", "Type", "Net Salary");
        System.out.println("---------------------------------------------------------------------");
        for (Employee employee : list) {
            System.out.println(employee);   // calls toString()
        }
        System.out.println("---------------------------------------------------------------------");
        System.out.println("Total employees: " + list.size());
    }

    /** Sum of net salary of all employees. */
    public double getTotalPayroll() {
        double total = 0;
        for (Employee employee : employees) {
            total += employee.getNetSalary();
        }
        return total;
    }

    public int getEmployeeCount() {
        return employees.size();
    }
}
