# Java Stream API – Day 2 Interview Preparation
## Advanced transformations: `map()`, `flatMap()`, `mapMulti()` and nested collections
---

# Interview Questions

1. What is the difference between `map()` and `flatMap()`?
2. Why do we need `flatMap()`? Give a practical backend example.
3. What are the resulting types of `map()` and `flatMap()`?
4. Can `flatMap()` flatten more than two levels of nested collections?
5. What happens if the mapper passed to `flatMap()` returns an empty stream?
6. Can a `flatMap()` mapper return `null`?
7. How is `Optional` related to `flatMap()`?
8. What is `mapMulti()`?
9. What is the difference between `flatMap()` and `mapMulti()`?
10. Is `mapMulti()` available in Java 8?
11. How does `distinct()` identify duplicate objects?
12. Does `distinct()` preserve encounter order?
13. What is the difference between filtering before and after `flatMap()`?
14. How would you flatten order line items in a backend service?
15. Can `flatMap()` be used with arrays?
16. What are common mistakes when using `flatMap()`?
17. Does `flatMap()` execute immediately?
18. Is `mapMulti()` always more efficient than `flatMap()`?
19. How would you get unique product names from all customer orders?
20. What is the difference between flattening and grouping?

---

# Solutions

## 1. What is the difference between `map()` and `flatMap()`?

**Explanation**

`map()` transforms each input element into one output element. `flatMap()` transforms each input element into a stream of zero or more elements and flattens those streams into one stream.

For orders containing product lists, `map()` can retain a nested structure, while `flatMap()` gives one stream of products.

**Example**

```java
List<List<String>> lists = List.of(
    List.of("A", "B"),
    List.of("C", "D")
);

List<List<String>> mapped = lists.stream()
    .map(List::stream)
    .map(Stream::toList)
    .toList();

List<String> flattened = lists.stream()
    .flatMap(List::stream)
    .toList();

System.out.println(flattened);
```

Output:

```text
[A, B, C, D]
```

## 2. Why do we need `flatMap()`? Give a practical backend example.

**Explanation**

We need `flatMap()` when each source element contains multiple values that should be processed as one sequence. It is common when flattening order line items, customer orders, user roles, or transaction entries.

**Example – Extract all products from orders**

```java
List<Product> allProducts = orders.stream()
    .flatMap(order -> order.products().stream())
    .toList();
```

This gives one stream containing every product from every order.

## 3. What are the resulting types of `map()` and `flatMap()`?

**Explanation**

If the mapper passed to `map()` returns `R`, the result is `Stream<R>`. If the mapper passed to `flatMap()` returns `Stream<R>`, the result is also `Stream<R>`, with the nested streams flattened.

**Example**

```java
List<List<String>> names = List.of(
    List.of("A", "B"),
    List.of("C")
);

Stream<List<String>> nested = names.stream()
    .map(list -> list.stream().toList());

Stream<String> flat = names.stream()
    .flatMap(List::stream);
```

The first stream contains lists. The second contains strings.

## 4. Can `flatMap()` flatten more than two levels of nested collections?

**Explanation**

Yes. Chain `flatMap()` for each nested level.

**Example – Customers contain orders, and orders contain products**

```java
List<Product> allProducts = customers.stream()
    .flatMap(customer -> customer.orders().stream())
    .flatMap(order -> order.products().stream())
    .toList();
```

## 5. What happens if the mapper passed to `flatMap()` returns an empty stream?

**Explanation**

That input element contributes no output elements. `Stream.empty()` is useful when a transformation conditionally emits zero or more values.

**Example**

```java
List<String> result = names.stream()
    .flatMap(name -> name.isBlank()
        ? Stream.empty()
        : Stream.of(name.toUpperCase()))
    .toList();
```

Blank names contribute nothing to the result.

## 6. Can a `flatMap()` mapper return `null`?

**Explanation**

No. The mapper should return a non-null Stream. Returning `null` can cause a `NullPointerException`. Return `Stream.empty()` when there are no values to emit.

**Correct pattern**

```java
.flatMap(value -> value == null
    ? Stream.empty()
    : Stream.of(value))
```

## 7. How is `Optional` related to `flatMap()`?

**Explanation**

`Optional` also provides `map()` and `flatMap()`. `Optional.map()` wraps the mapped value, while `Optional.flatMap()` is used when the mapping function already returns an Optional, avoiding nested `Optional<Optional<T>>`.

Since Java 9, `Optional.stream()` lets us flatten present values from a stream of Optionals.

**Example**

```java
List<Optional<String>> optionals = List.of(
    Optional.of("amit@example.com"),
    Optional.empty(),
    Optional.of("priya@example.com")
);

List<String> emails = optionals.stream()
    .flatMap(Optional::stream)
    .toList();
```

Output:

```text
[amit@example.com, priya@example.com]
```

## 8. What is `mapMulti()`?

**Explanation**

`mapMulti()` is an intermediate Stream operation introduced in Java 16. It lets a mapper emit zero or more output values directly to a downstream consumer, without explicitly creating a Stream for every input.

**Example**

```java
List<String> productNames = orders.stream()
    .<String>mapMulti((order, downstream) ->
        order.products().forEach(product ->
            downstream.accept(product.name())))
    .toList();
```

## 9. What is the difference between `flatMap()` and `mapMulti()`?

**Explanation**

Both support zero-to-many transformations.

- With `flatMap()`, the mapper returns a Stream for each input, and the framework flattens those streams.
- With `mapMulti()`, values are emitted directly to a downstream consumer.

`mapMulti()` can be convenient for imperative one-to-many transformations. It is not guaranteed to be faster; benchmark the actual workload.

**Equivalent examples**

```java
List<String> viaFlatMap = orders.stream()
    .flatMap(order -> order.products().stream())
    .map(Product::name)
    .toList();

List<String> viaMapMulti = orders.stream()
    .<String>mapMulti((order, downstream) ->
        order.products().forEach(p ->
            downstream.accept(p.name())))
    .toList();
```

## 10. Is `mapMulti()` available in Java 8?

**Explanation**

No. `mapMulti()` was introduced in Java 16. `map()` and `flatMap()` are Java 8 APIs. `Optional.stream()` was introduced in Java 9.

## 11. How does `distinct()` identify duplicate objects?

**Explanation**

For object streams, `distinct()` uses `equals()` to determine equality. Therefore, custom domain classes should implement `equals()` and `hashCode()` consistently if distinctness should be based on selected fields.

If uniqueness should be based only on a key such as product ID, consider collecting into a map keyed by that ID.

**Example**

```java
List<String> uniqueNames = products.stream()
    .map(Product::name)
    .distinct()
    .toList();
```

For custom objects, ensure their equality semantics match the business definition of duplicate.

## 12. Does `distinct()` preserve encounter order?

**Explanation**

For an ordered stream, `distinct()` preserves the first occurrence of each distinct element. For an unordered stream, there is no encounter-order guarantee. Maintaining stability can have a cost in parallel pipelines.

## 13. What is the difference between filtering before and after `flatMap()`?

**Explanation**

Filtering before flattening filters the parent elements. Filtering after flattening filters the child elements. These represent different business rules.

**Example A – Select orders whose total exceeds 10,000, then include all their products**

```java
orders.stream()
    .filter(order -> order.total() > 10_000)
    .flatMap(order -> order.products().stream());
```

**Example B – Select individual products priced above 10,000**

```java
orders.stream()
    .flatMap(order -> order.products().stream())
    .filter(product -> product.price() > 10_000);
```

The two pipelines are not equivalent.

## 14. How would you flatten order line items in a backend service?

**Explanation**

Start with the collection of orders, use `flatMap()` to turn each order's line-item collection into one stream, and then apply the required filters and aggregations. This is useful for reports such as total quantity sold per product or extracting successful transaction entries.

**Example**

```java
Map<String, Long> quantityByProduct = orders.stream()
    .flatMap(order -> order.lineItems().stream())
    .collect(Collectors.groupingBy(
        LineItem::productCode,
        Collectors.summingLong(LineItem::quantity)
    ));
```

## 15. Can `flatMap()` be used with arrays?

**Explanation**

Yes. Convert each array to a stream using `Arrays.stream()`.

**Example**

```java
String[][] data = {
    {"A", "B"},
    {"C", "D"}
};

List<String> result = Arrays.stream(data)
    .flatMap(Arrays::stream)
    .toList();
```

For primitive arrays, use `IntStream`, `LongStream`, or `DoubleStream` variants.

## 16. What are common mistakes when using `flatMap()`?

**Explanation**

Common mistakes include:

- Returning `null` instead of an empty stream.
- Filtering parent records when intending to filter child records.
- Forgetting that flattening removes the nested grouping structure.
- Using `map()` when a flattened result is required.
- Accidentally losing parent context needed later in the pipeline.

## 17. Does `flatMap()` execute immediately?

**Explanation**

No. It is an intermediate operation, so it is lazy. The pipeline is evaluated when a terminal operation such as `toList()`, `collect()`, `count()`, or `forEach()` is invoked.

## 18. Is `mapMulti()` always more efficient than `flatMap()`?

**Explanation**

No. It may avoid creating many short-lived Stream objects in some workloads, but performance depends on the transformation and runtime. Choose the clearer operation first and benchmark if performance is important.

## 19. How would you get unique product names from all customer orders?

**Explanation**

Flatten customers into orders, flatten orders into products, map products to names, and then apply `distinct()` and `sorted()`.

**Solution**

```java
List<String> names = customers.stream()
    .flatMap(customer -> customer.orders().stream())
    .flatMap(order -> order.products().stream())
    .map(Product::name)
    .distinct()
    .sorted()
    .toList();
```

## 20. What is the difference between flattening and grouping?

**Explanation**

Flattening combines nested elements into one stream and discards the parent-child grouping unless that context is explicitly retained. Grouping organizes elements into buckets based on a key, typically using `Collectors.groupingBy()`.

Use flattening when you need one combined sequence. Use grouping when you need to preserve categories such as account ID, department, or transaction status.

---
