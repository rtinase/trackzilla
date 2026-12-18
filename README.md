# TrackZilla

[![Build](https://github.com/rtinase/trackzilla/actions/workflows/build.yml/badge.svg)](https://github.com/rtinase/trackzilla/actions/workflows/build.yml)

Microservice-Bugtracker (Modul 324 – DevOps) als Multi-Modul-Maven-Projekt.

| Modul | Rolle |
|---|---|
| `trackzilla-common` | Bibliotheks-JAR (PersonDto, TicketDto, ErrorResponse), wird in GitHub Packages veröffentlicht |
| `eureka-server` | Service Registry (Port 8761) |
| `UserManagement3` | Personen-Service |
| `TicketManagement3` | Ticket-Service (mit Circuit Breaker) |
| `ApplicationCatalog3` | Applikations-Katalog |
| `api-gateway` | einziger Eingang (Port 8080) |

```bash
./mvnw -B verify                              # alle Module bauen und testen (Java 17)
./mvnw -pl TicketManagement3 -am clean package
```

Dokumentation der Lernaufgaben: [`docs/`](docs) (`Aufgabe-01.md` … `Aufgabe-12.md`).
