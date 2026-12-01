# Build et journalisation (SLF4J, Logback et Apache POI)

## Configuration de la journalisation
- **Fichier de configuration :** `src/main/resources/logback.xml`
- **Destination des journaux :** `logs/taskflow.log` (appender fichier Logback au niveau `INFO`).
- **Protection des données :** les journaux enregistrent les identifiants de tâches et événements techniques sans exposer le contenu sensible des tâches.

## Intégration d'Apache POI sans messages Log4j
- Apache POI utilise l'API **Log4j 2** (`log4j-api`) pour sa journalisation interne.
- Sans pont vers SLF4J, Log4j peut émettre des messages de statut ou d'avertissement lorsque aucun provider Log4j n'est configuré.
- **Solution retenue :** ajout de `org.apache.logging.log4j:log4j-to-slf4j` dans `pom.xml` pour diriger les journaux Log4j d'Apache POI vers **SLF4J** puis **Logback** (`logs/taskflow.log`), évitant ainsi les messages Log4j directs à l'exécution.
