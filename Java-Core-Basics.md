# Java Core Basics — Revision Notes

> The foundation you should know before design patterns, LLD, or Spring: JVM and memory, OOP, core language rules, collections, exceptions, generics, Java 8+ features, multithreading, and garbage collection.
> Each section has: the idea in one line, the key points, a small example where it helps, and common interview traps.

---

## Table of contents

1. [Java platform: JDK, JRE, JVM](#1-java-platform-jdk-jre-jvm)
2. [Primitive types and references](#2-primitive-types-and-references)
3. [Memory: stack, heap, metaspace](#3-memory-stack-heap-metaspace)
4. [Object-oriented programming](#4-object-oriented-programming)
5. [Classes, interfaces, abstract classes](#5-classes-interfaces-abstract-classes)
6. [Access modifiers, static, final](#6-access-modifiers-static-final)
7. [equals, hashCode, toString](#7-equals-hashcode-tostring)
8. [Strings and immutability](#8-strings-and-immutability)
9. [Exceptions](#9-exceptions)
10. [Generics](#10-generics)
11. [Collections framework](#11-collections-framework)
12. [Java 8+ features](#12-java-8-features)
13. [Multithreading and concurrency](#13-multithreading-and-concurrency)
14. [Garbage collection](#14-garbage-collection)
15. [Quick interview traps](#15-quick-interview-traps)

---

## 1. Java platform: JDK, JRE, JVM

- **JVM (Java Virtual Machine):** runs compiled bytecode (`.class` files). It is what makes Java "write once, run anywhere". It loads classes, verifies bytecode, manages memory, runs garbage collection, and JIT-compiles hot code to native machine code.
- **JRE (Java Runtime Environment):** JVM + core libraries. Enough to *run* Java programs.
- **JDK (Java Development Kit):** JRE + compiler (`javac`) + tools (`jar`, `javadoc`, `jshell`). Needed to *develop* Java.

```
Source (.java) --javac--> Bytecode (.class) --JVM--> Machine code (at runtime)
```

**Versions:** Java 8 (LTS, lambdas and streams), Java 11 (LTS), Java 17 (LTS, records, sealed classes), Java 21 (LTS, virtual threads). Use an LTS version in real projects.

---

## 2. Primitive types and references

**Primitives** store the value directly. **References** store the address of an object on the heap.

| Type | Size | Default | Example |
|------|------|---------|---------|
| `byte` | 8 bit | 0 | `byte b = 10;` |
| `short` | 16 bit | 0 | `short s = 100;` |
| `int` | 32 bit | 0 | `int x = 5;` |
| `long` | 64 bit | 0L | `long big = 1_000_000L;` |
| `float` | 32 bit | 0.0f | `float f = 3.14f;` |
| `double` | 64 bit | 0.0 | `double d = 3.14;` |
| `char` | 16 bit (Unicode) | '\u0000' | `char c = 'A';` |
| `boolean` | JVM-defined | false | `boolean ok = true;` |

**Wrapper classes:** `Integer`, `Long`, `Double`, `Character`, etc. They wrap primitives so they can be used in collections and generics. Java converts between them automatically (**autoboxing** and **unboxing**).

**Pass by value:** Java always passes a *copy* of the value. For objects, the copy is of the *reference*, so the method can change the object's fields but cannot make the caller's variable point to a different object.

**Integer cache trap:** `Integer` values from -128 to 127 are cached, so `Integer a = 100, b = 100; a == b` is `true`. For 1000, `a == b` is `false`. Always use `.equals()` for wrapper comparison.

---

## 3. Memory: stack, heap, metaspace

| Area | What is stored | Shared between threads? | Cleanup |
|------|----------------|-------------------------|---------|
| **Stack** (one per thread) | Method call frames, local variables, primitive values, references | No | Popped when the method returns |
| **Heap** (one per JVM) | All objects and arrays | Yes | Garbage collector |
| **Metaspace** (formerly PermGen) | Class metadata, method info, static members | Yes | Class unloading |
| **String pool** (in heap) | Unique string literals | Yes | GC |

```java
void demo() {
    int x = 10;                 // x lives on the stack
    Person p = new Person();    // reference p is on the stack, the Person object is on the heap
}                               // when demo() returns, x and p are removed from the stack
```

**StackOverflowError:** too many nested method calls (often infinite recursion) fill the stack.
**OutOfMemoryError: Java heap space:** too many live objects for the heap.

---

## 4. Object-oriented programming

The four pillars:

1. **Encapsulation:** hide the internal state; expose behaviour through methods. Private fields + public getters/setters (only where needed).
2. **Abstraction:** show *what* something does, hide *how*. Use interfaces and abstract classes.
3. **Inheritance:** a child class reuses and extends a parent class (`extends`). Models an "is-a" relationship.
4. **Polymorphism:** one interface, many forms.
   - **Compile-time (static):** method overloading, same name different parameters.
   - **Run-time (dynamic):** method overriding, the JVM picks the child's version at runtime.

```java
class Animal { void sound() { System.out.println("..."); } }
class Dog extends Animal { @Override void sound() { System.out.println("Woof"); } }

Animal a = new Dog();
a.sound();   // prints "Woof" (runtime polymorphism)
```

**Prefer composition over inheritance** when the relationship is "has-a" or when you want flexibility. Inheritance creates tight coupling.

---

## 5. Classes, interfaces, abstract classes

| | Abstract class | Interface |
|---|----------------|-----------|
| Purpose | Base class with shared code and state | Contract of behaviour |
| Methods | Abstract and concrete | Abstract by default; `default` and `static` methods allowed (Java 8+); `private` methods (Java 9+) |
| Fields | Any type | Only `public static final` constants |
| Inheritance | One class (`extends`) | Many interfaces (`implements`) |
| Constructor | Yes | No |

**Rule of thumb:** use an interface to say *what a class can do*. Use an abstract class when subclasses share *code and state*.

**Other class types:**
- **Nested static class:** does not need an outer object.
- **Inner class:** needs an outer object; can access its private members.
- **Anonymous class:** one-time class without a name; mostly replaced by lambdas today.
- **Record (Java 16+):** short, immutable data carrier with auto-generated `equals`, `hashCode`, `toString`, and getters.
- **Sealed class (Java 17+):** restricts which classes may extend it.

```java
record Point(int x, int y) {}   // immutable, with equals/hashCode/toString generated
```

---

## 6. Access modifiers, static, final

**Access levels (most to least restrictive):**

| Modifier | Same class | Same package | Subclass | Everywhere |
|----------|-----------|--------------|----------|-----------|
| `private` | yes | no | no | no |
| (default, no keyword) | yes | yes | no | no |
| `protected` | yes | yes | yes | no |
| `public` | yes | yes | yes | yes |

- **`static`:** belongs to the class, not to any object. One copy shared by all instances. Static methods cannot use `this`.
- **`final`:**
  - variable: can be assigned once
  - method: cannot be overridden
  - class: cannot be extended (e.g., `String`)

---

## 7. equals, hashCode, toString

**Contract:**
- If `a.equals(b)` is true, then `a.hashCode() == b.hashCode()` must also be true.
- The reverse is not required. Equal hash codes can still be unequal objects (a *collision*).
- If you override `equals`, always override `hashCode` too.

Why it matters: `HashMap` and `HashSet` use `hashCode` to find the bucket and `equals` to confirm the match. Break the contract and lookups fail.

```java
class User {
    private final String name;
    User(String name) { this.name = name; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return Objects.equals(name, ((User) o).name);
    }
    @Override public int hashCode() { return Objects.hashCode(name); }
    @Override public String toString() { return "User[" + name + "]"; }
}
```

**`==` vs `equals`:** `==` compares references (same object?). `equals` compares content (by the class's definition).

---

## 8. Strings and immutability

- `String` is **immutable**: once created, its value never changes. Every "change" creates a new `String`.
- **String pool:** literals like `"hi"` are stored once in the pool and reused. `new String("hi")` forces a separate object on the heap.
- **Why immutable?** Safe to share across threads, safe as HashMap keys (hash never changes), and allows string pool reuse and security (class names, file paths).

| Class | Mutable | Thread safe |
|-------|---------|-------------|
| `String` | No | Yes (immutable) |
| `StringBuilder` | Yes | No (fast, single thread) |
| `StringBuffer` | Yes | Yes (synchronized, slower) |

**Don't concatenate in a loop with `+`.** Use `StringBuilder`.

---

## 9. Exceptions

```
Throwable
├── Error                 (JVM problems: OutOfMemoryError, StackOverflowError. Don't catch.)
└── Exception
    ├── Checked           (must be handled or declared: IOException, SQLException)
    └── RuntimeException  (unchecked: NullPointerException, IllegalArgumentException)
```

```java
try {
    readFile("data.txt");              // throws IOException (checked)
} catch (IOException e) {
    log.error("Could not read", e);
} finally {
    closeResources();                  // always runs
}

// try-with-resources: closes automatically (AutoCloseable)
try (BufferedReader r = new BufferedReader(new FileReader("data.txt"))) {
    System.out.println(r.readLine());
}
```

**Rules:**
- Catch specific exceptions, not `Exception` or `Throwable`, unless you are at the top level.
- Don't swallow exceptions silently (empty `catch`).
- Throw early, catch late.
- Use `throw new X("message", cause)` to keep the original cause.
- `final`/`finally` and `finalize` are different things. `finalize()` is deprecated; don't rely on it.

---

## 10. Generics

Generics add **type safety** and remove casts at compile time.

```java
List<String> names = new ArrayList<>();
names.add("Rahul");
String first = names.get(0);     // no cast needed
```

- **Type erasure:** generic type info is removed at runtime. `List<String>` and `List<Integer>` are both `List` in bytecode. You can't do `new T()` or `instanceof List<String>`.
- **Bounded types:** `<T extends Comparable<T>>` restricts `T`.
- **Wildcards:**
  - `? extends T` (producer): read from it. Example: `List<? extends Number>`.
  - `? super T` (consumer): write into it. Example: `List<? super Integer>`.
  - PECS: **Producer Extends, Consumer Super.**

---

## 11. Collections framework

```
Iterable
└── Collection
    ├── List   (ordered, duplicates allowed)  → ArrayList, LinkedList, Vector (legacy)
    ├── Set    (no duplicates)                → HashSet, LinkedHashSet, TreeSet
    └── Queue  (FIFO-ish)                     → ArrayDeque, PriorityQueue, LinkedList
Map (key → value, not a Collection)           → HashMap, LinkedHashMap, TreeMap
```

| Need | Use | Notes |
|------|-----|-------|
| Indexed list, fast reads | `ArrayList` | Backed by an array |
| Frequent inserts/removes at ends | `ArrayDeque` | Better than `LinkedList` for stacks/queues |
| Unique items | `HashSet` | Needs proper `hashCode`/`equals` |
| Unique + insertion order | `LinkedHashSet` | |
| Sorted unique items | `TreeSet` | O(log n), needs `Comparable` or `Comparator` |
| Key-value lookup | `HashMap` | Null key allowed once; not thread safe |
| Key-value + order | `LinkedHashMap` | Can be used as an LRU cache |
| Sorted keys | `TreeMap` | |
| Priority order | `PriorityQueue` | Min-heap by default |

**Complexity (average):** `ArrayList.get` O(1). `HashMap.get/put` O(1). `TreeMap` operations O(log n).

**HashMap internals (interview favourite):** array of buckets. Key's `hashCode` picks the bucket. Collisions are chained as linked lists, converted to red-black trees when long (Java 8+). Resizes at 0.75 load factor.

**Fail-fast iterators:** modifying a collection while iterating with for-each throws `ConcurrentModificationException`. Use `iterator.remove()` or `removeIf`.

**Thread-safe collections:** `ConcurrentHashMap`, `CopyOnWriteArrayList`, `BlockingQueue` (see section 13). Or wrap with `Collections.synchronizedList(...)`.

---

## 12. Java 8+ features

**Lambdas:** short anonymous functions for functional interfaces (one abstract method).

```java
Runnable r = () -> System.out.println("run");
Comparator<String> byLength = (a, b) -> a.length() - b.length();
```

**Functional interfaces:** `Predicate<T>`, `Function<T,R>`, `Consumer<T>`, `Supplier<T>`, `BiFunction`, `UnaryOperator`.

**Streams:** process collections as a pipeline. Lazy until a terminal operation runs.

```java
List<String> result = names.stream()
    .filter(n -> n.startsWith("R"))   // intermediate
    .map(String::toUpperCase)          // intermediate
    .sorted()                          // intermediate
    .collect(Collectors.toList());     // terminal
```

**Optional:** a container that may or may not hold a value. Use it as a return type to avoid `null` checks. Don't call `get()` without checking; prefer `orElse`, `orElseThrow`, `map`.

**Method references:** `String::length`, `System.out::println`, `Person::new`.

**Other useful additions:** `var` (Java 10, local type inference), text blocks (Java 15, `"""..."""`), switch expressions (Java 14), records (Java 16), pattern matching for `instanceof` (Java 16), virtual threads (Java 21).

---

## 13. Multithreading and concurrency

### What is a thread?
A thread is an independent path of execution inside a process. Threads share the heap but each has its own stack. Java programs start with one thread (`main`); you can create more.

### Creating threads

```java
// 1. Runnable (preferred: separates the task from the thread)
Thread t = new Thread(() -> System.out.println("Hello from " + Thread.currentThread().getName()));
t.start();     // start() creates a new thread; run() would just call the method in the current thread
t.join();      // wait for t to finish
```

### Thread lifecycle
`NEW` → `RUNNABLE` → (`BLOCKED` / `WAITING` / `TIMED_WAITING`) → `TERMINATED`

### Race conditions and synchronization

A **race condition** happens when the result depends on the timing of threads. The cause is shared mutable state.

```java
class Counter {
    private int count = 0;
    public synchronized void increment() { count++; }   // only one thread at a time
    public synchronized int get() { return count; }
}
```

- **`synchronized`** (method or block): uses an object's **intrinsic lock** (monitor). Only one thread holds it at a time. Also gives **visibility** (changes are seen by other threads).
- **Atomicity:** `count++` is three steps (read, add, write), so it is not atomic without a lock.

### volatile
`volatile` guarantees **visibility**, not atomicity. A write to a volatile variable is seen by all threads. Use it for flags.

```java
private volatile boolean running = true;   // one thread sets it, another reads it
```

It does not make `count++` safe. Use `AtomicInteger` for that.

### java.util.concurrent (use these first)

| Tool | Purpose |
|------|---------|
| `AtomicInteger`, `AtomicLong`, `AtomicReference` | Lock-free atomic updates (`incrementAndGet`, `compareAndSet`) |
| `ReentrantLock` | Lock with more control than `synchronized` (tryLock, fairness, conditions) |
| `ReadWriteLock` | Many readers OR one writer |
| `CountDownLatch` | Wait until N tasks are done (one-time) |
| `CyclicBarrier` | N threads wait for each other, then continue (reusable) |
| `Semaphore` | Limit how many threads use a resource at once |
| `ConcurrentHashMap` | Thread-safe map with fine-grained locking |
| `BlockingQueue` (`ArrayBlockingQueue`, `LinkedBlockingQueue`) | Producer-consumer; `put` and `take` block when full or empty |

### Thread pools (Executor framework)
Creating a thread per task is expensive. Reuse threads with an `ExecutorService`.

```java
ExecutorService pool = Executors.newFixedThreadPool(4);
Future<Integer> f = pool.submit(() -> 42);   // returns a result
System.out.println(f.get());                  // blocks until done
pool.shutdown();                              // always shut down
```

Prefer creating the pool yourself with `ThreadPoolExecutor` in production. `Executors.newFixedThreadPool` uses an unbounded queue, which can run out of memory.

**CompletableFuture** for async pipelines:
```java
CompletableFuture.supplyAsync(() -> fetchUser(id))
    .thenApply(User::getName)
    .thenAccept(System.out::println);
```

**Virtual threads (Java 21):** lightweight threads managed by the JVM. Great for many blocking I/O tasks.
```java
try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
    exec.submit(() -> callRemoteService());
}
```

### Deadlock
Two or more threads each hold a lock and wait for the other's lock forever.

Prevent it by:
- always acquiring locks in the same order
- using `tryLock` with a timeout
- keeping lock sections short
- avoiding nested locks where possible

### Thread safety summary
- **Immutable** objects are always thread safe.
- **Local variables** (on the stack) are thread safe.
- **Confined** objects (used by one thread only) are safe.
- Shared mutable objects need synchronization, atomic classes, or concurrent collections.

### Common mistakes
- Calling `run()` instead of `start()`. `run()` does not create a new thread.
- Forgetting `shutdown()` on an executor, so the JVM does not exit.
- Using `HashMap` or `ArrayList` from several threads.
- Double-checked singleton without `volatile`.

---

## 14. Garbage collection

### The idea
Java frees memory automatically. The GC finds objects that are **no longer reachable** from a GC root and reclaims their memory.

**GC roots:** local variables on thread stacks, static fields, active threads, JNI references.

```java
Person p = new Person();   // reachable via p
p = null;                  // the Person object is now unreachable → eligible for GC
```

**Note:** `System.gc()` is only a *suggestion*. Don't rely on it.

### Generational hypothesis
Most objects die young. So the heap is split:

```
Heap
├── Young generation
│   ├── Eden       (new objects are allocated here)
│   └── Survivor S0, S1  (survivors are copied between them)
└── Old generation (Tenured)  (long-lived objects are promoted here)
```

- **Minor GC:** cleans Young gen. Fast and frequent.
- **Major / Full GC:** cleans Old gen. Slower and can cause long pauses.

### Garbage collectors

| Collector | Flag | Notes |
|-----------|------|-------|
| Serial | `-XX:+UseSerialGC` | Single thread; small apps |
| Parallel | `-XX:+UseParallelGC` | Throughput-focused; batch jobs |
| G1 | `-XX:+UseG1GC` | **Default since Java 9**; balances pause time and throughput |
| ZGC | `-XX:+UseZGC` | Very low pause times (sub-millisecond goals); large heaps |
| Shenandoah | `-XX:+UseShenandoahGC` | Low pauses, similar to ZGC |

### Memory leaks in Java
GC can't free objects that are still reachable, even if you no longer need them. Common causes:
- static collections that keep growing
- listeners or callbacks that are never removed
- caches with no eviction
- `ThreadLocal` values not removed in thread pools
- unclosed resources (use try-with-resources)

### Useful JVM options
```
-Xms512m          initial heap size
-Xmx2g            maximum heap size
-verbose:gc       log GC activity (or -Xlog:gc in Java 9+)
-XX:+HeapDumpOnOutOfMemoryError   write a heap dump when OOM happens
```

### Finalization
`finalize()` is deprecated and unreliable. Use `try-with-resources` or `Cleaner` for resource cleanup.

---

## 15. Quick interview traps

| Question | Short answer |
|----------|--------------|
| Is Java pass by value or reference? | Always pass by value. For objects, the value is the reference. |
| `==` vs `equals`? | Reference vs content. |
| Can `static` methods be overridden? | No, they are hidden, not overridden. |
| Can an interface have a constructor? | No. |
| Is `String` thread safe? | Yes, because it is immutable. |
| `start()` vs `run()`? | `start()` creates a new thread. `run()` just runs in the current thread. |
| `volatile` vs `synchronized`? | `volatile`: visibility only. `synchronized`: visibility and mutual exclusion. |
| `HashMap` vs `Hashtable` vs `ConcurrentHashMap`? | HashMap is not synchronized. Hashtable locks the whole map (old). ConcurrentHashMap locks in segments/bins and scales better. |
| `ArrayList` vs `LinkedList`? | ArrayList is better for most cases. LinkedList is rarely faster. |
| Can GC run immediately? | No. `System.gc()` is only a hint. |
| Where do local variables live? | On the thread's stack. Objects live on the heap. |
| What happens on `null` + `instanceof`? | `instanceof` returns `false` for `null`, so no NPE. |
| `final` vs `finally` vs `finalize`? | Keyword for constants/no override. Block that always runs. Deprecated GC hook. |
| Checked vs unchecked exception? | Checked must be handled at compile time. Unchecked (RuntimeException) need not be. |

---

## One-page master summary

- **JVM** runs bytecode; **JDK** develops, **JRE** runs.
- **Stack** = per thread, method frames and local refs. **Heap** = shared, all objects. **GC** frees unreachable heap objects.
- **OOP:** encapsulation, abstraction, inheritance, polymorphism. Prefer composition.
- **Immutable** objects are safe to share. `String` is immutable.
- **equals/hashCode** must agree. Override both.
- **Collections:** ArrayList, HashMap, HashSet are the everyday choices. Not thread safe.
- **Generics** are checked at compile time and erased at runtime. PECS.
- **Exceptions:** checked (must handle) vs unchecked (RuntimeException). Use try-with-resources.
- **Concurrency:** shared mutable state is the enemy. Fix with `synchronized`, `volatile`, atomics, locks, concurrent collections, or immutability. Use executors, not raw threads.
- **GC:** generational (young/old), G1 default, avoid memory leaks by removing references.

---

*Next steps for revision: read this file, then start the design patterns notes in `Java-Design-Patterns-Notes.md`. Concurrency details here are the base for the Singleton and thread-safety sections there.*
