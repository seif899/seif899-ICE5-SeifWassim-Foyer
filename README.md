# ICE5-SeifWassim-Foyer - DevOps project (Group G5, 2026-2027)

Spring Boot application **tpFoyer-17** (Java 17, Spring Boot 3.1.3, Maven, MySQL) with a complete DevOps chain:
Git Flow, JUnit/Mockito, JaCoCo, SonarQube, Nexus, Jenkins, Docker, Terraform, AWS EKS, Prometheus/Grafana,
Angular frontend, Git webhook (ngrok) and Jenkins email notifications.

| Student | Entity | Work |
|---|---|---|
| Seif (`seif899`) | Etudiant | logging, DTO, 4 Mockito + 4 integration CRUD tests, CI/CD, infrastructure |
| Wassim (`Wassim-Hamra`) | Foyer | logging, DTO, 4 Mockito + 4 integration CRUD tests, CI/CD, infrastructure |

## 1. Prerequisites
Java 17, Maven 3.9, Docker + Compose, Node 22 + Angular CLI 20, Terraform, AWS CLI, kubectl, ngrok.
Local services (Docker): Jenkins `:8088`, SonarQube `:9000`, Nexus `:8081`, Prometheus `:9090`, Grafana `:3000`.
Secrets (Nexus, Sonar, Docker Hub, AWS) live in Jenkins credentials or environment variables, never in the repository.

## 2. Run the application
```bash
mvn -B clean package -DskipTests
docker compose up -d                       # app + MySQL, DB settings come from environment variables
curl http://localhost:8082/tpFoyer17/actuator/health
```
Swagger UI: `http://localhost:8082/tpFoyer17/swagger-ui.html`. Metrics: `/tpFoyer17/actuator/prometheus`.

DB settings (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) default to a local MySQL on port 3307.

## 3. Tests and coverage
16 CRUD tests (Etudiant and Foyer, each 4 with Mockito + 4 integration tests on the dedicated `tpFoyer17_test` database).
```bash
docker run -d --name foyer-mysql -e MYSQL_ROOT_PASSWORD=... -p 3307:3306 mysql:8.0   # see "Test database"
mvn -B clean test                          # JaCoCo report: target/site/jacoco/index.html
```
Test database: MySQL on `localhost:3307`, schema `tpFoyer17_test`, user `foyer`. The URL can be overridden with `TEST_DB_URL`.

## 4. Quality (SonarQube) and artifacts (Nexus)
```bash
mvn -B verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
  -Dsonar.projectKey=tpfoyer17 -Dsonar.host.url=http://localhost:9000 -Dsonar.token=$SONAR_TOKEN
```
JaCoCo coverage is imported from `target/site/jacoco/jacoco.xml`. Fixes applied: `Optional.get()` replaced by `orElseThrow`,
DTOs instead of exposed entities (Etudiant, Foyer), unused imports and unneeded `Serializable` removed.

Nexus: `mvn deploy` publishes `0.0.1-SNAPSHOT` to `maven-snapshots`; the pipeline also publishes release `1.0.<build>` to `maven-releases`.

## 5. Jenkins pipeline (`Jenkinsfile`)
`CHECKOUT GIT` > `MVN CLEAN` > `ARTIFACT CONSTRUCTION` > `UNIT TESTS` > `MVN SONARQUBE` > `PUBLISH TO NEXUS` >
`BUILDING OUR IMAGE` > `DEPLOY OUR IMAGE` (Docker Hub) > `Test AWS Credentials` > `SETUP TERRAFORM` > `UPDATE KUBECONFIG` > `DEPLOY TO AWS KUBERNETES`.

Stages 9-12 run only when the `DEPLOY_TO_AWS` parameter is ticked (they create billable AWS resources; Terraform apply asks for confirmation).
Jenkins credentials: `nexus-creds`, `sonar-token`, `dockerhub-creds`, `aws-access-key-id`, `aws-secret-access-key`, `aws-session-token`.
The Jenkins image (JDK 17, Maven, Docker CLI, Terraform, AWS CLI, kubectl) is defined in `ci/jenkins/Dockerfile`.

Excellence: a push on GitHub reaches Jenkins through ngrok (`<ngrok-url>/github-webhook/`), starts the pipeline and an email reports the result.

## 6. Docker
`Dockerfile` (JRE 17, non-root). Images are published as `wassimhamra/tpfoyer:1.0.<build>` and `latest`.

## 7. Terraform and Kubernetes (AWS Learner Lab, us-east-1)
`terraform/`: EKS cluster + managed node group (2 x t3.medium) in the default VPC, reusing the existing `LabRole`.
`k8s/`: MySQL (demo database, `emptyDir`), application Deployment (2 replicas, health probes) and `LoadBalancer` Service.
The DB password is generated inside the cluster (secret `foyer-db`), never stored in Git.
```bash
cd terraform && terraform init && terraform validate && terraform plan
terraform destroy          # ALWAYS destroy after the demo: EKS costs about $0.21/hour
```

## 8. Monitoring
`monitoring/prometheus.yml` scrapes the application metrics; `monitoring/setup-grafana.sh` provisions the Prometheus datasource
and the dashboard **Foyer - Application Metrics** (requests, latency, errors, JVM, CPU, DB connections).

## 9. Frontend (Angular)
```bash
cd frontend && npm install && npm start    # http://localhost:4200, proxies /api to the Spring application
```
Against EKS: `API_TARGET=http://<load-balancer-dns>/tpFoyer17 npm start`.

## 10. Git Flow
`main` (stable), `develop` (integration), `feature/*` branches merged with `--no-ff`; both students commit under their own identity.
