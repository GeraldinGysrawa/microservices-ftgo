# AWS EKS & RDS Database Provisioning, Cleanup, & Initialization Logs

Dokumen ini mencatat seluruh perintah (commands) yang digunakan untuk membuat (provisioning) dan menghapus (cleanup) infrastruktur EKS, mengonfigurasi Kubernetes pod/storage, serta menginisialisasi skema database RDS MySQL.

---

## 1. Penyediaan (Provisioning) EKS Cluster & Node Group

### A. Membuat IAM Role untuk EKS Cluster & Node Group
Sebelum membuat EKS Cluster, IAM Role harus dipersiapkan (dapat dibuat via AWS Console atau AWS CLI):
1. **EKS Cluster Role:** Role dengan policy `AmazonEKSClusterPolicy`.
2. **EKS Node Group Role:** Role dengan policy `AmazonEKSWorkerNodePolicy`, `AmazonEKS_CNI_Policy`, dan `AmazonEC2ContainerRegistryReadOnly`.

### B. Membuat EKS Cluster
Dapat menggunakan `eksctl` (direkomendasikan) atau `aws eks` CLI:
```bash
# Menggunakan eksctl (Sangat Praktis - otomatis membuat VPC, Subnet, dan Node Group jika dikonfigurasi)
eksctl create cluster \
  --name FTGO-Cluster \
  --region ap-southeast-1 \
  --nodegroup-name FTGO-Node-Group \
  --node-type t3.medium \
  --nodes 2 \
  --nodes-min 2 \
  --nodes-max 5 \
  --managed

# ATAU menggunakan AWS CLI (Cluster Only - pastikan VPC & Subnet ID sudah ada)
aws eks create-cluster \
  --name FTGO-Cluster \
  --role-arn arn:aws:iam::<ACCOUNT_ID>:role/EKS-Cluster-Role \
  --resources-vpc-config subnetIds=<SUBNET_ID_1>,<SUBNET_ID_2>,securityGroupIds=<SECURITY_GROUP_ID> \
  --region ap-southeast-1
```

### C. Membuat EKS Node Group (Jika dibuat terpisah melalui AWS CLI)
```bash
aws eks create-nodegroup \
  --cluster-name FTGO-Cluster \
  --nodegroup-name FTGO-Node-Group \
  --node-role arn:aws:iam::<ACCOUNT_ID>:role/EKS-Node-Role \
  --subnets <SUBNET_ID_1> <SUBNET_ID_2> \
  --instance-types t3.medium \
  --scaling-config minSize=2,maxSize=5,desiredSize=2 \
  --region ap-southeast-1
```

### D. Menghubungkan Terminal (Kubeconfig)
Untuk mengarahkan `kubectl` lokal agar mengontrol cluster EKS yang baru dibuat:
```bash
aws eks update-kubeconfig --name FTGO-Cluster --region ap-southeast-1
```

### E. Instalasi Driver Storage (EBS CSI Driver)
EKS memerlukan driver CSI agar dapat membuat AWS EBS Volume secara dinamis untuk Pod Kubernetes (seperti Kafka, MySQL, Zookeeper):
```bash
# Menginstal EBS CSI Driver sebagai Add-on EKS
aws eks create-addon --cluster-name FTGO-Cluster --addon-name aws-ebs-csi-driver --region ap-southeast-1
```

### F. Mengonfigurasi Storage Class Default (gp3)
Menerapkan manifes StorageClass agar volume provision menggunakan tipe `gp3` yang lebih efisien dan murah dibanding `gp2`:
```bash
# Menerapkan manifes StorageClass gp3 (scratch/gp3-sc.yml)
kubectl apply -f scratch/gp3-sc.yml
```

### G. Memasang Metrics Server
Diperlukan oleh Horizontal Pod Autoscaler (HPA) untuk memantau penggunaan resource CPU/Memory pod sebelum melakukan scaling:
```bash
kubectl apply -f https://github.com/kubernetes-sigs/metrics-server/releases/latest/download/components.yaml
```

---

## 2. Pemasangan Pod & Deployment Aplikasi (EKS Deploy)

### A. Membuat Secret untuk Database MySQL
```bash
kubectl create secret generic ftgo-db-secret \
  --from-literal=username=admin \
  --from-literal=password=geraldinganteng
```

### B. Men-deploy Stateful Services (MySQL, Zookeeper, Kafka, DynamoDB Local)
Jika menjalankan Kafka dan database pendukung di dalam EKS pod menggunakan StatefulSets:
```bash
kubectl apply -f deployment/kubernetes/stateful-services/
```
*Catatan:* Tunggu sampai seluruh stateful pod berstatus `Running` dan `Ready`.

### C. Men-deploy CDC Service (Change Data Capture)
```bash
kubectl apply -f deployment/kubernetes/cdc-service/ftgo-cdc-service.yml
```

### D. Men-deploy Semua Microservices FTGO
Men-deploy seluruh service Spring Boot ke dalam cluster:
```bash
kubectl apply -f ftgo-accounting-service/src/deployment/kubernetes/ftgo-accounting-service.yml \
  -f ftgo-api-gateway/src/deployment/kubernetes/ftgo-api-gateway.yml \
  -f ftgo-consumer-service/src/deployment/kubernetes/ftgo-consumer-service.yml \
  -f ftgo-kitchen-service/src/deployment/kubernetes/ftgo-kitchen-service.yml \
  -f ftgo-order-history-service/src/deployment/kubernetes/ftgo-order-history-service.yml \
  -f ftgo-order-service/src/deployment/kubernetes/ftgo-order-service.yml \
  -f ftgo-restaurant-service/src/deployment/kubernetes/ftgo-restaurant-service.yml
```

### E. Memantau Status Pods
```bash
kubectl get pods -w
```

---

## 3. Pembersihan Infrastruktur (EKS, EC2, & Load Balancer)

### A. Menghapus Resource Kubernetes
Untuk memastikan AWS Load Balancer yang dibuat otomatis oleh Kubernetes terhapus dengan bersih sebelum cluster dimusnahkan:
```bash
# Menghapus seluruh deployment, service, configmap, dan secret berdasarkan manifes
kubectl delete -f deployment/kubernetes/cdc-service/ftgo-cdc-service.yml,deployment/kubernetes/stateful-services/,ftgo-accounting-service/src/deployment/kubernetes/ftgo-accounting-service.yml,ftgo-api-gateway/src/deployment/kubernetes/ftgo-api-gateway.yml,ftgo-consumer-service/src/deployment/kubernetes/ftgo-consumer-service.yml,ftgo-kitchen-service/src/deployment/kubernetes/ftgo-kitchen-service.yml,ftgo-order-history-service/src/deployment/kubernetes/ftgo-order-history-service.yml,ftgo-order-service/src/deployment/kubernetes/ftgo-order-service.yml,ftgo-restaurant-service/src/deployment/kubernetes/ftgo-restaurant-service.yml

# Menghapus PVC (EBS Volume) agar tidak meninggalkan sisa storage yang memakan biaya
kubectl delete pvc --all -n default
```

### B. Menghapus EKS Node Group (EC2 Nodes)
```bash
aws eks delete-nodegroup --cluster-name FTGO-Cluster --nodegroup-name FTGO-Node-Group --region ap-southeast-1
```
*Hasil:* Node group dinonaktifkan, memicu shutdown otomatis pada 2 instance EC2 (`t3.medium`). Kedua instance berhasil berstatus `terminated`.

### C. Menghapus EKS Cluster
```bash
aws eks delete-cluster --name FTGO-Cluster --region ap-southeast-1
```
*Hasil:* Cluster `FTGO-Cluster` terhapus sepenuhnya secara permanen (`ResourceNotFoundException` terverifikasi).

---

## 4. Inisialisasi Skema Database RDS MySQL

Sebelum men-deploy ulang aplikasi ke EKS, database MySQL di RDS harus dikonfigurasi dengan skema per service untuk Eventuate Saga/Event Store.

### A. Membuat Database Baru di RDS MySQL
```bash
mysql -h ftgo-database.c9awigsy2uq5.ap-southeast-1.rds.amazonaws.com -u admin -pgeraldinganteng -e "CREATE DATABASE IF NOT EXISTS eventuate; CREATE DATABASE IF NOT EXISTS ftgo_order_service; CREATE DATABASE IF NOT EXISTS ftgo_consumer_service; CREATE DATABASE IF NOT EXISTS ftgo_kitchen_service; CREATE DATABASE IF NOT EXISTS ftgo_restaurant_service; CREATE DATABASE IF NOT EXISTS ftgo_accounting_service; CREATE DATABASE IF NOT EXISTS ftgo_delivery_service; CREATE DATABASE IF NOT EXISTS ftgoorderhistoryservice;"
```
*Hasil:*
```
Database
eventuate
ftgo
ftgo_accounting_service
ftgo_consumer_service
ftgo_delivery_service
ftgo_kitchen_service
ftgo_order_service
ftgo_restaurant_service
ftgoorderhistoryservice
```

### B. Mengunduh & Memproses SQL Template Eventuate
Mengunduh template SQL Eventuate resmi dari repository GitHub:
- `1.initialize-database.sql` (Event store tables)
- `2.initialize-database.sql` (Message store tables)
- `tram-saga-schema.sql` (Saga orchestration tables)

Menjalankan script PowerShell `process.ps1` untuk menggabungkan file dan menghapus referensi database `eventuate` agar tabel-tabelnya bisa di-import secara fleksibel ke database masing-masing service:
```powershell
$c1 = Get-Content -Path scratch\1.sql -Raw
$c2 = Get-Content -Path scratch\2.sql -Raw
$c3 = Get-Content -Path scratch\3.sql -Raw
$combined = $c1 + "`n" + $c2 + "`n" + $c3
$combined = $combined -replace 'eventuate\.offset_store', 'offset_store'
$lines = $combined -split "`r?`n"
$filteredLines = $lines | Where-Object { $_ -notmatch 'eventuate' }
$filteredLines | Out-File -FilePath scratch\processed_template.sql -Encoding utf8
```

### C. Mengimport Skema ke RDS MySQL
Menjalankan script `import.ps1` menggunakan mode `source` SQL client:
```powershell
$rds = "ftgo-database.c9awigsy2uq5.ap-southeast-1.rds.amazonaws.com"
$user = "admin"
$pass = "geraldinganteng"

# Import tabel utama ke skema 'eventuate'
mysql -h $rds -u $user "-p$pass" -e "source D:\CloudComputing\Microservices\ftgo-application\scratch\1.sql"
mysql -h $rds -u $user "-p$pass" -e "source D:\CloudComputing\Microservices\ftgo-application\scratch\2.sql"

# Import tabel event-store ke masing-masing database microservice
$services = @(
    "ftgo_order_service",
    "ftgo_consumer_service",
    "ftgo_kitchen_service",
    "ftgo_restaurant_service",
    "ftgo_accounting_service",
    "ftgo_delivery_service",
    "ftgoorderhistoryservice"
)
foreach ($svc in $services) {
    mysql -h $rds -u $user "-p$pass" -D $svc -e "source D:\CloudComputing\Microservices\ftgo-application\scratch\processed_template.sql"
}
```
*Hasil:* Semua tabel Event store (`events`, `entities`, `snapshots`, `message`, `received_messages`, `offset_store`, `saga_instance`, dll.) telah terbuat dengan sempurna di seluruh database target.

---

## 5. Isolasi Database per Service & Limitasi Connection Pool

Untuk mematuhi prinsip *Database per Service* dan mencegah habisnya slot koneksi (deadlock rolling update) pada database RDS MySQL `db.t3.micro`:
1. Mengubah `SPRING_DATASOURCE_URL` pada setiap manifes deployment Kubernetes (`ftgo-consumer-service.yml`, `ftgo-restaurant-service.yml`, dll.) agar mengarah ke database masing-masing (misal: `/ftgo_restaurant_service` bukan `/ftgo`).
2. Menambahkan environment variable `EVENTUATE_DATABASE_SCHEMA` untuk menyamakan skema Eventuate.
3. Menambahkan batas maksimum connection pool Hikari agar tidak melebihi kapasitas database:
   ```yaml
   - name: SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE
     value: "3"
   ```
4. Melakukan restart paksa/pembersihan koneksi lama:
   ```bash
   kubectl scale deployment --all --replicas=0
   # Tunggu pod terminasi dan koneksi tertutup
   kubectl apply -f [deployment_files...]
   kubectl scale deployment ftgo-api-gateway ftgo-cdc-service --replicas=1
   ```

---

## 6. Aktivasi Binary Log Format ROW pada RDS MySQL

Untuk membuat CDC Service mampu menangkap event insert pada tabel outbox `message` (yang sebelumnya dilewati karena format binary log bawaan RDS adalah `MIXED`):
1. Membuat Parameter Group RDS baru:
   ```bash
   aws rds create-db-parameter-group --db-parameter-group-name ftgo-mysql80 --db-parameter-group-family mysql8.0 --description "FTGO MySQL 8.0 Parameter Group" --region ap-southeast-1
   ```
2. Mengubah parameter `binlog_format` menjadi `ROW`:
   ```bash
   aws rds modify-db-parameter-group --db-parameter-group-name ftgo-mysql80 --parameters "ParameterName=binlog_format,ParameterValue=ROW,ApplyMethod=pending-reboot" --region ap-southeast-1
   ```
3. Mengasosiasikan Parameter Group baru ke database:
   ```bash
   aws rds modify-db-instance --db-instance-identifier ftgo-database --db-parameter-group-name ftgo-mysql80 --apply-immediately --region ap-southeast-1
   ```
4. Melakukan reboot agar parameter static aktif:
   ```bash
   aws rds reboot-db-instance --db-instance-identifier ftgo-database --region ap-southeast-1
   ```
*Hasil:* Format binlog berubah menjadi `ROW`. CDC Service langsung mendeteksi event transaksi baru, mempublikasikannya ke Kafka, dan direplikasi dengan sukses oleh `ftgo-order-service` (`200 OK` pada query replikasi).

---

## 7. Perbaikan Indeks DynamoDB untuk Order History

Menyelesaikan error `ValidationException` (status 500) saat melakukan query order history karena hilangnya Global Secondary Index (GSI) di Amazon DynamoDB:
1. Menambahkan indeks secara dinamis via CLI:
   ```bash
   aws dynamodb update-table --table-name ftgo-order-history --attribute-definitions AttributeName=consumerId,AttributeType=S AttributeName=creationDate,AttributeType=N --global-secondary-index-updates file://scratch/gsi-update.json --region ap-southeast-1
   ```
*Hasil:* Indeks `ftgo-order-history-by-consumer-id-and-creation-time` terbuat dan siap melayani query order history.
