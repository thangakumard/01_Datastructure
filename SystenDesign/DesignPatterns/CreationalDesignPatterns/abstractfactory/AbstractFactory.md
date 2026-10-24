# Abstract Factory Pattern

## Intent
Provide an interface for creating **families of related or dependent objects** without specifying their concrete classes.

## Problem It Solves
Imagine a cross-platform UI toolkit that must render a consistent look-and-feel: Windows widgets should never mix with Mac widgets. If client code creates `new WindowsButton()` and `new MacCheckbox()` directly, it can accidentally combine incompatible product families and scatters `new` calls (and platform `if` checks) throughout the codebase. Abstract Factory groups the creation of a whole *family* of related products behind one factory interface, guaranteeing the products it returns are always compatible with each other.

## Structure
```
        AbstractFactory                     AbstractProductA   AbstractProductB
     +--------------------+                +----------------+ +----------------+
     | + createButton()   |--------------->|                | |                |
     | + createCheckbox() |--------------->+----------------+ +----------------+
     +--------------------+                        ^                  ^
              ^                                    |                  |
     +--------+---------+                +---------+------+  +--------+-------+
     |                  |                |ConcreteProductA1|  |ConcreteProductB1|
WindowsFactory       MacFactory          |ConcreteProductA2|  |ConcreteProductB2|
+----------------+  +----------------+   +-----------------+  +-----------------+
| createButton() |  | createButton() |
| createCheckbox()| | createCheckbox()|
+----------------+  +----------------+
```

- `AbstractFactory` — declares creation methods for each kind of product in the family (`createButton()`, `createCheckbox()`).
- `ConcreteFactory` — implements those methods, always returning products from the *same* family (e.g., `WindowsFactory` only ever returns Windows-flavored products).
- `AbstractProduct` — interface for one kind of product (`Button`, `Checkbox`).
- `ConcreteProduct` — a specific product tied to a specific family (`WindowsButton`, `MacButton`, ...).
- Client code is written entirely against `AbstractFactory` and `AbstractProduct` interfaces.

## Sample in This Package
Scenario: a GUI toolkit that renders either a Windows-style or a Mac-style `Button` + `Checkbox`, guaranteed to match.

- `Button.java`, `Checkbox.java` — abstract products.
- `WindowsButton.java`, `WindowsCheckbox.java` — Windows product family.
- `MacButton.java`, `MacCheckbox.java` — Mac product family.
- `GUIFactory.java` — the abstract factory interface.
- `WindowsFactory.java`, `MacFactory.java` — concrete factories, one per family.
- `AbstractFactoryDemo.java` — client (`Application`) that renders a UI using only `GUIFactory`, with no knowledge of which OS family is active.

## When to Use
- A system needs to be independent of how its products are created, composed, and represented.
- A system must work with multiple families of related products, and only one family should be used at a time.
- You want to enforce that a group of related products are always used together.

## Pros
- Guarantees compatibility among products created by the same factory.
- Isolates concrete classes from client code.
- Adding a whole new product family only requires adding a new factory implementation (Open/Closed Principle at the family level).

## Cons
- Adding a *new kind of product* (e.g., a `Scrollbar`) requires changing the `AbstractFactory` interface and every concrete factory — this is harder than with plain Factory Method.
- More classes/interfaces than Factory Method, which can be overkill if there's only ever one product family.

## Abstract Factory vs Factory Method
Abstract Factory is often implemented **using multiple Factory Methods** — each creation method on `GUIFactory` is itself a factory method. The distinction is scope: Factory Method produces one product; Abstract Factory produces a whole family of related products through one object.
