# PF monitoring — Architecture cible

PF monitoring reçoit des mesures de capteurs, décode leurs messages, conserve l'historique et alimente des tableaux de bord. La plateforme évalue des alertes à l'arrivée des mesures et calcule aussi des indicateurs à des intervalles configurés par les clients. Ce document décrit les décisions et propositions issues des échanges de conception. L'état de l'implémentation est à vérifier dans le dépôt.

## Contraintes et choix

| Sujet | État | Architecture ou besoin |
|---|---|---|
| Ingestion | Contrainte | Lots HTTP, environ 100 à 1 000 mesures/s, ordre de traitement par capteur, sans Kafka. Les messages peuvent être en JSON ou en texte brut. |
| Décodage | Choix acté | Blocs standards configurables et bloc `CUSTOM` exécutant une fonction JavaScript définie par l'utilisateur. GraalJS est une option d'implémentation. |
| Historique | Contrainte | Conserver les messages bruts pour recalculer les mesures après correction d'un décodeur, sur tout l'historique ou à partir d'une date. |
| Orchestration | Cible proposée | API Spring Boot, cluster Restate partagé et workers Quarkus. Kubernetes héberge les services. KEDA est envisagé pour adapter la capacité des workers. |
| Alertes programmées | Choix d'architecture | Une application Spring Boot dédiée porte la planification avec `@Scheduled`. Le modèle proposé stocke les échéances en PostgreSQL et soumet les calculs à Restate. |
| Stockage des mesures | À valider | PostgreSQL + TimescaleDB est la cible proposée pour remplacer le couple MongoDB + Elasticsearch utilisé comme point de départ. Le rôle futur d'Elasticsearch dépend des besoins de consultation. |

## Vue d'ensemble

```mermaid
flowchart TD
    C["Capteurs"] -->|Lots HTTP| A["API Spring Boot"]
    A --> R["Restate partagé"]
    R --> W["Workers d’ingestion"]
    W --> M["Messages bruts et mesures"]
    W --> E["Alertes à l’ingestion"]
    U["Configuration client"] --> P["Règles et échéances dans PostgreSQL"]
    P --> S["Scheduler Spring Boot"]
    S --> R
    R --> I["Workers de calcul"]
    M --> I
    I --> J["Indicateurs et alertes programmées"]
    M --> Q["API de consultation"]
    J --> Q
    Q --> D["Tableaux de bord"]
```

## Ingestion, décodage et alertes à l'arrivée

1. L'API d'ingestion reçoit le lot et le contenu du message, identifie le capteur et soumet le lot à Restate. Le contrat d'acquittement HTTP doit définir à quel moment le lot est considéré comme accepté durablement et comment le capteur peut le renvoyer en cas de timeout.
2. Un Virtual Object Restate par `sensorId` sérialise le traitement des lots d'un même capteur. Des capteurs différents peuvent être traités en parallèle. Si le réseau peut réordonner les lots, la sérialisation des appels doit être complétée par un numéro de séquence et une politique de gestion des doublons et des trous.
3. Le pipeline conserve le message brut et applique le décodeur associé au format. Les blocs standards réalisent les opérations usuelles. Le bloc `CUSTOM` reçoit le contenu prévu par sa configuration et renvoie les valeurs à normaliser. L'implémentation JavaScript doit définir les limites d'exécution et les accès autorisés.
4. Le traitement persiste les mesures décodées puis évalue les règles à l'arrivée des données, par exemple un seuil ou une variation. Les identifiants stables de lot et de mesure servent à rendre les écritures idempotentes en cas de nouvelle tentative. Si une alerte entraîne une notification, sa déduplication doit aussi être traitée.

## Indicateurs et alertes programmés

Le client configure une règle avec les séries à lire, une fréquence, un point de départ, une fenêtre de données, un calcul et ses paramètres. Une condition peut déclencher une alerte à partir du résultat. La fréquence et la fenêtre se règlent indépendamment.

| Paramètre | Exemple de configuration |
|---|---|
| Fréquence | Toutes les 3 heures à partir de minuit UTC |
| Fenêtre | Les 100 dernières mesures avant l'échéance ou les 24 heures qui la précèdent |
| Calcul simple | Moyenne des valeurs d'une série |
| Calcul multivarié | Corrélation croisée glissante entre deux séries alignées toutes les 5 minutes, avec des décalages de −30 à +30 minutes |
| Condition | Déclencher une alerte si la moyenne dépasse 28 °C |

Un seul `@Scheduled` relève les échéances en base, par exemple toutes les 15 secondes. Chaque règle a une prochaine échéance persistée. Sa fréquence peut être modifiée via l'API de configuration. L'intervalle de scrutation doit être choisi en fonction de la fréquence minimale autorisée et du retard de déclenchement acceptable.

### Soumission et calcul

1. Dans une transaction PostgreSQL, le scheduler sélectionne une échéance, crée une exécution à soumettre et avance la prochaine échéance de la règle. Une contrainte d'unicité sur `(ruleId, scheduledAt)` et une sélection transactionnelle permettent à plusieurs instances de relever les échéances sans créer plusieurs exécutions du même créneau.
2. Le scheduler envoie l'exécution à Restate via son API HTTP asynchrone, avec une clé d'idempotence dérivée de `ruleId` et `scheduledAt`. Si l'envoi échoue ou si l'application redémarre avant de confirmer l'acceptation, l'exécution reste disponible pour une nouvelle tentative. Le résultat est lui aussi associé à une clé unique en base pour rester idempotent au-delà de la fenêtre de déduplication de Restate.
3. Un worker Quarkus dédié aux calculs programmés charge la version de configuration enregistrée avec l'exécution. Il lit les séries autour de l'heure prévue, calcule l'indicateur, persiste le résultat et évalue la condition d'alerte.
4. Un calcul prévu à 09:00 et exécuté à 09:07 utilise 09:00 comme borne. Pour tenir compte des mesures tardives, un délai de traitement peut être appliqué en conservant la même borne. L'alignement temporel, le traitement des valeurs manquantes et l'effectif minimal sont à définir pour les calculs multivariés.

Le rattrapage doit être défini selon l'usage de la règle. Un indicateur historique peut nécessiter tous les créneaux manqués. Pour un contrôle de l'état courant, le dernier créneau peut suffire. Pour les règles dont l'alerte dépend du résultat précédent, définir comment préserver l'ordre des résultats et gérer les calculs qui se chevauchent.

## Stockage, consultation et recalcul

Dans la variante PostgreSQL + TimescaleDB, PostgreSQL porte les données métier, les configurations et leurs versions, les échéances, les exécutions et les messages bruts. TimescaleDB porte les mesures et leurs agrégats temporels. Les résultats d'indicateurs sont conservés avec leur règle, leur créneau et la version de configuration utilisée. L'API de consultation sert ces résultats et les séries aux tableaux de bord.

Un recalcul de mesures relit les messages bruts sur une période et applique la version de décodeur choisie. Les écritures doivent permettre une reprise par lots et éviter qu'une relance remplace un résultat issu d'une correction plus récente. Il reste à définir comment rafraîchir les agrégats et indicateurs dépendants et si un recalcul historique doit produire de nouvelles notifications.

## Déploiement et points à valider

- **Workers.** Séparer les workers d'ingestion et de calcul programmé pour dimensionner leurs capacités indépendamment. Déterminer les métriques et les limites de concurrence à utiliser avec KEDA. Le scheduler Spring Boot peut s'exécuter dans tout environnement qui atteint PostgreSQL et Restate.
- **Stockage.** Comparer les variantes sur un jeu de données représentatif. Mesurer le débit d'écriture, la latence des tableaux de bord, les recalculs historiques et l'effet de la rétention. Ces résultats permettront de valider TimescaleDB et de préciser le besoin d'Elasticsearch.
- **Protocoles capteurs.** HTTP batch sert de base. CoAP, avec Californium côté Java, et MQTT ont été étudiés. Pour les commandes descendantes, le scénario discuté prévoit leur récupération lors du prochain envoi accepté du capteur.
- **Interface.** Les tableaux de bord et la configuration des règles font partie du périmètre. React Flow et Monaco ont été évoqués pour l'éditeur de décodeurs. La stack frontend et l'authentification restent à confirmer.
