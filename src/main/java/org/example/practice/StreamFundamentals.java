package org.example.practice;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class StreamFundamentals {

    record Employee(int id, String name, String department, double salary) {}

    private static final List<Employee> EMPLOYEES = List.of(
            new Employee(1, "Amit", "IT", 70000),
            new Employee(2, "Rahul", "HR", 50000),
            new Employee(3, "Priya", "IT", 85000),
            new Employee(4, "Neha", "Finance", 60000),
            new Employee(5, "Raj", "IT", 45000),
            new Employee(6, "Sara", "HR", 75000),
            new Employee(7, "Karan", "Finance", 60000),
            new Employee(8, "Amit", "Finance", 80000)
    );

    public static void main(String[] args) {
        basicOperations();
        terminalOperations();
        sortingExamples();
        // Run the exercise solutions after trying on your own.
        // exerciseSolutions();
    }

    private static void basicOperations() {

        // filter(): keep only matching elements.
        System.out.println("Salary > 60000: " + EMPLOYEES.stream()
                .filter(e -> e.salary() > 60000).toList());

        // map(): transform Employee into String.
        System.out.println("Names: " + EMPLOYEES.stream()
                .map(Employee::name).toList());

        // distinct(): uses equals() and hashCode() to identify duplicates.
        System.out.println("Unique names: " + EMPLOYEES.stream()
                .map(Employee::name).distinct().toList());

        // sorted(): natural ordering of Strings.
        System.out.println("IT names sorted: " + EMPLOYEES.stream()
                .filter(e -> e.department().equals("IT"))
                .map(Employee::name).sorted().toList());
    }

    private static void terminalOperations() {

        // count() returns long.
        long total = EMPLOYEES.stream().count();
        long itCount = EMPLOYEES.stream()
                .filter(e -> e.department().equals("IT")).count();
        System.out.println("Total employees: " + total);
        System.out.println("IT employees: " + itCount);

        // findFirst() returns Optional because the stream may be empty.
        Optional<Employee> first = EMPLOYEES.stream().findFirst();
        first.ifPresent(e -> System.out.println("First employee: " + e));

        String firstEligibleIt = EMPLOYEES.stream()
                .filter(e -> e.department().equals("IT"))
                .filter(e -> e.salary() > 60000)
                .findFirst()
                .map(Employee::name)
                .orElse("Not Found");
        System.out.println("First eligible IT employee: " + firstEligibleIt);

        // anyMatch() returns true if at least one element matches.
        boolean hasHr = EMPLOYEES.stream()
                .anyMatch(e -> e.department().equals("HR"));
        boolean hasSalaryAbove100k = EMPLOYEES.stream()
                .anyMatch(e -> e.salary() > 100000);
        System.out.println("Any HR employee? " + hasHr);
        System.out.println("Any salary > 100000? " + hasSalaryAbove100k);
    }

    private static void sortingExamples() {

        List<Integer> numbers = List.of(5, 2, 8, 1, 3);
        System.out.println("Natural ascending: " + numbers.stream().sorted().toList());
        System.out.println("Reverse: " + numbers.stream()
                .sorted(Comparator.reverseOrder()).toList());

        // comparing(): sort by extracted key, salary ascending.
        System.out.println("Salary ascending: " + EMPLOYEES.stream()
                .sorted(Comparator.comparing(Employee::salary)).toList());

        // comparingDouble(): primitive-specialized key extractor.
        System.out.println("Salary descending: " + EMPLOYEES.stream()
                .sorted(Comparator.comparingDouble(Employee::salary).reversed())
                .toList());

        // comparingInt(): useful for primitive int fields.
        System.out.println("ID descending: " + EMPLOYEES.stream()
                .sorted(Comparator.comparingInt(Employee::id).reversed()).toList());

        /*
         thenComparing(): If after sorting few objects have same rank or the value and after that on which basis
         further comparison should be done department asc, salary desc, name asc.
        */
        Comparator<Employee> multiLevel = Comparator
                .comparing(Employee::department)
                .thenComparing(Comparator.comparingDouble(Employee::salary).reversed())
                .thenComparing(Employee::name);
        System.out.println("Multi-level sort: " + EMPLOYEES.stream()
                .sorted(multiLevel).toList());

        // Custom Comparator: salary descending, then name ascending.
        Comparator<Employee> custom = (e1, e2) -> {
            int bySalary = Double.compare(e2.salary(), e1.salary());
            return bySalary != 0 ? bySalary : e1.name().compareTo(e2.name());
        };
        System.out.println("Custom sort: " + EMPLOYEES.stream().sorted(custom).toList());

        // Null handling for extracted keys.
        List<String> names = Arrays.asList("Rahul", null, "Amit", "Neha");
        System.out.println("Nulls last: " + names.stream()
                .sorted(Comparator.nullsLast(Comparator.naturalOrder())).toList());
        System.out.println("Nulls first: " + names.stream()
                .sorted(Comparator.nullsFirst(Comparator.naturalOrder())).toList());
    }

     /*
         * PRACTICE PROBLEMS
         * 1. Return all employees earning more than 60,000.
         * 2. Return employee names in uppercase, alphabetically.
         * 3. Find the second-highest distinct salary.
         * 4. Check whether any employee belongs to "Finance".
         * 5. Return the first employee whose salary exceeds 80,000.
         *

      */

    private static void exerciseSolutions() {

        // 1. Count employees in IT.
        long itCount = EMPLOYEES.stream()
                .filter(e -> e.department().equals("IT")).count();
        System.out.println("1) IT count = " + itCount);

        // 2. Find the first employee earning at least 75,000.
        Optional<Employee> first75k = EMPLOYEES.stream()
                .filter(e -> e.salary() >= 75000).findFirst();
        System.out.println("2) First salary >= 75000 = " + first75k);

        // 3. Check whether any Finance employee earns more than 70,000.
        boolean financeAbove70k = EMPLOYEES.stream()
                .anyMatch(e -> e.department().equals("Finance") && e.salary() > 70000);
        System.out.println("3) Finance salary > 70000? " + financeAbove70k);

        // 4. Find top three earners.
        List<Employee> topThree = EMPLOYEES.stream()
                .sorted(Comparator.comparingDouble(Employee::salary).reversed())
                .limit(3).toList();
        System.out.println("4) Top three = " + topThree);

        // 5. Sort by department asc, salary desc, name asc.
        List<Employee> sorted = EMPLOYEES.stream()
                .sorted(Comparator.comparing(Employee::department)
                        .thenComparing(Comparator.comparingDouble(Employee::salary).reversed())
                        .thenComparing(Employee::name))
                .toList();
        System.out.println("5) Multi-level sorted = " + sorted);
    }
}
