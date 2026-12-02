/**
 * An intern gets a fixed monthly stipend. No bonus and no tax.
 *
 * OOP concepts used here:
 *  - Inheritance  : extends Employee.
 *  - Polymorphism : overrides calculateSalary() and getTax().
 */
public class Intern extends Employee {

    private double stipend;

    public Intern(int id, String name, String department, double stipend) {
        super(id, name, department);
        this.stipend = stipend;
    }

    @Override
    public double calculateSalary() {
        return stipend;
    }

    /** Interns do not pay tax on their stipend. */
    @Override
    public double getTax() {
        return 0;
    }

    @Override
    public String getType() {
        return "Intern";
    }

    @Override
    public String toFileLine() {
        return commonFileData() + "," + stipend;
    }

    public double getStipend() {
        return stipend;
    }

    public void setStipend(double stipend) {
        this.stipend = stipend;
    }
}
