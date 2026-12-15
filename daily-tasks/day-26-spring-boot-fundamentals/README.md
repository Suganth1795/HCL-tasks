# Day 26: Spring Boot Fundamentals

## Objective
Create a layered Spring Boot 3.4 application with **Web** and **Actuator** starters (plus **DevTools**), externalize **3 settings** using `@ConfigurationProperties`, switch configuration values between `dev` and `prod` profiles via `application.yml`, and inspect the Spring Boot auto-configuration report (`--debug` / `/actuator/conditions`).

---

## Directory Structure

```
day-26-spring-boot-fundamentals/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/hcl/springboot/
│   │   │   ├── SpringBootFundamentalsApplication.java
│   │   │   ├── config/AppSettingsProperties.java
│   │   │   ├── controller/StatusController.java
│   │   │   ├── runner/StartupConfigLogger.java
│   │   │   └── service/EnvironmentInfoService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-prod.yml
│   └── test/java/com/hcl/springboot/
│       └── ProfileConfigurationTest.java
└── README.md
```

---

## Externalized `@ConfigurationProperties` (`app.settings.*`)

| Property | `dev` Profile (`application-dev.yml`) | `prod` Profile (`application-prod.yml`) |
| :--- | :--- | :--- |
| `app.settings.environment-name` | `Development` | `Production` |
| `app.settings.max-retry-attempts` | `5` | `2` |
| `app.settings.feature-banner` | `DEV-SANDBOX-MODE` | `PROD-LIVE-CLUSTER` |
| `server.port` | `8081` | `8082` |

---

## Running & Viewing the Auto-Configuration Report

### 1. Run in `dev` profile (default)
```bash
mvn spring-boot:run
```
- Endpoint: `http://localhost:8081/api/status`
- Actuator conditions: `http://localhost:8081/actuator/conditions`

### 2. Run in `prod` profile
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```
- Endpoint: `http://localhost:8082/api/status`

### 3. View Auto-Configuration Report (`--debug`)
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--debug"
```
This prints the **CONDITIONS EVALUATION REPORT** showing:
- **Positive matches** (e.g., `DispatcherServletAutoConfiguration`, `JacksonAutoConfiguration`, `WebMvcAutoConfiguration`)
- **Negative matches** (e.g., `JdbcTemplateAutoConfiguration` skipped because no DataSource is on classpath)
- **Exclusions** and **Unconditional classes**

### 4. Run Tests
```bash
mvn test
```
