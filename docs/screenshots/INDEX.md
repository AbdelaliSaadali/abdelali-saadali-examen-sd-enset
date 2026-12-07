# Captures d'écran par question

| Fichier | Question | Contenu |
|---|---|---|
| [q2-01-architecture.png](../q2-01-architecture.png) | Q2 | Architecture technique |
| [q2-02-class-diagram.png](../q2-02-class-diagram.png) | Q2 | Diagramme de classes |
| [q3-01-beneficiary-unit-tests.png](q3-01-beneficiary-unit-tests.png) | Q3 | Tests Axon du BeneficiaryAggregate (mvn test, BUILD SUCCESS) |
| [q3-02-beneficiary-test-script.png](q3-02-beneficiary-test-script.png) | Q3 | Scénario de test : création, règles RIB / personne physique, event store, lecture |
| [q3-03-axon-server-beneficiary.png](q3-03-axon-server-beneficiary.png) | Q3 | Axon Server : beneficiary-service connecté |
| [q3-04-axon-event-store-beneficiary.png](q3-04-axon-event-store-beneficiary.png) | Q3 | Event store Axon : événements Created + Updated d'un bénéficiaire |
| [q3-05-h2-beneficiary-read-model.png](q3-05-h2-beneficiary-read-model.png) | Q3 | Console H2 : table BENEFICIARY (modèle de lecture) |
| [q3-06-swagger-create-beneficiary.png](q3-06-swagger-create-beneficiary.png) | Q3 | Swagger : POST /commands/beneficiaries (200) |
| [q3-07-swagger-invalid-rib.png](q3-07-swagger-invalid-rib.png) | Q3 | Swagger : RIB invalide refusé (400) |
| [q3-08-swagger-beneficiary-events.png](q3-08-swagger-beneficiary-events.png) | Q3 | Swagger : GET /commands/beneficiaries/{id}/events |
| [q3-09-swagger-query-beneficiaries.png](q3-09-swagger-query-beneficiaries.png) | Q3 | Swagger : GET /query/beneficiaries |
| [q4-01-transfer-unit-tests.png](q4-01-transfer-unit-tests.png) | Q4 | 22 tests du TransferAggregate (BUILD SUCCESS) |
| [q4-02-transfer-test-script.png](q4-02-transfer-test-script.png) | Q4 | Scénario de test : règles montant / solde / transitions |
| [q4-03-axon-server-two-services.png](q4-03-axon-server-two-services.png) | Q4 | Axon Server : beneficiary-service et transfer-service |
| [q4-04-axon-event-store-transfers.png](q4-04-axon-event-store-transfers.png) | Q4 | Event store Axon : événements TransferAggregate |
| [q4-05-swagger-cancel-executed.png](q4-05-swagger-cancel-executed.png) | Q4 | Swagger : annulation d'un virement EXECUTED refusée (400) |
| [q4-06-h2-transfer-read-model.png](q4-06-h2-transfer-read-model.png) | Q4 | Console H2 : table TRANSFER |
| [q4-07-h2-beneficiary-ref.png](q4-07-h2-beneficiary-ref.png) | Q4 | Console H2 : projection BENEFICIARY_REF (communication asynchrone) |
| [q5-01-chatbot-test-script.png](q5-01-chatbot-test-script.png) | Q5 | Questions à l'assistant : outils MCP découverts, réponses, appels d'outils |
| [q5-02-chatbot-mcp-tools.png](q5-02-chatbot-mcp-tools.png) | Q5 | GET /chat/tools : 7 outils MCP |
| [q5-03-chatbot-question.png](q5-03-chatbot-question.png) | Q5 | Question à l'assistant via la gateway (virements exécutés) |
| [q5-04-chatbot-tool-calls-log.png](q5-04-chatbot-tool-calls-log.png) | Q5 | Log des appels d'outils MCP (LoggingToolCallback) |
| [q6-01-transfer-script-via-gateway.png](q6-01-transfer-script-via-gateway.png) | Q6 | Scénario des virements à travers la gateway (8888) |
| [q6-02-eureka.png](q6-02-eureka.png) | Q6 | Eureka : services enregistrés |
| [q6-03-config-server.png](q6-03-config-server.png) | Q6 | Config Server : configuration de transfer-service |
| [q6-04-config-via-gateway.png](q6-04-config-via-gateway.png) | Q6 | Propriétés du Config Server lues par transfer-service via la gateway |
| [q6-05-gateway-routes.png](q6-05-gateway-routes.png) | Q6 | Routes de la gateway (statiques + discovery locator) |
| [q6-06-gateway-beneficiaries.png](q6-06-gateway-beneficiaries.png) | Q6 | GET /query/beneficiaries via la gateway |
| [q6-07-gateway-transfers.png](q6-07-gateway-transfers.png) | Q6 | GET /query/transfers via la gateway |
| [q6-08-eureka-with-chatbot.png](q6-08-eureka-with-chatbot.png) | Q6 | Eureka avec chat-bot-service (5 services) |
| [q7-01-frontend-beneficiaries.png](q7-01-frontend-beneficiaries.png) | Q7 | Page Bénéficiaires |
| [q7-02-frontend-invalid-rib.png](q7-02-frontend-invalid-rib.png) | Q7 | Erreur RIB invalide affichée |
| [q7-03-frontend-beneficiary-added.png](q7-03-frontend-beneficiary-added.png) | Q7 | Bénéficiaire ajouté |
| [q7-04-frontend-transfers-pending.png](q7-04-frontend-transfers-pending.png) | Q7 | Page Virements : virement en attente + actions |
| [q7-05-frontend-transfer-executed.png](q7-05-frontend-transfer-executed.png) | Q7 | Virement exécuté |
| [q7-06-frontend-insufficient-balance.png](q7-06-frontend-insufficient-balance.png) | Q7 | Erreur solde insuffisant |
| [q7-07-frontend-instant-transfer.png](q7-07-frontend-instant-transfer.png) | Q7 | Virement instantané exécuté |
| [q7-08-frontend-assistant.png](q7-08-frontend-assistant.png) | Q7 | Page Assistant (réponses en tableaux) |
| [q8-01-docker-compose-ps.png](q8-01-docker-compose-ps.png) | Q8 | docker compose ps : 9 conteneurs healthy |
| [q8-02-transfer-script-on-docker.png](q8-02-transfer-script-on-docker.png) | Q8 | Scénario des virements sur la stack Docker |
| [q8-03-postgres-transfers-db.png](q8-03-postgres-transfers-db.png) | Q8 | PostgreSQL : transfers_db |
| [q8-04-docker-desktop.png](q8-04-docker-desktop.png) | Q8 | Docker Desktop : conteneurs du projet |
| [q8-05-eureka-in-docker.png](q8-05-eureka-in-docker.png) | Q8 | Eureka dans Docker (5 services) |
| [q8-06-github-actions-success.png](q8-06-github-actions-success.png) | Q8 | GitHub Actions : pipeline CI/CD vert |
| [q9-01-security-test-script.png](q9-01-security-test-script.png) | Q9 | Tests de sécurité : 401 / 200 / 403 / 200 / 401 |
| [q9-02-keycloak-role-mapping.png](q9-02-keycloak-role-mapping.png) | Q9 | Keycloak : role mapping d'un utilisateur |
| [q9-03-keycloak-clients.png](q9-03-keycloak-clients.png) | Q9 | Keycloak : liste des clients |
