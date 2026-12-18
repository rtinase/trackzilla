# Aufgabe 12 – Circuit Breaker im Ticket-Service

Branch: `feature/circuit-breaker`.

## Umsetzung (TicketManagement3)

- Abhängigkeiten `spring-cloud-starter-circuitbreaker-reactor-resilience4j` und `resilience4j-micrometer` **ohne Version** (Spring-Cloud-BOM aus dem Parent).
- `TicketRestController.getTicket` mit `@CircuitBreaker(name = "ticket-service-cb", fallbackMethod = "getFallbackTicket")`. Der Fallback `getFallbackTicket(Integer id, Throwable ex)` hat dieselben Parameter plus `Throwable` und liefert ein Ersatz-Ticket («Fallback Ticket»).
- `application.properties` (Instanz `ticket-service-cb`): `slidingWindowSize=10`, `minimumNumberOfCalls=5`, `failureRateThreshold=50`, `waitDurationInOpenState=10s`, `permittedNumberOfCallsInHalfOpenState=3`, TimeLimiter `timeoutDuration=2s`, Actuator `management.endpoints.web.exposure.include=*` → `/actuator/circuitbreakers`.
- Unit-Test `TicketFallbackTest` ruft den Fallback direkt auf und prüft das Ersatz-Ticket (läuft in `./mvnw verify` und damit in der CI).

![Actuator und Konfiguration](img/12-actuator.png)

## Beobachtung

UserManagement3 gestoppt, danach 8× `GET http://localhost:8080/api/v1/tickets/1` über das Gateway; nach 11 s Wartezeit UserManagement3 wieder gestartet und weitere 4 Aufrufe.

![Tabelle](img/12-tabelle.png)

| Aufruf | Zustand des Breakers | Antwort |
|---|---|---|
| 1 | CLOSED (1 Fehler) | Fallback |
| 2 | CLOSED (2 Fehler) | Fallback |
| 3 | **OPEN** (3 von 5 Aufrufen fehlerhaft = 60 % ≥ 50 %) | Fallback |
| 4–8 | OPEN (`notPermittedCalls` steigt 1 → 5, der User-Service wird gar nicht mehr aufgerufen) | Fallback |
| (10 s Wartezeit) | bleibt OPEN, bis der nächste Aufruf kommt | – |
| 9–10 | **HALF_OPEN** (bis zu 3 Testaufrufe erlaubt) | Original |
| 11–12 | **CLOSED** (Testaufrufe erfolgreich, Zähler zurückgesetzt) | Original |

Das Fenster zählt die zwei erfolgreichen Aufrufe vor dem Test mit (buffered = 5 bei Aufruf 3): 2 × ok + 3 × Fehler → 60 % Fehlerrate bei mindestens 5 Aufrufen → OPEN. Zurück auf CLOSED ging der Breaker nach dem zweiten erfolgreichen Testaufruf in HALF_OPEN (Aufruf 11).

## Zustände

- **CLOSED:** normaler Betrieb, Aufrufe gehen durch, Fehlerrate wird im Fenster gemessen.
- **OPEN:** Fehlerschwelle überschritten, Aufrufe werden sofort abgewiesen (→ Fallback), der kaputte Service wird entlastet.
- **HALF_OPEN:** nach der Wartezeit dürfen wenige Testaufrufe durch; sind sie erfolgreich → CLOSED, sonst wieder OPEN.

## Was passiert, wenn der Instanzname in der Annotation und in der `application.properties` nicht übereinstimmt?

Resilience4j legt für den Namen aus der Annotation trotzdem einen Breaker an, aber mit den **Default-Werten** (Fenster 100, Schwelle 50 %, 60 s Wartezeit, `minimumNumberOfCalls=100`) statt mit unserer Konfiguration. Es gibt keinen Fehler, der Breaker öffnet nur viel später (hier erst nach 100 Aufrufen), und unter `/actuator/circuitbreakers` erscheint unter dem Annotationsnamen ein Breaker, der unsere Einstellungen nicht hat. Ein stiller Konfigurationsfehler, darum Namen immer identisch halten.
