/**
 * Abstract parent class for all employees.
 *
 * OOP concepts used here:
 *  - Abstraction   : calculateSalary() is abstract, each child decides how salary is calculated.
 *  - Encapsulation : fields are private, accessed only through getters/setters.
 */
public abstract class Employee {

    // Tax rule: 10% tax if gross salary is above this limit
    private static final double TAX_LIMIT = 50000.0;
    private static final double TAX_RATE = 0.10;

    private int id;
    private String name;
    private String department;

    public Employee(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    // ---------- Abstract methods (children must implement) ----------

    /** Basic salary before bonus and tax. */
    public abstract double calculateSalary();

    /** "Full-Time", "Part-Time", "Contract" or "Intern". */
    public abstract String getType();

    /** One line of CSV text used to save this employee to the file. */
    public abstract String toFileLine();

    /** Common part of the file line: type,id,name,department */
    protected String commonFileData() {
        return getType() + "," + id + "," + name + "," + department;
    }

    // ---------- Common salary logic for every employee ----------

    /** Bonus is 0 by default. FullTimeEmployee overrides this (polymorphism). */
    public double getBonus() {
        return 0;
    }

    public double getGrossSalary() {
        return calculateSalary() + getBonus();
    }

    /** Default tax rule. ContractEmployee and Intern override this (polymorphism). */
    public double getTax() {
        double gross = getGrossSalary();
        if (gross > TAX_LIMIT) {
            return gross * TAX_RATE;
        }
        return 0;
    }

    public double getNetSalary() {
        return getGrossSalary() - getTax();
    }

    /** Prints a neat payslip for this employee. */
    public void printPayslip() {
        System.out.println("+----------------------------------------+");
        System.out.println("|                PAYSLIP                 |");
        System.out.println("+----------------------------------------+");
        System.out.printf("| %-14s : %-21s |%n", "Employee ID", id);
        System.out.printf("| %-14s : %-21s |%n", "Name", name);
        System.out.printf("| %-14s : %-21s |%n", "Department", department);
        System.out.printf("| %-14s : %-21s |%n", "Type", getType());
        System.out.println("+----------------------------------------+");
        System.out.printf("| %-14s : %21.2f |%n", "Basic Salary", calculateSalary());
        System.out.printf("| %-14s : %21.2f |%n", "Bonus", getBonus());
        System.out.printf("| %-14s : %21.2f |%n", "Gross Salary", getGrossSalary());
        System.out.printf("| %-14s : %21.2f |%n", "Tax", getTax());
        System.out.println("+----------------------------------------+");
        System.out.printf("| %-14s : %21.2f |%n", "NET SALARY", getNetSalary());
        System.out.println("+----------------------------------------+");
    }

    // ---------- Getters and setters ----------

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return String.format("%-6d %-18s %-14s %-10s %12.2f",
                id, name, department, getType(), getNetSalary());
    }
}
