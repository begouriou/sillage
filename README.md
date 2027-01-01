# Sillage

Sillage couvre toute la chaîne des données de télémétrie, de leur acquisition à leur traitement et à leur visualisation.

Le projet Maven contient le premier portage de l’API terrain sur Java 27. Le [plan de développement](development_plan.md) et l’[architecture cible](target_architecture.md) décrivent les étapes suivantes.

- [datamodel](datamodel/pom.xml) regroupe les types et utilitaires auxquels CIMA accède directement ou par ses modèles imbriqués. Le portage conserve les packages et les mappings Spring Data MongoDB utilisés par les documents v1.
- [device-gateway](apis/device-gateway/pom.xml) reprend les routes terrain, les filtres et les services de CIMA v1. Le réacteur construit les deux modules sans registre Maven privé. La bibliothèque du protocole terrain et l’initialisation Mongo sont intégrées à la passerelle.

Le dépôt Sillage rassemble les modules de la plateforme dans un monorepo. Chaque module a son propre POM et peut être construit avec ses dépendances depuis la racine, par exemple avec `mvn -pl apis/device-gateway -am package`.

## Construire et exécuter

Depuis la racine, avec le JDK 27 et Maven 3.9 ou ultérieur :

```sh
mvn clean package
java -jar apis/device-gateway/target/device-gateway-0.1.0-SNAPSHOT.jar
```

Configurer `DATALOGGER_USER`, `DATALOGGER_PWD`, `MONNIT_USER`, `MONNIT_PWD`, `APIPOST_USER` et `APIPOST_PWD` avant le démarrage. Par défaut, le port est 8081 et MongoDB est attendu sur `mongodb://localhost:27017/cigma`. `SPRING_MONGODB_URI` permet d’utiliser une base de test dédiée. Le profil `prod` reprend le port 8080 et les variables historiques `APP_USER`, `APP_PASSWORD` et `MONGODB_DBURI`. CIMA vérifie les collections et crée les index au démarrage.

Le portage conserve Jackson 2 pour les sérialiseurs existants et la conversion HTTP sous Spring Boot 4. Le test de démarrage neutralise l’initialisation MongoDB. La qualification avec MongoDB doit vérifier la lecture de documents v1, la réception d’un lot représentatif et sa consommation par CIGATE v1.

Les routes terrain acceptent les corps historiques. Les émetteurs qui disposent d’un identifiant de lot stable peuvent envoyer `Idempotency-Key`. Une nouvelle tentative avec la même clé, le même contenu et la même séquence retrouve la trame d’origine. Un contenu ou une séquence différente renvoie HTTP 409. La clé est propre au protocole et à la source. Pour un datalogger, la source est son identifiant matériel. Les identifiants commençant par `ingest:` sont réservés aux dépôts avec clé.

L’en-tête facultatif `X-Sequence` transporte un entier positif ou nul attribué par l’émetteur. Il est conservé dans la trame et dans l’enveloppe. Les lots contenant plusieurs capteurs devront être découpés avant d’appliquer un ordre par capteur. `FrameIngestionService` centralise l’acceptation MongoDB et fournit l’enveloppe immuable destinée au futur raccordement Restate. Les routes Weather ont été retirées de CIMA v2.
