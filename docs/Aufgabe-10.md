# Aufgabe 10 – Container-Image und Abschluss-Reflexion

Branch: `feature/image`.

## Image bauen

`./mvnw -pl TicketManagement3 spring-boot:build-image` (Cloud Native Buildpacks, kein Dockerfile). Das Image heisst `ghcr.io/rtinase/trackzilla-ticket-management:<version>` (Docker-Namen müssen kleingeschrieben sein, der Default `TicketManagement3` wäre ungültig, deshalb expliziter `<image><name>` im POM).

**Stolperstein:** Der Docker-Daemon (Engine 29) akzeptiert nur noch API ≥ 1.44, das `spring-boot-maven-plugin` 3.3.3 spricht 1.24 → `400 Bad Request` beim Pull des Builders. Lösung: nur das **Plugin** im Ticket-Modul auf 3.5.8 angehoben (die App bleibt Spring Boot 3.3.3).

Start: `docker run -p 8080:8080 -e SERVER_PORT=8080 -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://host.docker.internal:8761/eureka/ …`. Im Container ist `localhost` der Container selbst, deshalb muss die Eureka-URL per Umgebungsvariable (Spring *relaxed binding*: `eureka.client.serviceUrl.defaultZone`) auf den Host zeigen. `server.port=0` wird mit `SERVER_PORT=8080` überschrieben, damit das Port-Mapping stimmt.

![Image](img/10-image.png)

## CI (Erweiterung)

`release.yml`: `docker/login-action` (ghcr.io, `GITHUB_TOKEN`), danach `build-image` und `docker push` – das Image entsteht bei jedem Tag `v*` mit der Tag-Version.

## Reflexionsfragen

**1) Welche Artefakt-Typen gibt es in TrackZilla?**
(a) **Library-JAR** `trackzilla-common`: nur eigene Klassen, wird als Dependency wiederverwendet und in GitHub Packages veröffentlicht. (b) **Fat-JAR** der Services (Spring-Boot-`repackage`): enthält alle Abhängigkeiten, direkt mit `java -jar` startbar, nicht als Dependency nutzbar, nur als Release-Asset/Pipeline-Artefakt abgelegt. (c) **OCI-Image** (Ticket-Service): JAR + JRE + Betriebssystem-Schichten, läuft überall mit einer Container-Runtime. Dazu kommt der Parent-POM (`pom`-Artefakt), den Konsumenten der Library zum Auflösen brauchen.

**2) Breaking Change in `trackzilla-common`, ein Service nutzt noch die alte Version?**
Der Service bleibt unverändert lauffähig, weil er die alte, **unveränderliche** Release-Version (z. B. 1.0.1) aus dem Repository bezieht. Erst beim Upgrade (MAJOR 2.0.0) bricht sein Build, wenn er das Entfernte nutzt – das ist gewollt und zeigt sich beim Kompilieren statt im Betrieb. Gefährlich wird es, wenn Services mit verschiedenen Versionen über JSON miteinander reden: dann können Felder fehlen. Darum SemVer, Rückwärtskompatibilität und koordiniertes Upgrade.

**3) Was gehört in den Parent, was in ein Modul?**
In den Parent: alles, was für **alle** gilt oder nur Versionen festlegt – Spring-Boot-Parent, `java.version`, `spring-cloud.version`, Cloud-BOM und interne Versionen in `dependencyManagement`, `distributionManagement`, Plugins wie enforcer, Abhängigkeiten, die wirklich jedes Modul braucht (Test). In das Modul: was nur dieses Modul braucht (JPA, Eureka-Client/-Server, Gateway, Lombok), sein `spring-boot-maven-plugin` und `maven.deploy.skip`. So bekommt z. B. `eureka-server` keine unnötigen Abhängigkeiten.

**4) Sicherheitsrisiken bei Tokens und Dependencies?**
Tokens: Ein PAT im Repository oder in Logs gibt Schreibzugriff auf Packages/Code. Darum nur in `~/.m2/settings.xml` bzw. als Secret, minimale Scopes, Ablaufdatum, in CI den kurzlebigen `GITHUB_TOKEN` mit `permissions` statt persönlichem Token, nie ausgeben. Dependencies: Transitive Bibliotheken mit bekannten Schwachstellen (CVE), kompromittierte oder verwechselte Pakete (Supply Chain), nicht gepinnte Versionen. Gegenmassnahmen: Versionen zentral pinnen, Dependabot/OWASP `dependency-check`, nur vertrauenswürdige Repositories, Releases nie überschreiben.
