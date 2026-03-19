# EduCore Monolith (Package-Based)

This branch restructures the project into a single Spring Boot application.

## Run

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## Build

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw clean compile
```

## Notes

- Active monolith source: `src/main/java` and `src/main/resources`.
- Package-based domains are preserved: `com.sms.user`, `com.sms.student`, `com.sms.academic`, `com.sms.common`.
- Legacy microservice module folders are retained in the repo as reference for future switching, but they are not part of the active build.
- Flyway migration scripts from user and academic domains are loaded from:
  - `classpath:db/migration/user`
  - `classpath:db/migration/academic`
