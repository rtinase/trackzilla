# Aufgabe 08 – CI-Pipeline mit GitHub Actions: Build und Test

Datei: `.github/workflows/build.yml`

## Umsetzung

- Trigger: `push` und `pull_request` auf `main`; `permissions: contents: read`.
- Schritte: `actions/checkout`, `actions/setup-java` (Temurin, `cache: maven`), `./mvnw -B verify`.
- Matrix (Erweiterung): Java **17 und 21** parallel (`build (Java 17)`, `build (Java 21)`).
- Artefakte (`actions/upload-artifact`): `surefire-reports-java17/21` (`**/target/surefire-reports`, auch bei Fehlern: `if: always()`) und `service-jars` (die fünf Fat-JARs der Services inkl. Gateway).
- Build-Badge im `README.md`.

## Läufe

![Workflow-Läufe](img/08-runs.png)

1. **Grün:** alle Module + Tests auf Java 17 und 21 (`build` ≈ 1,5–1,8 min).
2. **Rot:** in PR #1 (`test/broken-test`) wurde in `trackzilla-common` der Test `PersonDtoTest` absichtlich falsch gemacht → beide Jobs schlagen fehl (nach ≈ 20 s, weil `trackzilla-common` zuerst gebaut wird und der Build dort abbricht). Der PR wurde nicht gemergt.
3. **Branch-Protection** auf `main` (Require status checks: `build (Java 17)`, `build (Java 21)`): Der PR mit dem roten Test hat den Status `BLOCKED` und kann nicht gemergt werden. (Dafür musste das Repository öffentlich sein: im kostenlosen Plan gibt es Branch-Protection nur für öffentliche Repositories.)

![Workflow-Übersicht auf GitHub](img/gh-actions.png)
![Roter Lauf](img/gh-run-red.png)
![PR blockiert](img/gh-pr1.png)
![Branch-Protection](img/08-protection.png)

## Laufzeit mit und ohne Cache (Build-Schritt, Java 17)

| Lauf | Maven-Downloads | Dauer `./mvnw -B verify` |
|---|---|---|
| ohne Cache (1. Lauf) | 953 «Downloading from» | 1 min 24 s |
| mit Cache (Re-Run) | 0 | 1 min 00 s |

Der Cache spart den Download der Abhängigkeiten (≈ 25 %); den Rest machen Kompilieren und die Spring-Kontext-Tests aus.

## Warum `-B` und `verify` (statt `package`)?

- `-B` (*batch mode*): keine interaktiven Rückfragen, keine ANSI-Farben und Download-Fortschrittsbalken – saubere, lesbare und kleine Logs in der CI, die nie hängen bleiben.
- `verify` läuft durch **alle Phasen bis verify**: compile, **test**, package **und** Integrationstests/Prüfungen (z. B. enforcer, failsafe) – es ist die Phase, die sagt «das Artefakt ist gültig». `package` würde nur bis zum JAR gehen und Prüfungen aus späteren Phasen auslassen.
