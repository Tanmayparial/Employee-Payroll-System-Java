/**
 * A part-time employee is paid by the hour. No bonus.
 *
 * OOP concepts used here:
 *  - Inheritance  : extends Employee.
 *  - Polymorphism : overrides calculateSalary() with its own formula.
 */
public class PartTimeEmployee extends Employee {

    private int hoursWorked;
    private double hourlyRate;

    public PartTimeEmployee(int id, String name, String department, int hoursWorked, double hourlyRate) {
        super(id, name, department);   // call parent constructor
        this.hoursWorked = hoursWorked;
        this.hourlyRate = hourlyRate;
    }

    @Override
    public double calculateSalary() {
        return hoursWorked * hourlyRate;
    }

    @Override
    public String getType() {
        return "Part-Time";
    }

    @Override
    public String toFileLine() {
        return commonFileData() + "," + hoursWorked + "," + hourlyRate;
    }

    public int getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(int hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
}
