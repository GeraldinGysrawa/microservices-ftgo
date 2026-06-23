# Laporan Progres Implementasi Microservices FTGO di AWS
**Tanggal:** 11 Juni 2026
**Status:** Completed (Phase 5: Application Deployed)

---

## 1. Arsitektur Final AWS
Sistem telah berhasil di-deploy ke AWS EKS dengan infrastruktur pendukung (RDS, DynamoDB, ECR).

### Komponen Utama:
- **Amazon EKS:** Cluster Kubernetes `FTGO-Cluster` (v1.35) AKTIF.
- **Amazon ECR:** 9 images aplikasi tersimpan.
- **Amazon RDS (MySQL 8.0):** Database stateful AKTIF.
- **Amazon DynamoDB:** NoSQL untuk Order History AKTIF.
- **Kafka & Zookeeper on EKS:** Berjalan sebagai StatefulSets dengan EBS Persistent Volumes.

---

## 2. Status Implementasi Detail (Kode & Cloud)

### A. Yang SUDAH Selesai (Completed)
| No | Kategori | Tugas | Detail Teknis |
| :--- | :--- | :--- | :--- |
| 1 | **Development** | Build Contracts & JAR | Berhasil. |
| 2 | **Docker** | Containerization | Images tersimpan di ECR. |
| 3 | **Cloud** | EKS Cluster Activation | Cluster `ACTIVE`. |
| 4 | **Networking** | EKS Node Group | 2 Nodes `t3.medium` `ACTIVE`. |
| 5 | **Connectivity** | Kubectl Config | Terminal terhubung. |
| 6 | **Infrastructure** | EBS CSI Driver | Terpasang (Add-on) untuk Persistent Volumes. |
| 7 | **Infrastructure** | Metrics Server | Terpasang di namespace `kube-system`. |
| 8 | **Infrastructure** | Kafka & Zookeeper | Berjalan di EKS (StatefulSet). |
| 9 | **App Deployment** | Deploy Microservices | Semua servis (9 pod) telah di-deploy. |

### B. Yang BELUM Selesai (Pending)
| No | Kategori | Tugas | Rencana Tindakan |
| :--- | :--- | :--- | :--- |
| 1 | **Validation** | Service Readiness | Menunggu semua pod status `READY`. |
| 2 | **Validation** | Load Test & Monitoring | Uji coba JMeter dan observasi CloudWatch. |

---

## 5. Rencana Tindak Lanjut (Urutan Eksekusi)
1. Monitor kesiapan pod: `kubectl get pods -w`
2. Verifikasi endpoint API Gateway.
3. Jalankan pengujian JMeter.


---

## 3. Catatan Penting Perubahan Kode
Berikut adalah rangkuman modifikasi pada manifes Kubernetes (`.yml`):
- **API Upgrade:** Semua Deployment diubah dari `extensions/v1beta1` ke `apps/v1` + penambahan `selector: matchLabels`.
- **Database Connection:** `SPRING_DATASOURCE_URL` diarahkan ke RDS endpoint.
- **Image Source:** `image` diarahkan ke repositori privat ECR user.
- **Autoscaling:** Konfigurasi HPA dipersiapkan untuk `Order`, `Kitchen`, `Restaurant`, `Delivery`, dan `Gateway`.

---

## 4. Troubleshooting & Optimasi (Masalah Kafka)
Kami memutuskan untuk membatalkan penggunaan **Amazon MSK** karena kendala biaya ($300+/bulan). Solusi yang diambil adalah menjalankan **Kafka di dalam EKS** menggunakan **Helm Bitnami**, yang memberikan fungsionalitas sama dengan biaya $0 (menggunakan resource server yang sudah ada).

---

## 5. Rencana Tindak Lanjut (Urutan Eksekusi)
1. Hubungkan terminal: `aws eks update-kubeconfig --name FTGO-Cluster`
2. Pasang Metrics Server: `kubectl apply -f https://github.com/kubernetes-sigs/metrics-server/releases/latest/download/components.yaml`
3. Pasang Kafka: `helm install kafka bitnami/kafka`
4. Deploy aplikasi: `kubectl apply -f [folder-deployment]`

---
*Laporan diperbarui secara real-time berdasarkan progres terminal dan konsol AWS.*
