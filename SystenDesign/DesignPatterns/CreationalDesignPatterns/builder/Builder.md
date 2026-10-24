# Builder Pattern

## Intent
Separate the construction of a complex object from its representation, so the **same construction process** can create **different representations**.

## Problem It Solves
Some objects require many optional parameters or a multi-step assembly process (e.g., a pizza with a crust, sauce, toppings, and baking instructions). A single "telescoping" constructor with a dozen parameters (`new Pizza(size, crust, sauce, cheese, pepperoni, mushrooms, ...)`) becomes unreadable and error-prone (easy to swap two `boolean` args by mistake). Builder pulls the step-by-step construction logic out into a dedicated object, and lets a `Director` reuse the same steps to build different variations of the product.

## Structure (Classic GoF form)
```
   Director                     Builder (interface)              Product
+----------------+          +----------------------+          +-----------+
| - builder      |--------->| + buildPartA()        |          |           |
| + construct()  |          | + buildPartB()        |          +-----------+
+----------------+          | + getResult(): Product|
                             +----------------------+
                                        ^
                              +---------+---------+
                              |                   |
                       ConcreteBuilderA     ConcreteBuilderB
                       (builds Product      (builds Product
                        variant A)           variant B)
```

- `Product` — the complex object being built.
- `Builder` — declares the construction steps common to all representations.
- `ConcreteBuilder` — implements the steps and assembles/returns a specific `Product`.
- `Director` — calls the builder's steps in a specific sequence; the client only interacts with the `Director` and the resulting `Product`.

> **Note:** Modern Java code often uses a simplified "fluent builder" (a static nested `Builder` class with chained setters, as popularized by Joshua Bloch's *Effective Java*) instead of a separate `Director`. This directory demonstrates the classic GoF form (`Director` + interchangeable `Builder`s) because it more clearly shows the pattern's intent: the same director logic can produce different product variants just by swapping the builder.

## Sample in This Package
Scenario: building different kinds of `Pizza` objects.

- `Pizza.java` — the `Product`.
- `PizzaBuilder.java` — the `Builder` interface (`buildDough`, `buildSauce`, `buildTopping`, `getResult`).
- `MargheritaPizzaBuilder.java`, `PepperoniPizzaBuilder.java` — `ConcreteBuilder`s.
- `Waiter.java` — the `Director`; knows the *order* of steps but not the details of any specific pizza.
- `BuilderDemo.java` — shows the same `Waiter` producing two different pizzas just by swapping the builder.

## When to Use
- Construction of a complex object should be independent of the parts that make it up and how they're assembled.
- The construction process must allow different representations of the object being built.
- You want to avoid a telescoping constructor / large parameter list.

## Pros
- Lets you construct objects step-by-step, defer steps, or run steps recursively.
- Reuses the same construction code across different representations of the product.
- Isolates complex construction logic from the product's business logic (Single Responsibility Principle).

## Cons
- Requires creating a separate `Builder` (and often `Director`) per product, which increases the number of classes.
- Overkill for objects with only one or two simple constructor parameters.

## Builder vs Abstract Factory
Both hide construction details, but Builder focuses on constructing one **complex object step-by-step**, possibly leaving intermediate state accessible; Abstract Factory returns a **family of related objects immediately**, typically in a single call, with no notion of a multi-step build.
