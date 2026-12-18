# Aufgabe 03 – Gemeinsames Java-Submodul `trackzilla-common`

Branch: `feature/trackzilla-common`.

## Umsetzung

- Neues Modul `ch.clip:trackzilla-common` (packaging `jar`, Paket `ch.clip.trackzilla.common`), im Parent unter `<modules>` eingetragen.
- Klassen: `PersonDto` (id, firstName, lastName, role, `fullName()`), `TicketDto`, `ErrorResponse` (status, error, message, timestamp).
  `TicketDto` und `ErrorResponse` gab es im Code noch nicht, sie sind neu; `PersonDto` ersetzt die nachgebauten Owner-Felder im ApplicationCatalog3 (Aufgabe 04).
- **Kein** `spring-boot-maven-plugin` → `repackage` läuft nicht, das JAR bleibt ein normales Bibliotheks-JAR.
- Einzige Abhängigkeit: `jakarta.validation-api` mit `<scope>provided</scope>` (Version vom Spring-Boot-BOM). Die Services bringen die Implementierung selbst mit, die Library erzwingt nichts.
- 4 JUnit-5-Tests (`PersonDtoTest`: `fullName()`, fehlende Namensteile, `equals`; `ErrorResponseTest`).

## Build und Kontrolle

`./mvnw -pl trackzilla-common clean install` → 4 Tests grün, BUILD SUCCESS.

Im lokalen Repo `~/.m2/repository/ch/clip/trackzilla-common/0.0.1-SNAPSHOT/` liegen: `.jar`, `.pom`, `maven-metadata-local.xml` und `_remote.repositories`.
Die Paketstruktur im JAR ist korrekt (`ch/clip/trackzilla/common/*.class`).

![Artefakt](img/03-artefakt.png)

## Bibliotheks-JAR vs. Spring-Boot-Fat-JAR (3 Sätze)

Das Bibliotheks-JAR enthält nur die eigenen Klassen (hier 6 KB) und wird von anderen Projekten als Dependency eingebunden, deren Abhängigkeiten über die `.pom` aufgelöst werden. Das Fat-JAR von UserManagement3 (≈ 74 MB) wird durch das `spring-boot-maven-plugin` (`repackage`) gebaut und enthält unter `BOOT-INF/` alle Abhängigkeiten sowie den Spring-Boot-Loader, damit es mit `java -jar` startbar ist. Als Dependency einbinden lässt es sich nicht, weil die eigenen Klassen unter `BOOT-INF/classes` statt im Wurzel-Classpath liegen.
