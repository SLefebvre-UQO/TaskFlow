# Build Maven de TaskFlow

## Structure du projet

```text
TaskFlow/
├── .mvn/wrapper/          Configuration du Maven Wrapper
├── mvnw                   Script du wrapper pour Linux et macOS
├── mvnw.cmd               Script du wrapper pour Windows
├── pom.xml                Coordonnées, dépendances et configuration du build
├── src/main/java/         Sources Java de l’application
├── src/main/resources/    Ressources, dont la configuration Logback
├── data/                  Données JSON
├── docs/                  Documentation du projet
├── logs/                  Journaux générés à l’exécution
└── target/                Fichiers générés par Maven
```

`target/` contient les classes compilées et le JAR produit. `logs/` reçoit les journaux de l’application. Ces deux dossiers sont ignorés par Git.

## Rôle du `pom.xml`

Les coordonnées Maven identifient le projet :

- `groupId` : `ca.inf1763.equipe18`, identifiant de l’équipe;
- `artifactId` : `taskflow`, nom de l’artefact;
- `version` : `1.1.0-SNAPSHOT`, version de développement.

La section `properties` définit l’encodage UTF-8, la version Java cible (`27`) et les propriétés de version réutilisées pour Apache POI et Log4j.

La section `dependencies` déclare les bibliothèques dont l’application a besoin :

- Gson pour lire et écrire les données JSON;
- Apache POI pour exporter les tâches dans un fichier Excel;
- Logback comme implémentation de journalisation;
- `log4j-to-slf4j` pour rediriger les messages Log4j d’Apache POI vers SLF4J et Logback.

Aucune portée n’étant précisée dans ces déclarations, Maven utilise la portée `compile`.

La section `build/plugins` configure les outils de compilation et de création de l’artefact :

- `maven-compiler-plugin` 3.14.1 compile les sources selon la version Java configurée;
- `maven-shade-plugin` 3.6.2 assemble l’application et ses dépendances dans un JAR exécutable. Le manifeste désigne `TaskFlow` comme classe principale.

Les versions sont fixées dans le POM pour rendre les builds plus prévisibles. Gson 2.15.0 est la version retenue pour la sérialisation JSON. Apache POI 5.4.0 fournit l’export Excel. La version Log4j 2.24.3 est centralisée dans une propriété afin que le pont `log4j-to-slf4j` utilise la même version que l’API Log4j résolue avec POI. Logback 1.5.36 fournit l’implémentation SLF4J utilisée par l’application.

## Dépendances et arbre Maven

Pour afficher l’arbre complet réellement résolu par Maven, exécutez :

```bash
./mvnw dependency:tree
```

Sous Windows PowerShell :

```powershell
.\mvnw.cmd dependency:tree
```

Les principales branches déclarées et transitives sont résumées ci-dessous :

```text
ca.inf1763.equipe18:taskflow:jar:1.1.0-SNAPSHOT
+- com.google.code.gson:gson:2.15.0
|  \- com.google.errorprone:error_prone_annotations:2.50.0
+- ch.qos.logback:logback-classic:1.5.36
|  +- ch.qos.logback:logback-core:1.5.36
|  \- org.slf4j:slf4j-api:2.0.17
+- org.apache.poi:poi-ooxml:5.4.0
|  +- org.apache.poi:poi:5.4.0
|  |  +- commons-codec:commons-codec:1.17.1
|  |  +- org.apache.commons:commons-collections4:4.4
|  |  +- org.apache.commons:commons-math3:3.6.1
|  |  +- commons-io:commons-io:2.18.0
|  |  +- com.zaxxer:SparseBitSet:1.3
|  |  \- org.apache.logging.log4j:log4j-api:2.24.3
|  +- org.apache.poi:poi-ooxml-lite:5.4.0
|  +- org.apache.xmlbeans:xmlbeans:5.3.0
|  +- org.apache.commons:commons-compress:1.27.1
|  +- commons-io:commons-io:2.18.0
|  +- com.github.virtuald:curvesapi:1.08
|  \- org.apache.commons:commons-collections4:4.4
\- org.apache.logging.log4j:log4j-to-slf4j:2.24.3
   +- org.apache.logging.log4j:log4j-api:2.24.3
   \- org.slf4j:slf4j-api:2.0.17
```

Les dépendances écrites directement dans le POM sont directes. Les bibliothèques sous une autre dépendance sont transitives : Maven les ajoute parce qu’une bibliothèque du projet en a besoin. `slf4j-api` n’est pas déclaré directement; il est amené par Logback et par le pont Log4j vers SLF4J. Maven ne conserve qu’une seule version résolue de chaque dépendance.

La portée `compile` indique que les bibliothèques sont nécessaires à la compilation et à l’exécution. Le Shade Plugin les inclut dans le JAR livré. Apache POI et ses bibliothèques associées augmentent donc la taille de l’artefact, mais permettent d’exécuter l’application sans fournir séparément les JAR de dépendances.

## Problème Log4j et solution retenue

Apache POI utilise l’API Log4j 2 pour ses journaux internes. L’API seule ne fournit pas d’implémentation; en l’absence de backend configuré, Log4j peut afficher un avertissement comme « Log4j2 could not find a logging implementation ».

La solution retenue est `log4j-to-slf4j`, qui redirige les appels Log4j vers SLF4J. Logback, configuré dans `src/main/resources/logback.xml`, est l’implémentation utilisée pour écrire les journaux dans `logs/taskflow.log`. Cette configuration centralise les journaux dans une même implémentation. [Documentation de journalisation d’Apache POI](https://poi.apache.org/components/logging.html)

## Cycle de vie et création du JAR

Construisez le projet depuis sa racine :

```bash
./mvnw clean package
```

Sous Windows PowerShell :

```powershell
.\mvnw.cmd clean package
```

`clean` supprime les anciens fichiers générés dans `target/`. `package` exécute les étapes précédentes du cycle de vie Maven par défaut, dont la compilation, puis prépare l’artefact.

Le `maven-shade-plugin` est lié à la phase `package`. Son objectif `shade` rassemble les classes de TaskFlow et les dépendances nécessaires dans le JAR. Le transformateur du manifeste inscrit `TaskFlow` comme classe principale.

Le JAR exécutable est créé ici :

```text
target/taskflow-1.1.0-SNAPSHOT.jar
```

Lancez-le avec :

```bash
java -jar target/taskflow-1.1.0-SNAPSHOT.jar
```

`dependency:tree` est un objectif Maven indépendant : il affiche les dépendances résolues et leur portée, sans lancer le cycle de création du JAR.
