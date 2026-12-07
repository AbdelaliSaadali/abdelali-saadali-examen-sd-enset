# Sécurité de l'application E-Bank (question 9)

Ce document décrit la solution de sécurité proposée. Une partie est **implémentée et démontrable**
(Keycloak + gateway sécurisée), le reste est la cible pour une mise en production.

## 1. Vue d'ensemble

```mermaid
flowchart LR
  U((Client / Admin)) -->|1. login OIDC<br/>Authorization Code + PKCE| KC[Keycloak<br/>realm ebank]
  KC -->|2. access token JWT<br/>roles CLIENT / ADMIN| U
  U -->|3. HTTPS + Bearer JWT| GW[Gateway<br/>OAuth2 Resource Server]
  GW -.->|clés publiques JWKS| KC
  subgraph Réseau privé
    GW -->|JWT relayé| B[beneficiary-service]
    GW -->|JWT relayé| T[transfer-service]
    GW -->|JWT relayé| C[chat-bot-service]
    C -->|MCP + JWT de l'utilisateur| B
    C -->|MCP + JWT de l'utilisateur| T
    B & T -->|TLS + token| AX[(Axon Server)]
    B & T -->|TLS| PG[(PostgreSQL)]
  end
```

## 2. Authentification : Keycloak (OpenID Connect)

- Un **realm `ebank`** ([docker/keycloak/ebank-realm.json](../docker/keycloak/ebank-realm.json))
  importé au démarrage, avec deux rôles : `CLIENT` (client de la banque) et `ADMIN` (back-office).
- Client **`ebank-frontend`** : client public (aucun secret dans le navigateur), flux
  **Authorization Code + PKCE (S256)**, redirections limitées à `http://localhost:4200/*`.
- Le frontend Angular utilise `keycloak-angular` (ou `angular-oauth2-oidc`) : redirection vers la
  page de login Keycloak, stockage du token en mémoire, rafraîchissement automatique, et un
  intercepteur HTTP qui ajoute `Authorization: Bearer <token>` à chaque appel vers la gateway.
- Tokens courts (access token 15 min) + refresh token ; déconnexion via l'endpoint `logout` OIDC.
- Production : MFA (OTP) pour les rôles ADMIN, politique de mots de passe, détection de force brute
  (options natives de Keycloak).

Le flux *password* (direct access grant) est activé uniquement pour la démo en ligne de commande
(`curl`) ; il serait désactivé en production.

## 3. Contrôle d'accès

### Au niveau de la gateway (implémenté)

La gateway est un **OAuth2 Resource Server** (Spring Security WebFlux) :
[`SecurityConfig`](../gateway-service/src/main/java/ma/enset/ebank/gateway/security/SecurityConfig.java),
activé par le profil `secure` ([config-repo/gateway-service-secure.yml](../config-repo/gateway-service-secure.yml)).

- Vérification de la signature du JWT avec les clés publiques Keycloak (JWKS), de l'expiration et
  de l'émetteur → `401` si absent, expiré ou falsifié.
- Les rôles `realm_access.roles` du token sont convertis en autorités `ROLE_CLIENT` / `ROLE_ADMIN`.

| Requête | CLIENT | ADMIN |
|---|---|---|
| `GET /query/**`, historique d'événements | ✅ | ✅ |
| `/commands/beneficiaries/**` (créer, modifier, supprimer) | ✅ | ✅ |
| `POST /commands/transfers` (émettre un virement) | ✅ | ✅ |
| `PUT /commands/transfers/{id}/cancel` | ✅ | ✅ |
| `PUT /commands/transfers/{id}/execute`, `reject`, `status` | ❌ 403 | ✅ |
| `/chat/**` (assistant) | ✅ | ✅ |
| tout le reste (`/actuator/**`, routes non prévues) | ❌ 403 | ❌ 403 |

### Dans chaque micro-service (défense en profondeur, cible)

- Chaque service métier est aussi un resource server (`spring-boot-starter-oauth2-resource-server`)
  : un appel qui contournerait la gateway est refusé.
- `@PreAuthorize("hasRole('ADMIN')")` sur les handlers d'exécution / rejet.
- **Contrôle de propriété** : l'identifiant de l'utilisateur (`sub` du JWT) est ajouté aux
  commandes (`ownerId`) et enregistré dans les événements ; les requêtes filtrent par `ownerId`,
  un client ne voit et ne modifie que ses bénéficiaires et ses virements. Le RIB source d'un
  virement doit appartenir au client connecté.
- L'agrégat reste le garant des règles métier (RIB valide, montant > 100 DH, transitions d'état).

## 4. Assistant IA et MCP

- L'assistant passe par la gateway, il exige donc un utilisateur authentifié.
- **Token relay** : le chat-bot transmet le JWT de l'utilisateur aux serveurs MCP ; les outils
  MCP appliquent les mêmes règles (l'utilisateur ne voit que ses données à travers l'IA).
- Les outils MCP sont **en lecture seule** par conception (QueryGateway uniquement) : une injection
  de prompt ne peut pas créer ni exécuter de virement.
- Prompt système qui interdit de révéler des données d'autres clients, limitation du nombre de
  requêtes par utilisateur, journalisation des appels d'outils (`LoggingToolCallback`).
- La clé OpenAI reste côté serveur (variable d'environnement), jamais dans le frontend.

## 5. Protection des communications entre services

- **HTTPS** de bout en bout côté client : terminaison TLS sur la gateway (ou un reverse proxy /
  ingress), HSTS.
- Seule la gateway (et Keycloak) sont exposées ; les services, Eureka, Config, Axon Server et
  PostgreSQL sont sur un **réseau Docker / Kubernetes privé** sans port publié.
- **mTLS** entre services (certificats par service, ou service mesh Istio / Linkerd qui le fait
  automatiquement) : chiffrement et authentification de l'appelant.
- **Axon Server** : TLS activé et `axoniq.axonserver.accesscontrol.enabled=true` avec un token par
  application (`axon.axonserver.token`).
- **Eureka et Config Server** protégés par authentification (basic auth ou client credentials) ;
  propriétés sensibles chiffrées dans le dépôt de configuration (`{cipher}...`).
- **PostgreSQL** : connexions TLS, un utilisateur par base avec les droits minimaux.
- Appels service à service sans utilisateur : flux **Client Credentials** Keycloak (un client
  confidentiel par service).

## 6. Autres mesures

- **Secrets** : `.env` ignoré par git en local ; HashiCorp Vault ou Kubernetes Secrets en
  production ; secrets GitHub Actions pour la CI.
- **CORS** restreint à l'origine du frontend (déjà en place), en-têtes de sécurité (CSP,
  X-Frame-Options).
- **Rate limiting** sur la gateway (`RequestRateLimiter` + Redis), en particulier sur `/chat/**`
  et la création de virements.
- **Validation des entrées** (Bean Validation sur les DTO) en plus des règles de l'agrégat.
- **Audit** : l'event store Axon conserve l'historique immuable de chaque bénéficiaire et
  virement ; ajouter l'utilisateur (`sub`) dans les métadonnées des événements donne une piste
  d'audit complète (qui a fait quoi, quand).
- **CI** : analyse des dépendances (Dependabot / OWASP Dependency-Check) et scan des images
  (Trivy).

## 7. Démonstration

```bash
mvn clean package -DskipTests
docker compose --profile security up -d --build
TOKEN=$(curl -s -d grant_type=password -d client_id=ebank-frontend -d username=client1 -d password=... \
  http://localhost:8080/realms/ebank/protocol/openid-connect/token | jq -r .access_token)
curl -i http://localhost:8889/query/transfers                                   # 401
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8889/query/transfers # 200
curl -i -X PUT -H "Authorization: Bearer $TOKEN" http://localhost:8889/commands/transfers/{id}/execute  # 403 (ADMIN)
```

- Keycloak : http://localhost:8080 (console admin `admin` / valeur de `KEYCLOAK_ADMIN_PASSWORD`)
- Gateway sécurisée : http://localhost:8889 (la gateway ouverte reste sur 8888 pour le frontend)
- Utilisateurs de démonstration : `client1` (CLIENT) et `admin1` (CLIENT + ADMIN), mots de passe
  de test définis dans le fichier du realm.

Résultats attendus : `401` sans token ou avec un token falsifié, `200` en lecture pour `client1`,
`403` quand `client1` exécute un virement, `200` quand `admin1` l'exécute, `403` sur
`/actuator/**`.
