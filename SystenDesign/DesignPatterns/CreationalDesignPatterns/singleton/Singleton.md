# Singleton Pattern

## Intent
Ensure a class has only **one instance** and provide a global point of access to it.

## Problem It Solves
Some objects should exist exactly once in an application — a configuration manager, a connection pool, a logger, a cache. Creating multiple instances would waste resources, cause inconsistent state, or violate the resource's semantics (e.g., two connection pools competing for the same connections).

## Structure
```
+--------------------+
|     Singleton      |
+--------------------+
| - instance: Singleton (static) |
+--------------------+
| - Singleton()      |  <- private constructor
| + getInstance()    |  <- static accessor
+--------------------+
```

- A **private constructor** prevents external instantiation.
- A **private static field** holds the single instance.
- A **public static method** (`getInstance()`) creates the instance on first use (or eagerly) and returns it on every subsequent call.

## Common Implementations
1. **Eager initialization** — instance created at class-load time. Simple, thread-safe by the JVM's class-loading guarantees, but the instance is created even if never used.
2. **Lazy initialization** — instance created on first call to `getInstance()`. Not thread-safe without synchronization.
3. **Thread-safe lazy initialization (double-checked locking)** — synchronizes only during the first creation, using a `volatile` field to prevent instruction reordering issues.
4. **Enum singleton** — the JVM guarantees a single instance per enum constant, and it is serialization-safe and reflection-safe for free. Often considered the most robust approach in Java.

This directory demonstrates the **double-checked locking** approach because it is the most commonly asked about in interviews and shows the concurrency pitfalls explicitly.

## Sample in This Package
- `ConnectionManager.java` — a thread-safe singleton representing a shared database connection manager, implemented with double-checked locking.
- `SingletonDemo.java` — demonstrates that repeated calls to `getInstance()` return the exact same object reference.

## When to Use
- Exactly one instance of a class is needed, and it must be accessible from a well-known access point.
- The instance needs to be extendable by subclassing without changing client code.

## When to Avoid
- It introduces global state, which makes unit testing harder (hidden dependencies).
- It can hide poor design — often dependency injection is a cleaner alternative.
- In multi-threaded / multi-classloader environments, "single instance" guarantees can be subtle (e.g., one instance per classloader, not per JVM).

## Pros
- Controlled access to the sole instance.
- Reduced namespace pollution compared to global variables.
- Lazy initialization saves resources until first use.

## Cons
- Violates the Single Responsibility Principle (the class manages both its own logic and its lifecycle).
- Makes unit testing harder because it introduces hidden, global dependencies.
- Can become a bottleneck if synchronization is not implemented carefully in multi-threaded contexts.
