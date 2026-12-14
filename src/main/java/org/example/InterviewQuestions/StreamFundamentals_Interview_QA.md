# StreamFundamentals — Day 1 Interview Questions and Answers


# INTERVIEW QUESTIONS:
1. What is the Stream API?
2. Collection vs Stream?
3. Intermediate vs terminal operations?
4. What is lazy evaluation?
5. Difference between filter() and map()?
6. What does distinct() use to find duplicates?
7. Explain count()
8. Explain findFirst()
9. Explain anyMatch(), allMatch() and noneMatch()
10. What does sorted() do?
11. Explain Comparator.comparing()
12. comparing() vs comparingInt() / comparingDouble()?
13. How does reversed() work?
14. What is thenComparing()?
15. How do you write a custom Comparator? - MOST IMPORTANT CONCEPT IN REAL WORLD
16. How do you handle nulls while sorting?
17. Is Stream sorting stable?
18. Can a Stream be reused?
19. Does Stream API modify the source Collection?
20. What are short-circuiting operations?
21. Stream.toList() vs Collectors.toList()?

## Try to answer the questions first by yourself


## 1. What is the Stream API?

**Interview answer:**  
"The Stream API, introduced in Java 8, provides a declarative way to process data from collections and other sources. It supports operations such as filtering, mapping, sorting and aggregation through a pipeline. A Stream does not store data; it processes elements from a source and normally does not modify that source."

**Explanation:** A pipeline usually has a source, zero or more intermediate operations, and a terminal operation. Streams are lazy until a terminal operation triggers execution.

**Example:**
```java
List<String> names = employees.stream()
    .filter(e -> e.salary() > 60000)
    .map(Employee::name)
    .toList();
```
**Pitfall:** A Stream is not a Collection. A Collection stores elements; a Stream describes a computation over elements.

## 2. Collection vs Stream?

**Interview answer:**  
"A Collection is a data structure that stores elements. A Stream is a pipeline for processing elements from a source. A Collection can generally be traversed multiple times, whereas a Stream is consumed by a terminal operation and cannot be reused."

| Collection | Stream |
|---|---|
| Stores elements | Processes elements |
| Usually reusable for traversal | Cannot be reused after terminal operation |
| Can expose mutation methods | Does not provide collection mutation methods |
| Data structure | Computation pipeline |

## 3. Intermediate vs terminal operations?

**Interview answer:**  
"Intermediate operations return another Stream and build the pipeline; they are generally lazy. Terminal operations produce a result or side effect and trigger execution."

- Intermediate: `filter()`, `map()`, `distinct()`, `sorted()`, `limit()`.
- Terminal: `collect()`, `toList()`, `count()`, `findFirst()`, `anyMatch()`, `forEach()`.

**Pitfall:** `sorted()` is intermediate; `count()` is terminal.

## 4. What is lazy evaluation?

**Interview answer:**  
"Intermediate operations do not process elements immediately. Java builds the pipeline, and processing begins when a terminal operation is invoked. This enables pipeline optimizations and short-circuiting."

```java
Stream<Employee> stream = employees.stream()
    .filter(e -> {
        System.out.println("Checking " + e.name());
        return e.salary() > 60000;
    });
// Nothing is evaluated yet.
long count = stream.count(); // Evaluation starts here.
```

Avoid relying on side effects inside intermediate operations for required business behavior.

## 5. Difference between `filter()` and `map()`?

**Interview answer:**  
"`filter()` decides whether an element should remain, so it can reduce the number of elements but does not change the element type. `map()` transforms each element into another value and can change the type."

```java
List<Employee> highEarners = employees.stream()
    .filter(e -> e.salary() > 60000).toList();

List<String> names = employees.stream()
    .map(Employee::name).toList();
```

## 6. What does `distinct()` use to find duplicates?

**Interview answer:**  
"`distinct()` returns unique elements based on equality. For objects, `equals()` and `hashCode()` determine whether two objects are considered equal."

**Pitfall:** Define equality according to the business requirement. If employee identity means employee ID, equality should reflect that rather than object identity.

## 7. Explain `count()`.

**Interview answer:**  
"`count()` is a terminal operation that returns the number of elements as a `long`. It is often combined with `filter()` to count only elements matching a condition."

```java
long itCount = employees.stream()
    .filter(e -> e.department().equals("IT"))
    .count();
```

**Pitfall:** Its return type is `long`, not `int`. It consumes the Stream.

## 8. Explain `findFirst()`.

**Interview answer:**  
"`findFirst()` is a short-circuiting terminal operation that returns the first element according to encounter order, wrapped in an `Optional`. Optional is necessary because the Stream may be empty."

```java
Optional<Employee> firstIt = employees.stream()
    .filter(e -> e.department().equals("IT"))
    .findFirst();
```

**Pitfalls:** It returns `Optional<T>`. An ordered sequential Stream respects encounter order. For an unordered Stream, there may be no meaningful guaranteed first element. `findAny()` can return any element and can be useful in parallel processing.

## 9. Explain `anyMatch()`, `allMatch()` and `noneMatch()`.

**Interview answer:**  
"These terminal operations test a predicate and return a boolean. `anyMatch()` checks whether at least one element matches, `allMatch()` checks whether every element matches, and `noneMatch()` checks whether no element matches. They are short-circuiting."

```java
boolean anyHr = employees.stream()
    .anyMatch(e -> e.department().equals("HR"));
boolean allPositive = employees.stream()
    .allMatch(e -> e.salary() > 0);
boolean noneIntern = employees.stream()
    .noneMatch(e -> e.department().equals("Intern"));
```

**Empty Stream behavior:** `anyMatch()` is false; `allMatch()` is true; `noneMatch()` is true. The latter two are examples of vacuous truth.

## 10. What does `sorted()` do?

**Interview answer:**  
"`sorted()` is an intermediate operation. Without an argument, it uses natural ordering and the elements must be comparable. With a Comparator, we can define custom ordering."

```java
List<Integer> asc = numbers.stream().sorted().toList();
List<Integer> desc = numbers.stream()
    .sorted(Comparator.reverseOrder()).toList();
```

**Pitfall:** Sorting can be expensive for large datasets because it generally needs to observe the elements before producing sorted output. For top-N problems, consider whether a bounded priority queue is more suitable.

## 11. Explain `Comparator.comparing()`.

**Interview answer:**  
"`Comparator.comparing()` creates a Comparator from a key-extractor function. It makes sorting objects concise without writing comparison logic manually."

```java
employees.stream()
    .sorted(Comparator.comparing(Employee::name))
    .toList();
```

## 12. `comparing()` vs `comparingInt()` / `comparingDouble()`?

**Interview answer:**  
"`comparing()` works with an object key. The primitive-specialized methods accept primitive key extractors, such as `int` or `double`, and avoid boxing the extracted key."

```java
Comparator<Employee> byId = Comparator.comparingInt(Employee::id);
Comparator<Employee> bySalary = Comparator.comparingDouble(Employee::salary);
```

## 13. How does `reversed()` work?

**Interview answer:**  
"`reversed()` returns a Comparator with the opposite ordering. I can apply it to a key-based Comparator to sort descending."

```java
employees.stream()
    .sorted(Comparator.comparingDouble(Employee::salary).reversed())
    .toList();
```

**Important:** `reversed()` reverses the comparator expression built before it. To reverse only one level, reverse that nested Comparator before passing it to `thenComparing()`.

## 14. What is `thenComparing()`?

**Interview answer:**  
"`thenComparing()` creates multi-level sorting. The next comparator is used only when the previous comparison considers the two elements equal."

```java
Comparator<Employee> order = Comparator
    .comparing(Employee::department)
    .thenComparing(Comparator.comparingDouble(Employee::salary).reversed())
    .thenComparing(Employee::name);
```

Backend example: sort transactions by date descending, amount descending, and transaction ID ascending to get deterministic ordering.

## 15. How do you write a custom Comparator?

**Interview answer:**  
"I can implement Comparator or provide a lambda. The comparison must return a negative value, zero, or a positive value depending on the relative ordering."

```java
Comparator<Employee> custom = (a, b) -> {
    int salaryOrder = Double.compare(b.salary(), a.salary());
    return salaryOrder != 0 ? salaryOrder : a.name().compareTo(b.name());
};
```

Prefer `Integer.compare()`, `Double.compare()` or Comparator factory methods instead of subtracting numeric values, which can overflow.

## 16. How do you handle nulls while sorting?

**Interview answer:**  
"I use `nullsFirst()` or `nullsLast()` to define where null keys should appear, so a nullable key does not cause a NullPointerException."

```java
Comparator<Employee> byName = Comparator.comparing(
    Employee::name,
    Comparator.nullsLast(Comparator.naturalOrder())
);
```

This handles a null name. If the Employee object itself can be null, the outer Comparator also needs null handling.

## 17. Is Stream sorting stable?

**Interview answer:**  
"For ordered Streams, `sorted()` is stable: elements that compare equal retain their encounter order. For unordered Streams, no stability guarantee is made."

For deterministic API ordering or pagination, add a unique tie-breaker such as transaction ID rather than relying only on stability.

## 18. Can a Stream be reused?

**Interview answer:**  
"No. A Stream is intended to be operated on once. After a terminal operation it is consumed. If I need another operation, I create a new Stream from the source."

```java
long count = employees.stream().count();
List<String> names = employees.stream().map(Employee::name).toList();
```

## 19. Does Stream API modify the source Collection?

**Interview answer:**  
"Normally, Stream operations produce results without modifying the source. However, I should not modify a non-concurrent source while it is being traversed, and I avoid side effects in Stream operations."

## 20. What are short-circuiting operations?

**Interview answer:**  
"Short-circuiting operations can stop processing once enough information is available. For example, `anyMatch()` can stop when it finds a match, and `findFirst()` can stop once the first required element is determined."

Examples: `anyMatch()`, `allMatch()`, `noneMatch()`, `findFirst()`, `findAny()`, and the intermediate operation `limit()`.

## 21. `Stream.toList()` vs `Collectors.toList()`?

**Interview answer:**  
"`Stream.toList()` was added in Java 16 and returns an unmodifiable List. `Collectors.toList()` is available since Java 8, but its contract does not guarantee the mutability, concrete type, or thread-safety of the returned List. If I need a mutable ArrayList, I use `Collectors.toCollection(ArrayList::new)`."

```java
List<String> readOnly = names.stream().toList();
List<String> mutable = names.stream()
    .collect(Collectors.toCollection(ArrayList::new));
```
---

