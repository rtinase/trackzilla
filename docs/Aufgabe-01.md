# Aufgabe 01 – Ist-Analyse: Module und Artefakte von TrackZilla

## Modul-Tabelle

| Modul | groupId:artifactId | packaging | parent | Spring Boot | Port | spring.application.name |
|---|---|---|---|---|---|---|
| (Root) | ch.clip:bugtracker | pom | spring-boot-starter-parent | **3.1.5** | – | – |
| TicketManagement3 | ch.bbw:TicketManagement3 | jar | spring-boot-starter-parent | 3.3.3 | 0 (zufällig) | ticket-management-service |
| UserManagement3 | ch.bbw:UserManagement3 | jar | spring-boot-starter-parent | 3.3.3 | 0 (zufällig) | user-management-service |
| ApplicationCatalog3 | ch.bbw:**bugtracker** | jar | spring-boot-starter-parent | 3.3.3 | 0 (zufällig) | application-catalog-service |
| eureka-server | ch.clip:eureka-server | jar | spring-boot-starter-parent | 3.3.3 | 8761 | – (kein Name gesetzt) |
| api-gateway | ch.clip:api-gateway | jar | spring-boot-starter-parent | 3.3.3 | 8080 | api-gateway |

Kein Modul hat den Root-POM `ch.clip:bugtracker` als `<parent>` – jedes erbt direkt von Spring Boot.

## Unstimmigkeiten im Build

1. **eureka-server fehlt in `<modules>`** des Parents (nur Ticket, User, ApplicationCatalog, api-gateway) → `mvn verify` im Root baut ihn nicht.
2. **ApplicationCatalog3 hat die artifactId `bugtracker`** (und groupId `ch.bbw`) – identisch zum Parent-Namen, aber nicht der Parent. Verwechslungsgefahr, JAR heisst `bugtracker-0.0.1-SNAPSHOT.jar`.
3. **Spring-Boot-Versionen:** Root-Parent 3.1.5, alle Module 3.3.3. Der Root-POM ist also nicht konsistent mit den Modulen.
4. **`spring-boot-starter-actuator` doppelt** im Root-`<dependencies>`.
5. **Hart codierte Versionen:** `h2` 2.3.232 (in 3 Modulen), `spring-boot-starter-data-jpa/-data-rest` 3.3.3 in ApplicationCatalog3, Eureka-Client `4.1.3` (mit Leerzeichen `" 4.1.3"`!) und `spring-cloud-commons` 4.1.4 in UserManagement3.
6. **`spring-cloud.version` 2023.0.3 steht in 4 Modulen einzeln** (Ticket, Catalog, eureka, gateway); UserManagement3 hat gar keine Spring-Cloud-BOM.
7. **Uneinheitliche groupId:** `ch.clip` (Root, eureka, gateway) vs. `ch.bbw` (Ticket, User, Catalog).
8. Der Root-POM zieht in **alle** Module (`<dependencies>`) u. a. data-jpa, devtools, h2, restdocs – obwohl z. B. Gateway/Eureka sie nicht brauchen.

## JARs (`./mvnw clean package -DskipTests` pro Modul)

| Modul | JAR in `target/` | Grösse |
|---|---|---|
| UserManagement3 | UserManagement3-0.0.1-SNAPSHOT.jar | 78'207'143 B (≈ 74.6 MB) |
| ApplicationCatalog3 | bugtracker-0.0.1-SNAPSHOT.jar | 77'616'800 B (≈ 74.0 MB) |
| eureka-server | eureka-server-0.0.1-SNAPSHOT.jar | 56'722'028 B (≈ 54.1 MB) |
| TicketManagement3 | TicketManagement3-0.0.1-SNAPSHOT.jar | 86'777'399 B (≈ 82.8 MB) |

> **Hinweis:** Auf diesem Rechner ist nur Java 26 installiert; Lombok in `TicketManagement3` kompiliert damit nicht. Gebaut wird deshalb mit Java 17 in einem Docker-Container (`maven:3.9-eclipse-temurin-17`, Projekt und `~/.m2` als Volume).

## Abhängigkeiten

`./mvnw dependency:tree` pro Modul: siehe `docs/tree-<modul>.txt`.
Anzahl JAR-Abhängigkeiten (inkl. transitiv): User 158, Catalog 163, Ticket 191.
**149** davon sind in allen drei Microservices identisch (Spring Boot Web/JPA/Actuator, Eureka-Client, H2, …) → Kandidaten für gemeinsame Konfiguration im Parent (`dependencyManagement`, Properties).

![JARs und Java 17](img/01-jars.png)
