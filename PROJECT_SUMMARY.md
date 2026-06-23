# FTGO Microservices: Master Learning & Deployment Guide

This document is the authoritative reference for the FTGO (Food To Go) project. It covers the architectural theory, local setup, and a complete AWS production-grade deployment strategy.

---

## 1. Architectural Patterns (The "Why")

This project is a living laboratory for modern microservices patterns:

- **Database per Service:** Each service owns its data (MySQL schemas). This ensures loose coupling—one service's DB change doesn't break others.
- **Saga Pattern (Orchestration):** Managed by the `Order Service`. It coordinates local transactions across multiple services (Kitchen, Accounting, etc.) to ensure data consistency without using heavy distributed locks.
- **Transactional Outbox Pattern:** Implemented via the `CDC Service`. It ensures that database updates and message publishing to Kafka happen atomically. If the DB update fails, no message is sent.
- **CQRS (Command Query Responsibility Segregation):** The `Order History Service` subscribes to events from other services and maintains a "read-only view" in **DynamoDB** optimized for fast customer queries.
- **API Gateway Pattern:** Uses both a traditional REST Gateway and a **GraphQL Gateway** to aggregate data from multiple services into a single client request.

---

## 2. Project Decomposition (The "What")

### Core Microservices (Java/Spring Boot)

1.  **Order Service:** The heart of the system. Manages orders and Sagas.
2.  **Consumer Service:** Customer profiles and credit verification.
3.  **Kitchen Service:** Restaurant order management and ticket state.
4.  **Accounting Service:** Payment processing and billing.
5.  **Restaurant Service:** Menu management and restaurant metadata.
6.  **Delivery Service:** Courier tracking and logistics.
7.  **Order History Service:** Consolidated view (NoSQL/DynamoDB).

### Supporting Infrastructure

- **Apache Kafka (MSK):** The backbone for event-driven communication.
- **CDC (Change Data Capture) Service:** Links MySQL binlogs to Kafka.
- **Zipkin:** (Optional) Distributed tracing to visualize request flow.
- **CloudWatch:** Core monitoring for scaling and logs.

---

## 3. Local Development (For Learning)

- **Hardware Required:** 16GB RAM minimum.
- **Disk Warning:** Ensure at least 20GB free on your Docker storage drive.
- **Steps:**
  1.  `./gradlew clean assemble` (Builds all JAR files).
  2.  `docker-compose up -d mysql kafka zookeeper cdc-service` (Start infra).
  3.  `./initialize-dynamodb.sh` (Setup local DynamoDB tables).
  4.  `docker-compose up -d` (Start all services).
  5.  **Explore:** `http://localhost:8082/swagger-ui.html` (Order Service API).

---

## 4. Final AWS Architecture (The "Goal")

### Networking (VPC Structure)

- **Public Subnets:** Hosting the **Application Load Balancer (ALB)**.
- **Private Subnets:** Hosting the **EKS Nodes**, **RDS (MySQL)**, and **MSK (Kafka)**.
- **NAT Gateway:** Allows EKS pods to download updates while remaining invisible to the public internet.

### Compute (Amazon EKS)

- **Cluster:** `FTGO-Cluster` (Control Plane).
- **Node Group:** `t3.medium` instances (Min 2, Max 5).
- **HPA:** Monitors CPU/RAM and scales Pods independently (e.g., scaling Order Svc while Kitchen Svc stays small).

---

## 5. Step-by-Step AWS Deployment Guide

### Step 1: Networking (VPC)

1.  Go to **VPC Dashboard** -> **Create VPC**.
2.  Select **"VPC and more"**. Name: `FTGO-VPC`.
3.  AZs: 2 | Public Subnets: 2 | Private Subnets: 2 | NAT Gateway: 1 per AZ.

### Step 2: Database (RDS MySQL)

1.  **RDS Console** -> **Create Database**.
2.  Engine: **MySQL** | Template: **Free Tier**.
3.  Identifier: `ftgo-database` | User: `admin`.
4.  Connectivity: Select `FTGO-VPC`, Private Subnet, No Public Access.
5.  **Security Group:** Create `ftgo-db-sg` (Allow port 3306 from the VPC CIDR).

### Step 3: Container Registry (Amazon ECR)
Before deploying to EKS, you must upload your images to AWS.
1.  **ECR Console** -> **Create repository**.
2.  Create one **Private** repository for each service (e.g., `ftgo-order-service`, `ftgo-consumer-service`).
3.  Click **"View push commands"** in the ECR console for each repo to get the commands to Login, Build, Tag, and Push your local images to AWS.

### Step 4: Kubernetes (EKS)
**Important Note:** The author's YAML files use `extensions/v1beta1`. You **MUST** update them to `apps/v1` to work on modern EKS clusters.

1.  **IAM Role 1:** `EKS-Cluster-Role` (Permissions: `AmazonEKSClusterPolicy`).
2.  **IAM Role 2:** `EKS-Node-Role` (Permissions: `AmazonEKSWorkerNodePolicy`, `AmazonEKS_CNI_Policy`, `AmazonEC2ContainerRegistryReadOnly`).
3.  **Create Cluster:** Use `EKS-Cluster-Role` and `FTGO-VPC`.
4.  **Add Node Group:** Use `EKS-Node-Role`, Type `t3.medium`, Scaling 2-5.
5.  **Deploy CDC Service:** This is the "glue" that connects MySQL to Kafka. It must be deployed in EKS and requires Zookeeper for leadership election.

### Step 5: Messaging & Coordination
1.  **Amazon MSK (Kafka):** Quick Create, Provisioned, `kafka.t3.small`.
2.  **Zookeeper:** If your MSK version doesn't provide a public Zookeeper endpoint for locking, deploy a small Zookeeper Pod in EKS for the CDC Service.

### Step 6: Order History (DynamoDB)

1.  **DynamoDB Console** -> **Create Table**.
2.  Table Name: `ftgo-order-history` | Partition Key: `orderId` (String).

---

## 6. Critical Deployment "Cables" (ENV Vars)

When writing your Kubernetes YAML manifests, use these values:

| Variable                  | Value Source                                        |
| :------------------------ | :-------------------------------------------------- |
| `SPRING_DATASOURCE_URL`   | `jdbc:mysql://[RDS_ENDPOINT]:3306/[SCHEMA_NAME]`    |
| `KAFKA_BOOTSTRAP_SERVERS` | MSK Bootstrap Server String                         |
| `AWS_REGION`              | e.g., `ap-southeast-1` or `us-east-1`               |
| `ORDER_SERVICE_URL`       | `http://ftgo-order-service:8080` (Internal K8s DNS) |

---

## 7. Scaling & Verification (How to Learn)

1.  **Set HPA:** `kubectl autoscale deployment ftgo-order-service --cpu-percent=70 --min=1 --max=5`.
2.  **Run Load Test:** Use JMeter to send 100+ requests/second to the ALB DNS name.
3.  **Watch CloudWatch:** Look for the **CPUUtilization** metric for the Order Service.
4.  **Verify Pod Count:** Run `kubectl get pods -l app=ftgo-order-service -w` and watch new pods spin up.

---

## 8. Troubleshooting & Expert Tips
- **Java Version:** This project **REQUIRES Java 8**. Do not use Java 17, 21, or 22.
- **Gradle Configuration:** If you have multiple Java versions, set `org.gradle.java.home` in `gradle.properties`.
- **Folder Path Spaces:** **CRITICAL!** Do not use spaces in your project folder path (e.g., use `D:/ftgo-app` instead of `D:/Ujian Cloud/ftgo-app`). Spaces will cause "invalid URI syntax" errors during build.
- **Costs:** EKS and MSK are NOT free. Remember to delete the cluster and MSK when finished to avoid bills. RDS has a Free Tier.
- **Region Consistency:** Ensure VPC, RDS, MSK, and EKS are all in the **SAME REGION**.
---

## 9. Utility Scripts Cheat Sheet
The project includes several helper scripts to simplify operations:

| Script Name | Purpose |
| :--- | :--- |
| `set-env.sh` | Configures `DOCKER_HOST_IP`. Run this if services can't find the DB. |
| `publish-docker-images.sh` | Batch uploads all images. **Modify `DOCKER_REPO` for AWS ECR usage.** |
| `initialize-dynamodb.sh` | Creates the required tables in DynamoDB (Local or AWS). |
| `show-swagger-ui-urls.sh` | Displays all accessible API documentation links. |
| `build-and-test-all.sh` | The full pipeline: Build -> Infra Up -> Integration Tests -> E2E Tests. |
| `mysql-cli.sh` | Quick access to the MySQL container for manual queries. |

**Final Tip:** Always run `./gradlew buildContracts` before a full build to ensure all service communication schemas are up to date.

Arsitektur by mermaid
graph TB
subgraph Traffic_Source [External]
JMeter[JMeter Load Test]
User[Real User]
end

    subgraph AWS_Cloud [AWS Cloud - VPC]
        subgraph Networking [Public Subnet]
            ALB[Application Load Balancer]
        end

        subgraph EKS_Cluster [Amazon EKS - Microservices Fleet]
            direction TB
            Gateway[API Gateway]

            subgraph Independent_Services [Independent Scaling Pods]
                OrderSvc[Order Service]
                KitchenSvc[Kitchen Service]
                ConsumerSvc[Consumer Service]
                AccountSvc[Accounting Service]
                HistorySvc[Order History Service]
                DeliverySvc[Delivery Service]
                RestoSvc[Restaurant Service]
            end

            subgraph Scaling_Logic [Auto-Scaling Engine]
                HPA[Horizontal Pod Autoscaler]
            end
        end

        subgraph Data_Messaging [Private Subnet - State & Events]
            MSK[Amazon MSK - Kafka]
            RDS[(Amazon RDS - MySQL)]
            DDB[(Amazon DynamoDB)]
        end

        subgraph Observability [Monitoring]
            CW[CloudWatch - Metrics & Logs]
        end
    end

    %% Traffic Flow
    JMeter & User --> ALB
    ALB --> Gateway
    Gateway --> OrderSvc & HistorySvc & ConsumerSvc

    %% Communication & Persistence
    OrderSvc & KitchenSvc & AccountSvc --> MSK
    OrderSvc & KitchenSvc & ConsumerSvc & RestoSvc & AccountSvc & DeliverySvc --> RDS
    HistorySvc --> DDB

    %% Monitoring & Scaling Action
    Independent_Services -.->|Send Metrics| CW
    CW -.->|Trigger Scale| HPA
    HPA -.->|Individually Scales| OrderSvc
    HPA -.->|Individually Scales| KitchenSvc
