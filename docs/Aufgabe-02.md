# Aufgabe 02 – Sauberes Multi-Modul-Projekt mit Parent-POM

Branch: `feature/parent-pom`. Gebaut wird mit Java 17 (Docker-Container `maven:3.9-eclipse-temurin-17`), siehe Aufgabe 01.

## Was geändert wurde

| Problem (Aufgabe 01) | Lösung |
|---|---|
| Root-Parent 3.1.5, Module 3.3.3 | Root erbt von `spring-boot-starter-parent` **3.3.3**, alle Module erben von `ch.clip:bugtracker` |
| eureka-server fehlt in `<modules>` | alle Module aufgeführt (eureka-server zuerst) |
| ApplicationCatalog3 hiess `bugtracker` / `ch.bbw` | artifactId `ApplicationCatalog3`, groupId vom Parent (`ch.clip`) |
| Actuator doppelt | nur noch in den Modulen, die ihn brauchen |
| Hart codierte Versionen (h2, data-jpa 3.3.3, Eureka 4.1.3, spring-cloud-commons 4.1.4) | alle `<version>` entfernt; kommen von Spring Boot bzw. der Spring-Cloud-BOM |
| `spring-cloud.version` in jedem Modul | einmal im Parent (`2023.0.3`), plus `spring-cloud-dependencies`-BOM in `dependencyManagement` |
| `java.version`, H2-Version | im Parent: `java.version=17`, `h2.version=2.3.232` |
| Unnötige Parent-Dependencies (jpa, devtools, h2, restdocs, asciidoctor …) | entfernt |

## Entscheid: Was gehört in `<dependencies>` des Parents?

Nur `spring-boot-starter-test` (scope test) – das brauchen **alle** fünf Module.
**Nicht** in den Parent: Actuator und Eureka-Client. `eureka-server` ist der Server und braucht beides nicht; würde man sie im Parent deklarieren, bekäme er unnötige Abhängigkeiten (und einen Client, der sich selbst registriert).
Faustregel: `dependencyManagement` für Versionen (gilt für alle, wirkt nur bei Verwendung), `<dependencies>` nur für das, was wirklich jedes Modul braucht.

## Reactor-Build

`./mvnw -B clean verify`: alle 5 Module + Parent melden SUCCESS, alle Tests grün.

![Reactor Summary](img/02-c.png)

## `-pl` und `-am`

- `-pl TicketManagement3` baut **nur** dieses Modul. Abhängigkeiten aus dem Reactor (z. B. später `trackzilla-common`) würden dann aus dem lokalen Repo (`~/.m2`) geholt – ist dort nichts installiert, schlägt der Build fehl.
- `-am` (*also make*) baut zusätzlich alle Module, von denen das Zielmodul abhängt (hier den Parent, später auch `trackzilla-common`).

![mit -am](img/02-a.png)
![ohne -am](img/02-b.png)

## Erweiterung: maven-enforcer-plugin

Im Parent: `requireJavaVersion [17,)` und `requireMavenVersion [3.9,)`. Läuft in jedem Modul in der Phase `validate`; bei Java 11 oder Maven 3.8 bricht der Build ab.

![enforcer](img/02-d.png)

## Commit

`build: einheitlicher Parent, eureka-server als Modul`
