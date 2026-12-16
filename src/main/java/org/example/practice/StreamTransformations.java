package org.example.practice;

import java.util.*;
import java.util.stream.*;

/**
 * Day 2: Advanced Stream Transformations
 */
public class StreamTransformations {
    record Product(int id, String name, String category, double price) {}
    record Order(int id, String customer, List<Product> products) {}
    record Customer(int id, String name, List<Order> orders) {}

    public static void main(String[] args) {
        List<Product> products = List.of(
                new Product(1, "Keyboard", "Electronics", 2500),
                new Product(2, "Mouse", "Electronics", 900),
                new Product(3, "Notebook", "Stationery", 150),
                new Product(4, "Monitor", "Electronics", 12000),
                new Product(5, "Pen", "Stationery", 50)
        );

        List<Order> orders = List.of(
                new Order(101, "Amit", List.of(products.get(0), products.get(1))),
                new Order(102, "Priya", List.of(products.get(2), products.get(3))),
                new Order(103, "Rahul", List.of(products.get(1), products.get(4)))
        );

        List<Customer> customers = List.of(
                new Customer(1, "Amit", List.of(orders.get(0))),
                new Customer(2, "Priya", List.of(orders.get(1))),
                new Customer(3, "Rahul", List.of(orders.get(2)))
        );

        // 1. map(): one input produces one mapped output.
        System.out.println(products.stream().map(Product::name).toList());

        // 2. map() retains the nested structure: Stream<List<String>>.
        List<List<String>> namesByOrder = orders.stream()
                .map(o -> o.products().stream().map(Product::name).toList())
                .toList();
        System.out.println(namesByOrder);

        // 3. flatMap(): flatten nested product lists into one stream.
        List<String> allNames = orders.stream()
                .flatMap(o -> o.products().stream())
                .map(Product::name)
                .toList();
        System.out.println(allNames);

        // 4. Flatten, remove duplicate names, and sort.
        List<String> uniqueSorted = orders.stream()
                .flatMap(o -> o.products().stream())
                .map(Product::name)
                .distinct()
                .sorted()
                .toList();
        System.out.println(uniqueSorted);

        // 5. Filter parent orders by total, then flatten their products.
        List<String> productsInExpensiveOrders = orders.stream()
                .filter(o -> o.products().stream().mapToDouble(Product::price).sum() > 10000)
                .flatMap(o -> o.products().stream())
                .map(Product::name)
                .distinct()
                .toList();
        System.out.println(productsInExpensiveOrders);

        // 6. Flatten three levels: customers -> orders -> products.
        List<String> fromCustomers = customers.stream()
                .flatMap(c -> c.orders().stream())
                .flatMap(o -> o.products().stream())
                .map(Product::name)
                .distinct()
                .sorted()
                .toList();
        System.out.println(fromCustomers);

        // 7. Optional.stream()  with flatMap().
        List<Optional<String>> optionals = List.of(
                Optional.of("amit@example.com"),
                Optional.empty(),
                Optional.of("priya@example.com")
        );
        List<String> emails = optionals.stream()
                .flatMap(Optional::stream)
                .toList();
        System.out.println(emails);

        // 8. mapMulti() : emit zero or more values directly.
        List<String> viaMapMulti = orders.stream()
                .<String>mapMulti((o, downstream) ->
                        o.products().forEach(p -> downstream.accept(p.name())))
                .distinct()
                .toList();
        System.out.println(viaMapMulti);

        // 9. mapMulti(): conditionally emit products.
        List<Product> premium = products.stream()
                .<Product>mapMulti((p, downstream) -> {
                    if (p.price() >= 1000) downstream.accept(p);
                })
                .toList();
        System.out.println(premium);

        // Exercises with solutions.
//        solveExercise1();
//        solveExercise2(orders);
//        solveExercise3(customers);
    }

    // Exercise 1: flatten nested lists, distinct, sort.
    static List<String> solveExercise1() {
        List<List<String>> tags = List.of(
                List.of("java", "backend", "api"),
                List.of("spring", "java"),
                List.of("database", "backend")
        );
        List<String> result = tags.stream()
                .flatMap(Collection::stream)
                .distinct()
                .sorted()
                .toList();
        System.out.println("Exercise 1: " + result);
        return result;
    }

    // Exercise 2: orders over 10,000; return unique product names.
    static List<String> solveExercise2(List<Order> orders) {
        List<String> result = orders.stream()
                .filter(o -> o.products().stream().mapToDouble(Product::price).sum() > 10000)
                .flatMap(o -> o.products().stream())
                .map(Product::name)
                .distinct()
                .sorted()
                .toList();
        System.out.println("Exercise 2: " + result);
        return result;
    }

    // Exercise 3: flatten customers -> orders -> products.
    static List<String> solveExercise3(List<Customer> customers) {
        List<String> result = customers.stream()
                .flatMap(c -> c.orders().stream())
                .flatMap(o -> o.products().stream())
                .map(Product::name)
                .distinct()
                .sorted()
                .toList();
        System.out.println("Exercise 3: " + result);
        return result;
    }
}
