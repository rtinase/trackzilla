# Aufgabe 04 – Artefakt in die Microservices einbinden

Branch: `feature/use-common`.

## Umsetzung

- Parent-POM: `trackzilla-common` mit `<version>${project.version}</version>` in `dependencyManagement` – die **einzige** Stelle, an der die Version steht.
- `UserManagement3`, `TicketManagement3`, `ApplicationCatalog3`: Dependency `ch.clip:trackzilla-common` **ohne** `<version>`.
- `ApplicationCatalog3/Application.java`: die zwei Strings `ownerName`/`ownerRole` sind ersetzt durch ein `@Transient PersonDto owner`. Die Getter/Setter `getOwnerName()`/`getOwnerRole()` bleiben und delegieren an den DTO (`fullName()`, `role`), `getOwner()` ist `@JsonIgnore` → die REST-Antwort (`ownerName`, `ownerRole`) ist unverändert.

## Reactor-Reihenfolge

`./mvnw -B clean verify`: alle 6 Module SUCCESS, alle Tests grün. `trackzilla-common` baut **vor** den Services, weil diese es als Dependency brauchen – es muss fertig (und im Reactor auflösbar) sein, bevor sie kompilieren.

![Reactor](img/04-a.png)

**Fehler provoziert:** `trackzilla-common` in `<modules>` ans Ende gesetzt. Die Reihenfolge ändert sich **nicht** wirklich: Maven sortiert nach Abhängigkeiten (`trackzilla-common` steht trotzdem vor den Services; nur zwischen unabhängigen Modulen wie eureka-server gilt die Reihenfolge der `<modules>`).

![Reihenfolge](img/04-b.png)

## Einzelnes Modul ohne Reactor

`cd TicketManagement3 && ../mvnw package` **ohne** vorheriges `install` (lokales Repo vorher geleert) schlägt fehl: *Could not find artifact ch.clip:trackzilla-common:jar:0.0.1-SNAPSHOT*. Ohne Reactor kennt Maven das Nachbarmodul nicht und sucht es im lokalen/remote Repository, wo es noch nicht liegt. Nach `./mvnw -pl trackzilla-common install` (oder mit `-am`) funktioniert es.

![ohne install](img/04-c.png)

## Eureka-Dashboard

Eureka (8761) und die drei Services gestartet: alle registriert und `UP`.

![Eureka](img/04-eureka.png)

## Scopes (an unseren Dependencies)

| Scope | Bedeutung | Beispiel bei uns |
|---|---|---|
| `compile` (Default) | zum Kompilieren, Testen und zur Laufzeit; wandert ins Fat-JAR | `spring-boot-starter-data-jpa`, `trackzilla-common` |
| `provided` | nur zum Kompilieren, **nicht** im JAR – die Laufzeitumgebung liefert es | `jakarta.validation-api` in trackzilla-common, `lombok` im Ticket-Service |
| `runtime` | nicht zum Kompilieren, aber zur Laufzeit nötig | `h2` (Treiber), `spring-boot-devtools` |
| `test` | nur für Tests | `spring-boot-starter-test` |
