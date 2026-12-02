# Employee Payroll System (Java)

A menu-driven terminal application to manage employees, calculate their salary, save the data to a file and export payslips as PDF.
It is built with core Java and Object-Oriented Programming (OOP) concepts. The only external library is [OpenPDF](https://github.com/LibrePDF/OpenPDF), used for PDF payslips (included in `lib/`).

---

## Features

| # | Menu Option | What it does |
|---|---|---|
| 1 | Add Employee | Adds a Full-Time, Part-Time, Contract or Intern employee |
| 2 | View All Employees | Shows all employees in a table with their net salary |
| 3 | Search Employee by ID | Finds one employee and shows their details |
| 4 | Update Employee | Changes name, department and salary details |
| 5 | Remove Employee | Deletes an employee by ID |
| 6 | Generate Payslip | Prints a payslip with basic pay, bonus, tax and net salary, then offers to save it as a PDF |
| 7 | Sort Employees | Sorts by name (A to Z) or by net salary (highest first) |
| 8 | Show Total Payroll | Shows the total number of employees and the total net salary |
| 0 | Exit | Closes the application |

**Data is saved to a file:**
- Every add, update and remove is saved to `employees.csv` straight away.
- When the app starts again, it loads the saved employees from that file.
- On the very first run (when there is no file yet), 5 sample employees are added.

**PDF payslips:**
- After a payslip is shown (option 6), the app asks `Export this payslip to PDF? (y/n)`.
- The PDF is saved as `payslips/payslip_<ID>.pdf`, for example `payslips/payslip_101.pdf`.
- It contains the employee details, a salary breakdown table and the pay month.

**Input validation:**
- Letters typed where a number is expected → asks again
- Zero or negative salary, hours or rate → rejected
- Empty name or department → rejected
- Commas in names → rejected (commas separate the values in the file)
- Duplicate employee ID → rejected
- Wrong menu number → shows an error and returns to the menu

---

## Employee Types and Salary Rules

| Type | Basic Salary | Bonus | Tax |
|---|---|---|---|
| Full-Time | Monthly salary | 5% of salary | 10% if gross salary > 50,000 |
| Part-Time | Hours worked × hourly rate | None | 10% if gross salary > 50,000 |
| Contract | Fixed monthly contract amount | None | Flat 10% TDS, always |
| Intern | Monthly stipend | None | No tax |

```
Gross Salary = Basic Salary + Bonus
Net Salary   = Gross Salary - Tax
```

**Example:** a full-time employee with a monthly salary of 60,000:
`Bonus = 3,000` → `Gross = 63,000` → `Tax = 6,300` → `Net = 56,700`

---

## Project Structure

```
Employee-Payroll-System-Java/
├── src/
│   ├── Employee.java          → Abstract parent class (common data + salary/tax/payslip logic)
│   ├── FullTimeEmployee.java  → Monthly salary + 5% bonus
│   ├── PartTimeEmployee.java  → Hours × hourly rate
│   ├── ContractEmployee.java  → Fixed amount, flat 10% TDS
│   ├── Intern.java            → Stipend, no tax
│   ├── PayrollSystem.java     → Stores employees; add / search / remove / sort / total
│   ├── FileStorage.java       → Saves and loads employees to/from employees.csv
│   ├── PdfExporter.java       → Creates payslip PDFs using OpenPDF
│   └── Main.java              → Menu, user input and input validation
├── lib/
│   └── openpdf-1.3.30.jar     → PDF library
├── employees.csv              → Created automatically when the app runs
└── payslips/                  → Created automatically when a PDF is exported
```

---

## Class Design

```
                         ┌───────────────────────────────┐
                         │   Employee  (abstract)        │
                         │-------------------------------│
                         │ - id, name, department        │
                         │ + calculateSalary()  abstract │
                         │ + getType()          abstract │
                         │ + toFileLine()       abstract │
                         │ + getBonus()     (returns 0)  │
                         │ + getTax()  (10% if > 50,000) │
                         │ + getGrossSalary()            │
                         │ + getNetSalary()              │
                         │ + printPayslip()              │
                         └───────────────┬───────────────┘
                                         │ extends
        ┌────────────────────┬───────────┴────────┬────────────────────┐
┌────────────────┐  ┌────────────────┐  ┌──────────────────┐  ┌────────────────┐
│FullTimeEmployee│  │PartTimeEmployee│  │ ContractEmployee │  │     Intern     │
│----------------│  │----------------│  │------------------│  │----------------│
│ monthlySalary  │  │ hoursWorked    │  │ contractAmount   │  │ stipend        │
│                │  │ hourlyRate     │  │                  │  │                │
│ overrides:     │  │ overrides:     │  │ overrides:       │  │ overrides:     │
│ getBonus() 5%  │  │                │  │ getTax() 10% TDS │  │ getTax() = 0   │
└────────────────┘  └────────────────┘  └──────────────────┘  └────────────────┘

Main  ──uses──►  PayrollSystem  ──has a──►  List<Employee>
                       │
                       └──uses──►  FileStorage  ──reads/writes──►  employees.csv

Main  ──uses──►  PdfExporter  ──creates──►  payslips/payslip_<ID>.pdf
```

**Separation of responsibility:**
- `Main` handles only input and output.
- `PayrollSystem` manages the list of employees.
- `FileStorage` only reads and writes the file.
- `PdfExporter` only creates PDF files.
- `Employee` and its child classes handle only employee data and salary logic.

---

## OOP Concepts Used

| Concept | Where it is used |
|---|---|
| **Abstraction** | `Employee` is an abstract class. `calculateSalary()`, `getType()` and `toFileLine()` are abstract, so every child class must provide its own version. |
| **Inheritance** | Four classes extend `Employee` and reuse its fields and methods (id, name, payslip, net salary). |
| **Encapsulation** | All fields are `private` and are accessed only through getters and setters. |
| **Polymorphism** | `PayrollSystem` stores a `List<Employee>`. Calling `getNetSalary()` automatically uses the right `calculateSalary()`, `getBonus()` and `getTax()` for each employee type (method overriding / runtime polymorphism). |

---

## Other Java Concepts Used

| Concept | Where |
|---|---|
| File handling (`BufferedReader`, `BufferedWriter`) | `FileStorage` |
| try-with-resources (closes the file automatically) | `FileStorage.save()` and `load()` |
| Exception handling (`try-catch`) | Input validation in `Main`, reading the file in `FileStorage` |
| Collections (`ArrayList`, `List`) | `PayrollSystem` |
| Sorting with `Comparator` | `PayrollSystem.displaySortedByName()` and `displaySortedBySalary()` |
| Using an external library (`.jar` on the classpath) | `PdfExporter` uses OpenPDF |

---

## How to Run

**Requirement:** Java 17 or above

From the project folder:

**Windows (PowerShell / Command Prompt):**
```
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" Main
```

**Linux / macOS:**
```
javac -cp "lib/*" -d out src/*.java
java -cp "out:lib/*" Main
```

> The classpath separator is `;` on Windows and `:` on Linux/macOS. Keep the quotes around `"lib/*"`.

`employees.csv` and the `payslips/` folder are created in the folder you run the command from.
To start again with fresh sample data, delete `employees.csv`.

**In an IDE:**
- **VS Code** (with Extension Pack for Java): open the folder and run `Main.java`. Jars in `lib/` are picked up automatically.
- **IntelliJ IDEA:** open the folder, right-click `lib/openpdf-1.3.30.jar` → **Add as Library**, then run `Main.java`.

---

## Sample Output

```
First run: sample employees added.

===== EMPLOYEE PAYROLL SYSTEM =====
1. Add Employee
2. View All Employees
3. Search Employee by ID
4. Update Employee
5. Remove Employee
6. Generate Payslip
7. Sort Employees
8. Show Total Payroll
0. Exit
Enter your choice: 7

Sort by:
1. Name (A to Z)
2. Net Salary (highest first)
Enter option: 2

---------------------------------------------------------------------
ID     Name               Department     Type         Net Salary
---------------------------------------------------------------------
101    Rahul Sharma       IT             Full-Time      56700.00
102    Priya Verma        HR             Full-Time      42000.00
104    Karan Mehta        IT             Contract       40500.00
103    Amit Das           Support        Part-Time      20000.00
105    Sneha Roy          Marketing      Intern         15000.00
---------------------------------------------------------------------
Total employees: 5
```

**Payslip (option 6):**

```
+----------------------------------------+
|                PAYSLIP                 |
+----------------------------------------+
| Employee ID    : 104                   |
| Name           : Karan Mehta           |
| Department     : IT                    |
| Type           : Contract              |
+----------------------------------------+
| Basic Salary   :              45000.00 |
| Bonus          :                  0.00 |
| Gross Salary   :              45000.00 |
| Tax            :               4500.00 |
+----------------------------------------+
| NET SALARY     :              40500.00 |
+----------------------------------------+
```

**Saved file (`employees.csv`):**

```
Full-Time,101,Rahul Sharma,IT,60000.0
Full-Time,102,Priya Verma,HR,40000.0
Part-Time,103,Amit Das,Support,80,250.0
Contract,104,Karan Mehta,IT,45000.0
Intern,105,Sneha Roy,Marketing,15000.0
```

---

## Future Enhancements

- Store data in a MySQL database using JDBC instead of a CSV file
- Add a login for Admin and HR users
- Add a graphical interface (JavaFX or Swing)
- Email the payslip PDF to the employee
- Use Maven to manage the OpenPDF library instead of keeping the jar in `lib/`
