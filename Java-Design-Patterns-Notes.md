# Java Design Patterns — Revision Notes

> All 23 Gang of Four (GoF) patterns, in learning order. Each main pattern has: what it is, the problem it solves, code, when to use or avoid it, where it shows up in Java/Spring, interview Q&A, a 30-second revision and a practice task.
> At the end are the sections interviewers love: **look-alike patterns compared**, **patterns inside Spring**, **patterns for LLD problems**, and a **one-page master cheat sheet**.

---

## Roadmap

Tick the **Learned** column as you finish each one.

| # | Pattern | Type | Notes | Learned |
|---|---------|------|-------|---------|
| 1 | Singleton | Creational | ✅ | ✅ |
| 2 | Factory Method (+ Simple Factory) | Creational | ✅ | 📖 In progress |
| 3 | Builder | Creational | ✅ | ⬜ |
| 4 | Strategy | Behavioral | ✅ | ⬜ |
| 5 | Observer | Behavioral | ✅ | ⬜ |
| 6 | Decorator | Structural | ✅ | ⬜ |
| 7 | Adapter | Structural | ✅ | ⬜ |
| 8 | Proxy | Structural | ✅ | ⬜ |
| 9 | Abstract Factory | Creational | ✅ | ⬜ |
| 10 | Template Method | Behavioral | ✅ | ⬜ |
| 11 | Facade | Structural | ✅ | ⬜ |
| 12 | Command | Behavioral | ✅ | ⬜ |
| 13 | Chain of Responsibility | Behavioral | ✅ | ⬜ |
| 14 | State | Behavioral | ✅ | ⬜ |
| 15 | Prototype | Creational | ✅ | ⬜ |
| 16 | Composite | Structural | ✅ | ⬜ |
| 17 | Iterator | Behavioral | ✅ | ⬜ |
| 18 | Quick pass: Bridge, Flyweight, Mediator, Memento, Visitor, Interpreter | Mixed | ✅ | ⬜ |
| — | Look-alikes, Spring, LLD, master cheat sheet | Revision | ✅ | ⬜ |

**The three groups:**
- **Creational (5)**: how objects are *created*. Singleton, Factory Method, Abstract Factory, Builder, Prototype.
- **Structural (7)**: how objects are *combined*. Adapter, Bridge, Composite, Decorator, Facade, Flyweight, Proxy.
- **Behavioral (11)**: how objects *talk to each other*. Chain of Responsibility, Command, Interpreter, Iterator, Mediator, Memento, Observer, State, Strategy, Template Method, Visitor.

**Suggested pace:** one main pattern per week alongside DSA. Patterns 1–8 cover most interview questions, so prioritise those.

---

## #1 Singleton

### What is it?
A class has **only one object** in the whole application, with **one global way to get it**.

- **Type:** Creational
- **Problem it solves:** some things should exist only once (logger, config, connection pool, cache). Two copies waste memory or cause conflicts.
- **Analogy:** a country has one Prime Minister at a time. Everyone goes through the same office and gets the same person.

### The 3 golden rules
1. **Private constructor**: nobody outside can call `new`.
2. **Private static variable**: holds the single instance.
3. **Public static method** (`getInstance()`): the only way to get it.

Memory trick: **"Lock the door, keep one key, give one entry."**

### 6 ways to write it

**1. Eager:** created when the class loads.
```java
public class Logger {
    private static final Logger INSTANCE = new Logger();
    private Logger() { }
    public static Logger getInstance() { return INSTANCE; }
}
```
Simple and thread-safe. Wastes memory if the object is heavy and never used.

**2. Lazy (NOT thread-safe):**
```java
public static Logger getInstance() {
    if (instance == null) instance = new Logger();
    return instance;
}
```
Two threads can both see `null` and create two objects. Never use in multi-threaded code.

**3. Synchronized method:**
```java
public static synchronized Logger getInstance() { ... }
```
Thread-safe but slow: every call waits for the lock.

**4. Double-checked locking:**
```java
private static volatile Logger instance;

public static Logger getInstance() {
    if (instance == null) {                 // 1st check, no lock
        synchronized (Logger.class) {
            if (instance == null) {         // 2nd check, with lock
                instance = new Logger();
            }
        }
    }
    return instance;
}
```
Fast after the first call. **`volatile` is required**, or another thread may see a half-built object.

**5. Bill Pugh holder: recommended**
```java
public class Logger {
    private Logger() { }
    private static class Holder {
        private static final Logger INSTANCE = new Logger();
    }
    public static Logger getInstance() { return Holder.INSTANCE; }
}
```
Lazy and thread-safe (the JVM loads classes safely), with no `synchronized` and no `volatile`.

**6. Enum: safest**
```java
public enum Logger {
    INSTANCE;
    public void log(String msg) { System.out.println(msg); }
}
// Logger.INSTANCE.log("Hello");
```
Immune to reflection and serialization attacks. Not lazy, and it can't extend a class. Effective Java's recommended approach.

### How it can be broken
| Attack | How it breaks | Fix |
|---|---|---|
| Reflection | `setAccessible(true)` calls the private constructor | Throw in the constructor if the instance exists, or use Enum |
| Serialization | Deserializing creates a new object | `readResolve()` returns the existing instance |
| Cloning | `clone()` makes a copy | Override `clone()` and throw `CloneNotSupportedException` |

### When to use / avoid
- **Use:** logger, config, cache, connection pool, thread pool.
- **Avoid:** mutable shared state (it becomes a hidden global), code that needs easy unit testing (hard to mock), or cases where you might need two later.
- **In the JDK:** `Runtime.getRuntime()`, `Desktop.getDesktop()`
- **In Spring:** `@Component` / `@Service` beans are singletons **per container**, not per JVM.

### Interview Q&A
- **Why a private constructor?** So nobody else can call `new`.
- **Why `volatile` in DCL?** Object creation has 3 steps (allocate, construct, assign) that the CPU can reorder. `volatile` prevents another thread seeing a half-built object.
- **Best approach?** Enum for safety. Bill Pugh if you need laziness or must extend a class.
- **One per JVM?** No, one per **ClassLoader**.
- **Singleton vs static class?** A Singleton is a real object: it can implement interfaces, be passed around, and be lazy-loaded.
- **Spring singleton = GoF Singleton?** No. Spring has one per container, GoF has one per class loader.

### 30-second revision
| Approach | Lazy? | Thread-safe? | Verdict |
|---|---|---|---|
| Eager | No | Yes | OK for light objects |
| Lazy | Yes | No | Never multi-threaded |
| Synchronized | Yes | Yes | Slow |
| DCL + volatile | Yes | Yes | Good |
| Bill Pugh | Yes | Yes | Best (lazy) |
| Enum | No | Yes | Safest |

---

## #2 Factory Method

### What is it?
Instead of calling `new ConcreteClass()` all over your code, you **ask a factory to create the object for you**. The caller works with an **interface** and doesn't know or care which concrete class it gets.

- **Type:** Creational
- **Problem it solves:** `new` ties your code to a specific class. If object creation is spread everywhere with `if/else` or `switch`, adding a new type means editing many places. The factory keeps that decision in **one place**.
- **Analogy:** at a restaurant you order "a pizza". You don't go into the kitchen and build it. The kitchen (factory) decides how to make it and hands you something that "is a pizza".

Memory trick: **"Ask, don't `new`."**

### The problem without a factory
```java
// Scattered across the codebase...
Notification n;
if (type.equals("EMAIL"))      n = new EmailNotification();
else if (type.equals("SMS"))   n = new SmsNotification();
else if (type.equals("PUSH"))  n = new PushNotification();
n.send("Hello");
```
Every class that needs a notification repeats this. Add `WHATSAPP` and you must hunt down every copy.

---

### Version A: Simple Factory (not an official GoF pattern, but the most used)

One class with one static method decides what to create.

```java
// 1. Common interface
public interface Notification {
    void send(String message);
}

// 2. Concrete products
public class EmailNotification implements Notification {
    public void send(String message) { System.out.println("Email: " + message); }
}
public class SmsNotification implements Notification {
    public void send(String message) { System.out.println("SMS: " + message); }
}
public class PushNotification implements Notification {
    public void send(String message) { System.out.println("Push: " + message); }
}

// 3. The factory: the ONLY place that knows the concrete classes
public class NotificationFactory {
    public static Notification create(String type) {
        return switch (type) {
            case "EMAIL" -> new EmailNotification();
            case "SMS"   -> new SmsNotification();
            case "PUSH"  -> new PushNotification();
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }
}

// 4. Client: only knows the interface
Notification n = NotificationFactory.create("SMS");
n.send("Your OTP is 4821");
```

- **Pro:** creation logic lives in one place, and the client depends only on `Notification`.
- **Con:** adding a new type still means **editing the factory's switch**, which breaks the **Open/Closed Principle** (open for extension, closed for modification).

---

### Version B: Factory Method (the real GoF pattern)

Define a method for creating the object in a **parent class**, and let **subclasses decide** which class to instantiate. New types = new subclass, with no edits to existing code.

```java
// Creator: has the business logic plus an abstract "factory method"
public abstract class NotificationService {

    // The factory method: subclasses decide what to create
    protected abstract Notification createNotification();

    // Business logic that USES the product without knowing its type
    public void notifyUser(String message) {
        Notification n = createNotification();
        n.send(message);
    }
}

// Concrete creators: one per product
public class EmailService extends NotificationService {
    protected Notification createNotification() { return new EmailNotification(); }
}
public class SmsService extends NotificationService {
    protected Notification createNotification() { return new SmsNotification(); }
}

// Client
NotificationService service = new SmsService();
service.notifyUser("Your OTP is 4821");
```

**Adding WhatsApp:** create `WhatsAppNotification` + `WhatsAppService`. **No existing class changes**, so Open/Closed holds.

**The 4 roles (know these names for interviews):**
| Role | In our example |
|---|---|
| Product (interface) | `Notification` |
| Concrete Product | `EmailNotification`, `SmsNotification` |
| Creator (declares factory method) | `NotificationService` |
| Concrete Creator (implements it) | `EmailService`, `SmsService` |

---

### Version C: Modern Java registry factory (practical middle ground)

Avoids a growing `switch` without needing a subclass per type. Common in real projects.

```java
public class NotificationFactory {
    private static final Map<String, Supplier<Notification>> REGISTRY = Map.of(
        "EMAIL", EmailNotification::new,
        "SMS",   SmsNotification::new,
        "PUSH",  PushNotification::new
    );

    public static Notification create(String type) {
        Supplier<Notification> supplier = REGISTRY.get(type);
        if (supplier == null) throw new IllegalArgumentException("Unknown: " + type);
        return supplier.get();
    }
}
```

**The Spring Boot way:** let Spring build the map for you. Every bean that implements `Notification` gets injected automatically.
```java
@Component("SMS")
public class SmsNotification implements Notification { ... }

@Component("EMAIL")
public class EmailNotification implements Notification { ... }

@Service
public class NotificationFactory {
    private final Map<String, Notification> notifications;   // bean name -> bean

    public NotificationFactory(Map<String, Notification> notifications) {
        this.notifications = notifications;
    }

    public Notification get(String type) {
        return Optional.ofNullable(notifications.get(type))
                .orElseThrow(() -> new IllegalArgumentException("Unknown: " + type));
    }
}
```
Adding a new type = add one `@Component` class. Nothing else changes. **This is the version to show in a team-lead or senior interview.**

---

### Static factory methods (related idea, very common in the JDK)
A static method that returns an instance instead of a public constructor. This is not the GoF pattern, but interviewers often mix them up.

```java
Integer.valueOf(10);          // may return a cached object
List.of(1, 2, 3);             // returns an immutable list impl you never name
LocalDate.of(2026, 12, 7);
Optional.of(value);
```
Why: they have meaningful names, can return cached objects, and can return any subtype.

### Where you see Factory in Java / Spring
- `Calendar.getInstance()`, `NumberFormat.getInstance()`: return different subclasses based on locale.
- `DriverManager.getConnection(url)`: returns the right DB driver's `Connection`.
- `ThreadFactory` in `ExecutorService`.
- Spring's `BeanFactory` / `ApplicationContext`: the whole IoC container is one big factory.
- Spring's `FactoryBean<T>` interface: a bean whose job is to create another bean.

### When to use / avoid
- **Use when:**
  - The exact type to create is decided at **runtime** (config, user input, request type).
  - You want callers to depend on an **interface**, not concrete classes.
  - Creation is complex or likely to change (adding new types often).
- **Avoid when:**
  - There's only one implementation and no sign of more. A factory is extra classes for nothing.
  - Plain `new` is perfectly readable.

### Factory vs Abstract Factory (quick preview, covered later as #9)
| Factory Method | Abstract Factory |
|---|---|
| Creates **one** product | Creates a **family** of related products |
| e.g. `createNotification()` | e.g. `createButton()` + `createCheckbox()` for Windows vs Mac UI |
| Uses inheritance (subclass decides) | Uses composition (pass in a factory object) |

### Interview Q&A
- **Q1. What problem does Factory solve?** It removes direct dependency on concrete classes and keeps object-creation logic in one place.
- **Q2. Simple Factory vs Factory Method?** Simple Factory is one class with a `switch`, and adding a type means editing it. Factory Method lets subclasses decide, so adding a type means adding a class (Open/Closed).
- **Q3. Which SOLID principles does it support?** **Open/Closed** (extend without modifying) and **Dependency Inversion** (depend on abstractions, not concretions).
- **Q4. Factory Method vs static factory method?** The GoF Factory Method is an overridable method in a class hierarchy. A static factory method (`List.of`) is a named static alternative to a constructor. Different things.
- **Q5. Real example from your work?** Payment gateways (`StripePayment`, `PayPalPayment`), file parsers (`CsvParser`, `JsonParser`), notification channels, report exporters (`PdfExporter`, `ExcelExporter`), all chosen by a type string from a request or config.
- **Q6. Downside?** More classes and indirection. Overkill if there's only one product type.

### 30-second revision
- **Idea:** ask a factory for an object instead of calling `new`. The client knows only the interface.
- **Simple Factory:** one static method + `switch`. Easy, but breaks Open/Closed.
- **Factory Method:** abstract `createX()` in the parent, and subclasses decide. Supports Open/Closed.
- **Modern:** `Map<String, Supplier<T>>` or a Spring-injected `Map<String, Bean>`.
- **4 roles:** Product, Concrete Product, Creator, Concrete Creator.
- **JDK:** `Calendar.getInstance()`, `DriverManager.getConnection()`, Spring `BeanFactory`.

### Practice task
Build a `FileParserFactory` that returns a `CsvParser`, `JsonParser` or `XmlParser` based on the file extension. Do it twice: once as a Simple Factory, once with the Spring `Map<String, Parser>` injection. Then add a `YamlParser` and notice which version needed existing code changed.

---


## #3 Builder

### What is it?
Build a complex object **step by step** with readable, named method calls, then call `build()` to get a finished, usually **immutable**, object.

- **Type:** Creational
- **Problem it solves:** a class with many fields, most of them optional. Constructors become unreadable, and setters leave the object half-built and mutable.
- **Analogy:** ordering at Subway. You pick bread, then cheese, then veggies, then sauce, one step at a time, and get the finished sandwich at the end.

Memory trick: **"Many options? Build, don't construct."**

### The problem: telescoping constructors
```java
new User("Rahul", "rahul@example.com", null, 0, true, null, "SG");   // what is null? what is 0? what is true?
```
Writing a constructor for every combination of fields becomes a mess. JavaBean setters (`new User(); u.setName(...)`) fix readability but let the object exist in an invalid, half-filled state, and it can never be immutable.

### Code
```java
public class User {
    private final String name;      // required
    private final String email;     // required
    private final String phone;     // optional
    private final int age;          // optional
    private final boolean active;   // optional, default true

    private User(Builder b) {                       // only the Builder can call this
        this.name = b.name;
        this.email = b.email;
        this.phone = b.phone;
        this.age = b.age;
        this.active = b.active;
    }

    // Required fields go in here, so you can't forget them
    public static Builder builder(String name, String email) {
        return new Builder(name, email);
    }

    public static class Builder {
        private final String name;
        private final String email;
        private String phone;
        private int age;
        private boolean active = true;

        private Builder(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public Builder phone(String phone)    { this.phone = phone; return this; }   // return this = chaining
        public Builder age(int age)           { this.age = age; return this; }
        public Builder active(boolean active) { this.active = active; return this; }

        public User build() {                       // validate once, in one place
            if (name == null || name.isBlank()) throw new IllegalStateException("name is required");
            if (email == null || !email.contains("@")) throw new IllegalStateException("valid email is required");
            if (age < 0) throw new IllegalStateException("age cannot be negative");
            return new User(this);
        }
    }
    // getters only, no setters
}

// Client: reads like a sentence
User user = User.builder("Rahul", "rahul@example.com")
        .phone("+65 9123 4567")
        .age(30)
        .build();
```

**The 4 parts to remember:** private constructor that takes the Builder, static nested `Builder` class, setter-like methods that `return this`, and a `build()` that validates.

### With Lombok (what you'd write in a real Spring project)
```java
@Getter
@Builder(toBuilder = true)
public class User {
    @NonNull private final String name;
    @NonNull private final String email;
    private final String phone;
    @Builder.Default private final boolean active = true;
}

User u = User.builder().name("Rahul").email("rahul@example.com").build();
User changed = u.toBuilder().phone("+65 9123 4567").build();   // copy with one field changed
```
Lombok doesn't stop you calling `build()` without a required field until runtime (`@NonNull` throws then). The hand-written version above enforces required fields at compile time.

### When to use / avoid
- **Use when:** 4+ fields, many optional; you want immutable objects; construction needs validation; building test data.
- **Avoid when:** 2–3 fields, all required. A constructor or a `record` is clearer.

### Where you see it in Java / Spring
- `StringBuilder`, `Stream.builder()`, `Locale.Builder`
- `HttpRequest.newBuilder().uri(...).header(...).GET().build()` (Java 11 HTTP client)
- Spring: `UriComponentsBuilder`, `WebClient.builder()`, `ResponseEntity.ok().header(...).body(...)`, `MockMvcRequestBuilders.get(...)`

### Interview Q&A
- **Q1. Builder vs Factory?** A Factory decides *which* class to create, in one call. A Builder decides *how* to assemble one complex object, over many calls.
- **Q2. Why is the constructor private?** It forces everyone through `build()`, so validation can't be skipped.
- **Q3. Why make the result immutable?** It's thread-safe, can be shared or cached safely, and can't be left half-updated.
- **Q4. How do you force required fields?** Put them in `builder(...)` arguments, as above. For many required fields, use a **step builder**: each step returns an interface that only exposes the next required step.
- **Q5. Is `StringBuilder` a real GoF Builder?** Loosely. It builds a `String` step by step, but it has no separate director or product hierarchy. Interviewers accept it as an example.

### 30-second revision
- Many optional fields → Builder.
- Private constructor(Builder) + static nested Builder + `return this` + `build()` with validation.
- Result is immutable. Required fields go in `builder(...)`.
- Lombok `@Builder` in practice, and `toBuilder` for copies.
- JDK: `HttpRequest.newBuilder()`. Spring: `UriComponentsBuilder`, `ResponseEntity`.

### Practice task
Write an `EmailMessage` builder: required `to` and `subject`; optional `cc` (list), `bcc` (list), `body`, `attachments`, `priority` (default NORMAL). `build()` should reject an invalid email address and more than 10 attachments.

---

## #4 Strategy

### What is it?
Define a **family of interchangeable algorithms**, put each in its own class behind one interface, and **swap them at runtime**.

- **Type:** Behavioral
- **Problem it solves:** a method full of `if/else` or `switch` choosing between ways of doing the same job (pay by card / PayNow / wallet; price normally / with discount). Every new option means editing that method.
- **Analogy:** Google Maps. Same destination, but you pick a route strategy: driving, MRT, walking. The app doesn't change, only the strategy does.

Memory trick: **"Same goal, swappable how."**

### Code
```java
// Strategy interface
public interface PaymentStrategy {
    void pay(double amount);
}

// Concrete strategies
public class CardPayment implements PaymentStrategy {
    public void pay(double amount) { System.out.println("Paid " + amount + " by card"); }
}
public class PayNowPayment implements PaymentStrategy {
    public void pay(double amount) { System.out.println("Paid " + amount + " via PayNow QR"); }
}
public class WalletPayment implements PaymentStrategy {
    public void pay(double amount) { System.out.println("Paid " + amount + " from wallet"); }
}

// Context: uses a strategy, doesn't know which one
public class Checkout {
    private PaymentStrategy strategy;

    public Checkout(PaymentStrategy strategy) { this.strategy = strategy; }
    public void setStrategy(PaymentStrategy strategy) { this.strategy = strategy; }   // swap at runtime

    public void complete(double amount) { strategy.pay(amount); }
}

// Client
Checkout checkout = new Checkout(new CardPayment());
checkout.complete(49.90);
checkout.setStrategy(new PayNowPayment());
checkout.complete(12.00);
```

**The 3 roles:** Strategy (interface), Concrete Strategy (each algorithm), Context (the class that uses one).

### Modern Java: strategies as lambdas
If the interface has one method, each strategy can just be a lambda.
```java
Map<String, UnaryOperator<Double>> discounts = Map.of(
    "NONE",    amount -> amount,
    "FESTIVE", amount -> amount * 0.90,
    "VIP",     amount -> amount * 0.80
);
double finalPrice = discounts.get("VIP").apply(100.0);   // 80.0
```
(For real money use `BigDecimal`, not `double`.)

### The Spring way: pick the strategy by key
Add a `String type()` method to `PaymentStrategy`, annotate each strategy with `@Component`, and let Spring inject all of them.
```java
@Service
public class PaymentService {
    private final Map<String, PaymentStrategy> byType;

    public PaymentService(List<PaymentStrategy> strategies) {
        this.byType = strategies.stream()
                .collect(Collectors.toMap(PaymentStrategy::type, s -> s));
    }

    public void pay(String type, double amount) {
        PaymentStrategy s = byType.get(type);
        if (s == null) throw new IllegalArgumentException("Unsupported payment: " + type);
        s.pay(amount);
    }
}
```
New payment method = one new `@Component` class. `PaymentService` never changes (Open/Closed).

### When to use / avoid
- **Use when:** several ways to do the same thing, chosen by config, user choice or request type; you want to kill a growing `if/else`; you want to test each algorithm alone.
- **Avoid when:** only 2 options that will never grow. An `if` is fine.

### Where you see it in Java / Spring
- `Comparator` passed to `Collections.sort` / `list.sort`: the sort algorithm is fixed, the comparison is the strategy.
- `RejectedExecutionHandler` in `ThreadPoolExecutor` (Abort, CallerRuns, Discard…).
- Spring: `PasswordEncoder` (BCrypt, Argon2…), `PlatformTransactionManager` implementations, `ResourceLoader`.

### Interview Q&A
- **Q1. How does Strategy follow Open/Closed?** New behaviour is a new class. Existing code isn't edited.
- **Q2. Strategy vs Factory?** Factory is about *creating* an object. Strategy is about *behaviour*. They're often used together: a factory picks which strategy to use.
- **Q3. Strategy vs State?** With Strategy, the *client* picks the algorithm and strategies don't know about each other. With State, the object *changes its own state* and states know the transitions.
- **Q4. Strategy vs Template Method?** Strategy uses composition (swap the whole algorithm at runtime). Template Method uses inheritance (fixed skeleton, subclasses override steps).
- **Q5. Real example?** Pricing/discount rules, payment methods, file compression (zip/gzip), retry policies (fixed/exponential backoff), sorting/ranking.

### 30-second revision
- One interface, many algorithm classes, a context that holds one.
- Kills `if/else` chains. New option = new class.
- Single-method interface → use lambdas.
- Spring: inject `List<Strategy>` and map it by key.
- JDK: `Comparator`. Spring: `PasswordEncoder`.

### Practice task
Build a `ShippingCostCalculator` with `StandardShipping` (flat $5), `ExpressShipping` ($5 + $2/kg) and `FreeShipping` (orders over $100). Choose the strategy from the order, then add `SameDayShipping` without touching the calculator.

---

## #5 Observer

### What is it?
When one object (the **subject**) changes, it automatically **notifies all its subscribers** (the **observers**). The subject doesn't know what they do with the news.

- **Type:** Behavioral
- **Problem it solves:** after an order is placed you need to send an email, update inventory, record analytics and award points. Hard-coding all of those calls into `placeOrder()` couples it to every other module.
- **Analogy:** subscribing to a YouTube channel. The creator uploads once, and every subscriber is notified. The creator doesn't call each person.

Memory trick: **"Don't call me, I'll notify you."**

### Code
```java
public record Order(String id) {}

// Observer
public interface OrderListener {
    void onOrderPlaced(Order order);
}

// Subject
public class OrderService {
    private final List<OrderListener> listeners = new CopyOnWriteArrayList<>();   // safe if listeners change during notify

    public void subscribe(OrderListener l)   { listeners.add(l); }
    public void unsubscribe(OrderListener l) { listeners.remove(l); }

    public void placeOrder(Order order) {
        // ... save the order ...
        listeners.forEach(l -> l.onOrderPlaced(order));    // notify everyone
    }
}

// Concrete observers
public class EmailListener implements OrderListener {
    public void onOrderPlaced(Order o) { System.out.println("Email sent for " + o.id()); }
}
public class InventoryListener implements OrderListener {
    public void onOrderPlaced(Order o) { System.out.println("Stock reduced for " + o.id()); }
}

// Client
OrderService service = new OrderService();
service.subscribe(new EmailListener());
service.subscribe(new InventoryListener());
service.subscribe(o -> System.out.println("Analytics: " + o.id()));   // a lambda works too
service.placeOrder(new Order("ORD-1"));
```
Adding loyalty points = one new listener. `OrderService` doesn't change.

### The Spring way: application events
```java
public record OrderPlacedEvent(String orderId) {}

@Service
public class OrderService {
    private final ApplicationEventPublisher publisher;

    public OrderService(ApplicationEventPublisher publisher) { this.publisher = publisher; }

    @Transactional
    public void placeOrder(String orderId) {
        // ... save ...
        publisher.publishEvent(new OrderPlacedEvent(orderId));
    }
}

@Component
public class EmailListener {
    @EventListener
    public void on(OrderPlacedEvent event) { /* send email */ }
}

@Component
public class AnalyticsListener {
    @Async                                                        // run in background (needs @EnableAsync)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)   // only if the DB commit succeeded
    public void on(OrderPlacedEvent event) { /* track */ }
}
```
**Gotcha:** Spring events are **synchronous and run on the same thread** by default. A slow or failing listener slows or breaks `placeOrder()`. Use `@Async` and/or `@TransactionalEventListener` for side effects.

### When to use / avoid
- **Use when:** one event triggers many independent reactions; you want modules decoupled; GUIs, event-driven systems.
- **Avoid when:** order of execution matters a lot, or you need the result back. The flow becomes hard to trace ("who reacts to this event?").

### Where you see it in Java / Spring
- `java.util.Observer` / `Observable`: **deprecated since Java 9**. Mention this; it shows you know.
- `PropertyChangeListener`, Swing/AWT `ActionListener`, Java 9 `Flow` API (reactive streams).
- Spring `ApplicationEvent` / `@EventListener`; RxJava / Project Reactor.
- At system level: Kafka, RabbitMQ, SNS (that's pub-sub, see Q1).

### Interview Q&A
- **Q1. Observer vs Pub-Sub?** In Observer, the subject holds a list of observers and calls them directly (in-process, coupled by interface). In Pub-Sub, a **broker** sits in between, so publishers and subscribers don't know each other and can be different services.
- **Q2. What's the "lapsed listener" problem?** Observers that are never unsubscribed stay referenced by the subject, causing a memory leak. Fix: always unsubscribe, or use weak references.
- **Q3. One observer throws an exception. What happens?** In a simple loop, the rest are skipped. Wrap each call in try/catch, or notify asynchronously.
- **Q4. Thread safety?** Use `CopyOnWriteArrayList` so subscribing during notification doesn't throw `ConcurrentModificationException`.
- **Q5. Push vs pull?** Push sends the data with the notification (`onOrderPlaced(order)`). Pull just says "something changed" and observers fetch what they need.

### 30-second revision
- Subject keeps a list, observers subscribe, subject notifies all on change.
- Decouples the event source from its reactions.
- Spring: `publishEvent` + `@EventListener`. Synchronous by default, so add `@Async` / `@TransactionalEventListener`.
- `java.util.Observer` is deprecated.
- Observer = direct, in-process. Pub-Sub = via a broker.

### Practice task
Build a `StockPriceTicker` that observers (`MobileAlert`, `DashboardWidget`, `TradingBot`) subscribe to. The bot only reacts when the price drops more than 5%. Then rewrite it with Spring events, and make the alert async.

---

## #6 Decorator

### What is it?
**Wrap** an object in another object that has the **same interface** and adds behaviour before or after delegating. Wrappers can be **stacked** in any combination.

- **Type:** Structural
- **Problem it solves:** adding optional features through subclasses explodes: `MilkCoffee`, `MilkCaramelCoffee`, `DoubleMilkCaramelCoffee`… Decorator adds features at runtime by composition instead.
- **Analogy:** clothing. You're still you, but you can add a shirt, then a jacket, then a raincoat, in any combination, and take them off again.

Memory trick: **"Same interface, wrap and add."**

### Code
```java
// Component
public interface Coffee {
    double cost();
    String description();
}

// Concrete component
public class SimpleCoffee implements Coffee {
    public double cost() { return 3.0; }
    public String description() { return "Coffee"; }
}

// Base decorator: implements the interface AND holds one
public abstract class CoffeeDecorator implements Coffee {
    protected final Coffee inner;
    protected CoffeeDecorator(Coffee inner) { this.inner = inner; }
}

// Concrete decorators
public class Milk extends CoffeeDecorator {
    public Milk(Coffee inner) { super(inner); }
    public double cost() { return inner.cost() + 0.5; }
    public String description() { return inner.description() + ", milk"; }
}
public class Caramel extends CoffeeDecorator {
    public Caramel(Coffee inner) { super(inner); }
    public double cost() { return inner.cost() + 0.8; }
    public String description() { return inner.description() + ", caramel"; }
}

// Client: stack in any order and combination
Coffee order = new Caramel(new Milk(new Milk(new SimpleCoffee())));
order.description();   // Coffee, milk, milk, caramel
order.cost();          // 4.8
```

### Backend example (what you'd really write)
Add cross-cutting behaviour to a client without touching it:
```java
public class RetryingPaymentClient implements PaymentClient {
    private final PaymentClient inner;
    public RetryingPaymentClient(PaymentClient inner) { this.inner = inner; }

    public Receipt charge(Charge c) {
        for (int attempt = 1; ; attempt++) {
            try { return inner.charge(c); }
            catch (TimeoutException e) { if (attempt == 3) throw e; }
        }
    }
}
PaymentClient client = new LoggingPaymentClient(new RetryingPaymentClient(new StripeClient()));
```
(Assumes `TimeoutException` is unchecked here.)

### When to use / avoid
- **Use when:** you need optional, combinable add-ons; adding logging, retry, caching, metrics, encryption or compression around something; you can't or shouldn't modify the original class.
- **Avoid when:** many layers make debugging hard (deep stack traces). Order matters too: encrypt-then-compress ≠ compress-then-encrypt.

### Where you see it in Java / Spring
- **Java I/O is the classic example:** `new BufferedReader(new InputStreamReader(new FileInputStream("a.txt")))`. Each layer adds buffering or byte→char conversion.
- `Collections.unmodifiableList(list)`, `Collections.synchronizedList(list)`.
- Spring / Servlet: `HttpServletRequestWrapper`, `ContentCachingRequestWrapper`, `TransactionAwareCacheDecorator`.

### Interview Q&A
- **Q1. Decorator vs inheritance?** Inheritance is fixed at compile time and leads to a class explosion for combinations. Decorator combines features at runtime.
- **Q2. Decorator vs Proxy?** Same structure (wrap, same interface). Decorator *adds features*, the client builds the stack, and you often stack several. Proxy *controls access* (lazy loading, security, caching, transactions), is usually created for you, and the client doesn't know it's there.
- **Q3. Which SOLID principle?** Open/Closed (extend without modifying) and Single Responsibility (each decorator does one thing).
- **Q4. Give a JDK example.** `BufferedInputStream` wrapping `FileInputStream`.

### 30-second revision
- Wrapper with the same interface; it delegates to the inner object and adds behaviour.
- Stackable, combinable, added at runtime. Beats a subclass explosion.
- Java I/O streams are the go-to example.
- Decorator adds features. Proxy controls access.

### Practice task
Build a `DataSource` interface with `write(String)` and `read()`, a `FileDataSource`, and decorators `EncryptionDecorator` (e.g. Base64) and `CompressionDecorator`. Stack them both ways round and check that reading gives back the original text.

---

## #7 Adapter

### What is it?
A **translator** class that makes an existing class with an **incompatible interface** work where your code expects a different interface.

- **Type:** Structural
- **Problem it solves:** you want to use a third-party or legacy class, but its method names, parameters or data formats don't match the interface your code is built around, and you can't change it.
- **Analogy:** a travel plug adapter. Your Indian charger doesn't fit a Singapore socket. The adapter changes the shape, not the electricity.

Memory trick: **"Can't change it? Adapt it."**

### Code
```java
// Target: what OUR code expects
public interface PaymentGateway {
    void pay(String orderId, long amountInCents);
}

// Adaptee: third-party class we can't modify
public class LegacyPayClient {
    public void makePayment(double amountInDollars, String reference) {
        System.out.println("LegacyPay charged $" + amountInDollars + " ref " + reference);
    }
}

// Adapter: implements Target, wraps Adaptee, translates
public class LegacyPayAdapter implements PaymentGateway {
    private final LegacyPayClient client;

    public LegacyPayAdapter(LegacyPayClient client) { this.client = client; }

    @Override
    public void pay(String orderId, long amountInCents) {
        client.makePayment(amountInCents / 100.0, orderId);   // translate units and parameter order
    }
}

// Client: only knows PaymentGateway
PaymentGateway gateway = new LegacyPayAdapter(new LegacyPayClient());
gateway.pay("ORD-1", 2599);      // LegacyPay charged $25.99 ref ORD-1
```

**The 4 roles:** Target (interface you want), Adaptee (class you have), Adapter (translator), Client.

### Object adapter vs class adapter
| Object adapter (above) | Class adapter |
|---|---|
| Adapter **holds** the adaptee (composition) | Adapter **extends** the adaptee and implements the target |
| Works with any subclass of the adaptee | Locked to one class; Java allows only one `extends` |
| **Preferred in Java** | Rare in Java |

### When to use / avoid
- **Use when:** integrating third-party SDKs, legacy systems or external APIs; switching vendors behind your own interface (an **anti-corruption layer**); converting data formats (XML ↔ JSON, units, DTOs).
- **Avoid when:** you control both sides. Just change the interface.

### Where you see it in Java / Spring
- `Arrays.asList(array)`: array → `List`.
- `InputStreamReader`: byte stream → character stream.
- `Collections.list(enumeration)`, `Collections.enumeration(collection)`.
- Spring MVC `HandlerAdapter`: lets `DispatcherServlet` call any kind of handler (`@Controller` methods, `HttpRequestHandler`…) the same way.

### Interview Q&A
- **Q1. Adapter vs Decorator?** Adapter **changes** the interface. Decorator **keeps** the interface and adds behaviour.
- **Q2. Adapter vs Facade?** Adapter makes **one** existing class fit an interface you already expect. Facade **creates a new, simpler** interface over **many** classes.
- **Q3. Real example?** Wrapping Stripe, Adyen and PayPal SDKs behind one `PaymentGateway`, so switching vendors doesn't touch business logic.
- **Q4. Why prefer the object adapter?** Composition over inheritance; Java has single inheritance; it works with the adaptee's subclasses.

### 30-second revision
- Translator between an incompatible class and the interface you need.
- Implements Target, holds Adaptee, translates calls and data.
- Object adapter (composition) is preferred.
- JDK: `Arrays.asList`, `InputStreamReader`. Spring: `HandlerAdapter`.
- Adapter changes the interface; Decorator adds behaviour; Facade simplifies many.

### Practice task
Your app uses `interface WeatherProvider { double celsius(String city); }`. A third-party `UsWeatherApi` has `getTempF(String zip)`. Write the adapter, including a city → zip lookup and the °F → °C conversion.

---

## #8 Proxy

### What is it?
A **stand-in object** with the **same interface** as the real one, which **controls access** to it: delaying creation, checking permissions, caching, logging or adding transactions.

- **Type:** Structural
- **Problem it solves:** you need extra control around an object (it's expensive to create, remote, needs security checks or caching) without changing it or its callers.
- **Analogy:** a company receptionist. You can't walk straight into the CEO's office; the receptionist checks who you are, maybe answers simple questions, and lets you through only when needed.

Memory trick: **"Same face, guarded door."**

### Types of proxy
| Type | What it controls | Example |
|---|---|---|
| Virtual | Delays creating an expensive object until needed | Hibernate lazy-loaded entities |
| Protection | Access rights | Spring Security method security |
| Remote | Hides a network call behind a local object | RMI stubs, Feign clients, gRPC stubs |
| Caching | Returns stored results | `@Cacheable` |
| Logging / Smart | Adds logging, metrics, transactions | `@Transactional`, AOP |

### Code: a caching proxy
```java
public interface ProductService {
    Product findById(String id);
}

public class RealProductService implements ProductService {
    public Product findById(String id) {
        // slow database call
        return new Product(id);
    }
}

public class CachingProductProxy implements ProductService {
    private final ProductService real;
    private final Map<String, Product> cache = new ConcurrentHashMap<>();

    public CachingProductProxy(ProductService real) { this.real = real; }

    @Override
    public Product findById(String id) {
        return cache.computeIfAbsent(id, real::findById);   // hit DB only on a cache miss
    }
}

ProductService service = new CachingProductProxy(new RealProductService());
```

### Dynamic proxy: one proxy for any interface
Writing a proxy class per interface gets repetitive. Java can generate one at runtime:
```java
ProductService real = new RealProductService();

ProductService timed = (ProductService) Proxy.newProxyInstance(
        ProductService.class.getClassLoader(),
        new Class<?>[]{ProductService.class},
        (proxy, method, args) -> {                         // InvocationHandler
            long start = System.nanoTime();
            Object result = method.invoke(real, args);
            System.out.println(method.getName() + " took "
                    + (System.nanoTime() - start) / 1_000_000 + " ms");
            return result;
        });

timed.findById("P1");   // findById took 12 ms
```
**This is exactly how Spring AOP works.**

### How Spring uses proxies (very common senior interview topic)
When a bean has `@Transactional`, `@Cacheable`, `@Async` or `@PreAuthorize`, Spring injects a **proxy** instead of your object. The proxy starts the transaction / checks the cache, then calls your real method.
- **JDK dynamic proxy:** used when the bean implements an interface. Proxies the interface.
- **CGLIB proxy:** creates a subclass at runtime. Used when there's no interface; Spring Boot uses it by default.

**The self-invocation trap:**
```java
@Service
public class OrderService {
    public void placeOrder() {
        saveOrder();                  // this.saveOrder(): bypasses the proxy
    }

    @Transactional
    public void saveOrder() { ... }   // NO transaction starts when called from placeOrder()
}
```
Calls from inside the same class don't go through the proxy, so the annotation is ignored. **Fixes:** move `saveOrder()` to another bean; or put `@Transactional` on `placeOrder()`; or use `TransactionTemplate`. Also, `private` and `final` methods can't be proxied by CGLIB.

### When to use / avoid
- **Use when:** lazy loading, access control, caching, remote calls, logging/metrics/transactions around existing code.
- **Avoid when:** the extra layer adds latency or hides behaviour that should be explicit.

### Interview Q&A
- **Q1. Proxy vs Decorator?** Same shape. Proxy controls *access* and manages the real object's lifecycle; it's usually created by a framework and the client doesn't know. Decorator adds *features* and is composed by the client.
- **Q2. JDK dynamic proxy vs CGLIB?** JDK needs an interface and proxies the interface. CGLIB subclasses the class, so it can't proxy `final` classes or `final`/`private` methods.
- **Q3. Why doesn't `@Transactional` work on a method called from the same class?** Self-invocation bypasses the proxy (see above).
- **Q4. Hibernate `LazyInitializationException`?** The lazy proxy tries to load data after the session has closed. Fix with fetch joins, DTO projections or an entity graph, not by enabling open-session-in-view.

### 30-second revision
- Stand-in with the same interface that controls access to the real object.
- Types: virtual (lazy), protection, remote, caching, logging.
- `Proxy.newProxyInstance` + `InvocationHandler` = dynamic proxy.
- Spring AOP = proxies (JDK if interface, CGLIB otherwise).
- Self-invocation skips the proxy, so `@Transactional` / `@Cacheable` are ignored.

### Practice task
Write a protection proxy for `DocumentService.delete(String id, User user)` that only lets `ADMIN` users through. Then write the same thing as a dynamic proxy that reads a custom `@AdminOnly` annotation on the interface method.

---

## #9 Abstract Factory

### What is it?
A factory of factories: an interface for creating a **family of related objects** that must be used **together**, without naming their concrete classes.

- **Type:** Creational
- **Problem it solves:** your app runs on AWS or GCP. If you use AWS storage, you must also use the AWS queue; mixing S3 with Pub/Sub would break. Abstract Factory guarantees you get a **matching set**.
- **Analogy:** IKEA furniture collections. Pick the "Modern" collection and the chair, sofa and table all match. You never get a Modern chair with a Victorian table.

Memory trick: **"One factory, one matching family."**

### Code
```java
// Abstract products
public interface Storage      { void upload(String file); }
public interface MessageQueue { void send(String message); }

// AWS family
public class S3Storage implements Storage      { public void upload(String f) { System.out.println("S3: " + f); } }
public class SqsQueue  implements MessageQueue { public void send(String m)   { System.out.println("SQS: " + m); } }

// GCP family
public class GcsStorage   implements Storage      { public void upload(String f) { System.out.println("GCS: " + f); } }
public class PubSubQueue  implements MessageQueue { public void send(String m)   { System.out.println("Pub/Sub: " + m); } }

// Abstract factory
public interface CloudFactory {
    Storage createStorage();
    MessageQueue createQueue();
}

// Concrete factories: each creates one consistent family
public class AwsFactory implements CloudFactory {
    public Storage createStorage()    { return new S3Storage(); }
    public MessageQueue createQueue() { return new SqsQueue(); }
}
public class GcpFactory implements CloudFactory {
    public Storage createStorage()    { return new GcsStorage(); }
    public MessageQueue createQueue() { return new PubSubQueue(); }
}

// Client: depends only on interfaces
public class FileProcessor {
    private final Storage storage;
    private final MessageQueue queue;

    public FileProcessor(CloudFactory factory) {
        this.storage = factory.createStorage();
        this.queue = factory.createQueue();
    }

    public void process(String file) {
        storage.upload(file);
        queue.send("uploaded " + file);
    }
}

// Choose the family once, e.g. from config
CloudFactory factory = "aws".equals(System.getenv("CLOUD")) ? new AwsFactory() : new GcpFactory();
new FileProcessor(factory).process("invoice.pdf");
```

### When to use / avoid
- **Use when:** you have product families that must match (cloud providers, UI themes, database vendors, test vs production environments).
- **Avoid when:** you only create one kind of product (use Factory Method), or new product *types* are added often. Adding `createCache()` means changing the interface and **every** factory.

### Where you see it in Java / Spring
- `DocumentBuilderFactory`, `TransformerFactory`, `XPathFactory` (JAXP): pick an XML implementation family.
- JDBC: a driver supplies a matching `Connection`, `Statement` and `ResultSet` family.
- Spring profiles (`@Profile("aws")` vs `@Profile("gcp")`) are a practical way to wire one family of beans or the other.

### Interview Q&A
- **Q1. Factory Method vs Abstract Factory?** Factory Method creates **one** product, with subclasses deciding which. Abstract Factory creates a **family** of related products, and you pass in the factory object (composition).
- **Q2. Main benefit?** Consistency: products from the same family are always used together.
- **Q3. Main drawback?** Adding a new product type touches the interface and every concrete factory.
- **Q4. How do you do this in Spring?** Define beans per family under `@Profile` or `@ConditionalOnProperty`, so the right family is wired at startup.

### 30-second revision
- Factory of factories: creates families of related objects.
- Concrete factory per family (`AwsFactory`, `GcpFactory`).
- Guarantees matching products. Hard to add new product types.
- JDK: `DocumentBuilderFactory`. Spring: profiles per family.

### Practice task
Build a `UiThemeFactory` with `LightThemeFactory` and `DarkThemeFactory`, each producing a matching `Button`, `TextBox` and `Dialog`. Render a login screen with each theme.

---

## #10 Template Method

### What is it?
A parent class defines the **skeleton of an algorithm** in one `final` method (the "template"), and lets subclasses fill in **specific steps** without changing the order.

- **Type:** Behavioral
- **Problem it solves:** several classes follow the same steps (fetch → format → write) but differ in one or two steps. Copy-pasting the flow everywhere leads to drift and bugs.
- **Analogy:** a recipe card for any curry. Heat oil → fry onions → add spices → add main ingredient → simmer. The steps are fixed; chicken vs paneer vs dal is what changes.

Memory trick: **"Parent owns the order, children own the steps."** It follows the **Hollywood Principle**: "Don't call us, we'll call you." The parent calls the subclass, not the other way round.

### Code
```java
public abstract class ReportExporter {

    // The template method: final, so subclasses can't change the order
    public final void export(String reportId) {
        List<String> rows = fetchData(reportId);
        String content = format(rows);
        if (shouldCompress()) {                 // hook
            content = compress(content);
        }
        write(content);
    }

    // Shared step with a default implementation
    protected List<String> fetchData(String reportId) {
        return List.of("row1", "row2", "row3");
    }

    // Steps subclasses MUST implement
    protected abstract String format(List<String> rows);
    protected abstract void write(String content);

    // Hook: optional override, sensible default
    protected boolean shouldCompress() { return false; }

    private String compress(String s) { return "[zipped]" + s; }
}

public class CsvExporter extends ReportExporter {
    protected String format(List<String> rows) { return String.join(",", rows); }
    protected void write(String content)       { System.out.println("CSV -> " + content); }
}

public class PdfExporter extends ReportExporter {
    protected String format(List<String> rows) { return "<pdf>" + rows + "</pdf>"; }
    protected void write(String content)       { System.out.println("PDF -> " + content); }
    @Override
    protected boolean shouldCompress()         { return true; }
}

new CsvExporter().export("R-1");   // CSV -> row1,row2,row3
new PdfExporter().export("R-1");   // PDF -> [zipped]<pdf>[row1, row2, row3]</pdf>
```

**Three kinds of methods:** the **template method** (`final`, defines order), **abstract steps** (must override), and **hooks** (may override, with a default).

### When to use / avoid
- **Use when:** several classes share the same process with a few varying steps; you're building a framework where users plug in their own logic.
- **Avoid when:** steps vary independently in many combinations (use Strategy), or deep inheritance is already a problem. Template Method locks you into inheritance.

### Where you see it in Java / Spring
- `AbstractList`: implement `get()` and `size()`, and you get `iterator()`, `indexOf()`, `contains()` and more for free.
- `InputStream.read(byte[])` is built on the abstract `read()`.
- `HttpServlet.service()` calls your `doGet()` / `doPost()`.
- Spring: `JdbcTemplate`, `RestTemplate`, `TransactionTemplate`, `AbstractController`. These use a **callback** variant: you pass a lambda (`RowMapper`) instead of subclassing.

### Interview Q&A
- **Q1. Template Method vs Strategy?** Template Method uses **inheritance**: the skeleton is fixed and steps are overridden at compile time. Strategy uses **composition**: the whole algorithm is swapped at runtime.
- **Q2. Why is the template method `final`?** So subclasses can't reorder or skip steps.
- **Q3. What's a hook?** A step with a default (often empty) implementation that subclasses can optionally override.
- **Q4. How is `JdbcTemplate` a template?** It owns the fixed steps: get connection, create statement, execute, handle exceptions, close resources. You only supply the SQL and a `RowMapper` callback.

### 30-second revision
- `final` template method defines the order; subclasses fill in the steps.
- Abstract steps (must) + hooks (may).
- Hollywood Principle: the parent calls the child.
- JDK: `AbstractList`, `HttpServlet`. Spring: `JdbcTemplate` (callback style).
- Inheritance-based; Strategy is the composition-based alternative.

### Practice task
Write `DataMigrationJob` with a template `run()`: `connectSource()` → `extract()` → `transform()` (hook, default no-op) → `load()` → `report()`. Implement `MySqlToMongoJob` and `CsvToPostgresJob`.

---

## #11 Facade

### What is it?
One **simple front-door class** that hides a **complex subsystem** of many classes behind a few easy methods.

- **Type:** Structural
- **Problem it solves:** placing an order means calling inventory, payment, shipping and notification services in the right order with the right error handling. Every controller doing that itself duplicates logic and couples it to four services.
- **Analogy:** a hotel concierge. You say "book me dinner and a taxi". You don't call the restaurant, the taxi company and the doorman yourself.

Memory trick: **"One door to a complicated house."**

### Code
```java
// Complex subsystem (each could itself be big)
class InventoryService    { void reserve(String productId, int qty) { } double priceOf(String productId) { return 20.0; } }
class PaymentService      { String charge(String userId, String card, double amount) { return "PAY-1"; } }
class ShippingService     { String schedule(String userId, String productId, int qty) { return "TRK-9"; } }
class NotificationService { void sendConfirmation(String userId, String trackingId) { } }

// Facade
public class OrderFacade {
    private final InventoryService inventory;
    private final PaymentService payment;
    private final ShippingService shipping;
    private final NotificationService notification;

    public OrderFacade(InventoryService i, PaymentService p, ShippingService s, NotificationService n) {
        this.inventory = i; this.payment = p; this.shipping = s; this.notification = n;
    }

    public String placeOrder(String userId, String productId, int qty, String card) {
        inventory.reserve(productId, qty);
        payment.charge(userId, card, inventory.priceOf(productId) * qty);
        String trackingId = shipping.schedule(userId, productId, qty);
        notification.sendConfirmation(userId, trackingId);
        return trackingId;
    }
}

// Client: one call instead of four
String tracking = orderFacade.placeOrder("U1", "P42", 2, "card-token");
```
In real code the facade also handles failures, e.g. releasing the reserved stock if payment fails.

### When to use / avoid
- **Use when:** clients need a simple entry point to a complex subsystem; you want to layer a system (controllers → facade/service → many components); wrapping a messy legacy or third-party library.
- **Avoid when:** it turns into a **god class** that does everything. Split it by use case. Also don't *force* everyone through it: advanced clients may still use the subsystem directly.

### Where you see it in Java / Spring
- **SLF4J**: literally "Simple Logging **Facade** for Java", one API over Logback, Log4j2 and others.
- `JdbcTemplate` is also a facade over raw JDBC boilerplate.
- In Spring apps, a well-designed `@Service` is often a facade over repositories, clients and other services.

### Interview Q&A
- **Q1. Facade vs Adapter?** Adapter makes one class fit an interface you already expect. Facade creates a **new, simpler** interface over **many** classes.
- **Q2. Facade vs Mediator?** A facade is one-way: clients call it, and the subsystem doesn't know it exists. A mediator is two-way: components talk to each other *through* it.
- **Q3. Which principle does it support?** The Principle of Least Knowledge (Law of Demeter). Clients only talk to one friend.
- **Q4. Risk?** Becoming a god object. Keep each facade focused on one use case.

### 30-second revision
- One simple class in front of a complex subsystem.
- Reduces coupling: clients know 1 class, not 10.
- SLF4J is the textbook example; service layers act as facades.
- Facade simplifies many; Adapter converts one; Mediator coordinates both ways.

### Practice task
Create a `HomeTheaterFacade` with `watchMovie(title)` and `endMovie()` that coordinate `Projector`, `SoundSystem`, `StreamingPlayer` and `Lights`. Then do a work-style version: `UserOnboardingFacade.onboard(request)` that creates the account, the default settings, a welcome email and an audit log entry.

---

## #12 Command

### What is it?
Turn a **request into an object**. That object holds everything needed to perform the action later, so you can **queue it, log it, retry it or undo it**.

- **Type:** Behavioral
- **Problem it solves:** buttons, menus, schedulers and job queues need to trigger actions without knowing what the action does, and you may need undo/redo, history or delayed execution.
- **Analogy:** a restaurant order slip. The waiter writes your order (the command), puts it in the queue, and the chef (the receiver) executes it later. The waiter doesn't know how to cook.

Memory trick: **"Wrap the action in an object."**

### Code: undo/redo
```java
// Command
public interface Command {
    void execute();
    void undo();
}

// Receiver: does the real work
public class TextEditor {
    private final StringBuilder text = new StringBuilder();
    public void insert(String s)  { text.append(s); }
    public void deleteLast(int n) { text.setLength(text.length() - n); }
    public String getText()       { return text.toString(); }
}

// Concrete command
public class InsertCommand implements Command {
    private final TextEditor editor;
    private final String value;

    public InsertCommand(TextEditor editor, String value) {
        this.editor = editor;
        this.value = value;
    }
    public void execute() { editor.insert(value); }
    public void undo()    { editor.deleteLast(value.length()); }
}

// Invoker: runs commands and keeps history
public class CommandManager {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void run(Command c) {
        c.execute();
        undoStack.push(c);
        redoStack.clear();                 // a new action clears the redo history
    }
    public void undo() {
        if (undoStack.isEmpty()) return;
        Command c = undoStack.pop();
        c.undo();
        redoStack.push(c);
    }
    public void redo() {
        if (redoStack.isEmpty()) return;
        Command c = redoStack.pop();
        c.execute();
        undoStack.push(c);
    }
}

TextEditor editor = new TextEditor();
CommandManager manager = new CommandManager();
manager.run(new InsertCommand(editor, "Hello"));
manager.run(new InsertCommand(editor, " World"));
manager.undo();    // "Hello"
manager.redo();    // "Hello World"
```

**The 4 roles:** Command (interface), Concrete Command (knows the receiver and parameters), Receiver (does the work), Invoker (triggers commands, keeps history).

### When to use / avoid
- **Use when:** undo/redo; job queues and schedulers; retries; macro recording; audit logs of actions; decoupling a UI element from the action it triggers.
- **Avoid when:** it's a simple direct call with none of the above. It adds a class per action.

### Where you see it in Java / Spring
- `Runnable` and `Callable` submitted to an `ExecutorService`: the executor (invoker) runs commands without knowing what they do.
- Swing `Action`, `TimerTask`.
- Spring Batch steps, Spring `@Scheduled` tasks, message-queue payloads ("SendEmailCommand").
- Architecture: **CQRS** (Command Query Responsibility Segregation) commands, and event sourcing.

### Interview Q&A
- **Q1. How do you implement undo?** Each command stores what it needs to reverse itself; the invoker keeps a stack of executed commands.
- **Q2. Command vs Strategy?** Command is *what* to do: a request object you can queue, log or undo. Strategy is *how* to do something: an algorithm you plug in.
- **Q3. Is `Runnable` a command?** Yes: an action wrapped as an object and executed later by someone else.
- **Q4. Undo with Command vs Memento?** Command stores the *operation* and reverses it. Memento stores a *snapshot of state* and restores it. Memento is simpler when reversing is hard.

### 30-second revision
- Request → object (execute + undo).
- Roles: Command, Concrete Command, Receiver, Invoker.
- Enables queues, retries, logging, undo/redo, macros.
- JDK: `Runnable` / `Callable` + `ExecutorService`.

### Practice task
Build a smart-home remote with slots: `LightOnCommand`, `FanSpeedCommand` (remembers the previous speed for undo) and a `MacroCommand` ("Movie mode" = lights off + fan low + TV on) that undoes all its steps in reverse order.

---

## #13 Chain of Responsibility

### What is it?
Pass a request along a **chain of handlers**. Each handler either **handles it**, **rejects it**, or **passes it to the next** one. The sender doesn't know which handler will deal with it.

- **Type:** Behavioral
- **Problem it solves:** a request needs several checks (authentication, rate limiting, validation…) or needs to find the right approver. One giant method with all the checks is hard to change and reorder.
- **Analogy:** expense approval. Under $500 your manager approves; up to $5,000 the director; above that the CFO. You submit once and it travels up until someone can approve it.

Memory trick: **"Handle it or pass it on."**

### Code: request filter pipeline
```java
public record Request(String token, String ip, String body) {}

// Base handler
public abstract class Handler {
    private Handler next;

    public Handler linkWith(Handler next) {    // returns next, so you can chain .linkWith().linkWith()
        this.next = next;
        return next;
    }

    public abstract boolean handle(Request request);

    protected boolean passToNext(Request request) {
        return next == null || next.handle(request);   // end of chain = success
    }
}

// Concrete handlers
public class AuthHandler extends Handler {
    public boolean handle(Request r) {
        if (r.token() == null) { System.out.println("401 Unauthorized"); return false; }
        return passToNext(r);
    }
}
public class RateLimitHandler extends Handler {
    private final Map<String, Integer> hits = new ConcurrentHashMap<>();
    public boolean handle(Request r) {
        if (hits.merge(r.ip(), 1, Integer::sum) > 100) { System.out.println("429 Too Many Requests"); return false; }
        return passToNext(r);
    }
}
public class ValidationHandler extends Handler {
    public boolean handle(Request r) {
        if (r.body() == null || r.body().isBlank()) { System.out.println("400 Bad Request"); return false; }
        return passToNext(r);
    }
}

// Build the chain: order matters, and it's easy to reorder or add steps
Handler chain = new AuthHandler();
chain.linkWith(new RateLimitHandler())
     .linkWith(new ValidationHandler());

chain.handle(new Request("abc", "1.2.3.4", "{\"item\":1}"));   // passes all three
chain.handle(new Request(null, "1.2.3.4", "{}"));              // 401 Unauthorized
```

### Two flavours
| Pipeline / filter (above) | Single handler (approval chain) |
|---|---|
| Every handler checks and passes on; any can stop the chain | The **first handler able to deal with it** handles it, and the rest never see it |
| Servlet filters, Spring Security | Expense approval, support ticket escalation, exception handlers |

### When to use / avoid
- **Use when:** multiple handlers might process a request and the set or order should be configurable; request pipelines; escalation and approval flows.
- **Avoid when:** you need a guarantee someone handles the request (it can fall off the end), or the chain gets so long it's hard to debug.

### Where you see it in Java / Spring
- Servlet `Filter` + `FilterChain.doFilter()`.
- **Spring Security**: a chain of security filters (CSRF, authentication, authorization…).
- Spring MVC `HandlerInterceptor`s; Spring Cloud Gateway filters.
- `java.util.logging.Logger`: passes log records up to parent loggers' handlers.
- Java `try/catch`: an exception travels up the call stack until a matching `catch` handles it.

### Interview Q&A
- **Q1. CoR vs Decorator?** Similar structure. A decorator **always** calls the wrapped object and adds to the result. A handler in a chain **can stop** the chain.
- **Q2. How does Spring Security use it?** Each request passes through an ordered list of filters inside a `SecurityFilterChain`. Each filter does one job and calls `chain.doFilter()` to continue, or stops with a 401/403.
- **Q3. What if nobody handles the request?** Add a default handler at the end, or treat "end of chain" as success or failure explicitly.
- **Q4. Benefits?** Single Responsibility (one check per class), Open/Closed (add handlers without changing others), and reorderable at runtime.

### 30-second revision
- Linked handlers: handle, reject, or pass on.
- Two flavours: pipeline (all check) vs first-match (one handles).
- Servlet filters, Spring Security filter chain, interceptors, logging.
- Unlike Decorator, a handler can stop the flow.

### Practice task
Build an ATM cash dispenser chain: `Note100Handler` → `Note50Handler` → `Note10Handler`. Each dispenses as many of its notes as possible and passes the remainder on. Reject amounts not divisible by 10.

---

## #14 State

### What is it?
An object **changes its behaviour when its internal state changes**. Each state is its own class, and the object hands each action to its current state object.

- **Type:** Behavioral
- **Problem it solves:** an `Order` whose every method has `if (status == NEW) … else if (status == PAID) … else if (status == SHIPPED) …`. Adding a status means editing every method, and invalid transitions (shipping an unpaid order) slip through.
- **Analogy:** a traffic light. The same "next" signal does different things depending on whether it's red, green or amber, and each state knows which state comes next.

Memory trick: **"Behaviour lives in the state, not in if/else."**

### Code: order lifecycle
```
NEW ──pay──▶ PAID ──ship──▶ SHIPPED ──deliver──▶ DELIVERED
 │            │
 └──cancel──▶ CANCELLED ◀──cancel──┘
```
```java
// State interface: by default every action is invalid
public interface OrderState {
    default void pay(Order o)     { throw new IllegalStateException("Can't pay when " + name()); }
    default void ship(Order o)    { throw new IllegalStateException("Can't ship when " + name()); }
    default void deliver(Order o) { throw new IllegalStateException("Can't deliver when " + name()); }
    default void cancel(Order o)  { throw new IllegalStateException("Can't cancel when " + name()); }
    String name();
}

// Concrete states: each overrides only the actions valid for it
public class NewState implements OrderState {
    public void pay(Order o)    { o.setState(new PaidState()); }
    public void cancel(Order o) { o.setState(new CancelledState()); }
    public String name()        { return "NEW"; }
}
public class PaidState implements OrderState {
    public void ship(Order o)   { o.setState(new ShippedState()); }
    public void cancel(Order o) { /* refund first */ o.setState(new CancelledState()); }
    public String name()        { return "PAID"; }
}
public class ShippedState implements OrderState {
    public void deliver(Order o) { o.setState(new DeliveredState()); }
    public String name()         { return "SHIPPED"; }
}
public class DeliveredState implements OrderState { public String name() { return "DELIVERED"; } }
public class CancelledState implements OrderState { public String name() { return "CANCELLED"; } }

// Context
public class Order {
    private OrderState state = new NewState();

    void setState(OrderState state) { this.state = state; }

    public void pay()      { state.pay(this); }
    public void ship()     { state.ship(this); }
    public void deliver()  { state.deliver(this); }
    public void cancel()   { state.cancel(this); }
    public String status() { return state.name(); }
}

Order order = new Order();
order.pay();
order.ship();
order.cancel();   // IllegalStateException: Can't cancel when SHIPPED
```

### Compact version: enum state machine
Good when states hold no data of their own. Easy to store in a DB column.
```java
public enum OrderStatus {
    NEW     { OrderStatus pay()     { return PAID; }      OrderStatus cancel() { return CANCELLED; } },
    PAID    { OrderStatus ship()    { return SHIPPED; }   OrderStatus cancel() { return CANCELLED; } },
    SHIPPED { OrderStatus deliver() { return DELIVERED; } },
    DELIVERED,
    CANCELLED;

    OrderStatus pay()     { throw invalid("pay"); }
    OrderStatus ship()    { throw invalid("ship"); }
    OrderStatus deliver() { throw invalid("deliver"); }
    OrderStatus cancel()  { throw invalid("cancel"); }

    private IllegalStateException invalid(String action) {
        return new IllegalStateException("Cannot " + action + " when " + this);
    }
}

status = status.pay();   // NEW -> PAID
```

### When to use / avoid
- **Use when:** an object has clear states with different allowed actions (orders, payments, tickets, documents in approval, vending machines, elevators, TCP connections); you see the same `switch(status)` in many methods.
- **Avoid when:** there are only 2–3 states with trivial behaviour. An enum + `switch` is enough.

### Where you see it in Java / Spring
- **Spring State Machine** library (states, events, transitions, guards).
- Workflow engines (Camunda), TCP connection states, thread states (`Thread.State`) at the concept level.
- LLD interviews: vending machine, elevator, ATM, order lifecycle. **State is one of the most-used patterns in LLD rounds.**

### Interview Q&A
- **Q1. State vs Strategy?** Same structure (context + interface + implementations). With Strategy the **client chooses** and strategies are independent. With State the **object switches itself** and states know the transitions.
- **Q2. Who changes the state: context or state?** Usually the state objects decide the next state (as above). Alternatively a central transition table in the context. Both are valid; say which and why.
- **Q3. How do you persist it?** Store the state name (or enum) in a DB column, and rebuild the state object when loading.
- **Q4. Benefits?** Removes repeated conditionals, makes invalid transitions impossible or explicit, and a new state is a new class.

### 30-second revision
- Each state = a class. The context delegates to its current state.
- States decide the valid actions and the next state.
- Enum with constant-specific methods = compact version.
- Strategy: the client picks. State: the object changes itself.
- LLD favourite: vending machine, elevator, order lifecycle.

### Practice task
Model a vending machine: `Idle` → (insert coin) → `HasMoney` → (select item) → `Dispensing` → `Idle`, plus `OutOfStock`. Handle "select item with no money", "refund", and "insert coin when out of stock".

---

## #15 Prototype

### What is it?
Create new objects by **copying (cloning) an existing object** instead of building one from scratch.

- **Type:** Creational
- **Problem it solves:** creating an object is expensive (DB calls, parsing, heavy configuration), or you need many similar objects with small differences.
- **Analogy:** photocopying a filled-in form and changing one field, instead of filling a blank form from scratch every time.

Memory trick: **"Copy, then tweak."**

### Shallow vs deep copy (the part interviewers actually test)
| Shallow copy | Deep copy |
|---|---|
| Copies field values; **references point to the same objects** | Also copies the objects those references point to |
| Changing `copy.address.city` also changes the original's | Copy and original are fully independent |
| `Object.clone()` default | You have to write it |

### Code
```java
public class Address {
    private String city;
    public Address(String city) { this.city = city; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}

public class Employee implements Cloneable {
    private String name;
    private Address address;
    private List<String> skills;

    public Employee(String name, Address address, List<String> skills) {
        this.name = name;
        this.address = address;
        this.skills = skills;
    }

    @Override
    public Employee clone() {
        try {
            Employee copy = (Employee) super.clone();          // shallow: copies references
            copy.address = new Address(address.getCity());     // deep-copy mutable fields
            copy.skills = new ArrayList<>(skills);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);                       // can't happen: we implement Cloneable
        }
    }
}
```

**Preferred in modern Java: a copy constructor** (no `Cloneable`, no checked exception, no casting):
```java
public Employee(Employee other) {
    this.name = other.name;
    this.address = new Address(other.address.getCity());
    this.skills = new ArrayList<>(other.skills);
}

Employee copy = new Employee(original);
```

**Prototype registry:** keep ready-made templates and hand out copies.
```java
public class TemplateRegistry {
    private final Map<String, Document> templates = new HashMap<>();
    public void register(String key, Document template) { templates.put(key, template); }
    public Document create(String key) { return templates.get(key).copy(); }   // copy() = your deep-copy method
}
```

### When to use / avoid
- **Use when:** creation is costly and copies are cheap; you need many near-identical objects (game entities, document templates, test fixtures); you want to keep a snapshot before modifying.
- **Avoid when:** objects are immutable (just share them; records need no copying), or the object graph has cycles that make deep copying painful.

### Where you see it in Java / Spring
- `Object.clone()`, `ArrayList.clone()` and `HashMap.clone()` (both **shallow**).
- **Spring `@Scope("prototype")`** means a *new bean instance every time it's requested*. It borrows the name but **does not clone** anything. A common trick question.

### Interview Q&A
- **Q1. Shallow vs deep copy?** See the table. Give the `Address` example.
- **Q2. Why is `Cloneable` considered broken?** It's a marker interface with no `clone()` method; `Object.clone()` is protected, throws a checked exception, returns `Object`, and is shallow. Effective Java recommends copy constructors or copy factories instead.
- **Q3. Is Spring's prototype scope the Prototype pattern?** No. Spring creates a fresh instance through the normal bean lifecycle; nothing is cloned.
- **Q4. How do immutable objects relate?** Immutable objects never need copying: share one instance safely. That's often a better design.

### 30-second revision
- Make new objects by copying an existing one.
- Shallow copy shares references; deep copy duplicates them.
- Prefer copy constructors over `Cloneable`.
- `ArrayList.clone()` is shallow. Spring prototype scope ≠ cloning.

### Practice task
Create a `GameCharacter` with `name`, `Stats stats` (mutable) and `List<Item> inventory`. Write a deep copy, then prove it works by modifying the copy's stats and inventory and checking the original is unchanged.

---

## #16 Composite

### What is it?
Arrange objects into a **tree**, and let clients treat a **single item** and a **group of items** the **same way** through one interface.

- **Type:** Structural
- **Problem it solves:** file systems, org charts, menus and UI layouts are trees. Without Composite, client code is full of `if (item instanceof Folder) { loop } else { … }`.
- **Analogy:** an army. A general gives an order to a division; it passes to brigades, then squads, then soldiers. Whether you command one soldier or a whole division, the order is the same.

Memory trick: **"Treat one and many the same."**

### Code: file system
```java
// Component
public interface FileSystemItem {
    String name();
    long size();
    void print(String indent);
}

// Leaf
public class FileItem implements FileSystemItem {
    private final String name;
    private final long size;

    public FileItem(String name, long size) { this.name = name; this.size = size; }

    public String name() { return name; }
    public long size()   { return size; }
    public void print(String indent) { System.out.println(indent + name + " (" + size + " B)"); }
}

// Composite: holds children, which can be files OR folders
public class Folder implements FileSystemItem {
    private final String name;
    private final List<FileSystemItem> children = new ArrayList<>();

    public Folder(String name) { this.name = name; }

    public Folder add(FileSystemItem item) { children.add(item); return this; }

    public String name() { return name; }
    public long size()   { return children.stream().mapToLong(FileSystemItem::size).sum(); }   // recursion
    public void print(String indent) {
        System.out.println(indent + name + "/");
        children.forEach(c -> c.print(indent + "  "));
    }
}

Folder root = new Folder("root")
        .add(new FileItem("readme.md", 120))
        .add(new Folder("src")
                .add(new FileItem("App.java", 900))
                .add(new FileItem("Util.java", 300)));

root.size();     // 1320, the client never checks file vs folder
root.print("");
```

**The 3 roles:** Component (shared interface), Leaf (no children), Composite (has children and delegates to them).

### When to use / avoid
- **Use when:** your data is naturally a tree (part–whole hierarchy) and you want operations (size, price, render, permissions) to work uniformly at every level.
- **Avoid when:** the structure isn't really a tree, or leaves and composites need very different operations (you end up with `add()` on a leaf that throws).

### Where you see it in Java / Spring
- AWT/Swing: `Container` extends `Component` and holds other `Component`s.
- XML/HTML DOM: `Node` with child `Node`s.
- Spring: `CompositeCacheManager`, `CompositePropertySource`, `CompositeHealthContributor` (Actuator).
- Real systems: org charts, category trees, menus, bills of materials, permission groups (a group contains users and groups).

### Interview Q&A
- **Q1. Where does `add()` / `remove()` go?** Only in the composite (type-safe, used above), or in the component interface (uniform, but leaves must throw). Say the trade-off.
- **Q2. How is `size()` computed?** Recursively: the composite asks each child, and leaves return their own value.
- **Q3. Composite vs Decorator?** Both are recursive structures. Composite has **many** children and *aggregates* them. Decorator has **one** wrapped object and *adds behaviour*.
- **Q4. Real example?** An e-commerce bundle: a `Product` and a `Bundle` of products (which may contain bundles) both have `price()`.

### 30-second revision
- Tree of objects; leaves and groups share one interface.
- The composite delegates to its children (recursion).
- Clients never write `instanceof` checks.
- Swing `Container`, DOM, Spring `Composite*` classes.

### Practice task
Model a company org chart: `Employee` (leaf) and `Manager` (composite with reports). Implement `totalSalary()` and `headcount()` for any node, and print the tree with indentation.

---

## #17 Iterator

### What is it?
A standard way to **go through the elements of a collection one by one**, without exposing how the collection stores them (array, linked list, tree…).

- **Type:** Behavioral
- **Problem it solves:** clients shouldn't need to know whether a collection is an array, a linked list or a tree to loop over it, and the collection should be able to offer different traversal orders.
- **Analogy:** a TV remote's "next channel" button. You don't need to know how channels are stored; you just press next.

Memory trick: **"`hasNext()`, `next()`, don't peek inside."**

### Code: make your own class work with for-each
```java
public class Range implements Iterable<Integer> {
    private final int start, end, step;

    public Range(int start, int end, int step) {
        this.start = start; this.end = end; this.step = step;
    }

    @Override
    public Iterator<Integer> iterator() {
        return new Iterator<>() {
            private int current = start;

            @Override
            public boolean hasNext() { return current < end; }

            @Override
            public Integer next() {
                if (!hasNext()) throw new NoSuchElementException();
                int value = current;
                current += step;
                return value;
            }
        };
    }
}

for (int x : new Range(0, 10, 3)) {
    System.out.print(x + " ");    // 0 3 6 9
}
```
Implementing `Iterable<T>` is what makes the enhanced for-loop work.

### Fail-fast vs fail-safe (classic Java interview question)
```java
List<Integer> list = new ArrayList<>(List.of(1, 2, 3, 4));
for (Integer x : list) {
    if (x % 2 == 0) list.remove(x);     // throws ConcurrentModificationException
}
```
| Fail-fast | Fail-safe (weakly consistent) |
|---|---|
| `ArrayList`, `HashMap` iterators | `CopyOnWriteArrayList`, `ConcurrentHashMap` iterators |
| Throw `ConcurrentModificationException` if the collection is changed during iteration (tracked by `modCount`) | Iterate over a snapshot or tolerate changes; never throw |
| Fast, no copying | Extra memory or may not show the latest changes |

**Correct ways to remove while iterating:**
```java
Iterator<Integer> it = list.iterator();
while (it.hasNext()) {
    if (it.next() % 2 == 0) it.remove();       // safe
}

list.removeIf(x -> x % 2 == 0);                // simplest (Java 8+)
```

### When to use / avoid
- **Use when:** you build a custom collection or data structure (tree, graph, paginated API results) and want clients to loop over it naturally; you need multiple traversal orders (in-order vs level-order).
- **Avoid when:** a standard Java collection already does the job, which is almost always.

### Where you see it in Java / Spring
- `java.util.Iterator`, `Iterable`, `ListIterator` (bidirectional), `Spliterator` (parallel streams), `Scanner`.
- Spring Data: `Page` / `Slice` and `Stream<T>` results from repositories.
- Paginated REST clients that fetch the next page lazily inside `hasNext()`.

### Interview Q&A
- **Q1. Why `ConcurrentModificationException`?** Fail-fast iterators compare the collection's `modCount` with the value they saw when they started; a mismatch means the collection changed underneath them.
- **Q2. How do you remove safely while iterating?** `iterator.remove()` or `removeIf()`; or use a concurrent collection.
- **Q3. `Iterator` vs `Iterable`?** `Iterable` is something you *can* loop over (it has `iterator()`). `Iterator` is the cursor doing the looping (`hasNext()`, `next()`).
- **Q4. Internal vs external iterator?** External: you control the loop (`hasNext`/`next`). Internal: you pass behaviour and the collection loops (`forEach(lambda)`, streams).

### 30-second revision
- Traverse without exposing internals: `hasNext()` + `next()`.
- Implement `Iterable<T>` to support for-each.
- Fail-fast (`ArrayList`, `HashMap`) vs fail-safe (`CopyOnWriteArrayList`, `ConcurrentHashMap`).
- Remove with `iterator.remove()` or `removeIf()`.

### Practice task
Write a `BinaryTree<T>` that implements `Iterable<T>` with **in-order** traversal using an explicit stack (no recursion). This is also a common DSA question.

---

## #18 Quick pass: the less common six

These come up less often in interviews. Know the idea, one example and where it's used.

### Bridge (Structural)
**Idea:** split a class into two separate hierarchies, the **abstraction** (what) and the **implementation** (how), connected by composition, so both can grow independently.
**Problem:** 3 alert types × 3 channels as subclasses = 9 classes (`UrgentSmsAlert`, `UrgentEmailAlert`…). With Bridge it's 3 + 3 = 6, and it grows as N + M instead of N × M.
```java
public interface MessageSender { void send(String text); }          // implementation side
public class SmsSender   implements MessageSender { public void send(String t) { System.out.println("SMS: " + t); } }
public class EmailSender implements MessageSender { public void send(String t) { System.out.println("Email: " + t); } }

public abstract class Alert {                                         // abstraction side
    protected final MessageSender sender;                             // the "bridge"
    protected Alert(MessageSender sender) { this.sender = sender; }
    public abstract void raise(String message);
}
public class UrgentAlert extends Alert {
    public UrgentAlert(MessageSender s) { super(s); }
    public void raise(String m) { sender.send("[URGENT] " + m); }
}

new UrgentAlert(new SmsSender()).raise("DB is down");
```
**Where:** JDBC (your code uses the JDBC API; vendor drivers are the implementations), SLF4J with its bindings.
**vs Adapter:** Bridge is designed **up front** to let two sides vary. Adapter is applied **afterwards** to make mismatched things fit.

### Flyweight (Structural)
**Idea:** save memory when you have **huge numbers of similar objects** by **sharing** the common part (intrinsic state) and keeping only the unique part (extrinsic state) per object.
```java
public record TreeType(String species, String color, byte[] texture) {}   // shared, heavy (intrinsic)
public record Tree(int x, int y, TreeType type) {}                        // unique, light (extrinsic)

public class TreeTypeFactory {
    private static final Map<String, TreeType> CACHE = new ConcurrentHashMap<>();
    public static TreeType get(String species, String color) {
        return CACHE.computeIfAbsent(species + ":" + color,
                k -> new TreeType(species, color, loadTexture(species)));   // loadTexture: expensive, done once
    }
}
// A million Trees, but only a handful of TreeType objects in memory
```
**Where:** `Integer.valueOf()` caches -128 to 127 (this is why `Integer ==` "works" for small numbers); the **String pool** / `intern()`; `Boolean.valueOf()`; characters in text editors; game particles.
**Rule:** shared state must be **immutable**.

### Mediator (Behavioral)
**Idea:** objects don't talk to each other directly; they all talk through **one central mediator**. Many-to-many connections become many-to-one.
```java
public class ChatRoom {                                          // Mediator
    private final List<User> users = new ArrayList<>();
    public void join(User u) { users.add(u); }
    public void broadcast(String msg, User from) {
        users.stream().filter(u -> u != from).forEach(u -> u.receive(from.name() + ": " + msg));
    }
}

public class User {
    private final String name;
    private final ChatRoom room;
    public User(String name, ChatRoom room) { this.name = name; this.room = room; room.join(this); }
    public String name() { return name; }
    public void send(String msg)    { room.broadcast(msg, this); }      // talks to the mediator, not to users
    public void receive(String msg) { System.out.println(name + " got -> " + msg); }
}
```
**Analogy:** air traffic control. Planes talk to the tower, not to each other.
**Where:** Spring MVC `DispatcherServlet` (coordinates handler mappings, adapters, view resolvers), UI dialogs coordinating widgets, message brokers at system level.
**Risk:** the mediator becomes a god object.

### Memento (Behavioral)
**Idea:** take a **snapshot** of an object's state so you can **restore it later**, without exposing its internals.
```java
public class Editor {
    private String content = "";

    public void type(String s) { content += s; }
    public String content()    { return content; }

    public Snapshot save()             { return new Snapshot(content); }
    public void restore(Snapshot s)    { this.content = s.content(); }

    public record Snapshot(String content) {}       // immutable snapshot
}

Editor editor = new Editor();
Deque<Editor.Snapshot> history = new ArrayDeque<>();

editor.type("Hello");
history.push(editor.save());
editor.type(" oops");
editor.restore(history.pop());     // back to "Hello"
```
**Roles:** Originator (`Editor`), Memento (`Snapshot`), Caretaker (the `history` stack).
**Where:** undo in editors, game save points, DB transaction rollback (conceptually), draft autosave.
**vs Command for undo:** Memento stores **state**; Command stores the **operation** and reverses it. Memento is memory-heavy for big objects.

### Visitor (Behavioral)
**Idea:** add **new operations** to a stable class hierarchy **without modifying those classes**. The operation lives in a visitor class with one `visit` method per element type ("double dispatch").
```java
public interface ShapeVisitor<R> {
    R visit(Circle c);
    R visit(Rect r);
}
public interface Shape { <R> R accept(ShapeVisitor<R> v); }

public record Circle(double r) implements Shape {
    public <R> R accept(ShapeVisitor<R> v) { return v.visit(this); }
}
public record Rect(double w, double h) implements Shape {
    public <R> R accept(ShapeVisitor<R> v) { return v.visit(this); }
}

public class AreaVisitor implements ShapeVisitor<Double> {        // a new operation = a new visitor
    public Double visit(Circle c) { return Math.PI * c.r() * c.r(); }
    public Double visit(Rect r)   { return r.w() * r.h(); }
}

double area = new Circle(2).accept(new AreaVisitor());
```
**Trade-off:** adding operations is easy; adding a new element type is hard (every visitor changes).
**Where:** compilers and AST tools, `java.nio.file.FileVisitor` (`Files.walkFileTree`), `javax.lang.model` element visitors.
**Modern Java (21+):** sealed interfaces + pattern-matching `switch` often replace Visitor:
```java
sealed interface Shape2 permits Circle2, Rect2 {}
record Circle2(double r) implements Shape2 {}
record Rect2(double w, double h) implements Shape2 {}

double area(Shape2 s) {
    return switch (s) {                          // compiler checks every type is handled
        case Circle2 c -> Math.PI * c.r() * c.r();
        case Rect2 r   -> r.w() * r.h();
    };
}
```

### Interpreter (Behavioral)
**Idea:** represent a small language's grammar as classes, and evaluate sentences by building and walking an expression tree.
```java
interface Expr { int eval(); }
record Num(int value)          implements Expr { public int eval() { return value; } }
record Add(Expr left, Expr right) implements Expr { public int eval() { return left.eval() + right.eval(); } }
record Mul(Expr left, Expr right) implements Expr { public int eval() { return left.eval() * right.eval(); } }

// (2 + 3) * 4
Expr e = new Mul(new Add(new Num(2), new Num(3)), new Num(4));
e.eval();   // 20
```
**Where:** `java.util.regex.Pattern`, Spring Expression Language (**SpEL**, e.g. `@Value("#{...}")`, `@PreAuthorize("hasRole('ADMIN')")`), rule engines, SQL parsers.
**Use rarely:** only for small, simple grammars. For anything bigger use a parser generator (ANTLR).

---

## Look-alike patterns: how to tell them apart

Interviewers love "what's the difference between X and Y?". These are the common pairs.

| Pair | The difference in one line |
|---|---|
| **Adapter vs Decorator vs Proxy** | All wrap an object. Adapter **changes** the interface. Decorator keeps it and **adds features**. Proxy keeps it and **controls access**. |
| **Decorator vs Proxy** | Decorator: the client builds the stack, often several layers. Proxy: usually created by a framework, invisible to the client, manages the real object's lifecycle. |
| **Adapter vs Facade** | Adapter makes **one** class fit an existing interface. Facade creates a **new simpler** interface over **many** classes. |
| **Facade vs Mediator** | Facade is one-way (client → subsystem). Mediator is two-way (components talk *through* it). |
| **Strategy vs State** | Strategy: the client picks, and strategies are independent. State: the object switches itself, and states know the transitions. |
| **Strategy vs Template Method** | Strategy = composition, swap the whole algorithm at runtime. Template Method = inheritance, fixed skeleton, override steps. |
| **Strategy vs Command** | Strategy = *how* to do something. Command = *what* to do, as an object you can queue, log or undo. |
| **Factory Method vs Abstract Factory** | One product, chosen by a subclass vs a **family** of matching products from a factory object. |
| **Factory vs Builder** | Factory picks *which* class in one call. Builder assembles *one* complex object step by step. |
| **Chain of Responsibility vs Decorator** | A handler **can stop** the chain. A decorator **always** delegates. |
| **Composite vs Decorator** | Composite has **many** children and aggregates. Decorator wraps **one** object and adds behaviour. |
| **Observer vs Mediator** | Observer: one-to-many broadcast. Mediator: many-to-many coordination through a hub. |
| **Observer vs Pub-Sub** | Observer: the subject calls observers directly. Pub-Sub: a broker in between, fully decoupled. |
| **Command vs Memento (undo)** | Command reverses the **operation**. Memento restores a **snapshot of state**. |
| **Prototype vs Spring prototype scope** | Prototype pattern **clones**. Spring prototype scope creates a **new bean** each time; no cloning. |

---

## Patterns inside Spring (great for "where have you used patterns?")

| Pattern | Where in Spring |
|---|---|
| Singleton | Default bean scope (one per container) |
| Factory | `BeanFactory`, `ApplicationContext`, `FactoryBean<T>` |
| Abstract Factory | Profile-based bean families (`@Profile`, `@ConditionalOnProperty`) |
| Builder | `UriComponentsBuilder`, `WebClient.builder()`, `ResponseEntity`, `MockMvcRequestBuilders` |
| Prototype (name only) | `@Scope("prototype")`: new instance per request, not cloning |
| Proxy | AOP: `@Transactional`, `@Cacheable`, `@Async`, `@PreAuthorize` (JDK proxy or CGLIB) |
| Decorator | `HttpServletRequestWrapper`, `ContentCachingRequestWrapper`, `TransactionAwareCacheDecorator` |
| Adapter | Spring MVC `HandlerAdapter`, `MessageListenerAdapter` |
| Facade | `JdbcTemplate` over raw JDBC; your own `@Service` classes |
| Template Method | `JdbcTemplate`, `RestTemplate`, `TransactionTemplate` (callback style) |
| Strategy | `PasswordEncoder`, `PlatformTransactionManager`, injected `List<Strategy>` / `Map<String, Strategy>` |
| Observer | `ApplicationEventPublisher` + `@EventListener` / `@TransactionalEventListener` |
| Chain of Responsibility | Spring Security `SecurityFilterChain`, `HandlerInterceptor`s, Gateway filters |
| Mediator / Front Controller | `DispatcherServlet` |
| Interpreter | SpEL (`#{...}`, `@PreAuthorize("...")`) |
| Composite | `CompositeCacheManager`, `CompositePropertySource`, Actuator `CompositeHealthContributor` |

---

## Patterns for common LLD (low-level design) interview problems

In LLD rounds you're expected to *use* patterns naturally, not list them. This is which ones usually fit.

| LLD problem | Patterns that usually fit |
|---|---|
| Parking lot | Singleton (lot), Factory (vehicles/spots), Strategy (pricing, spot allocation), Observer (display boards) |
| Elevator system | State (idle/moving/doors open), Strategy (scheduling algorithm), Command (floor requests), Observer |
| Vending machine | State (idle/has money/dispensing/out of stock), Strategy (payment) |
| Notification service | Factory or Strategy (channel), Observer (events), Builder (message), Decorator (retry/logging), Template Method (send flow) |
| Logging framework | Singleton (logger), Chain of Responsibility (log levels), Strategy (appenders/formatters), Builder (config) |
| Payment system | Strategy (methods), Adapter (gateway SDKs), Factory, State (payment lifecycle), Proxy (fraud check / retry) |
| Food delivery / order system | State (order lifecycle), Observer (status updates), Strategy (rider assignment), Facade (place order) |
| Text editor | Command (undo/redo), Memento (snapshots), Flyweight (characters), Composite (document structure) |
| Rate limiter | Strategy (token bucket vs sliding window), Factory, Proxy/Decorator (wrap the API) |
| Cache (LRU/LFU) | Strategy (eviction policy), Proxy/Decorator (cache in front of a slow service) |
| Splitwise / expense sharing | Strategy (equal/exact/percentage split), Observer (balance updates), Factory |
| Chess / board game | State (game status), Command (moves + undo), Factory (pieces), Strategy (move rules per piece) |

**How to answer any "use a pattern" question:**
1. **Problem first:** say what's painful without the pattern.
2. **Name the pattern and its roles** (e.g. Context, Strategy, Concrete Strategies).
3. **Sketch the code:** interfaces and one implementation are enough.
4. **Real example:** from your work, the JDK or Spring.
5. **Trade-off:** when you would *not* use it.

---

## Master cheat sheet (one page)

| # | Pattern | One-liner | Remember it by |
|---|---|---|---|
| 1 | Singleton | Exactly one instance, one global access point | `Runtime.getRuntime()`; Spring default scope |
| 2 | Factory Method | Ask for an object instead of `new`; subclass or registry decides the type | `Calendar.getInstance()`, `BeanFactory` |
| 3 | Builder | Build a complex immutable object step by step | `HttpRequest.newBuilder()`, Lombok `@Builder` |
| 4 | Strategy | Swappable algorithms behind one interface | `Comparator`, `PasswordEncoder` |
| 5 | Observer | Subject notifies all subscribers on change | `@EventListener`, listeners |
| 6 | Decorator | Wrap with the same interface to add features; stackable | `BufferedReader(new FileReader(...))` |
| 7 | Adapter | Translate an incompatible interface into the one you need | `Arrays.asList`, `InputStreamReader` |
| 8 | Proxy | Stand-in that controls access (lazy, cache, security, transactions) | Spring AOP, `@Transactional`, Hibernate lazy loading |
| 9 | Abstract Factory | Create families of matching objects | `DocumentBuilderFactory`, AWS vs GCP family |
| 10 | Template Method | Parent fixes the steps' order, children fill in steps | `HttpServlet`, `JdbcTemplate`, `AbstractList` |
| 11 | Facade | One simple front door to a complex subsystem | SLF4J, service layer |
| 12 | Command | Request as an object: queue, log, undo | `Runnable` + `ExecutorService` |
| 13 | Chain of Responsibility | Pass along handlers until one handles or rejects | Servlet filters, Spring Security |
| 14 | State | Behaviour changes with internal state; states handle transitions | Order lifecycle, vending machine |
| 15 | Prototype | Create by copying an existing object (shallow vs deep) | `clone()`, copy constructors |
| 16 | Composite | Tree where one item and a group share an interface | Swing `Container`, file system |
| 17 | Iterator | Traverse without exposing internals | `Iterator`, for-each, fail-fast |
| 18 | Bridge | Split abstraction and implementation so both vary | JDBC API + drivers |
| 19 | Flyweight | Share common immutable state across many objects | `Integer.valueOf` cache, String pool |
| 20 | Mediator | Objects talk through a central hub, not each other | `DispatcherServlet`, chat room |
| 21 | Memento | Snapshot and restore state without exposing internals | Undo, save points |
| 22 | Visitor | Add operations to a hierarchy without changing it | `FileVisitor`; sealed + `switch` in Java 21 |
| 23 | Interpreter | Grammar as classes; evaluate expression trees | Regex, SpEL |

**SOLID connection (one line each):**
- **S**ingle Responsibility → Decorator, Chain of Responsibility, Command (one job per class)
- **O**pen/Closed → Strategy, Factory, Observer, Decorator (add a class, don't edit)
- **L**iskov Substitution → every pattern built on interfaces relies on it (any Strategy/Decorator must be swappable)
- **I**nterface Segregation → small focused interfaces (`Command`, `OrderListener`)
- **D**ependency Inversion → Factory, Abstract Factory, Strategy (depend on interfaces, not concrete classes)

---

**You've covered all 23.** Next step: pick 3 LLD problems from the table above (start with parking lot, vending machine and notification service) and design each in code, using the patterns naturally.
