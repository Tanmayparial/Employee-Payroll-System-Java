/**
 * A contract employee gets a fixed contract amount every month.
 * No bonus. A flat 10% TDS (tax) is always cut, whatever the amount.
 *
 * OOP concepts used here:
 *  - Inheritance  : extends Employee.
 *  - Polymorphism : overrides calculateSalary() and getTax().
 */
public class ContractEmployee extends Employee {

    private static final double TDS_RATE = 0.10;

    private double contractAmount;

    public ContractEmployee(int id, String name, String department, double contractAmount) {
        super(id, name, department);
        this.contractAmount = contractAmount;
    }

    @Override
    public double calculateSalary() {
        return contractAmount;
    }

    /** Contract staff always pay 10% TDS, unlike the normal tax rule. */
    @Override
    public double getTax() {
        return getGrossSalary() * TDS_RATE;
    }

    @Override
    public String getType() {
        return "Contract";
    }

    @Override
    public String toFileLine() {
        return commonFileData() + "," + contractAmount;
    }

    public double getContractAmount() {
        return contractAmount;
    }

    public void setContractAmount(double contractAmount) {
        this.contractAmount = contractAmount;
    }
}
