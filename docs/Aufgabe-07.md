# Aufgabe 07 – Artefakt aus dem Remote-Repository konsumieren

Separates Projekt: `trackzilla-reporting` (einfaches Maven-JAR, Ordner `DevOps/trackzilla-reporting`, eigenes Git-Repository).

## Umsetzung

- `pom.xml`: Abhängigkeit `ch.clip:trackzilla-common:${trackzilla.version}` (zuerst `1.0.0`) und
  `<repository><id>github</id><url>https://maven.pkg.github.com/rtinase/trackzilla</url></repository>`.
  Die `<id>` muss zum `<server><id>` in `~/.m2/settings.xml` passen, sonst werden keine Zugangsdaten mitgeschickt.
- `ReportingApp` und ein JUnit-Test geben einen `PersonDto` aus (`PersonDto{id=1, name='Mary Richards', role='SW-Engineer'}`).
- Vorher das lokale Artefakt gelöscht (`rm -rf ~/.m2/repository/ch/clip/trackzilla-common`, ebenso den Parent `bugtracker`), damit sicher aus dem Remote geladen wird.

## Build mit `-U`

`./mvnw -U clean package`: im Log erscheint `Downloading from github: …/trackzilla-common-1.0.0.pom`, danach der Parent-POM `bugtracker-1.0.0.pom` und das `.jar` (6 kB). Test grün.

![Download aus GitHub Packages](img/07-ok.png)

`-U` (*update snapshots*) erzwingt die erneute Prüfung des Remote-Repositories, auch wenn Maven eine frühere Auflösung als fehlgeschlagen zwischengespeichert hat (`*.lastUpdated`).

## Fehlerfälle

| Fall | Meldung |
|---|---|
| falsche Repository-`id` (`github-falsch`) | `Failed to read artifact descriptor for ch.clip:trackzilla-common:jar:1.0.0` … `status code: 401, reason phrase: Unauthorized (401)`: GitHub Packages verlangt immer eine Anmeldung, ohne passenden `<server>` gehen keine Zugangsdaten mit. |
| ungültiges/abgelaufenes Token (Demo-Token in separater settings-Datei) | dieselbe Meldung: `401 Unauthorized` |
| falsche Version (`9.9.9`) | `Could not find artifact ch.clip:trackzilla-common:jar:9.9.9 in github` / `Could not resolve dependencies` |

![Fehlerfälle](img/07-fehler.png)

## Cache-Probleme

Ein fehlgeschlagener Download wird lokal markiert (`.lastUpdated`), Maven versucht es dann nicht sofort erneut. Abhilfe: `-U`, oder das betroffene Verzeichnis unter `~/.m2/repository/ch/clip/…` löschen. Das lokale Repo dient als Cache – darum wurde es vor dem Test geleert.

## Update auf 1.0.1 (Aufgabe 09)

Nach dem Release `v1.0.1` aus der Pipeline wurde `trackzilla.version` auf `1.0.1` gesetzt und mit `-U` gebaut. Siehe `img/09-konsument.png` in Aufgabe 09.
