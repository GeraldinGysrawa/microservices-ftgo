```
Kisi – Kisi Soal Ujian Teori
Matakuliah Pengembangan Aplikasi Berbasis Cloud
```
1. Jelaskan fungsi Docker dalam deployment FTGO dan mengapa lebih konsisten dibanding
    deployment langsung pada host!
2. FTGO menerapkan Database per Service. Jelaskan tujuan, keuntungan, dan tantangannya
    dibandingkan database terpusat!
3. Jelaskan dampak pemisahan Order Service, Kitchen Service, dan Accounting Service
    berdasarkan Business Capability dan Bounded Context.
4. Jelaskan fungsi Docker dalam deployment FTGO dan mengapa lebih konsisten dibanding
    deployment langsung pada host!
5. Jelaskan langkah troubleshooting ketika image salah satu service FTGO gagal dijalankan
    pada Kubernetes!
6. Bandingkan fungsi Docker Container, Kubernetes Pod, dan Kubernetes Deployment
    dalam konteks FTGO!
7. Jelaskan fungsi Pod, Service, ConfigMap, dan Secret serta contoh penggunaannya pada
    FTGO!
8. Jelaskan bagaimana Kubernetes memulihkan layanan ketika Pod Order Service gagal!
9. Jelaskan mekanisme horizontal scaling pada Kubernetes untuk meningkatkan kapasitas
    FTGO!
10. Jelaskan bagaimana FTGO mendukung Availability, Scalability, Modifiability, dan
    Deployability!
11. Jelaskan bagaimana microservices memungkinkan pembaruan Kitchen Service dengan
    dampak minimal terhadap service lain!
12. Bandingkan risiko kegagalan Monolithic FTGO dan Microservices FTGO dari perspektif
    availability dan fault isolation!
13. Mengapa event-driven architecture cocok untuk microservices dan apa keunggulannya
    dibanding komunikasi sinkron penuh?
14. Jelaskan konsep Saga Pattern pada FTGO dan alasan pemilihannya dibanding distributed
    transaction (2PC)!
15. Jelaskan mekanisme kompensasi Saga ketika Order berhasil dibuat, kredit berhasil
    direservasi, tetapi Kitchen Service gagal membuat ticket!
16. Identifikasi tiga tantangan utama penerapan microservices pada cloud dan berikan solusi
    yang sesuai!
17. Jika FTGO dimigrasikan ke server tunggal dengan sumber daya terbatas, apakah
    microservices masih tepat? Berikan argumentasi teknis!
18. Sebagai Cloud Architect FTGO, rekomendasikan tiga peningkatan arsitektur untuk
    meningkatkan reliability sistem!
19. FTGO mengalami peningkatan trafik dari 500 menjadi 50.000 transaksi per jam.
    Identifikasi bottleneck dan strategi scaling yang sesuai!
20. Jelaskan perbedaan Vertical Scaling dan Horizontal Scaling. Mana yang lebih sesuai untuk
    FTGO?
21. Mengapa hanya Order Service yang dapat di-scale tanpa harus melakukan scaling seluruh
    aplikasi? Bandingkan dengan monolitik!


22. Deployment memiliki replicas=5 namun response time tetap meningkat. Jelaskan minimal
    tiga kemungkinan penyebabnya!
23. Bagaimana autoscaling Kubernetes membantu FTGO menghadapi trafik fluktuatif?
24. Mengapa penambahan replica tidak selalu meningkatkan throughput? Jelaskan dengan
    konsep bottleneck architecture?
25. Apakah seluruh service FTGO perlu memiliki jumlah replica yang sama? Berikan
    argumentasi?
26. Bagaimana prinsip Single Responsibility meningkatkan maintainability FTGO?
27. Bandingkan maintainability Monolithic FTGO dan FTGO berbasis microservices!
28. Restaurant Service perlu ditambah fitur promo menu. Jelaskan langkah perubahan dan
    service yang terdampak!
29. Mengapa maintainability dapat menurun jika jumlah service terlalu banyak?
30. Apa yang dimaksud loosely coupling dan bagaimana dampaknya terhadap
    maintainability?
31. Bagaimana API Gateway membantu maintainability sistem?
32. Bagaimana versioning API menjaga maintainability dan kompatibilitas sistem?
33. Jelaskan peran OpenAPI/Swagger dalam maintainability FTGO!
34. Jelaskan perbedaan Continuous Integration, Continuous Delivery, dan Continuous
    Deployment!
35. Mengapa CI/CD lebih penting pada microservices dibanding monolitik?
36. Gambarkan alur CI/CD ideal FTGO dari commit hingga deployment Kubernetes!
37. Bagaimana pipeline CI/CD memastikan perubahan pada Kitchen Service tidak merusak
    service lain?
38. Apa fungsi automated testing dalam pipeline CI/CD FTGO?
39. Jelaskan tujuan tahapan Commit, Build, Unit Test, Container Build, Integration Test,
    Deploy Staging, dan Deploy Production!
40. Apa risiko deployment manual tanpa pipeline CI/CD?
41. Jelaskan penerapan Blue-Green Deployment pada FTGO beserta kelebihan dan
    kekurangannya!
42. Jelaskan penggunaan Canary Deployment saat upgrade Order Service!
43. Mengapa rollback otomatis penting pada deployment FTGO?
44. Bagaimana CI/CD dan observability digunakan untuk mendeteksi peningkatan error rate?
45. Rancang strategi scalability FTGO untuk menangani trafik 10 kali lipat dalam dua tahun!
46. Evaluasi trade-off antara Scalability, Maintainability, dan Operational Complexity!
47. Apakah microservices dan Kubernetes tepat untuk startup kecil dengan 5 developer dan
    1.000 pengguna aktif?
48. Atribut kualitas apa yang paling meningkat setelah migrasi ke microservices? Berikan
    justifikasi!
49. Rancang pipeline DevOps lengkap yang mendukung testing, deployment, rollback, dan
    monitoring.
50. Apakah manfaat microservices FTGO sebanding dengan kompleksitas tambahan yang
    muncul?
