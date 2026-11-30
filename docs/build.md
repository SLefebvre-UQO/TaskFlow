# Build Maven de TaskFlow

## Structure du projet

```text
TaskFlow/
├── .mvn/wrapper/          Configuration du Maven Wrapper
├── mvnw                   Script du wrapper pour Linux et macOS
├── mvnw.cmd               Script du wrapper pour Windows
├── pom.xml                Configuration du projet et du build Maven
├── src/main/java/         Sources Java de l’application
├── docs/                  Documentation du projet
├── data/                  Données JSON de l’application
└── target/                Fichiers générés par Maven
```

Le dossier `target/` est généré pendant le build et ignoré par Git.

## Rôle des éléments du `pom.xml`

Le POM identifie le projet avec les coordonnées Maven suivantes :

- `groupId` : `ca.inf1763.equipe18`, identifiant de l’équipe ou de l’organisation;
- `artifactId` : `taskflow`, nom de l’artefact;
- `version` : `1.1.0-SNAPSHOT`, version de développement du projet.

La section `properties` configure l’encodage des sources en UTF-8 et indique à Maven de compiler pour le JDK 27 avec `maven.compiler.release`.

La section `dependencies` déclare Gson 2.15.0. Maven le récupère automatiquement; il n’est pas nécessaire de télécharger son JAR ni de l’ajouter manuellement au classpath.

La section `build/plugins` configure les outils du build :

- `maven-compiler-plugin` 3.14.1 compile les sources Java;
- `maven-shade-plugin` 3.6.2 assemble l’application et ses dépendances dans un JAR exécutable. Sa configuration définit `TaskFlow` comme classe principale du manifeste.

Les versions des dépendances et des plugins sont indiquées explicitement afin de rendre le build plus prévisible que si Maven choisissait ses valeurs par défaut.

## Dépendances

Pour afficher l’arbre des dépendances, exécutez :

```bash
./mvnw dependency:tree
```

Sous Windows PowerShell :

```powershell
.\mvnw.cmd dependency:tree
```

La sortie correspondant au POM actuel est :

```text
ca.inf1763.equipe18:taskflow:jar:1.1.0-SNAPSHOT
\- com.google.code.gson:gson:jar:2.15.0:compile
```

Gson est une dépendance directe de TaskFlow : le code l’utilise pour lire et écrire les fichiers JSON. La portée `compile` indique qu’elle est nécessaire à la compilation et à l’exécution.

L’arbre ne montre pas de dépendance transitive pour Gson dans cette configuration. Le plugin Shade inclut Gson dans le JAR livré, ce qui le rend plus volumineux qu’un JAR contenant uniquement les classes de TaskFlow, mais permet de le lancer sans fournir séparément le JAR de Gson.

La version 2.15.0 est celle déclarée par le projet. La fixer dans le POM permet de construire le projet avec cette version précise de Gson.

## Cycle de vie et création du JAR

Construisez le projet depuis sa racine :

```bash
./mvnw clean package
```

Sous Windows PowerShell :

```powershell
.\mvnw.cmd clean package
```

La commande exécute deux phases Maven :

1. `clean` supprime les fichiers de build précédents, notamment le contenu de `target/`.
2. `package` suit le cycle de vie par défaut : les ressources sont préparées, les sources compilées, les tests sont compilés et exécutés s’il y en a, puis l’artefact est empaqueté.

Le `maven-shade-plugin` est lié à la phase `package`. Son objectif `shade` rassemble les classes du projet et les dépendances nécessaires, puis inscrit `TaskFlow` dans le manifeste du JAR comme classe principale. Le résultat est :

```text
target/taskflow-1.1.0-SNAPSHOT.jar
```

Lancez l’application avec :

```bash
java -jar target/taskflow-1.1.0-SNAPSHOT.jar
```

`dependency:tree` est un objectif Maven exécuté séparément; il affiche les dépendances sans lancer le cycle de packaging.
