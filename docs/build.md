# Build Maven de TaskFlow 1.2.0

TaskFlow utilise Maven pour compiler le code Java, exécuter les tests JUnit, produire le rapport de couverture JaCoCo et assembler le JAR exécutable. Le même JAR sert à l'exécution locale et à la construction de l'image Docker.

## Prérequis et structure du projet

Le JDK 27 et Git sont nécessaires pour construire le projet à partir du dépôt. Le Maven Wrapper 3.3.4 télécharge et utilise Maven 3.10.0. Une connexion Internet est nécessaire lors du premier build afin de récupérer Maven et les dépendances.

Depuis la racine de TaskFlow, vérifiez les versions utilisées.

```bash
java -version
./mvnw -version
```

Sous Windows PowerShell, utilisez `.\mvnw.cmd -version` pour la version de Maven.

```text
TaskFlow/
├── .github/workflows/ci.yml       Pipeline GitHub Actions
├── .mvn/wrapper/                   Configuration du Maven Wrapper
├── mvnw                            Wrapper pour Bash, Linux et macOS
├── mvnw.cmd                        Wrapper pour Windows
├── pom.xml                         Dépendances et configuration du build
├── Dockerfile                      Construction de l'image Docker
├── compose.yaml                    Service, volume et montage des exports
├── .dockerignore                   Exclusions du contexte Docker
├── .env.example                    Modèle de configuration
├── src/
│   ├── main/java/                  Sources Java de l'application
│   ├── main/resources/             Fichiers application*.properties et Logback
│   └── test/java/                  Tests JUnit
├── verification/scenarios/         Entrée et sortie attendue du scénario CI
├── docs/                           Documentation du projet
├── data/                           Données JSON générées localement
├── exports/                        Classeurs Excel exportés
├── logs/                           Journaux d'exécution
└── target/                         Classes, rapports et JAR générés par Maven
```

Les répertoires `target/`, `logs/` et `exports/` ainsi que le fichier local `.env` sont ignorés par Git. Les données JSON générées sont également exclues par la règle `*.json`.

## Rôle du `pom.xml`

Les coordonnées Maven de la version livrée sont les suivantes.

| Coordonnée | Valeur |
| --- | --- |
| `groupId` | `ca.inf1763.equipe18` |
| `artifactId` | `taskflow` |
| `version` | `1.2.0` |

La section `properties` définit l'encodage UTF-8, la version Java cible (`maven.compiler.release=27`) et les propriétés de version réutilisées pour Apache POI et Log4j.

| Dépendance | Version | Portée | Rôle |
| --- | --- | --- | --- |
| Gson (`gson`) | 2.15.0 | `compile` | Lecture et écriture des tâches en JSON, dont les dates |
| Logback (`logback-classic`) | 1.5.36 | `compile` | Implémentation de journalisation SLF4J |
| Apache POI (`poi-ooxml`) | 5.4.0 | `compile` | Export des tâches dans des classeurs Excel |
| Log4j (`log4j-to-slf4j`) | 2.24.3 | `compile` | Redirection des événements Log4j vers SLF4J |
| JUnit Jupiter (`junit-jupiter`) | 6.1.3 | `test` | Écriture et exécution des tests unitaires et paramétrés |

Maven applique la portée `compile` par défaut aux dépendances d'exploitation. La portée `test` réserve JUnit et ses dépendances au cycle et au classpath des tests.

La section `build/plugins` fixe les versions des plugins explicitement configurés.

| Plugin | Version | Rôle |
| --- | --- | --- |
| `maven-compiler-plugin` | 3.14.1 | Compile les sources et les tests pour Java 27 |
| `jacoco-maven-plugin` | 0.8.16 | Prépare l'agent de couverture puis produit le rapport pendant la phase `test` |
| `maven-shade-plugin` | 3.6.2 | Assemble les classes de l'application et leurs dépendances pendant la phase `package` |

Maven 3.10.0 utilise également Maven Surefire 3.6.0 pour exécuter les tests JUnit. Cette version provient de la configuration par défaut du cycle Maven.

## Dépendances et arbre Maven

Pour afficher l'arbre réellement résolu, exécutez depuis la racine du projet.

```bash
./mvnw dependency:tree
```

Sous Windows PowerShell, utilisez la commande correspondante.

```powershell
.\mvnw.cmd dependency:tree
```

L'arbre résolu pour TaskFlow 1.2.0 est le suivant.

```text
ca.inf1763.equipe18:taskflow:jar:1.2.0
+- com.google.code.gson:gson:jar:2.15.0:compile
|  \- com.google.errorprone:error_prone_annotations:jar:2.50.0:compile
+- ch.qos.logback:logback-classic:jar:1.5.36:compile
|  +- ch.qos.logback:logback-core:jar:1.5.36:compile
|  \- org.slf4j:slf4j-api:jar:2.0.17:compile
+- org.apache.poi:poi-ooxml:jar:5.4.0:compile
|  +- org.apache.poi:poi:jar:5.4.0:compile
|  |  +- commons-codec:commons-codec:jar:1.17.1:compile
|  |  +- org.apache.commons:commons-math3:jar:3.6.1:compile
|  |  \- com.zaxxer:SparseBitSet:jar:1.3:compile
|  +- org.apache.poi:poi-ooxml-lite:jar:5.4.0:compile
|  +- org.apache.xmlbeans:xmlbeans:jar:5.3.0:compile
|  +- org.apache.commons:commons-compress:jar:1.27.1:compile
|  |  \- org.apache.commons:commons-lang3:jar:3.16.0:compile
|  +- commons-io:commons-io:jar:2.18.0:compile
|  +- com.github.virtuald:curvesapi:jar:1.08:compile
|  +- org.apache.logging.log4j:log4j-api:jar:2.24.3:compile
|  \- org.apache.commons:commons-collections4:jar:4.4:compile
+- org.apache.logging.log4j:log4j-to-slf4j:jar:2.24.3:compile
\- org.junit.jupiter:junit-jupiter:jar:6.1.3:test
   +- org.junit.jupiter:junit-jupiter-api:jar:6.1.3:test
   |  +- org.opentest4j:opentest4j:jar:1.3.0:test
   |  +- org.junit.platform:junit-platform-commons:jar:6.1.3:test
   |  +- org.apiguardian:apiguardian-api:jar:1.1.2:test
   |  \- org.jspecify:jspecify:jar:1.0.0:test
   +- org.junit.jupiter:junit-jupiter-params:jar:6.1.3:test
   \- org.junit.jupiter:junit-jupiter-engine:jar:6.1.3:test
      \- org.junit.platform:junit-platform-engine:jar:6.1.3:test
```

Les bibliothèques déclarées dans le POM sont des dépendances directes. Maven résout aussi leurs dépendances transitives, par exemple `slf4j-api` via Logback. Le Shade Plugin rassemble les dépendances d'exécution dans le JAR et les dépendances JUnit restent réservées aux tests.

## Journalisation et pont Log4j

Apache POI utilise l'API Log4j 2 pour ses messages internes. Le pont `log4j-to-slf4j` redirige ces messages vers SLF4J et Logback, configuré par `src/main/resources/logback.xml`. Les événements sont enregistrés au format UTF-8 dans `logs/taskflow.log`.

Cette configuration utilise une implémentation de journalisation commune pour TaskFlow et Apache POI. [Documentation de journalisation d'Apache POI](https://poi.apache.org/components/logging.html)

## Cycle de vie, tests et construction du JAR

| Phase ou commande | Résultat |
| --- | --- |
| `clean` | Supprime les fichiers générés précédemment dans `target/` |
| `compile` | Compile les sources Java de l'application |
| `test` | Compile puis exécute les tests JUnit. JaCoCo produit le rapport de couverture |
| `package` | Exécute les phases précédentes et assemble le JAR exécutable |
| `verify` | Exécute le cycle jusqu'à la vérification, incluant les tests et la création du JAR |

Depuis la racine du dépôt, effectuez une construction complète avec Git Bash, Linux ou macOS.

```bash
./mvnw clean verify
```

Sous Windows PowerShell, utilisez la commande suivante.

```powershell
.\mvnw.cmd clean verify
```

Le résultat attendu est `BUILD SUCCESS`. La commande exécute 34 cas répartis dans cinq classes de test et produit les éléments suivants.

- `target/surefire-reports/` contient les résultats JUnit.
- `target/site/jacoco/index.html` est la page principale du rapport JaCoCo.
- `target/jacoco.exec` contient les données de couverture utilisées par le rapport.
- `target/taskflow-1.2.0.jar` est le JAR exécutable contenant les classes et dépendances nécessaires.

Le rapport JaCoCo est généré dès la phase `test`. Le seuil de 70 % des lignes des classes de logique et de persistance est évalué à partir des valeurs par classe du rapport. Les résultats mesurés sont détaillés dans [verification.md](verification.md).

Pour exécuter une classe de test spécifique, utilisez la commande suivante.

```bash
./mvnw -Dtest=AppConfigTest test
```

Pour construire jusqu'à la phase `package`, le wrapper accepte également la commande `./mvnw clean package`. Les tests et la génération du rapport restent inclus dans ce cycle.

## Exécution locale et configuration

Le manifeste du JAR indique `TaskFlow` comme classe principale. Le JDK 27 permet de construire le JAR et un environnement Java 27 permet de l'exécuter.

TaskFlow exige une clé de rapports non vide pour démarrer. Configurez `RAPPORTS_CLE` dans l'environnement du processus ou fournissez la propriété Java `-Drapports.cle`. La commande suivante utilise une valeur fictive de démonstration.

```bash
java "-Dapp.env=dev" "-Drapports.cle=cle-de-demonstration" -jar target/taskflow-1.2.0.jar
```

Le résultat attendu est l'affichage du menu TaskFlow, qui comprend l'option 8 de génération du résumé. Les guillemets autour des propriétés Java permettent également d'exécuter cette commande dans PowerShell.

La classe `AppConfig` charge les profils `dev`, `test` et `prod`. Elle résout les valeurs dans cet ordre de priorité décroissante.

1. Propriété système Java, par exemple `-Dapp.env=dev`.
2. Variable d'environnement, par exemple `APP_ENV`.
3. Propriété du fichier `application-<environnement>.properties`.
4. Propriété du fichier commun `application.properties`.

Sans surcharge explicite des chemins, le profil `dev` utilise `data/tasks-dev.json` et `exports/dev`. Le profil `test` utilise `data/tasks-test.json` et `exports/test`. Le profil `prod` utilise `/var/lib/taskflow/tasks.json` et `/var/lib/taskflow/exports`. Pour sélectionner les emplacements souhaités, la configuration locale ou Docker peut fournir `TASKFLOW_DONNEES` et `TASKFLOW_EXPORTS`.

## Construction et lancement avec Docker

Le Dockerfile utilise le JRE Eclipse Temurin `27.0.1.1_4-jre-resolute` et copie le JAR Maven `target/taskflow-1.2.0.jar` dans l'image. L'ENTRYPOINT démarre l'application avec Java.

Après une construction Maven réussie, construisez l'image depuis la racine du projet.

```bash
docker build -t taskflow:1.2.0 .
docker image ls taskflow:1.2.0
```

Le résultat attendu est l'image locale `taskflow:1.2.0`.

Pour utiliser Compose, préparez un fichier `.env` à partir de `.env.example` et renseignez une clé de rapports de test. Utilisez les chemins de conteneur `/app/data/tasks.json` pour `TASKFLOW_DONNEES` et `/app/exports` pour `TASKFLOW_EXPORTS`. Le service `taskflow` charge ce fichier au lancement.

```bash
mkdir -p exports
docker compose config --quiet
docker compose build taskflow
docker compose run --rm taskflow
```

Le volume nommé `data` est monté sur `/app/data` et le dossier `exports/` de l'hôte est relié au chemin d'export dans le conteneur. Le volume conserve les tâches sauvegardées après la suppression du conteneur. Le dossier de l'hôte conserve les classeurs. Le fichier `.env` est exclu du contexte Docker par `.dockerignore`.

## Intégration continue et publication

Le workflow [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) est déclenché lors d'un push sur `main` ou d'une pull request vers `main`.

Le job `build` installe Java 27 (Temurin) avec un cache Maven, puis exécute la vérification Maven depuis la racine du projet.

```bash
./mvnw -B verify -Dmaven.compiler.release=27
```

Il exécute ensuite le JAR en environnement `test` avec l'entrée `verification/scenarios/smoke.in`. La sortie est enregistrée dans `target/scenario.out` et comparée à `verification/scenarios/smoke.expected` via `diff -u`. La clé de rapports est injectée depuis le secret GitHub Actions `RAPPORTS_CLE_TEST` sous le nom `RAPPORTS_CLE`.

Les artefacts `taskflow-jar` et `jacoco-report` permettent de télécharger les JAR construits et le rapport de couverture du workflow.

Après un push sur `main` et après le succès du job `build`, le job `publish` télécharge le JAR et construit l'image Docker. Il utilise le token GitHub du workflow pour publier sur `ghcr.io/slefebvre-uqo/taskflow`. Chaque publication est identifiée par le numéro du run et par une étiquette de la forme `sha-<SHA du commit>`.

Les instructions détaillées de lancement, de configuration, de publication et de retour arrière sont regroupées dans [Documentation_TaskFlow.docx](Documentation_TaskFlow.docx).
