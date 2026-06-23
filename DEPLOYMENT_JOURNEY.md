# FTGO Microservices: Deployment Journey & Learning Log

This document serves as a complete record of the deployment session for the FTGO application. It tracks the progress from local build to AWS readiness.

---

## 1. Project Overview & Architecture
The FTGO application is a microservices-based food delivery system using:
- **Language:** Java 8 (Spring Boot)
- **Patterns:** Saga (for distributed transactions), CQRS (with DynamoDB), API Gateway.
- **Infastructure:** MySQL (RDS), Kafka (MSK), EKS (Kubernetes).

---

## 2. Completed Milestones

### ✅ Phase 1: Local Build & Verification
- **Command:** `./gradlew buildContracts`
  - *Purpose:* Generates communication schemas between services.
- **Command:** `./gradlew assemble`
  - *Status:* **SUCCESSFUL** (105 actionable tasks executed).
  - *Outcome:* JAR files generated in `build/libs` of each service.

---

## 3. Current Phase: AWS Container Readiness (ECR)

### Step 1: ECR Repository Strategy
Confirmed that each microservice requires its own dedicated repository in AWS ECR. 
**List of Repositories created:**
1. `ftgo-consumer-service`
2. `ftgo-order-service`
3. `ftgo-kitchen-service`
4. `ftgo-restaurant-service`
5. `ftgo-accounting-service`
6. `ftgo-order-history-service`
7. `ftgo-api-gateway`
8. `dynamodblocal-init`
9. `mysql`

### Step 2: AWS ECR Authentication
**Command:**
```powershell
aws ecr get-login-password --region [REGION] | docker login --username AWS --password-stdin [ACCOUNT_ID].dkr.ecr.[REGION].amazonaws.com
```

### Step 3: Automated Image Publishing
The script `publish-docker-images.sh` is configured to automate the **Build -> Tag -> Push** cycle.
**Configuration Change:**
Modified `DOCKER_REPO` in `publish-docker-images.sh` to point to the AWS ECR endpoint: `[ACCOUNT_ID].dkr.ecr.[REGION].amazonaws.com`.

---

## 4. Pending Steps (Roadmap)

### Phase 4: Cloud Infrastructure Setup (IN PROGRESS)
- [x] Create **Amazon RDS** (MySQL) in Default VPC.
- [ ] Create **Amazon MSK** (Kafka) Cluster.
- [x] Setup **Amazon DynamoDB** Table (`ftgo-order-history`).
- [ ] Provision **Amazon EKS** Cluster (`FTGO-Cluster`).


### Phase 5: Kubernetes Deployment
- [ ] Connect `kubectl` to EKS.
- [ ] Update Kubernetes Manifests (`.yml` files) with AWS Endpoints (RDS & MSK).
- [ ] Apply manifests: `kubectl apply -f ...`.

---

## 5. Key Learning Notes
- **Java Version:** Strictly **Java 8**. Higher versions will break the Swagger code generation.
- **ECR Structure:** 1 Repository per Microservice is standard practice for isolation.
- **Contract Testing:** Always run `buildContracts` before `assemble` to ensure inter-service compatibility.

---
*Last Updated: Thursday, June 4, 2026 - Image Push Completed*
