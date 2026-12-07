# E-Bank Transfers — CQRS / Event Sourcing POC

Examen Systèmes Distribués Agentiques — ENSET (Pr. Mohamed YOUSSFI)
Auteur : Abdelali SAADALI

POC d'une application permettant aux clients d'une banque de gérer leurs **bénéficiaires** et leurs
**virements**, basée sur des micro-services Spring Boot / Spring Cloud / Axon Framework (CQRS + Event
Sourcing), avec un assistant conversationnel connecté aux services métier via **MCP**.

## 1. Architecture technique

```mermaid
flowchart LR
  subgraph Clients
    WEB[Frontend Angular]
    MOB[Mobile]
  end
  WEB -->|HTTP REST| GW[gateway-service<br/>Spring Cloud Gateway réactif :8888]
  MOB --> GW
  GW -->|lb://| BS[beneficiary-service :8081]
  GW -->|lb://| TS[transfer-service :8082]
  GW -->|lb://| BOT[chat-bot-service :8085<br/>Agent Spring AI]

  BOT -->|MCP Streamable HTTP<br/>outils lecture| BS
  BOT -->|MCP Streamable HTTP<br/>outils lecture| TS
  BOT -->|HTTP| LLM[(LLM)]

  BS <-->|gRPC: commandes / événements / requêtes| AX[(Axon Server :8024/:8124<br/>Message broker + Event Store)]
  TS <-->|gRPC| AX

  BS --- DB1[(H2 / PostgreSQL<br/>read model bénéficiaires)]
  TS --- DB2[(H2 / PostgreSQL<br/>read model virements)]

  BS -. register .-> DS[discovery-service<br/>Eureka :8761]
  TS -. register .-> DS
  BOT -. register .-> DS
  GW -. discover .-> DS
  BS -. config .-> CFG[config-service :9999]
  TS -. config .-> CFG
  BOT -. config .-> CFG
  GW -. config .-> CFG
```

### CQRS + Event Sourcing dans chaque service métier

```mermaid
flowchart LR
  C[REST Command API<br/>/commands/**] -->|CommandGateway| CB((Command Bus))
  CB --> AG[Aggregate<br/>@CommandHandler = règles métier]
  AG -->|apply events| ES[(Event Store<br/>Axon Server)]
  ES -->|@EventSourcingHandler| AG
  ES -->|Event Bus| EH[Projection<br/>@EventHandler]
  EH --> RDB[(Read DB JPA)]
  Q[REST Query API<br/>/query/**] -->|QueryGateway| QB((Query Bus))
  QB --> QH[@QueryHandler] --> RDB
```

### Services et ports

| Service | Port | Rôle |
|---|---|---|
| discovery-service | 8761 | Eureka Server |
| config-service | 9999 | Spring Cloud Config Server |
| gateway-service | 8888 | Spring Cloud Gateway (WebFlux) |
| beneficiary-service | 8081 | Gestion des bénéficiaires (CQRS/ES) |
| transfer-service | 8082 | Gestion des virements (CQRS/ES) |
| chat-bot-service | 8085 | Assistant IA (client MCP) |
| Axon Server | 8024 (UI) / 8124 (gRPC) | Broker + Event Store |
| frontend | 4200 | Angular |

### Modules Maven

```
abdelali-saadali-examen-sd-enset (pom parent)
├── common-api            commandes, événements, enums partagés (contrat CQRS)
├── beneficiary-service
├── transfer-service
├── chat-bot-service
├── discovery-service
├── config-service
├── gateway-service
└── frontend (Angular, hors Maven)
```

## 2. Diagramme de classes global

```mermaid
classDiagram
  direction LR
  class PersonType { <<enum>> PHYSIQUE MORALE }
  class TransferType { <<enum>> NORMAL INSTANT }
  class TransferStatus { <<enum>> PENDING EXECUTED REJECTED CANCELED +canTransitionTo(TransferStatus) bool }

  class BeneficiaryAggregate {
    <<Aggregate>>
    -String id
    -String firstName
    -String lastName
    -String rib
    -PersonType personType
    -boolean deleted
    +BeneficiaryAggregate(CreateBeneficiaryCommand)
    +handle(UpdateBeneficiaryCommand)
    +handle(DeleteBeneficiaryCommand)
    -isRibValid(String) bool
  }
  class Beneficiary {
    <<Entity read model>>
    String id
    String firstName
    String lastName
    String rib
    PersonType personType
    Instant createdAt
    Instant updatedAt
  }

  class TransferAggregate {
    <<Aggregate>>
    -String id
    -String beneficiaryId
    -String sourceRib
    -BigDecimal amount
    -TransferType type
    -TransferStatus status
    +TransferAggregate(CreateTransferCommand)
    +handle(UpdateTransferStatusCommand)
    -getBalance(String rib) BigDecimal
  }
  class Transfer {
    <<Entity read model>>
    String id
    String beneficiaryId
    String sourceRib
    BigDecimal amount
    String description
    Instant date
    TransferType type
    TransferStatus status
  }

  class CreateBeneficiaryCommand { <<record>> }
  class UpdateBeneficiaryCommand { <<record>> }
  class DeleteBeneficiaryCommand { <<record>> }
  class BeneficiaryCreatedEvent { <<record>> }
  class BeneficiaryUpdatedEvent { <<record>> }
  class BeneficiaryDeletedEvent { <<record>> }
  class CreateTransferCommand { <<record>> }
  class UpdateTransferStatusCommand { <<record>> }
  class TransferCreatedEvent { <<record>> }
  class TransferStatusChangedEvent { <<record>> }

  BeneficiaryAggregate ..> CreateBeneficiaryCommand : handles
  BeneficiaryAggregate ..> UpdateBeneficiaryCommand : handles
  BeneficiaryAggregate ..> DeleteBeneficiaryCommand : handles
  BeneficiaryAggregate ..> BeneficiaryCreatedEvent : applies
  BeneficiaryAggregate ..> BeneficiaryUpdatedEvent : applies
  BeneficiaryAggregate ..> BeneficiaryDeletedEvent : applies
  BeneficiaryCreatedEvent ..> Beneficiary : projected into
  BeneficiaryAggregate --> PersonType

  TransferAggregate ..> CreateTransferCommand : handles
  TransferAggregate ..> UpdateTransferStatusCommand : handles
  TransferAggregate ..> TransferCreatedEvent : applies
  TransferAggregate ..> TransferStatusChangedEvent : applies
  TransferCreatedEvent ..> Transfer : projected into
  TransferAggregate --> TransferType
  TransferAggregate --> TransferStatus
  Transfer "*" --> "1" Beneficiary : beneficiaryId
```

## 3. Service des bénéficiaires (beneficiary-service)

- **Command side** : `BeneficiaryAggregate` (Axon `@Aggregate`). Règles vérifiées dans la fonction de
  décision avant d'émettre un événement :
  - type de personne obligatoire ; nom obligatoire ; prénom obligatoire pour une personne physique ;
  - **validité du RIB** via la méthode privée `isRibValid` qui simule l'appel au service REST de
    validation : 24 chiffres (banque 3 + ville 3 + compte 16 + clé 2) et `RIB mod 97 == 0`.
- **Event Store** : Axon Server (événements `BeneficiaryCreatedEvent`, `BeneficiaryUpdatedEvent`,
  `BeneficiaryDeletedEvent`).
- **Query side** : projection `BeneficiaryEventHandler` → table `BENEFICIARY` (H2) ; `BeneficiaryQueryHandler`
  répond aux requêtes via le `QueryGateway`.

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/beneficiaries` | Créer un bénéficiaire |
| PUT | `/commands/beneficiaries/{id}` | Modifier |
| DELETE | `/commands/beneficiaries/{id}` | Supprimer |
| GET | `/commands/beneficiaries/{id}/events` | Événements stockés (Event Store) |
| GET | `/query/beneficiaries` | Liste (read model) |
| GET | `/query/beneficiaries/{id}` | Détail |
| GET | `/query/beneficiaries/search?keyword=` | Recherche |

RIB valides pour les tests : `007780000123456789012396`, `181000000098765432100097`,
`230780001234560000009994`, `011010000011112222333323`.

Tests : `mvn -pl beneficiary-service test` (8 tests `AggregateTestFixture` given/when/then) et
Swagger UI (`http://localhost:8081/swagger-ui.html`) pour les tests de bout en bout.

## 4. Service des virements (transfer-service)

- **Règles à la création** (fonction de décision de `TransferAggregate`) :
  - montant **strictement supérieur à 100 DH** (`AmountTooLowException`) ;
  - **solde du compte source suffisant** : la méthode privée `getBalance(rib)` simule le service
    core-banking (`007780000123456789012396` → 50 000 DH, `181000000098765432100097` → 500 DH,
    autres comptes → 10 000 DH) (`InsufficientBalanceException`) ;
  - RIB source sur 24 chiffres, bénéficiaire et type obligatoires ;
  - le bénéficiaire doit exister : transfer-service maintient une **projection locale**
    (`BeneficiaryRef`) alimentée de façon **asynchrone** par les événements de beneficiary-service
    via Axon Server (aucun appel synchrone entre services).
- Un virement `NORMAL` est créé en `PENDING` ; un virement `INSTANT` produit `TransferCreatedEvent`
  puis immédiatement `TransferStatusChangedEvent(PENDING → EXECUTED)`.
- **Transitions d'état autorisées** (définies dans `TransferStatus.allowedTransitions()` et appliquées
  par le `@CommandHandler` de mise à jour) :

```mermaid
stateDiagram-v2
  [*] --> PENDING : NORMAL
  [*] --> EXECUTED : INSTANT (PENDING puis EXECUTED)
  PENDING --> EXECUTED : execute (solde revérifié)
  PENDING --> REJECTED : reject (banque)
  PENDING --> CANCELED : cancel (client)
  EXECUTED --> [*]
  REJECTED --> [*]
  CANCELED --> [*]
```

Toute autre transition (ex. `EXECUTED → CANCELED`, `CANCELED → EXECUTED`, `PENDING → PENDING`) lève
`IllegalTransferStateException` et aucun événement n'est émis.

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/transfers` | Créer un virement |
| PUT | `/commands/transfers/{id}/status` | Changer l'état (`{"status":"REJECTED","reason":"..."}`) |
| PUT | `/commands/transfers/{id}/execute` · `/reject` · `/cancel` | Raccourcis de transition |
| GET | `/commands/transfers/{id}/events` | Événements stockés |
| GET | `/query/transfers` | Liste |
| GET | `/query/transfers/{id}` | Détail |
| GET | `/query/transfers/beneficiary/{beneficiaryId}` | Virements d'un bénéficiaire |
| GET | `/query/transfers/status/{status}` | Virements par état |

Tests : `mvn -pl transfer-service test` (22 tests : règles de création + matrice complète des
transitions) et Swagger UI (`http://localhost:8082/swagger-ui.html`).

## 5. Assistant conversationnel (chat-bot-service)

```mermaid
flowchart LR
  U[Client] -->|GET /chat?query=| GW[gateway :8888] --> BOT
  subgraph BOT[chat-bot-service :8085]
    A[EBankAgent<br/>ChatClient + mémoire] --> TC[MCP client<br/>ToolCallbackProvider]
  end
  A <-->|function calling| LLM[(OpenAI gpt-4o-mini)]
  TC -->|MCP Streamable HTTP /mcp| BS[beneficiary-service<br/>BeneficiaryMcpTools]
  TC -->|MCP Streamable HTTP /mcp| TS[transfer-service<br/>TransferMcpTools]
  BS -->|QueryGateway| RB[(read model)]
  TS -->|QueryGateway| RT[(read model)]
```

- **Serveurs MCP** (`spring-ai-starter-mcp-server-webmvc`, protocole Streamable HTTP, endpoint `/mcp`)
  dans les services métier. Les outils (`@McpTool`) n'utilisent que le **QueryGateway** : l'agent
  n'interagit qu'avec la **partie lecture** (CQRS), il ne peut rien modifier.
  - beneficiary-service : `listBeneficiaries`, `getBeneficiaryById`, `searchBeneficiaries`
  - transfer-service : `listTransfers`, `getTransferById`, `getTransfersByBeneficiary`, `getTransfersByStatus`
- **Agent** (`chat-bot-service`, Spring AI 1.1) : `ChatClient` + prompt système (assistant bancaire,
  lecture seule, réponses en tableaux Markdown) + outils MCP découverts automatiquement +
  `MessageChatMemoryAdvisor` (mémoire par `conversationId`). Boucle ReAct : le LLM choisit l'outil,
  Spring AI l'appelle via MCP, le résultat est renvoyé au LLM. Chaque appel est journalisé par
  `LoggingToolCallback`.
- La clé OpenAI n'est jamais dans le dépôt : variable `OPENAI_API_KEY` lue depuis `.env`
  (ignoré par Git, modèle : `.env.example`).

| Méthode | URL | Description |
|---|---|---|
| GET | `/chat?query=...&conversationId=...` | Question à l'assistant (réponse Markdown) |
| GET | `/chat/tools` | Outils MCP découverts |

Test : `curl "http://localhost:8888/chat?query=Quels%20sont%20mes%20b%C3%A9n%C3%A9ficiaires"` puis les appels d'outils dans les logs du service.

## 6. Services techniques

- **discovery-service** (Eureka Server, `@EnableEurekaServer`, :8761) : tous les services s'y
  enregistrent (`BENEFICIARY-SERVICE`, `TRANSFER-SERVICE`, `CHAT-BOT-SERVICE`, `GATEWAY-SERVICE`,
  `CONFIG-SERVICE`). Dashboard : http://localhost:8761
- **config-service** (Spring Cloud Config Server, `@EnableConfigServer`, :9999), backend `native`
  sur le dossier [`config-repo/`](config-repo) :
  - `application.properties` : configuration commune (Eureka, Axon Server, sérialisation Jackson,
    actuator) ;
  - `beneficiary-service.properties`, `transfer-service.properties` : datasource de chaque service ;
  - `gateway-service.yml` : routes et CORS de la passerelle.
  Les services n'ont plus localement que leur nom, leur port et
  `spring.config.import=optional:configserver:${CONFIG_SERVICE_URL:http://localhost:9999}`.
  Vérification : `GET http://localhost:9999/transfer-service/default` et
  `GET http://localhost:8888/query/transfers/config` (valeurs lues depuis le config-service,
  `@RefreshScope` + `POST /actuator/refresh` pour un rechargement à chaud).
- **gateway-service** (Spring Cloud Gateway **réactif** WebFlux/Netty, :8888) :
  - routes statiques `lb://` (load balancing via Eureka) : `/commands/beneficiaries/**`,
    `/query/beneficiaries/**` → BENEFICIARY-SERVICE ; `/commands/transfers/**`, `/query/transfers/**`
    → TRANSFER-SERVICE ; `/chat/**` → CHAT-BOT-SERVICE ;
  - routes dynamiques (discovery locator) : `http://localhost:8888/TRANSFER-SERVICE/query/transfers` ;
  - CORS centralisé pour le frontend (`http://localhost:4200`) ;
  - liste des routes : `GET http://localhost:8888/actuator/gateway/routes`.

Ordre de démarrage : Axon Server → discovery → config → services métier → gateway
(`./scripts/start-all.sh`, arrêt `./scripts/stop-all.sh`, logs dans `logs/`).

## 7. Interface web (frontend, Angular 22)

Application Angular standalone (signals, `HttpClient`, nouveau control flow `@if/@for`) qui
n'appelle **que la gateway** (`http://localhost:8888`, CORS autorisé pour `http://localhost:4200`).

| Page | Fonctionnalités | API utilisées |
|---|---|---|
| `/beneficiaires` | liste, recherche, ajout, modification, suppression ; erreurs métier affichées (RIB invalide…) | `/query/beneficiaries`, `/commands/beneficiaries` |
| `/virements` | liste, filtre par état, nouveau virement (normal / instantané), actions Exécuter / Rejeter (motif) / Annuler visibles uniquement pour un virement `PENDING` | `/query/transfers`, `/commands/transfers` |
| `/assistant` | conversation avec l'agent IA, réponses Markdown rendues avec `marked` | `/chat` |

Le read model étant mis à jour de façon asynchrone (consistance éventuelle), la liste est
rechargée ~400 ms après chaque commande.

```bash
cd frontend
npm install
npm start        # http://localhost:4200
```

## 8. Pipeline DevOps

### Docker

- Un `Dockerfile` par micro-service (`eclipse-temurin:21-jre` + jar construit par Maven) et un
  `Dockerfile` multi-stage pour le frontend (build `node:22` → fichiers statiques servis par
  `nginx`, fallback SPA dans `frontend/nginx.conf`).
- [`docker-compose.yml`](docker-compose.yml) : 9 conteneurs sur un réseau commun.
  - **Axon Server** (broker + event store, volumes persistants) ;
  - **PostgreSQL 16** avec une base par service (`beneficiaries_db`, `transfers_db`,
    [`docker/postgres-init.sql`](docker/postgres-init.sql)) à la place de H2 ;
  - discovery, config (le dossier `config-repo` est monté en lecture seule), services métier,
    chat-bot, gateway, frontend ;
  - les `localhost` sont remplacés par des variables d'environnement résolues sur les noms de
    services (`DISCOVERY_SERVICE_URL`, `CONFIG_SERVICE_URL`, `AXON_SERVER`, `DB_URL`, URLs MCP) ;
  - `healthcheck` sur `/actuator/health` et `depends_on: condition: service_healthy` pour respecter
    l'ordre de démarrage ;
  - secrets (`OPENAI_API_KEY`, `POSTGRES_PASSWORD`) lus depuis `.env` (non versionné).

```bash
cp .env.example .env        # puis renseigner OPENAI_API_KEY
mvn clean package -DskipTests
docker compose up -d --build
docker compose ps           # tous les services "healthy"
```
Frontend : http://localhost:4200 · Gateway : http://localhost:8888 · Eureka : http://localhost:8761 ·
Axon Server : http://localhost:8024

### GitHub Actions ([`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml))

```mermaid
flowchart LR
  P[push / PR sur main] --> B[backend<br/>mvn verify<br/>tests Axon]
  P --> F[frontend<br/>npm ci + ng build]
  B --> D[docker<br/>compose config + build]
  F --> D
  D -->|push sur main| R[(ghcr.io<br/>un package, un tag par service)]
```

1. **backend** : JDK 21, `mvn -B clean verify` (compilation de tous les modules + 30 tests
   unitaires), rapports de tests et jars publiés comme artefacts ;
2. **frontend** : Node 22, `npm ci`, build Angular de production ;
3. **docker** : validation du compose, construction des 7 images, puis sur `main` publication dans
   GitHub Container Registry, dans un seul package lié au dépôt
   (`ghcr.io/abdelalisaadali/abdelali-saadali-examen-sd-enset:<service>` et `:<service>-<sha>`).

Déploiement : sur un serveur cible, `docker compose pull && docker compose up -d` avec les images
publiées (ou un manifeste Kubernetes par service : Deployment + Service, ConfigMap pour les URLs,
Secret pour la clé OpenAI, probes sur `/actuator/health`).

## 9. Sécurité

Détail complet : [docs/SECURITY.md](docs/SECURITY.md).

```mermaid
sequenceDiagram
  participant U as Navigateur
  participant KC as Keycloak (realm ebank)
  participant GW as Gateway (resource server)
  participant S as Service métier
  U->>KC: login (Authorization Code + PKCE)
  KC-->>U: access token JWT (roles CLIENT / ADMIN)
  U->>GW: requête + Authorization: Bearer JWT
  GW->>KC: clés publiques (JWKS, mises en cache)
  alt token absent / invalide
    GW-->>U: 401
  else rôle insuffisant
    GW-->>U: 403
  else autorisé
    GW->>S: requête routée (JWT relayé)
    S-->>U: réponse
  end
```

- **Authentification** : Keycloak (OIDC), client public `ebank-frontend` avec PKCE, rôles
  `CLIENT` et `ADMIN`.
- **Contrôle d'accès** : la gateway valide le JWT et applique les règles par rôle (seul un ADMIN
  exécute, rejette ou change le statut d'un virement ; `/actuator/**` est fermé). Cible : chaque
  service est aussi resource server et filtre les données par propriétaire (`sub` du JWT).
- **Communication entre services** : réseau privé, seule la gateway est exposée en HTTPS, mTLS
  (ou service mesh), Axon Server avec TLS et token, Eureka/Config protégés, secrets dans Vault.
- **Assistant IA** : outils MCP en lecture seule, JWT de l'utilisateur relayé aux serveurs MCP.

Démonstration (implémentée) :

```bash
docker compose --profile security up -d --build   # + Keycloak :8080 et gateway sécurisée :8889
TOKEN=$(curl -s -d grant_type=password -d client_id=ebank-frontend -d username=client1 -d password=... \
  http://localhost:8080/realms/ebank/protocol/openid-connect/token | jq -r .access_token)
curl -i http://localhost:8889/query/transfers                                   # 401
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8889/query/transfers # 200
curl -i -X PUT -H "Authorization: Bearer $TOKEN" http://localhost:8889/commands/transfers/{id}/execute  # 403 (ADMIN)
```

## Lancer en local

```bash
mvn clean install
./scripts/start-all.sh          # Axon Server + tous les services dans l'ordre
./scripts/stop-all.sh
```

## Technologies

Java 21 · Spring Boot 3.5.10 · Spring Cloud 2025.0.1 · Axon Framework 4.11.3 + Axon Server ·
Spring AI 1.1.8 (MCP) · Spring Security + Keycloak · H2 / PostgreSQL · Angular · Docker / Docker Compose · GitHub Actions
