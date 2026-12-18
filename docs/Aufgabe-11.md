# Aufgabe 11 – API-Gateway als einziger Eingang

## Stand im Projekt

Das Modul `api-gateway` (Spring Cloud Gateway, Eureka-Client, Actuator) ist in den Multi-Modul-Build integriert:

- erbt von `ch.clip:bugtracker`, steht in `<modules>`, Port 8080, `spring.application.name=api-gateway`
- `maven.deploy.skip=true` (Fat-JAR wird nicht in GitHub Packages veröffentlicht)
- keine Versionen im Modul; Spring Cloud `2023.0.3` kommt aus dem Parent und passt zu Spring Boot 3.3.x (Release Train *Leyton*)
- Routen in `application.yml` mit `lb://<spring.application.name>`:

| Pfad | Ziel |
|---|---|
| `/tickets/**` und `/api/v1/tickets/**` | `lb://ticket-management-service` |
| `/persons/**` | `lb://user-management-service` |
| `/applications/**` | `lb://application-catalog-service` |

## `./mvnw -pl api-gateway -am verify`

Maven baut **den Parent und `api-gateway`**: `-pl` wählt das Gateway, `-am` (*also make*) nimmt die Module dazu, von denen es abhängt. Das Gateway hängt von keinem Geschwister-Modul ab (nur vom Parent, der es erbt); die Services werden nicht mitgebaut.

## Betrieb

Eureka, die drei Services und das Gateway gestartet – alle in Eureka registriert (`UP`):

![Eureka mit Gateway](img/11-eureka.png)

Aufrufe über `http://localhost:8080/…` liefern die Daten der drei Services:

![Routen](img/11-routes.png)

## Wie findet das Gateway den Ticket-Service trotz `server.port=0`?

Jeder Service meldet sich beim Start bei **Eureka** (`localhost:8761`) mit seinem Namen **und dem tatsächlich gewählten Port** (hier z. B. 49740) an. Das Gateway fragt für `lb://ticket-management-service` die Registry nach den Instanzen dieses Namens (Client-seitiges Load Balancing über Spring Cloud LoadBalancer) und leitet die Anfrage an eine davon weiter. Das Gateway muss die Ports also nie kennen, nur den Servicenamen; mehrere Instanzen würden reihum bedient.

## CI

`api-gateway` ist im Reactor (`./mvnw -B verify`) enthalten; seine JAR wird in `build.yml` zusammen mit den Service-JARs als Artefakt «service-jars» gespeichert.
