# SET B — ESE Question Paper SSED (AI316B)

## Task: Deployment of Fullstack Applications in Kubernetes

| Particular | Details |
|---|---|
| Task | Deployment and Monitoring of an Online Food Ordering System |
| Duration | 3 Hours |
| Maximum Marks | 100 |
| Questions | 2 (50 marks each) |

## General Instructions

1. Attempt both questions. Both questions are based on the **same Online Food Ordering application** supplied in the Set B starter project.
2. Use Minikube, Kind, or any available Kubernetes cluster.
3. Build and push application images to Docker Hub or another accessible container registry.
4. Use standard Kubernetes resources and YAML manifests. Do not use cloud-provider-specific services.
5. Use Ingress where available; otherwise use NodePort or `kubectl port-forward`.
6. Use the supplied Angular frontend, Java Spring Boot backend, and MySQL database as the application baseline.
7. You may modify the supplied source code and configuration to complete the tasks.
8. Submit source code, Dockerfiles, Kubernetes manifests, Prometheus configuration, Grafana dashboard export, screenshots, and a README containing commands and URLs.
9. **Fork the Repository:** Before cloning the starter project, students must fork the official Set A repository into their own GitHub account.

10. **Clone Your Fork:** Clone the forked repository to your local system. Do not directly clone the instructor's original repository.

11. **Work on Your Fork:** Complete all tasks, including Dockerfiles, Kubernetes manifests, Prometheus configuration, Grafana dashboard exports, and documentation, within your forked repository.

12. **Commit and Push:** Commit your changes regularly with meaningful commit messages and push them to your forked GitHub repository.

13. **Create a Pull Request:** Once all tasks are completed, create a Pull Request (PR) from your forked repository to the original instructor repository.

14. **PR Documentation:** Include your name, university roll number, deployment details, application URL, and a summary of completed tasks in the Pull Request description.

15. **Final Submission:** Submit the following on Moodle:
    - GitHub repository URL (forked repository).
    - Pull Request URL.
    - Completed project source code and configuration files.
    - Screenshots and evidence of successful deployment and monitoring.
    - README.md containing setup instructions, application URLs, and verification steps.

**Important:** Submission through a GitHub Pull Request is mandatory. Submissions without a valid Pull Request will be considered incomplete.

---

# Q1. Containerization and Kubernetes Deployment of the Online Food Ordering System (50 Marks)

## Scenario

A food delivery company wants to deploy an Online Food Ordering System. Customers can browse a sample menu, select food items, and place demo orders.

The supplied starter application contains:

- **Frontend:** Angular application.
- **Backend:** Java Spring Boot REST API.
- **Database:** MySQL configuration and service.
- **API endpoints:** `/api/menu`, `/api/orders`, `/health`, and `/actuator/prometheus`.

Your task is to containerize the application and deploy it on Kubernetes.

### Part A — Docker Containerization (10 Marks)

1. Review the supplied Angular and Spring Boot source code.
2. Create or optimize Dockerfiles for the Angular frontend and Spring Boot backend.
3. Use multi-stage builds to separate build-time and runtime environments.
4. Build and tag both images.
5. Push both images to Docker Hub or another accessible registry.
6. Configure the backend's MySQL connection using environment variables.

### Part B — Kubernetes Deployment (30 Marks)

Create and apply Kubernetes manifests to deploy the application.

1. Create a Namespace named `food-ordering`.
2. Create Deployments for frontend, backend, and MySQL.
3. Create ClusterIP Services for backend and MySQL.
4. Expose the frontend using Ingress or NodePort.
5. Create a ConfigMap for non-sensitive configuration such as database host, database name, and application port.
6. Create a Secret for MySQL credentials.
7. Create a PVC for MySQL data persistence.
8. Configure CPU and memory requests and limits for frontend and backend.
9. Configure liveness and readiness probes for the Spring Boot backend using `/health`.
10. Configure the backend to use Kubernetes Service DNS to connect to MySQL.
11. Verify that the frontend can retrieve the menu and submit a demo order through the backend.

### Verification

- `kubectl get pods -n food-ordering` shows the application Pods Running/Ready.
- `kubectl get svc -n food-ordering` shows the expected Services.
- `kubectl get pvc -n food-ordering` shows the database PVC Bound, where dynamic provisioning is available.
- The frontend is accessible through the configured URL or port-forward.
- The menu loads and a demo order request returns a successful response.

### Q1 Deliverables

- Angular and Spring Boot Dockerfiles.
- Docker image names and registry links.
- Namespace, Deployment, Service, ConfigMap, Secret, PVC, and Ingress/NodePort manifests.
- Screenshots or command output showing successful deployment.
- Application URL and test evidence for menu retrieval and demo order submission.

**Expected Outcome:** The Online Food Ordering frontend, backend, and MySQL database are containerized and deployed on Kubernetes, with working service connectivity, configuration, health probes, and persistent database storage.

### Q1 Marking Scheme

| Component | Marks |
|---|---:|
| Frontend and backend Dockerfiles/builds | 6 |
| Image tagging and registry push | 4 |
| Namespace, Deployments and Services | 10 |
| ConfigMap and Secret | 4 |
| MySQL PVC and persistence configuration | 4 |
| Ingress/NodePort and application connectivity | 4 |
| Resource requests/limits and health probes | 4 |
| Demonstration and deployment evidence | 4 |
| Documentation and submission quality | 4 |
| **Total** | **50** |

---

# Q2. Performance Monitoring, Dashboarding and Alerting for the Online Food Ordering System (50 Marks)

## Scenario

The Online Food Ordering System has been deployed successfully. The company wants to monitor API traffic, response latency, and server errors to ensure a responsive customer experience.

Continue working with the **same Online Food Ordering deployment from Q1**. Do not create a different application.

### Part A — Application Metrics and Prometheus (20 Marks)

1. Verify that the Spring Boot application exposes Prometheus-compatible metrics at `/actuator/prometheus`.
2. Ensure Spring Boot Actuator and the Micrometer Prometheus registry are enabled.
3. Configure Prometheus to scrape the backend Service in the `food-ordering` Namespace.
4. Verify that the backend scrape target is `UP`.
5. Execute and explain these PromQL queries. The metric names below are standard Micrometer HTTP server metric names; adapt them only if the deployed instrumentation differs.

**Query 1 — HTTP request rate**
```promql
sum(rate(http_server_requests_seconds_count[5m]))
```

**Query 2 — 95th percentile HTTP response latency**
```promql
histogram_quantile(
  0.95,
  sum by (le) (
    rate(http_server_requests_seconds_bucket[5m])
  )
)
```

**Query 3 — HTTP 5xx response rate**
```promql
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
```

### Part B — Grafana Dashboard (15 Marks)

Connect Grafana to Prometheus and create a dashboard named **Food Ordering Application Performance**.

Include the following panels:

1. HTTP request rate over time.
2. 95th percentile HTTP response latency.
3. HTTP 5xx response rate.
4. Backend Pod availability or readiness, if kube-state-metrics is available.

For each panel, provide a meaningful title, correct query, and suitable visualization.

### Part C — Alerting (10 Marks)

Create one Grafana alert rule:

- Alert condition: 95th percentile HTTP response latency exceeds 1 second for 2 consecutive minutes.
- Use a minimum-traffic condition or explain how you avoid false alerts when there are no requests.
- Configure an alert evaluation interval and a meaningful rule name.
- Demonstrate the alert rule using a controlled test condition or simulated metric if necessary. External email delivery is not required.

### Part D — Verification and Documentation (5 Marks)

1. Demonstrate the Prometheus target status.
2. Demonstrate all dashboard panels with collected data.
3. Show the configured alert rule and its evaluation status.
4. Submit the Prometheus configuration, Grafana dashboard JSON export, screenshots, and PromQL queries.

### Q2 Deliverables

- Spring Boot metrics endpoint evidence.
- Prometheus scrape configuration.
- Three PromQL queries and their output screenshots.
- Grafana dashboard JSON export.
- Dashboard screenshots showing the required panels.
- Alert rule configuration and screenshot.
- Short README explaining how to reproduce the monitoring setup.

**Expected Outcome:** The deployed Online Food Ordering application is monitored through Prometheus, visualized in Grafana, and protected by a latency alert rule.

### Q2 Marking Scheme

| Component | Marks |
|---|---:|
| Spring Boot Actuator and Prometheus metrics | 6 |
| Prometheus scrape configuration and target verification | 6 |
| Three PromQL queries and interpretation | 8 |
| Grafana data source and dashboard panels | 15 |
| Alert rule configuration and demonstration | 10 |
| Documentation and evidence | 5 |
| **Total** | **50** |

---

## Examiner Notes

1. Students may use `kube-prometheus-stack` or manually deployed Prometheus and Grafana.
2. Prometheus must be able to reach the Spring Boot metrics endpoint through a Kubernetes Service or another documented in-cluster target.
3. Micrometer metric names and labels may vary with application versions and configuration. Accept equivalent working PromQL queries when students document the metrics exposed by their application.
4. Pod readiness metrics may require kube-state-metrics. If it is not available in the examination cluster, assess the application metrics panels and allow students to document the missing cluster-level exporter.
5. HPA is not required in this Set B paper.
6. Use the cluster's default StorageClass for PVC provisioning where available. If dynamic provisioning is unavailable, assess the PVC manifest and documented storage limitation fairly.
7. Award marks for working, verifiable configurations rather than the mere presence of YAML files.

---

# Solution & Reproduction Documentation

## Repository & Image Details

- **GitHub Repository (Fork):** `https://github.com/Amit-Kumar019/SSED-ESE-Set-B`
- **Backend Docker Image:** `amitkumar2e/food-ordering-backend:1.0.0` (digest `sha256:bb613ca29503410fe151d37fd3719663336c6aebdad13186c61545d5832410e3`)
  - Docker Hub: `https://hub.docker.com/r/amitkumar2e/food-ordering-backend`
- **Frontend Docker Image:** `amitkumar2e/food-ordering-frontend:1.0.0` (digest `sha256:ed8362ea7d9ecb9116a0d5bb77b2628c34a65166ad3b9fe77ffdfc28bb5d0088`)
  - Docker Hub: `https://hub.docker.com/r/amitkumar2e/food-ordering-frontend`
- **Kubernetes Cluster:** Kind (`kind-ssed`, Kubernetes `v1.31.0`)

---

## Q1 Setup Instructions (Docker + Kubernetes)

### 1. Multi-Stage Docker Build & Push

- **Backend (`backend/Dockerfile`):** Multi-stage build using `maven:3.9.9-eclipse-temurin-17-alpine` to compile `food-api-1.0.0.jar`, and `eclipse-temurin:17-jre-alpine` running as non-root `appuser`.
- **Frontend (`frontend/Dockerfile`):** Multi-stage build using `node:20-alpine` (`ng build --configuration production`) and `nginx:1.27-alpine` serving `/app/dist/food-ui/browser` with `frontend/nginx.conf` proxying `/api/`, `/actuator/`, and `/health` to `http://backend:8080`.

```bash
# Build & tag images
docker build -t amitkumar2e/food-ordering-backend:1.0.0 -t amitkumar2e/food-ordering-backend:latest ./backend
docker build -t amitkumar2e/food-ordering-frontend:1.0.0 -t amitkumar2e/food-ordering-frontend:latest ./frontend

# Push to Docker Hub
docker push amitkumar2e/food-ordering-backend:1.0.0
docker push amitkumar2e/food-ordering-backend:latest
docker push amitkumar2e/food-ordering-frontend:1.0.0
docker push amitkumar2e/food-ordering-frontend:latest

# Optional local test via Docker Compose
docker compose up -d --build
```

### 2. Deploy to Kubernetes (`food-ordering` Namespace)

```bash
# Load images into kind if running locally
kind load docker-image amitkumar2e/food-ordering-backend:1.0.0 amitkumar2e/food-ordering-frontend:1.0.0 --name ssed

# Apply all manifests
kubectl apply -f k8s/
```

Manifest summary:
- `k8s/00-namespace.yaml` — Creates `food-ordering` Namespace.
- `k8s/01-configmap.yaml` — ConfigMap `food-config` (`DB_HOST=mysql.food-ordering.svc.cluster.local`, `DB_PORT=3306`, `DB_NAME=food`, `SERVER_PORT=8080`, `SPRING_DATASOURCE_URL`).
- `k8s/02-secret.yaml` — Secret `food-secret` (`MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`).
- `k8s/03-database-pvc.yaml` — PVC `mysql-pvc` (`1Gi`, `ReadWriteOnce`, dynamically bound via `standard` StorageClass).
- `k8s/04-database.yaml` — `mysql:8.0` Deployment + ClusterIP Service `mysql` (`3306`).
- `k8s/05-backend.yaml` — Spring Boot `backend` Deployment (CPU/memory requests & limits, `/health` liveness & readiness probes) + ClusterIP Service `backend` (`8080`).
- `k8s/06-frontend.yaml` — Angular + Nginx `frontend` Deployment (CPU/memory requests & limits) + NodePort Service `frontend` (`80:30088`).
- `k8s/07-ingress.yaml` — Ingress `food-ordering-ingress` (`food-ordering.local` routing `/api` -> `backend:8080` and `/` -> `frontend:80`). Note: `kind-ssed` does not have an Ingress controller installed, so the application is accessed via NodePort (`30088`) or `kubectl port-forward`.

### 3. Q1 Verification Commands

```bash
kubectl get pods,svc,pvc,ingress -n food-ordering
kubectl port-forward -n food-ordering svc/frontend 8088:80
kubectl port-forward -n food-ordering svc/backend 8080:8080
```

- **Frontend URL:** `http://localhost:8088` (or `http://<node-ip>:30088`)
- **Backend Health:** `curl http://localhost:8080/health` -> `{"status":"ok"}`
- **Menu API:** `curl http://localhost:8088/api/menu`
- **Demo Order API:**
  ```bash
  curl -X POST http://localhost:8088/api/orders -H "Content-Type: application/json" \
    -d '{"items":[{"id":1,"name":"Margherita Pizza","price":249}]}'
  ```
- **MySQL Persistence Check:**
  ```bash
  kubectl exec -n food-ordering deploy/mysql -- mysql -u food -pchange-me -D food -e "SELECT * FROM demo_orders;"
  ```

---

## Q2 Monitoring, Dashboarding & Alerting Setup

### 1. Deploy Prometheus, Grafana, and kube-state-metrics (`monitoring` Namespace)

```bash
kubectl apply -f k8s/monitoring/
```

- `prometheus/prometheus.yml` (and ConfigMap `prometheus-config` in `k8s/monitoring/02-prometheus.yaml`) scrapes `backend.food-ordering.svc.cluster.local:8080` at `/actuator/prometheus` and `kube-state-metrics.monitoring.svc.cluster.local:8080` at `/metrics`.
- `backend/src/main/resources/application.properties` enables `management.metrics.distribution.percentiles-histogram.http.server.requests=true` and `slo` buckets so Micrometer emits `http_server_requests_seconds_bucket`.
- Grafana datasource `Prometheus` (`uid: prometheus-ds`) is provisioned pointing to `http://prometheus.monitoring.svc.cluster.local:9090`.

```bash
kubectl port-forward -n monitoring svc/prometheus 9090:9090
kubectl port-forward -n monitoring svc/grafana 3000:3000
```

- **Prometheus URL:** `http://localhost:9090` (Targets: `http://localhost:9090/targets`, NodePort `30090`)
- **Grafana URL:** `http://localhost:3000` (Credentials: `admin` / `admin`, NodePort `30091`)

### 2. PromQL Queries & Interpretation

1. **HTTP Request Rate:**
   ```promql
   sum(rate(http_server_requests_seconds_count[5m]))
   ```
   Computes total HTTP requests per second across all endpoints, status codes, and backend pods over a 5-minute sliding window.

2. **95th Percentile HTTP Response Latency:**
   ```promql
   histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))
   ```
   Aggregates per-bucket request rates across labels while preserving the `le` bucket boundary, then interpolates the 95th percentile latency in seconds.

3. **HTTP 5xx Response Rate:**
   ```promql
   sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
   ```
   Filters HTTP requests returning `5xx` server errors and computes the per-second error rate over 5 minutes.

### 3. Grafana Dashboard & Alert Rule

- **Dashboard Export:** [`grafana/food-ordering-dashboard.json`](grafana/food-ordering-dashboard.json) (**Food Ordering Application Performance** — 4 panels: HTTP Request Rate Over Time, 95th Percentile HTTP Response Latency, HTTP 5xx Response Rate, Backend Pod Availability & Readiness).
- **Alert Rule Export:** [`grafana/alert-rule.json`](grafana/alert-rule.json)
  - **Rule Name:** `High P95 HTTP Response Latency (> 1s for 2m)`
  - **Evaluation Interval:** `30s` | **Pending Period (`for`):** `2m`
  - **Queries & Condition:**
    - `A`: `histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[2m])))`
    - `B`: `sum(rate(http_server_requests_seconds_count[2m]))`
    - `C` (Math): `$A > 1 && $B > 0.05` (`noDataState: OK`, `execErrState: OK`) — prevents false alerts during zero/low-traffic periods when `histogram_quantile` returns `NaN` or noisy single-request spikes.
  - **Controlled Latency Test:** Sustained `GET /api/menu?delayMs=1500` requests for ~175s transitioned the rule from `inactive` -> `pending` -> `firing` (`p95 = 1.766s`, `rate = 0.952 req/s`).

### 4. Evidence Screenshots

All verification screenshots are stored in [`screenshots/`](screenshots/):
- `01-frontend-order.png` — Campus Eats Angular UI with placed demo order
- `02-actuator-prometheus.png` — Spring Boot `/actuator/prometheus` endpoint
- `03-prometheus-targets.png` — Prometheus targets showing `food-ordering-spring` and `kube-state-metrics` `UP`
- `04-promql-query1-request-rate.png` — PromQL Query 1 graph
- `05-promql-query2-p95-latency.png` — PromQL Query 2 graph
- `06-promql-query3-5xx-rate.png` — PromQL Query 3 graph
- `07-grafana-dashboard.png` — Grafana **Food Ordering Application Performance** dashboard
- `08-grafana-alert-rule.png` — Grafana alert rule detail (`Firing`)
- `09-grafana-alert-list.png` — Grafana alert rules list (`Firing`)

