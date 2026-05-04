# Microservices Application — Setup Guide

## Architecture

```
[Browser]
   │
   ▼
[Nginx : 80]  ← Frontend + API Gateway
   │
   ├──▶ auth-service    :8081  (PostgreSQL: authdb)
   ├──▶ product-service :8082  (PostgreSQL: productdb)
   ├──▶ order-service   :8083  (PostgreSQL: orderdb)
   └──▶ user-service    :8084  (PostgreSQL: userdb)

[Prometheus :9090] ← scrapes /actuator/prometheus from each service
[Grafana    :3000] ← visualises Prometheus metrics
```

## Tech Stack

| Layer          | Technology              |
|----------------|-------------------------|
| Backend        | Java 17 + Spring Boot 3 |
| Frontend       | HTML/JS served by Nginx |
| Database       | PostgreSQL 15           |
| Containerisation | Docker + Docker Compose |
| Monitoring     | Prometheus + Grafana    |
| IaC            | Terraform (AWS EC2)     |

---

## Local Deployment (Docker Compose)

### Prerequisites
- Docker Desktop or Docker Engine + Compose v2
- At least 4 GB RAM available

### Steps

```bash
# 1. Clone / download the project
cd microservices-app

# 2. Build and start all services
docker compose up --build -d

# 3. Verify all containers are running
docker compose ps
```

### Service URLs (local)

| Service     | URL                          |
|-------------|------------------------------|
| Frontend    | http://localhost             |
| Auth API    | http://localhost:8081/api/auth/health |
| Product API | http://localhost:8082/api/products/health |
| Order API   | http://localhost:8083/api/orders/health |
| User API    | http://localhost:8084/api/users/health |
| Prometheus  | http://localhost:9090        |
| Grafana     | http://localhost:3000 (admin/admin) |

### Stop everything
```bash
docker compose down
# Remove volumes too:
docker compose down -v
```

---

## Cloud Deployment (Terraform + AWS)

### Prerequisites
- AWS account with programmatic access
- AWS CLI configured (`aws configure`)
- Terraform >= 1.0 installed
- SSH key pair (`~/.ssh/id_rsa` and `~/.ssh/id_rsa.pub`)

### Steps

```bash
cd terraform

# 1. Initialise providers
terraform init

# 2. Preview changes
terraform plan

# 3. Apply (creates EC2 + Security Group + Elastic IP)
terraform apply

# 4. Get the public IP
terraform output public_ip

# 5. SSH into the server
terraform output -raw ssh_command | bash

# 6. On the server — deploy the app
git clone <your-repo> /opt/app
cd /opt/app
docker compose up -d

# 7. Destroy infrastructure when done
terraform destroy
```

---

## API Reference

### Auth Service (:8081)

| Method | Endpoint              | Body / Params                          |
|--------|-----------------------|----------------------------------------|
| POST   | /api/auth/register    | `{username, email, password}`          |
| POST   | /api/auth/login       | `{username, password}`                 |
| GET    | /api/auth/validate    | Header: `Authorization: Bearer <token>` |
| GET    | /api/auth/health      | —                                      |

### Product Service (:8082)

| Method | Endpoint           | Body / Params                                   |
|--------|--------------------|-------------------------------------------------|
| GET    | /api/products      | Optional `?search=keyword`                      |
| GET    | /api/products/{id} | —                                               |
| POST   | /api/products      | `{name, description, price, stock, category}`   |
| PUT    | /api/products/{id} | `{name, description, price, stock, category}`   |
| DELETE | /api/products/{id} | —                                               |

### Order Service (:8083)

| Method | Endpoint              | Body / Params                          |
|--------|-----------------------|----------------------------------------|
| GET    | /api/orders           | Optional `?userId=1`                   |
| GET    | /api/orders/{id}      | —                                      |
| POST   | /api/orders           | `{userId, productId, quantity, totalPrice}` |
| PATCH  | /api/orders/{id}/status | `{status: "CONFIRMED"}`              |
| DELETE | /api/orders/{id}      | —                                      |

### User Service (:8084)

| Method | Endpoint        | Body / Params                                     |
|--------|-----------------|---------------------------------------------------|
| GET    | /api/users      | —                                                 |
| GET    | /api/users/{id} | —                                                 |
| POST   | /api/users      | `{userId, username, email, fullName, phone, address}` |
| PUT    | /api/users/{id} | `{fullName, email, phone, address}`               |

---

## Incident Simulation (Assignment 4)

To simulate the Order Service DB failure:

```bash
# 1. Break order-service by pointing it to wrong DB host
docker compose stop order-service
DB_HOST=wrong-host docker compose run -d --name order-service-broken order-service

# 2. Observe in Prometheus / Grafana — service goes DOWN
# 3. Check logs
docker logs order-service-broken

# 4. Fix — restore correct configuration
docker compose up -d order-service

# 5. Verify recovery
curl http://localhost:8083/api/orders/health
```

---

## Monitoring

### Grafana Setup
1. Open http://localhost:3000 → login with `admin / admin`
2. Go to **Dashboards → Import**
3. Import dashboard ID **4701** (JVM Micrometer) or **12900** (Spring Boot)
4. Select **Prometheus** as the data source

### Key Metrics to Watch
- `up{job="order-service"}` — service availability (0 = down)
- `jvm_memory_used_bytes` — JVM heap usage
- `http_server_requests_seconds_count` — request count per endpoint
- `process_cpu_usage` — CPU utilisation
