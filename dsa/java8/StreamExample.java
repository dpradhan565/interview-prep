import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class StreamExample {

    public static void main(String[] args) {


        String s = "aaebcd";
        Optional<Character> firstUnique = s.chars()
        .mapToObj(c -> (char) c)
        .collect(Collectors.groupingBy(Function.identity(),LinkedHashMap::new, Collectors.counting()))
        .entrySet()
        .stream()
        .filter(e -> e.getValue() == 1)
        .map(Map.Entry::getKey)
        .findFirst();

        Optional<Character> firstRepeating = s.chars()
        .mapToObj(c -> (char) c)
        .collect(Collectors.groupingBy(Function.identity(),LinkedHashMap::new, Collectors.counting()))
        .entrySet()
        .stream()
        .filter(e -> e.getValue() > 1)
        .map(Map.Entry::getKey)
        .findFirst();


        List<String> names = Arrays.asList("Amit", "Rahul", "Sneha", "Anjali", "Ravi");

        // Filter names that start with 'A', convert to uppercase, and collect to a list
        List<String> filteredNames = names.stream()
                .filter(name -> name.startsWith("A"))
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        System.out.println("Filtered Names: " + filteredNames);

        // Count names with length > 4
        long count = names.stream()
                .filter(name -> name.length() > 4)
                .count();

        System.out.println("Names with length > 4: " + count);
        String aName = names.stream().filter(name -> name.startsWith("A")).findFirst().get();

        //Employee example
        List<Employee> employees = Arrays.asList(
                new Employee("John", "HR", 25),
                new Employee("Jane", "Finance", 30),
                new Employee("Jack", "IT", 28),
                new Employee("Jill", "HR", 35),
                new Employee("Arun", "HR", 22)
        );
        System.out.println("Employee example");
        employees.stream().filter(employee -> employee.getDepartment().equals("HR"))
                .map(Employee::getName)
                .forEach(System.out::println);

                // Grouping employees by department and filtering by age
        Map<String,List<Employee>> map = employees.stream().filter(employee -> employee.getAge()<30).collect(Collectors.groupingBy(Employee::getDepartment));
        map.forEach((department, employeeList) -> {
            System.out.println("Department: " + department);
            employeeList.forEach(employee -> System.out.println("Employee Name: " + employee.getName()+" Age: "+employee.getAge()));
        });

        //sorting integer example 
        List<Integer> numbers = Arrays.asList(5, 3, 8, 1, 4);
        List<Integer> sortedNumbers = numbers.stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
        System.out.println("Sorted Numbers: " + sortedNumbers);
            Optional<Integer> result = numbers.stream().max(Comparator.naturalOrder());
            result.ifPresent( a -> System.out.println("Result = "+a));

    }
}
 class Employee {
    String name;
    String department;
    int age;

    public Employee(String name, String department,int age) {
        this.name = name;
        this.department = department;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
    public String getDepartment() {
        return department;
    }

}