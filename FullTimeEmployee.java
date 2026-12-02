/**
 * A full-time employee gets a fixed monthly salary plus a 5% bonus.
 *
 * OOP concepts used here:
 *  - Inheritance  : extends Employee.
 *  - Polymorphism : overrides calculateSalary() and getBonus().
 */
public class FullTimeEmployee extends Employee {

    private static final double BONUS_RATE = 0.05;

    private double monthlySalary;

    public FullTimeEmployee(int id, String name, String department, double monthlySalary) {
        super(id, name, department);   // call parent constructor
        this.monthlySalary = monthlySalary;
    }

    @Override
    public double calculateSalary() {
        return monthlySalary;
    }

    @Override
    public double getBonus() {
        return monthlySalary * BONUS_RATE;
    }

    @Override
    public String getType() {
        return "Full-Time";
    }

    @Override
    public String toFileLine() {
        return commonFileData() + "," + monthlySalary;
    }

    public double getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(double monthlySalary) {
        this.monthlySalary = monthlySalary;
    }
}
