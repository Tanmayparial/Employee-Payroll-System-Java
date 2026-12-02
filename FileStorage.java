import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves employees to a CSV text file and loads them back,
 * so the data is kept after the app is closed.
 *
 * File format (one employee per line):
 *   Full-Time,101,Rahul Sharma,IT,60000.0
 *   Part-Time,103,Amit Das,Support,80,250.0
 *   Contract,104,Karan Mehta,IT,45000.0
 *   Intern,105,Sneha Roy,Marketing,15000.0
 */
public class FileStorage {

    private String fileName;

    public FileStorage(String fileName) {
        this.fileName = fileName;
    }

    public boolean fileExists() {
        return new File(fileName).exists();
    }

    /** Writes all employees to the file (old content is replaced). */
    public void save(List<Employee> employees) {
        // try-with-resources closes the file automatically
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Employee employee : employees) {
                writer.write(employee.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error: could not save data. " + e.getMessage());
        }
    }

    /** Reads all employees from the file. Returns an empty list if there is no file. */
    public List<Employee> load() {
        List<Employee> employees = new ArrayList<>();
        if (!fileExists()) {
            return employees;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                Employee employee = parseLine(line);
                if (employee != null) {
                    employees.add(employee);
                }
            }
        } catch (IOException e) {
            System.out.println("Error: could not load data. " + e.getMessage());
        }
        return employees;
    }

    /** Turns one line of the file back into the right Employee object. */
    private Employee parseLine(String line) {
        try {
            String[] parts = line.split(",");
            String type = parts[0];
            int id = Integer.parseInt(parts[1]);
            String name = parts[2];
            String department = parts[3];

            switch (type) {
                case "Full-Time":
                    return new FullTimeEmployee(id, name, department, Double.parseDouble(parts[4]));
                case "Part-Time":
                    return new PartTimeEmployee(id, name, department,
                            Integer.parseInt(parts[4]), Double.parseDouble(parts[5]));
                case "Contract":
                    return new ContractEmployee(id, name, department, Double.parseDouble(parts[4]));
                case "Intern":
                    return new Intern(id, name, department, Double.parseDouble(parts[4]));
                default:
                    System.out.println("Skipping line with unknown type: " + line);
                    return null;
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Skipping invalid line: " + line);
            return null;
        }
    }
}
