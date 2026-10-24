# Factory Method Pattern

## Intent
Define an interface for creating an object, but let **subclasses decide which class to instantiate**. Factory Method lets a class defer instantiation to subclasses.

## Problem It Solves
Client code often shouldn't be coupled to concrete classes (`new EmailNotification()`), because that hardcodes the choice of implementation. If a new notification type is added later, every place that calls `new` has to change. Factory Method centralizes object creation behind a method that subclasses (or configuration) can override.

## Structure
```
          Creator (abstract)                Product (interface)
        +---------------------+           +------------------+
        | + factoryMethod()   |---------->|                  |
        | + someOperation()   |           +------------------+
        +---------------------+                    ^
                 ^                                  |
    +------------+------------+          +----------+----------+
    |                         |          |                     |
ConcreteCreatorA        ConcreteCreatorB ConcreteProductA  ConcreteProductB
+------------------+   +------------------+
| + factoryMethod()|   | + factoryMethod()|
| returns ProductA  |   | returns ProductB |
+------------------+   +------------------+
```

- `Product` — the common interface for objects the factory method creates.
- `ConcreteProduct` — actual implementations of `Product`.
- `Creator` — declares the factory method, which returns a `Product`. May also contain business logic (`someOperation()`) that uses the product without knowing its concrete type.
- `ConcreteCreator` — overrides the factory method to return a specific `ConcreteProduct`.

## Sample in This Package
Scenario: a notification system that can send **Email** or **SMS** notifications without the calling code knowing which concrete class is used.

- `Notification.java` — the `Product` interface.
- `EmailNotification.java`, `SMSNotification.java` — `ConcreteProduct` implementations.
- `NotificationFactory.java` — the abstract `Creator`, declaring `createNotification()` and a `send()` template method that uses it.
- `EmailNotificationFactory.java`, `SMSNotificationFactory.java` — `ConcreteCreator`s.
- `FactoryMethodDemo.java` — shows client code depending only on `NotificationFactory`/`Notification`, never on concrete classes.

## When to Use
- A class can't anticipate the class of objects it must create.
- A class wants its subclasses to specify the objects it creates.
- You want to localize the knowledge of which concrete class to instantiate.

## Pros
- Removes the need to bind application-specific classes into your code — code works with the `Product` interface.
- Follows the Open/Closed Principle: new product types can be introduced without breaking existing client code.
- Single Responsibility: object-creation code lives in one place.

## Cons
- Introduces an extra layer of subclasses/interfaces purely for creation, which can be overkill for simple cases.
- Client code must still know which `ConcreteCreator` to use somewhere (often resolved with config or a registry).

## Factory Method vs Abstract Factory
Factory Method creates **one** product via inheritance/overriding a single method. Abstract Factory creates **families of related products** via composition (an object holding multiple factory methods). See the `abstractfactory` package for comparison.
