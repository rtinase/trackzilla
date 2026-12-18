# Aufgabe 09 – CD-Pipeline: Release-Artefakt automatisch veröffentlichen

Dateien: `.github/workflows/release.yml` (Tag), `.github/workflows/snapshot.yml` (main, Erweiterung)

## `release.yml`

- Trigger `push: tags: ['v*']`, Rechte minimal: `contents: write` (Release anlegen) und `packages: write` (Package veröffentlichen).
- `actions/setup-java` mit `server-id: github`; Benutzer und Passwort kommen aus `GITHUB_ACTOR` und dem Secret `GITHUB_TOKEN` (kein persönliches Token!). **Falle:** `server-username`/`server-password` sind die *Namen* der Umgebungsvariablen; die Werte werden beim Deploy-Schritt als `env:` übergeben. Mit `${{ secrets.GITHUB_TOKEN }}` direkt in `server-password` entstand ein `401 Unauthorized`.
- Version aus dem Tag: `./mvnw versions:set -DnewVersion=${GITHUB_REF_NAME#v}` (`${VAR#v}` entfernt das führende `v`), danach `./mvnw -B verify` und `./mvnw -B -pl trackzilla-common -am deploy` (`-am` nimmt den Parent-POM mit, den Konsumenten zum Auflösen brauchen).
- Optional umgesetzt: GitHub Release mit den Fat-JARs der Services als Assets, Image-Build und Push nach `ghcr.io` (Aufgabe 10).

## Durchgeführt

`git tag v1.0.1 && git push origin v1.0.1` → Workflow → Package `1.0.1`. Beim ersten Versuch scheiterte nur das Hochladen des 87-MB-Assets (HTTP 408); der Workflow lädt die JARs jetzt einzeln mit Wiederholung hoch (`v1.0.2`, `v1.0.3` liefen vollständig durch).

![Tag, Läufe, Release, Packages](img/09-release.png)

![Releases auf GitHub](img/gh-releases.png)
![Packages auf GitHub](img/gh-packages.png)
![Tags](img/gh-tags.png)

## Ablaufdiagramm

![Ablauf](img/09-ablauf.png)

## Erweiterung: Snapshot vs. Release sauber trennen

- **Zwei Workflows mit getrennten Triggern:** `snapshot.yml` läuft bei jedem Push auf `main`, `release.yml` nur bei einem Tag `v*`.
- `snapshot.yml` prüft zuerst, dass die POM-Version auf `-SNAPSHOT` endet (`help:evaluate`), sonst bricht es ab. So kann nie versehentlich ein Release von `main` überschrieben werden.
- Releases sind unveränderlich (ein zweiter Deploy derselben Version liefert `409 Conflict`), SNAPSHOTs werden bewusst überschrieben.

## Konsument aktualisieren

`trackzilla-reporting` (Aufgabe 07) auf `1.0.1` gesetzt und mit `-U` gebaut: `trackzilla-common-1.0.1.jar` wird aus GitHub Packages geladen, der Test ist grün.

![Konsument](img/09-konsument.png)
