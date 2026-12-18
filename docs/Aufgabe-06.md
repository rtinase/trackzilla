# Aufgabe 06 – Artefakte in GitHub Packages veröffentlichen (`mvn deploy`)

## Umsetzung

- GitHub-Repository `rtinase/trackzilla` angelegt und das Projekt gepusht.
- Parent-POM: `distributionManagement` mit `<id>github</id>` (Release und Snapshot) und `https://maven.pkg.github.com/rtinase/trackzilla`.
- Personal Access Token (Classic) mit `write:packages` und `read:packages` **nur** in `~/.m2/settings.xml` unter `<server><id>github</id>` (die `id` muss mit `distributionManagement` übereinstimmen). Im Repository liegt nur die Vorlage `docs/settings.xml.example` ohne Token.
- Fat-JARs der Services werden **nicht** veröffentlicht: in jedem Service-POM `<maven.deploy.skip>true</maven.deploy.skip>` (Trockenlauf in ein lokales Datei-Repo: `trackzilla-common` und der Parent werden hochgeladen, bei den fünf Services steht «Skipping artifact deployment»).

![settings.xml (Token unkenntlich)](img/06-settings.png)

## Deploy von Release 1.0.0

`git checkout v1.0.0`, dann `./mvnw -B -pl trackzilla-common -am deploy -DaltDeploymentRepository=github::https://maven.pkg.github.com/rtinase/trackzilla`
(Der Tag stammt aus der Zeit vor `distributionManagement`, darum wird das Ziel hier explizit angegeben.) `-am` nimmt den Parent-POM mit: Konsumenten brauchen ihn, um `trackzilla-common` aufzulösen.

![Deploy](img/06-deploy.png)

Auf GitHub unter «Packages» erscheint `ch.clip.trackzilla-common` (und `ch.clip.bugtracker` für den Parent) mit der Version `1.0.0`:

![Packages](img/06-package.png)

## Zweiter Deploy derselben Release-Version

GitHub antwortet mit **`409 Conflict`**. Eine veröffentlichte Release-Version ist unveränderlich und kann nicht überschrieben werden; wer etwas korrigieren will, muss eine neue Version (z. B. 1.0.1) veröffentlichen. Das schützt alle Konsumenten, die sich darauf verlassen, dass `1.0.0` immer dasselbe Artefakt ist. SNAPSHOTs dürfen dagegen mehrfach hochgeladen werden.
