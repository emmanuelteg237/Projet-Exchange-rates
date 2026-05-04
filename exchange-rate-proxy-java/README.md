# Exchange Rate Proxy (Java Spring Boot)

## Objectif

Cette application Java Spring Boot est un **portage du projet Python** :
[emmanuelteg237/-exchange-rate-proxy](https://github.com/emmanuelteg237/-exchange-rate-proxy).

Elle sert de proxy entre une API externe de taux de change et les équipes
internes de l'entreprise. Elle centralise la récupération des taux de change
à partir de l'API externe, publie les données dans Kafka, les stocke dans
Elasticsearch, détecte les variations anormales et permet leur visualisation
dans Kibana.

## Fonctionnement

1. Un scheduler appelle périodiquement l'API externe `exchangerate-api` pour
   plusieurs devises de base.
2. Les taux sont publiés sur le topic Kafka `exchange-rates`.
3. Un consommateur Kafka lit les messages et les indexe dans Elasticsearch
   (index `exchange-rates`).
4. Un second consommateur Kafka surveille les variations : si une paire varie
   de plus de `app.alert.threshold-percent`, une alerte est publiée sur le
   topic `exchange-alerts` et indexée dans Elasticsearch (index
   `exchange-alerts`).
5. Kibana permet la visualisation des taux et des alertes.

## Architecture

```
         API exchangerate-api
                  |
                  v
          +-----------------+
          | ExchangeRate    |   (Spring scheduler)
          | Scheduler       |
          +-----------------+
                  |
                  v
          Kafka topic: exchange-rates
            /                \
           v                  v
  +---------------+    +---------------------+
  | ExchangeRate  |    | AlertDetector       |
  | EsConsumer    |    | Consumer            |
  +---------------+    +---------------------+
           |                    |
           v                    v
   ES exchange-rates     Kafka exchange-alerts
                                |
                                v
                        ES exchange-alerts
                                |
                                v
                            Kibana
```

## Technologies

- Java 17
- Spring Boot 3.3.5
- Spring Kafka
- Spring Data Elasticsearch
- Lombok
- Apache Kafka (Confluent 7.5)
- Elasticsearch 8.11
- Kibana 8.11
- Docker Compose
- Maven

## Lancement de l'environnement

```bash
docker compose up -d
```

Services exposés :

| Service       | URL                       |
|---------------|---------------------------|
| Kafka         | `localhost:9092`          |
| Kafka UI      | http://localhost:8082     |
| Elasticsearch | http://localhost:9200     |
| Kibana        | http://localhost:5601     |
| Application   | http://localhost:8081     |

## Lancement de l'application

```bash
./mvnw spring-boot:run
```

## Endpoints REST

| Méthode | URL                         | Description                              |
|---------|-----------------------------|------------------------------------------|
| GET     | `/health`                   | Vérifie que l'application est démarrée   |
| GET     | `/rates/latest?base=USD`    | Retourne les taux pour la devise donnée  |
| POST    | `/rates/publish?base=USD`   | Force l'appel API + publication Kafka    |
| GET     | `/metrics/snapshot`         | Affiche les compteurs internes           |

## Configuration

Toute la configuration est externalisée dans `src/main/resources/application.yaml` :

- `app.exchange.api-url` : URL de l'API externe
- `app.exchange.base-currencies` : devises de base à monitorer
- `app.exchange.target-currencies` : devises cibles à conserver
- `app.exchange.fetch-interval-ms` : période du scheduler
- `app.alert.threshold-percent` : seuil de déclenchement d'alerte
