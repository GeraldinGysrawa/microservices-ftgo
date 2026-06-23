# FTGO AWS Architecture - Final Design

## Architecture Diagram (Simplified for Learning)

```mermaid
graph TB
    subgraph Traffic_Source [External]
        JMeter[JMeter Load Test]
        User[Real User]
    end

    subgraph AWS_Services [AWS Management]
        ECR[(Amazon ECR - Private Registry)]
    end

    subgraph AWS_Cloud [AWS Cloud - VPC]
        subgraph Networking [Public Subnet]
            ALB[Application Load Balancer]
        end

        subgraph EKS_Cluster [Amazon EKS - Microservices Fleet]
            direction TB
            Gateway[API Gateway]
            CDC[CDC Service - Outbox Pattern]
            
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

    %% Image Flow
    ECR -.->|Pull Images| EKS_Cluster

    %% Traffic Flow
    JMeter & User --> ALB
    ALB --> Gateway
    Gateway --> OrderSvc & HistorySvc & ConsumerSvc
    
    %% Communication & Persistence
    OrderSvc & KitchenSvc & AccountSvc & ConsumerSvc & RestoSvc & DeliverySvc --> RDS
    RDS -.->|Binlog| CDC
    CDC -.->|Events| MSK
    MSK -.-> HistorySvc
    HistorySvc --> DDB

    %% Monitoring & Scaling Action
    Independent_Services -.->|Send Metrics| CW
    CW -.->|Trigger Scale| HPA
    HPA -.->|Individually Scales| OrderSvc
```

## Service Inventory & Scaling Logic
Each service runs in its own **Kubernetes Deployment**, allowing you to observe:
1.  **Selective Scaling:** During a "Flash Sale", you will see `Order Service` pods increase from 1 to 5, while `Consumer Service` stays at 1.
2.  **CloudWatch Visibility:** You can open the CloudWatch Dashboard to see real-time graphs of "CPU Utilization" and "Active Pod Count".
3.  **CDC Logic:** Observe how changes in `RDS MySQL` are captured by the `CDC Service` and sent to `MSK Kafka`.

## The "Cables" (Environment Variables & IAM)
To make this work, you will configure these "cables" in your EKS manifests:

| Source | Variable Name | Purpose |
| :--- | :--- | :--- |
| **Amazon ECR** | `IMAGE_URL` | `202077790155.dkr.ecr.ap-southeast-1.amazonaws.com/[SERVICE_NAME]:latest` |
| **RDS MySQL** | `SPRING_DATASOURCE_URL` | JDBC Endpoint of your RDS instance |
| **RDS MySQL** | `SPRING_DATASOURCE_USER` | Admin username for MySQL |
| **RDS MySQL** | `SPRING_DATASOURCE_PASSWORD`| Admin password for MySQL |
| **Amazon MSK** | `KAFKA_BOOTSTRAP_SERVERS` | The list of Kafka broker endpoints |
| **IAM Role** | `AmazonEC2ContainerRegistryReadOnly` | Permission for EKS to pull images from ECR |
| **CloudWatch** | `IAM Role Policy` | Permission for Pods to send logs to CloudWatch |

## Key Learning Outcomes
*   **Scale Up/Down:** Watch pods appear and disappear based on CPU metrics in CloudWatch.
*   **Microservices Orchestration:** See how the API Gateway routes requests to different internal services.
*   **Event-Driven Architecture:** Observe how messages flow through MSK (Kafka) (captured via CDC) to keep services in sync.
*   **Managed Services:** Learn the benefit of using RDS, MSK, and ECR instead of managing infrastructure manually.
