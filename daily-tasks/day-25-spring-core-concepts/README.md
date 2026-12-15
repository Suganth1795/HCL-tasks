# Day 25: Spring Core Concepts — NotificationLab

## Objective
Build **NotificationLab** using pure Spring Framework (`spring-context`) to demonstrate:
1. **IoC Container** (`AnnotationConfigApplicationContext`) with `@Configuration`, `@ComponentScan`, `@Service`, `@Component`, and `@Bean`.
2. **Constructor Injection Only**: Injecting dependencies via constructors (ensuring immutability, explicit dependencies, and easy unit testing).
3. **Disambiguating Beans**: Choosing between `EmailNotificationSender` and `SmsNotificationSender` using `@Primary` and `@Qualifier("smsSender")`.
4. **Bean Lifecycle**: Logging `@PostConstruct` and `@PreDestroy` hooks.
5. **Bean Scopes**: Comparing `singleton` (default) vs `prototype` scopes using `System.identityHashCode(...)`.

---

## Directory Structure

```
day-25-spring-core-concepts/
├── NotificationLab/
│   ├── pom.xml
│   └── src/main/java/com/hcl/notification/
│       ├── NotificationLabApplication.java
│       ├── config/
│       │   ├── AppConfig.java
│       │   └── MessageFormatter.java
│       ├── scope/
│       │   ├── PrototypeTraceContext.java
│       │   └── SingletonAuditTracker.java
│       └── service/
│           ├── NotificationSender.java
│           ├── EmailNotificationSender.java
│           ├── SmsNotificationSender.java
│           └── NotificationService.java
└── README.md
```

---

## Key Concepts Demonstrated

- **Why Constructor Injection?**
  - Dependencies are `final` and guaranteed non-null when the object is constructed.
  - Prevents hidden `NullPointerException`s in unit tests (no Spring container required to instantiate `NotificationService`).
- **`@Primary` vs `@Qualifier`**:
  - `EmailNotificationSender` is marked `@Primary`, so requesting `NotificationSender` without a qualifier injects Email.
  - `@Qualifier("smsSender")` explicitly selects `SmsNotificationSender`.
- **Singleton vs Prototype**:
  - `SingletonAuditTracker` returns the **exact same** `System.identityHashCode` across `getBean()` calls (`s1 == s2` is `true`), and Spring invokes both `@PostConstruct` and `@PreDestroy`.
  - `PrototypeTraceContext` creates a **new object** with a distinct `System.identityHashCode` on each `getBean()` call (`p1 == p2` is `false`), and Spring invokes `@PostConstruct` but **not** `@PreDestroy`.

---

## How to Run

```bash
cd NotificationLab
mvn compile exec:java
```
