# Prototype Pattern

## Intent
Specify the kinds of objects to create using a **prototypical instance**, and create new objects by **copying (cloning)** this prototype rather than by instantiating a class directly.

## Problem It Solves
Creating an object from scratch can be expensive (e.g., it requires a database query, heavy computation, or complex initialization) or the exact class of the object to create isn't known until runtime. If you already have a similar, fully-configured object, it's often cheaper and simpler to **clone** it and tweak the copy than to rebuild an equivalent object field-by-field via `new` + a long chain of setters.

## Structure
```
        Prototype (interface)
     +------------------------+
     | + clone(): Prototype   |
     +------------------------+
                ^
     +----------+-----------+
     |                      |
ConcretePrototypeA    ConcretePrototypeB
+-------------------+ +-------------------+
| + clone()         | | + clone()         |
| returns a copy     | | returns a copy     |
| of itself          | | of itself          |
+-------------------+ +-------------------+
```

- `Prototype` — declares a `clone()` method.
- `ConcretePrototype` — implements `clone()`, typically by copying its own fields into a new instance of the same class.
- Client code calls `clone()` on an existing object instead of calling `new ConcreteClass(...)`, so it does not need to know the object's concrete class.

## Shallow vs Deep Copy
- **Shallow copy** — copies primitive fields directly and copies *references* to any mutable object fields, so the clone and the original still share the same nested objects.
- **Deep copy** — recursively clones mutable object fields too, so the clone is fully independent of the original.
This directory's `Rectangle` demonstrates a deep-copy pitfall: it holds a mutable `Color` reference and deliberately clones it too, alongside a comment explaining why a naive `super.clone()` alone would not be enough if `Color` were mutable and shared.

## Sample in This Package
Scenario: a graphics editor that duplicates existing `Shape` objects instead of re-specifying all their properties.

- `Shape.java` — abstract `Prototype`, implements `Cloneable` and declares `clone()`.
- `Circle.java` — `ConcretePrototype` with radius and color.
- `Rectangle.java` — `ConcretePrototype` with width, height, and color; illustrates deep-copying a mutable field.
- `PrototypeDemo.java` — clones existing shapes, modifies the clones, and shows the originals are unaffected.

## When to Use
- The classes to instantiate are specified at runtime (e.g., loaded dynamically).
- Creating a new instance is more expensive than copying an existing, similar one.
- You want to avoid a large hierarchy of factory classes that parallels the hierarchy of products (Prototype lets any configured instance act as its own factory).

## Pros
- Adds and removes products at runtime by registering/deregistering prototype instances.
- Reduces subclassing compared to Factory Method — you configure an instance once, then clone it, instead of writing a `ConcreteCreator` per variation.
- Can be significantly cheaper than constructing an object from scratch when initialization is expensive.

## Cons
- Cloning objects that contain circular references or complex object graphs can be tricky to implement correctly (deep vs. shallow copy bugs are a common source of hard-to-find defects).
- Every subclass that participates in cloning must implement `clone()` correctly, which can be easy to forget when new mutable fields are added.

## Prototype vs Builder
Builder constructs a complex object step-by-step from raw parts; Prototype produces a new object by **copying an existing, already-built** object. Prototype is preferred when "mostly-similar to something I already have" is cheaper than "built fresh from parts."
