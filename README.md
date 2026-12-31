# Student Budget & Debt Manager: Microservices on Google Cloud

![CI](https://github.com/ridham5/student-budget-microservices/actions/workflows/ci.yml/badge.svg)

A web app that helps students manage budgets, track debt and get financial tips, built as
**five Java microservices** with four separate MySQL databases, packaged with **Docker** and deployed
on **Kubernetes (Google Kubernetes Engine)**. Two services talk **asynchronously** through
**Apache Kafka** instead of calling each other directly.

Built by a 2-person team (Ridham Aggarwal, Saiyon Jeyakumar) at Toronto Metropolitan University
in Winter 2025, with Kafka, login security and tests added in Fall 2026.

## Architecture

```mermaid
flowchart LR
    B[Browser] --> I[Ingress / gateway]
    I --> F[Frontend]
    I --> U[User Management]
    I --> BM[Budget Management]
    I --> D[Debt Management]
    I --> R[Report & Tips]
    U --> DBU[(UserManagementDB)]
    BM --> DBB[(BudgetManagementDB)]
    D --> DBD[(DebtManagementDB)]
    R --> DBR[(ReportTipsManagementDB)]
    R -- publish tip --> Q{{Kafka topic<br/>report-tips}}
    Q -- consume --> BM
```

| Service | What it does | Endpoints (`/webresources/...`) |
|---|---|---|
| **User Management** | Register and log in; issues login tokens | `POST users/register`, `POST users/login` |
| **Frontend** | Login page and dashboard | `GET frontend/session` |
| **Budget Management** | Income/expense categories; stores tips it receives | `POST budget/add`, `GET budget/get/{email}`, `GET budget/tips/{email}` |
| **Debt Management** | Loans, interest rates, due dates | `POST debt/add`, `GET debt/get/{email}` |
| **Report & Tips** | Financial reports and tips; publishes each new tip | `POST reports/add`, `GET reports/get/{email}` |

Each service follows the same layers: `endpoint` (JAX-RS REST) → `business` → `persistence`
(JDBC + MySQL) → `helper` (data objects).

## Security: hashed passwords and login tokens

1. **Register:** User Management checks the email and an 8+ character password, then stores
   only a **bcrypt hash** (salted, cost 12). The password itself is never saved or returned.
2. **Log in:** if the password matches the hash, User Management returns a signed
   **JWT** (HS256, expires after 1 hour) containing the user's email. Wrong password and
   unknown email get the same `401`, so nobody can probe which emails exist.
3. **Every other call:** Budget, Debt, Reports & Tips and Frontend each run an `AuthFilter`
   that rejects requests without a valid `Authorization: Bearer <token>` header (`401`).
   It checks the signature with the shared `JWT_SECRET`, so no service has to call User
   Management or its database to know who you are.
4. **Only your own data:** each endpoint compares the email in the request with the email in
   the token and returns `403` if they differ, so one user can't read another's budget.

## Asynchronous messaging (Report & Tips → Budget)

1. A new report with a tip is saved in the Report & Tips database.
2. `TipPublisher` sends the tip to the `report-tips` Kafka topic without blocking the
   request. The user's email is the message key, so one user's tips stay in order.
3. In the Budget service, `TipListener` starts a `TipConsumer` thread when the app starts.
   It reads the topic as consumer group `budget-service` and stores each tip in Budget's
   own `tips` table.

Why it holds up:
- **Loose coupling:** the two services never call each other, so either can be down or
  redeployed without breaking the other.
- **No lost tips:** the producer waits for the broker to store each message (`acks=all`,
  idempotent retries), and the consumer commits its offset only after the tip is saved,
  so a crash re-delivers instead of dropping. Tips sent while Budget is down are read when
  it comes back.
- **Scales out:** extra Budget replicas join the same consumer group and split the topic's
  partitions between them.
- **Never blocks users:** a broker outage can't fail or hang a report request.

## Tests

```bash
cd services/user-service && mvn verify   # same for each service
```

Unit tests cover password hashing (hash ≠ password, salted, wrong password fails), login
decisions, registration rules, and tokens (valid, expired, tampered, signed with another
secret, malformed headers, other users' data). GitHub Actions runs them for all five services
on every push.

## Run it locally (Docker Compose)

```bash
DB_PASSWORD=choose-a-password JWT_SECRET=$(openssl rand -base64 48) docker compose up --build
# open http://localhost:8080/FrontendMicroservice/
```

## Deploy to Google Kubernetes Engine

```bash
# 1. Build and push the images (replace DOCKERHUB_USER with your Docker Hub username)
for s in user-service budget-service debt-service report-tips-service frontend-service; do
  docker build -t DOCKERHUB_USER/$s:1.0 services/$s && docker push DOCKERHUB_USER/$s:1.0
done
sed -i 's/DOCKERHUB_USER/<your-username>/' k8s/*.yaml

# 2. Create a cluster and connect kubectl
gcloud container clusters create budget-app --num-nodes=2 --zone=northamerica-northeast2-a
gcloud container clusters get-credentials budget-app --zone=northamerica-northeast2-a

# 3. Secrets and DB schema (kept out of git), then everything else
kubectl create secret generic mysql-secret --from-literal=password=<choose-one>
kubectl create configmap mysql-init --from-file=db/init.sql
kubectl create secret generic jwt-secret --from-literal=secret=$(openssl rand -base64 48)
kubectl apply -f k8s/

# 4. Get the public IP
kubectl get ingress budget-app
```

## Project layout

```
services/<name>/        one Maven project per microservice (WAR on Tomcat 9)
services/<name>/Dockerfile
db/init.sql             one database per service
k8s/                    Deployments, Services, Ingress, MySQL, Kafka
docker-compose.yml      local run, with an nginx gateway in place of the Ingress
```

## Tech

Java (JAX-RS / Jersey) · Tomcat · JDBC · MySQL · Apache Kafka · bcrypt · JWT · JUnit 5 · Docker · Kubernetes · Google Cloud (GKE) · GitHub Actions

## Known limitations

- Tokens can't be revoked before they expire (a real system would add refresh tokens and a revocation list).
- Each service keeps its own copy of the token code; a shared library would remove the duplication.

## Note

The service code is our original version from Winter 2025. The original deployment files and
messaging code were not recovered, so the `Dockerfile`s, `k8s/` manifests and the
`messaging` packages were rebuilt from our project report. Password hashing, login tokens
and the tests were added in Fall 2026.
