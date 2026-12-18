# Aufgabe 05 – Versionierung: SNAPSHOT, Release und SemVer

Branch: `release/1.0.0`, Tag `v1.0.0`.

## Ablauf

1. `./mvnw versions:set -DnewVersion=1.0.0 -DgenerateBackupPoms=false` – ändert in **allen 7 POMs** genau eine Zeile (Parent-Version bzw. Parent-Referenz in den Modulen, `git diff --stat`).
2. `./mvnw clean install` → JARs heissen jetzt `…-1.0.0.jar` (statt `…-0.0.1-SNAPSHOT.jar`).
3. Commit `release: Version 1.0.0`, danach `git tag -a v1.0.0 -m "Release 1.0.0"` und `git push origin v1.0.0`.
4. `./mvnw versions:set -DnewVersion=1.1.0-SNAPSHOT` und committen (Entwicklung geht weiter, nächste Version ist 1.1.0).

![versions:set](img/05-a.png)
![JARs 1.0.0](img/05-b.png)
![Tag und Commits](img/05-c.png)

## SemVer: neues Feld `email` im `PersonDto`

**MINOR** (1.0.0 → 1.1.0): Es kommt Funktionalität hinzu, ohne dass bestehender Code bricht. Bestehende Konsumenten rufen weiter die alten Konstruktoren/Getter auf und ignorieren das neue Feld (Jackson-Deserialisierung mit unbekanntem Feld ist unkritisch, neues Feld ist `null`).
Wird ein Feld **entfernt** (oder umbenannt), kompiliert der Code der Konsumenten nicht mehr bzw. die JSON-Antwort verliert Daten → das ist ein Breaking Change → **MAJOR** (2.0.0). PATCH wäre nur ein reiner Bugfix ohne API-Änderung.

## Warum darf ein Release nie überschrieben werden, ein SNAPSHOT schon?

Ein Release (`1.0.0`) ist ein unveränderlicher Stand: Builds und Caches (lokales Repo, CI, andere Teams) verlassen sich darauf, dass `1.0.0` immer **dasselbe** JAR ist (Reproduzierbarkeit, Nachvollziehbarkeit, Sicherheit). Würde man es überschreiben, hätten zwei Entwickler mit gleicher Version unterschiedlichen Code, und Maven lädt eine einmal gecachte Release-Version nicht neu. Ein SNAPSHOT (`1.1.0-SNAPSHOT`) bedeutet «Arbeitsstand, kann sich ändern»: Maven prüft ihn regelmässig neu (bzw. mit `-U`), das Überschreiben ist erwartet.

![Commits auf GitHub](img/gh-commits.png)
