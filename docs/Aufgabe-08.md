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
3. **Branch-Protection** (Require status checks `build (Java 17)` / `build (Java 21)`): _siehe Hinweis unten._

> **Hinweis Branch-Protection:** Auf einem **privaten** Repository im kostenlosen GitHub-Plan ist die Branch-Protection nicht verfügbar (`403 Upgrade to GitHub Pro or make this repository public`). Sie lässt sich erst aktivieren, wenn das Repository öffentlich ist (Settings → Branches → *Add rule* für `main` → *Require status checks to pass* → `build (Java 17)`, `build (Java 21)`).

## Laufzeit mit und ohne Cache (Build-Schritt, Java 17)

| Lauf | Maven-Downloads | Dauer `./mvnw -B verify` |
|---|---|---|
| ohne Cache (1. Lauf) | 953 «Downloading from» | 1 min 24 s |
| mit Cache (Re-Run) | 0 | 1 min 00 s |

Der Cache spart den Download der Abhängigkeiten (≈ 25 %); den Rest machen Kompilieren und die Spring-Kontext-Tests aus.

## Warum `-B` und `verify` (statt `package`)?

- `-B` (*batch mode*): keine interaktiven Rückfragen, keine ANSI-Farben und Download-Fortschrittsbalken – saubere, lesbare und kleine Logs in der CI, die nie hängen bleiben.
- `verify` läuft durch **alle Phasen bis verify**: compile, **test**, package **und** Integrationstests/Prüfungen (z. B. enforcer, failsafe) – es ist die Phase, die sagt «das Artefakt ist gültig». `package` würde nur bis zum JAR gehen und Prüfungen aus späteren Phasen auslassen.
