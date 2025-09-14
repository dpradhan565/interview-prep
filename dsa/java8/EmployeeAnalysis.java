import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

class Employee {
    private int id;
    private String name;
    private String department;
    private double salary;

    // Constructor
    public Employee(int id, String name, String department, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    Employee(String toUpperCase, double salary) {
        this.name = toUpperCase;
        this.salary = salary;
        throw new UnsupportedOperationException("Not supported yet.");
    }

    // Getters
    public String getDepartment() {
        return department;
    }

    public double getSalary() {
        return salary;
    }

    public String getName() {
        return name;
    }

    // toString for easy printing
    @Override
    public String toString() {
        return name + " (" + department + ", ₹" + salary + ")";
    }
}

public class EmployeeAnalysis {
    public static void main(String[] args) {
        List<Employee> employees = Arrays.asList(
            new Employee(1, "Alice", "HR", 50000),
            new Employee(2, "Bob", "IT", 70000),
            new Employee(3, "Charlie", "HR", 60000),
            new Employee(4, "David", "Finance", 80000),
            new Employee(5, "Eve", "IT", 90000),
            new Employee(6, "Frank", "Finance", 75000)
        );

        // 1. Find highest paid employee in each department
        Map<String, Optional<Employee>> highestPaidByDept = employees.stream()
            .collect(Collectors.groupingBy(
                Employee::getDepartment
               // Collectors.maxBy(Comparator.comparingDouble(Employee::getSalary))
            ));

        // Print results
        highestPaidByDept.forEach((dept, emp) ->
            System.out.println("Highest paid in " + dept + ": " + emp.orElse(null))
        );

        //2. List employees in each department
        Map<String, List<Employee>> employeesByDept = employees.stream()
            .collect(Collectors.groupingBy(Employee::getDepartment));
        employeesByDept.forEach((dept, empList) -> {
            System.out.println("Employees in " + dept + ": " + empList);
        });

        //3. Average salary by department
        Map<String, Double> avgSalaryByDept = employees.stream()
            .collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.averagingDouble(Employee::getSalary)
            ));
        avgSalaryByDept.forEach((dept, avg) -> {
            System.out.println("Average salary in " + dept + ": ₹" + avg);
        });

        //4. Employees with salary > 10000, names in uppercase, sorted by name in descending order
        List<List<Employee>> input = Arrays.asList( employees, employees // Example input with two lists
        );
        
    List<Employee> result = input.stream()
    .flatMap(List::stream)
    .filter(e -> e.getSalary() > 10000)
    .map(e -> new Employee(e.getName().toUpperCase(), e.getSalary())) // assuming constructor
    .sorted(Comparator.comparing(Employee::getName).reversed())
    .collect(Collectors.toList());

    }
}
