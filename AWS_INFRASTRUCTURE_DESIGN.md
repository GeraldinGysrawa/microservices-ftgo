# AWS Infrastructure Design - FTGO Application

This document outlines the proposed AWS architecture for deploying the FTGO microservices application, specifically designed for high availability, auto-scaling, and load testing verification.

## Architecture Overview
The system uses Amazon EKS for container orchestration, with automated scaling at both the Pod (HPA) and Node (Cluster Autoscaler) levels. Monitoring is integrated via CloudWatch and X-Ray to visualize scaling events during load tests (e.g., using JMeter).

## Infrastructure Diagram (Mermaid)

```mermaid
graph TB
    subgraph Pengujian_Luar [Traffic Source]
        JMeter[JMeter Load Test Client]
    end

    subgraph AWS_Cloud [AWS Cloud]
        subgraph Networking [Networking & Edge]
            APIGW[Amazon API Gateway]
            ALB[Application Load Balancer]
        end

        subgraph EKS_Cluster [Amazon EKS - Kubernetes Cluster]
            direction TB
            
            subgraph Microservices_Fleet [Microservices Pods]
                OrderSvc[Order Service Pods]
                KitchenSvc[Kitchen Service Pods]
                ConsumerSvc[Consumer Service Pods]
                GatewaySvc[API Gateway Service Pods]
            end

            subgraph Scaling_Engine [Scaling Mechanisms]
                HPA[Horizontal Pod Autoscaler]
                CA[Cluster Autoscaler / Karpenter]
            end
        end

        subgraph Messaging_Layer [Event Streaming]
            Kafka[Amazon MSK - Kafka]
        end

        subgraph Storage_Layer [Data Persistence]
            RDS[(Amazon RDS - MySQL)]
            DDB[(Amazon DynamoDB)]
        end

        subgraph Observability_Layer [Monitoring & Visibility]
            CW[CloudWatch Container Insights]
            XRay[AWS X-Ray - Tracing]
            Grafana[Managed Grafana - Dashboard]
        end

        subgraph Serverless [Serverless Components]
            Lambda[AWS Lambda - Restaurant Service]
        end
    end

    %% Flow Trafik
    JMeter --> APIGW
    APIGW --> ALB
    ALB --> GatewaySvc
    GatewaySvc --> OrderSvc
    GatewaySvc --> KitchenSvc
    
    %% Flow Data & Event
    OrderSvc --> Kafka
    OrderSvc --> RDS
    OrderSvc --> DDB
    KitchenSvc --> Kafka
    KitchenSvc --> Lambda

    %% Monitoring & Scaling Connections
    OrderSvc -.-> CW
    HPA -.->|Scale Out/In| OrderSvc
    CA -.->|Provision Node| EKS_Cluster
    CW -.->|Metrics| HPA
    OrderSvc -.-> XRay
    CW --> Grafana
```

## Key Components for Load Testing
1. **Amazon EKS & HPA**: Handles horizontal scaling of service instances based on CPU/RAM metrics.
2. **Application Load Balancer (ALB)**: Distributes JMeter traffic across healthy service pods.
3. **CloudWatch Container Insights**: Provides real-time graphs of "Running Pod Count" to verify scaling.
4. **AWS X-Ray**: Enables distributed tracing to identify bottlenecks during high load.
5. **Amazon MSK (Kafka)**: Ensures asynchronous communication remains stable under stress.

## Future Action Items
- Critique and refine the scaling thresholds in HPA.
- Define specific JMeter test scenarios for each service.
- Prepare Kubernetes YAML manifests for the infrastructure.
