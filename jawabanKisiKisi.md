# Jawaban Kisi-Kisi Ujian Teori
**Matakuliah: Pengembangan Aplikasi Berbasis Cloud**
**Aplikasi Studi Kasus: FTGO (Food Delivery Application)**

---

### 1. Jelaskan fungsi Docker dalam deployment FTGO dan mengapa lebih konsisten dibanding deployment langsung pada host!

* **Fungsi Docker dalam FTGO**:
  Docker berfungsi sebagai teknologi *containerization* yang mengemas kode aplikasi setiap layanan FTGO (seperti *Order Service*, *Kitchen Service*, dll.) beserta semua pustaka (library), dependensi pihak ketiga, runtime environment (seperti Java Runtime Environment/JRE), dan konfigurasi sistem ke dalam satu unit mandiri yang disebut **Container**.
  
* **Alasan Lebih Konsisten dibanding Deployment Langsung pada Host**:
  1. **Isolasi Lingkungan (Environment Isolation)**: Docker memisahkan aplikasi dari sistem operasi host. Dengan ini, tidak ada lagi konflik dependensi (misalnya, perbedaan versi Java atau pustaka pendukung) antara satu service dengan service lainnya atau dengan aplikasi lain yang terinstal pada server host. Hal ini meminimalkan masalah klasik *"it works on my machine"*.
  2. **Portabilitas Tinggi (Portability)**: Container yang dibuat di komputer lokal developer akan berjalan dengan perilaku yang persis sama ketika dideploy ke server testing (Staging) maupun server produksi di cloud (seperti Amazon Web Services / AWS).
  3. **Kemudahan Replikasi**: Kita dapat menjalankan banyak instansi container yang identik dengan sangat cepat karena ukurannya yang ringan dan tidak memerlukan instalasi manual atau konfigurasi ulang sistem operasi setiap kali menambahkan instance baru.

---

### 2. FTGO menerapkan Database per Service. Jelaskan tujuan, keuntungan, dan tantangannya dibandingkan database terpusat!

* **Tujuan**:
  Memastikan kelonggaran ikatan (*loose coupling*) yang maksimal antar layanan. Dengan pola ini, setiap microservice memiliki kepemilikan penuh (*ownership*) atas skema dan data database miliknya sendiri. Service lain tidak boleh mengakses database tersebut secara langsung, melainkan harus melalui API resmi dari service pemilik.

* **Keuntungan**:
  1. **Otonomi Pengembangan**: Tim pengembang *Order Service* bebas mengubah struktur tabel database mereka (misalnya menambah kolom baru) tanpa perlu berkoordinasi atau khawatir merusak fungsi layanan lain seperti *Kitchen Service*.
  2. **Skalabilitas Independen**: Beban kueri yang sangat berat pada satu database (misal kueri pencarian menu) tidak akan memengaruhi performa database transaksi pembayaran.
  3. **Penyimpanan Poliglot (Polyglot Persistence)**: Setiap service bisa menggunakan jenis database yang paling sesuai dengan kebutuhan datanya. Contohnya, *Order Service* menggunakan database relasional (seperti PostgreSQL) untuk transaksi, sedangkan *Order History Service* menggunakan NoSQL (seperti DynamoDB) untuk pembacaan riwayat pesanan yang cepat.

* **Tantangan**:
  1. **Konsistensi Data Lintas Service**: Karena data tersebar di berbagai database terpisah, transaksi ACID tradisional (seperti `BEGIN TRANSACTION ... COMMIT`) yang mencakup beberapa database tidak dapat digunakan. Kita harus menggunakan pola konsistensi bertahap (*eventual consistency*) seperti **Saga Pattern**.
  2. **Kueri Data Gabungan (Join Query)**: Mengambil data gabungan dari beberapa service (misalnya menampilkan detail pesanan beserta status dapur dan informasi pembayaran) menjadi lebih rumit. Solusinya adalah dengan menggunakan *API Composition* atau pola **CQRS** (Command Query Responsibility Segregation).

---

### 3. Jelaskan dampak pemisahan Order Service, Kitchen Service, dan Accounting Service berdasarkan Business Capability dan Bounded Context.

* **Berdasarkan Business Capability (Kemampuan Bisnis)**:
  FTGO membagi sistem berdasarkan fungsi bisnis nyata yang dijalankan oleh organisasi:
  * Pengelolaan pemesanan makanan dialokasikan ke **Order Service**.
  * Operasional dapur restoran dialokasikan ke **Kitchen Service**.
  * Urusan pembayaran dan keuangan dialokasikan ke **Accounting Service**.
  
  *Dampaknya*: Setiap tim pengembang dapat fokus penuh pada satu aspek bisnis tertentu, mempercepat proses perilisan fitur baru, dan menyelaraskan struktur organisasi TI dengan kebutuhan operasional perusahaan.

* **Berdasarkan Bounded Context (Batas Konseptual dari Domain-Driven Design)**:
  Setiap service mendefinisikan batas konseptual di mana model data tertentu berlaku. Istilah yang sama dapat memiliki arti dan struktur data yang berbeda di setiap konteks:
  * **Order Service Bounded Context**: Model "Pesanan (Order)" di sini fokus pada status pembayaran, alamat pengiriman, dan harga total.
  * **Kitchen Service Bounded Context**: Model "Pesanan" di sini diwakili sebagai "Tiket (Ticket)" yang fokus pada daftar bahan makanan, instruksi memasak, dan estimasi waktu kesiapan dapur.
  * **Accounting Service Bounded Context**: Model "Pesanan" fokus pada tagihan keuangan, batas kredit (credit limit) pelanggan, dan status transaksi perbankan.

  *Dampaknya*: Desain basis data dan kode program menjadi lebih sederhana, bersih, dan terfokus karena tidak ada model raksasa (*god class*) yang mencoba merepresentasikan konsep "Pesanan" untuk seluruh aplikasi secara sekaligus.

---

### 4. Jelaskan fungsi Docker dalam deployment FTGO dan mengapa lebih konsisten dibanding deployment langsung pada host!

*(Pertanyaan ini merupakan duplikat dari nomor 1. Untuk melengkapi pemahaman, berikut penjelasan tambahan dari perspektif siklus hidup CI/CD dan konsep Immutability)*

* **Fungsi Docker dalam CI/CD**:
  Docker berperan sebagai pembentuk **Artefak Imut (Immutable Artifact)**. Sekali Docker Image dibuat dan lolos pengujian pada pipeline integrasi otomatis, image tersebut tidak akan diubah lagi. Image yang sama persis itulah yang didorong (*push*) ke container registry dan ditarik (*pull*) untuk dijalankan di server produksi.

* **Alasan Lebih Konsisten dibanding Deployment Langsung pada Host**:
  1. **Konfigurasi Deklaratif**: Seluruh instruksi pembuatan lingkungan server (seperti instalasi Java runtime, pengaturan port, penyalinan file konfigurasi) ditulis dalam berkas teks bernama `Dockerfile`. Ini menggantikan panduan instalasi manual yang rawan kesalahan manusia (*human error*).
  2. **Kebersihan Host (Host Cleanliness)**: Server host tidak perlu dikotori oleh berbagai instalasi pustaka pemrograman yang berbeda. Server host cukup menginstal Docker Engine saja, dan seluruh aplikasi berjalan terisolasi di dalam kontainernya masing-masing.

---

### 5. Jelaskan langkah troubleshooting ketika image salah satu service FTGO gagal dijalankan pada Kubernetes!

Jika sebuah pod aplikasi (misalnya `Order Service`) gagal berjalan di Kubernetes (berstatus `CrashLoopBackOff`, `ImagePullBackOff`, atau `Error`), lakukan langkah penanganan masalah secara sistematis berikut:

1. **Cek Status Detil Pod (`kubectl get pods`)**:
   Melihat nama pod dan status kesalahannya saat ini untuk memahami jenis kegagalan awal (apakah kegagalan unduh image atau aplikasi *crash* setelah berjalan).
2. **Periksa Riwayat Kejadian (Event Log) Pod (`kubectl describe pod <nama-pod>`)**:
   Langkah ini membantu mendeteksi masalah di tingkat infrastruktur Kubernetes. Contohnya:
   * Kesalahan penulisan nama/tag image (`ImagePullBackOff`).
   * Kubernetes kehabisan sumber daya server untuk menaruh pod.
   * Konfigurasi eksternal seperti *ConfigMap* atau *Secret* yang dirujuk oleh pod tidak ditemukan di kluster.
3. **Analisis Log Internal Aplikasi (`kubectl logs <nama-pod>`)**:
   Jika pod sempat berstatus `Running` lalu langsung mati (`CrashLoopBackOff`), periksa log aplikasinya. Biasanya kesalahan terjadi karena kegagalan internal kode Java Spring Boot, seperti:
   * Koneksi ke database MySQL atau Kafka yang terputus/ditolak.
   * Port aplikasi yang bentrok.
   * Kesalahan format file konfigurasi `.properties` atau `.env`.
4. **Periksa Koneksi Antar-Layanan (Network Troubleshooting)**:
   Gunakan perintah `kubectl exec -it <nama-pod> -- /bin/sh` untuk masuk ke container yang sehat dan tes koneksi jaringan ke service database menggunakan utilitas seperti `curl` atau `ping`.
5. **Verifikasi Kesiapan Database & Broker**:
   Pastikan database SQL dan broker pesan (Kafka/RabbitMQ) sudah aktif dan siap menerima koneksi sebelum meluncurkan kembali service utama.

---

### 6. Bandingkan fungsi Docker Container, Kubernetes Pod, dan Kubernetes Deployment dalam konteks FTGO!

| Komponen | Definisi & Fungsi Utama | Analogi / Contoh Kasus di FTGO |
| :--- | :--- | :--- |
| **Docker Container** | Unit terkecil yang mengemas aplikasi FTGO beserta dependensinya secara terisolasi. | Berkas biner dan runtime Java Spring Boot untuk `ftgo-order-service` yang berjalan dalam satu wadah proses terisolasi. |
| **Kubernetes Pod** | Unit komputasi terkecil di Kubernetes yang membungkus satu atau beberapa container. Container di dalam pod berbagi alamat IP dan penyimpanan yang sama. | Pod `order-service-pod` yang membungkus satu container utama `ftgo-order-service` dan menyediakan antarmuka jaringan untuk berkomunikasi. |
| **Kubernetes Deployment** | Objek deklaratif yang mengelola siklus hidup Pod, seperti jumlah replika, pembaruan aplikasi tanpa downtime, dan pemulihan otomatis. | Aturan deklaratif yang memastikan ada **3 replika** pod `order-service` yang selalu aktif berjalan secara seimbang di kluster Kubernetes. |

---

### 7. Jelaskan fungsi Pod, Service, ConfigMap, dan Secret serta contoh penggunaannya pada FTGO!

* **Pod**:
  * *Fungsi*: Unit eksekusi tempat container aplikasi FTGO berjalan.
  * *Contoh Penggunaan*: Pod `ftgo-kitchen-service` yang mengeksekusi logika operasional dapur restoran.
* **Service**:
  * *Fungsi*: Menyediakan alamat IP stabil dan penyeimbang beban (Load Balancer) internal untuk mengakses kelompok Pod. IP Pod bersifat dinamis (sering berubah saat pod mati/dibuat ulang), sehingga Service bertindak sebagai alamat tujuan yang permanen.
  * *Contoh Penggunaan*: Service bernama `kitchen-service` yang bertindak sebagai gerbang masuk bagi `Order Service` untuk mengirim request HTTP tanpa perlu tahu IP asli Pod dapur yang sedang aktif.
* **ConfigMap**:
  * *Fungsi*: Menyimpan konfigurasi aplikasi yang bersifat non-sensitif di luar container, sehingga satu Docker Image yang sama bisa digunakan di lingkungan mana pun dengan konfigurasi berbeda.
  * *Contoh Penggunaan*: Menyimpan parameter alamat server broker Kafka (`KAFKA_BOOTSTRAP_SERVERS`) atau konfigurasi port aplikasi.
* **Secret**:
  * *Fungsi*: Menyimpan data sensitif (seperti kata sandi, token API, kunci enkripsi) secara aman dan terenkripsi.
  * *Contoh Penggunaan*: Menyimpan kredensial akses database MySQL (username & password) serta kunci integrasi API pembayaran eksternal.

---

### 8. Jelaskan bagaimana Kubernetes memulihkan layanan ketika Pod Order Service gagal!

Kubernetes memulihkan layanan secara otomatis melalui mekanisme **Self-Healing (Pemulihan Mandiri)**:

1. **Pemantauan Kesehatan Aplikasi (Probes)**:
   Kubernetes memantau kondisi kesehatan Pod `Order Service` menggunakan dua detektor utama:
   * **Liveness Probe**: Memeriksa apakah aplikasi di dalam container masih hidup. Jika aplikasi mengalami kegagalan fatal (misalnya *deadlock* memori) sehingga tidak merespons probe ini, Kubernetes akan secara otomatis merestart container tersebut.
   * **Readiness Probe**: Memeriksa apakah pod sudah siap menerima lalu lintas pengguna. Jika pod baru dinyalakan dan masih melakukan proses inisialisasi, Kubernetes tidak akan mengirimkan trafik ke pod tersebut hingga probe ini berhasil.
2. **Replication Management (ReplicaSet)**:
   Pod dikelola di bawah objek *Deployment* yang mengontrol jumlah replika aktif (misal kita mensyaratkan harus ada 3 pod). Jika salah satu pod mati karena crash atau server fisik (node) tempat pod berada mengalami gangguan, Kubernetes akan mendeteksi perbedaan jumlah pod aktif (tinggal 2) dengan target (harus 3). Kubernetes kemudian akan segera menjadwalkan dan membuat pod baru di server node lain yang sehat untuk memulihkan kapasitas sistem.

---

### 9. Jelaskan mekanisme horizontal scaling pada Kubernetes untuk meningkatkan kapasitas FTGO!

Kubernetes melakukan peningkatan kapasitas secara mendatar melalui fitur **Horizontal Pod Autoscaler (HPA)**:

1. **Pemantauan Metrik secara Berkala**:
   HPA secara terus-menerus memantau pemakaian sumber daya (seperti penggunaan CPU atau memori) dari pod-pod FTGO melalui komponen *Metrics Server*.
2. **Pemicu Batas Ambang (Threshold)**:
   Developer menetapkan batas aman pemakaian CPU (misalnya, jika pemakaian rata-rata CPU pod `Order Service` melebihi 75%).
3. **Peningkatan Jumlah Pod (Scale-Out)**:
   Ketika terjadi lonjakan pesanan yang membuat penggunaan CPU melewati batas 75%, HPA mendeteksi hal tersebut dan memerintahkan Deployment untuk menambah jumlah replika pod (misal dari 2 pod menjadi 5 pod). Kubernetes segera menjalankan pod tambahan tersebut. Trafik pengguna kemudian dibagi rata ke seluruh pod yang baru menggunakan penyeimbang beban (*Service*).
4. **Penurunan Jumlah Pod (Scale-In)**:
   Saat jam sibuk berlalu dan pemakaian CPU turun di bawah ambang batas untuk jangka waktu tertentu, HPA akan mematikan pod-pod tambahan secara bertahap untuk menghemat biaya operasional server cloud.

---

### 10. Jelaskan bagaimana FTGO mendukung Availability, Scalability, Modifiability, dan Deployability!

* **Availability (Ketersediaan Layanan)**:
  Didukung oleh sifat isolasi kegagalan (*fault isolation*) microservices. Jika `Accounting Service` mengalami masalah dan mati, layanan utama seperti pencarian menu dan pemesanan makanan tetap dapat berjalan. Ketersediaan juga dijaga oleh replikasi Pod di Kubernetes yang memastikan tidak ada titik kegagalan tunggal (*no single point of failure*).
* **Scalability (Kemampuan Peningkatan Kapasitas)**:
  Trafik yang tinggi pada bagian tertentu (misal lonjakan pemesanan saat jam makan siang) dapat diatasi dengan melakukan *scale-out* (menambah replika pod) pada `Order Service` saja, tanpa perlu membuang-buang sumber daya untuk menduplikasi service lain yang sedang sepi.
* **Modifiability (Kemudahan Modifikasi)**:
  Pemisahan kode berdasarkan batas konteks (*Bounded Context*) membuat sistem mudah dimodifikasi. Pengembang dapat menambah fitur promosi menu di `Restaurant Service` tanpa perlu memahami atau menyentuh kode rumit pembayaran yang ada di `Accounting Service`.
* **Deployability (Kemudahan Rilis)**:
  Setiap microservice dideploy secara independen (*Independent Deployability*). Pengembang dapat merilis perbaikan bug di `Kitchen Service` ke lingkungan produksi kapan saja melalui pipeline CI/CD tanpa perlu men-deploy ulang service lainnya.

---

### 11. Jelaskan bagaimana microservices memungkinkan pembaruan Kitchen Service dengan dampak minimal terhadap service lain!

* **Penerapan Independent Deployability**:
  Pada arsitektur monolitik, seluruh sistem dibundel dalam satu file besar. Untuk mengubah satu baris logika di modul dapur, kita harus mematikan dan mendeploy ulang seluruh aplikasi, yang berisiko mengganggu modul pemesanan atau pembayaran.
* **Cara Kerja di Microservices FTGO**:
  1. `Kitchen Service` memiliki repositori kode dan database tersendiri.
  2. Perubahan di dalam `Kitchen Service` tidak memerlukan kompilasi ulang pada service lain selama **kontrak API** (REST endpoint atau struktur event/message Kafka) tidak diubah secara drastis (*backward compatible*).
  3. Proses update di Kubernetes menggunakan strategi *Rolling Update*, yang mengganti pod lama dengan pod baru secara bertahap satu per satu. Dengan demikian, layanan dapur tetap aktif melayani pengguna selama proses pembaruan berlangsung tanpa ada interupsi (*zero downtime*).

---

### 12. Bandingkan risiko kegagalan Monolithic FTGO dan Microservices FTGO dari perspektif availability dan fault isolation!

* **Monolithic FTGO**:
  * **Isolasi Kegagalan Buruk (Poor Fault Isolation)**: Semua fitur berjalan dalam satu proses memori yang sama (misalnya satu JVM). Jika terjadi kebocoran memori (*memory leak*) pada fitur laporan keuangan di modul *Accounting*, seluruh aplikasi akan kehabisan memori dan mengalami crash. Akibatnya, seluruh sistem FTGO mati total.
  * **Ketersediaan Rendah**: Satu bug kritis di satu modul dapat melumpuhkan seluruh fungsionalitas bisnis aplikasi.

* **Microservices FTGO**:
  * **Isolasi Kegagalan Baik (Good Fault Isolation)**: Setiap service berjalan di container dan proses memori terpisah. Jika `Accounting Service` mengalami crash atau kehabisan memori, service tersebut akan mati secara terisolasi.
  * **Ketersediaan Tinggi**: Pengguna masih dapat membuka aplikasi, memesan makanan (`Order Service`), dan dapur tetap dapat memproses makanan (`Kitchen Service`). Transaksi keuangan hanya ditunda sementara dan akan diproses secara asinkron begitu `Accounting Service` pulih kembali.

---

### 13. Mengapa event-driven architecture cocok untuk microservices dan apa keunggulannya dibanding komunikasi sinkron penuh?

* **Mengapa Cocok**:
  Microservices didesain untuk saling lepas (*loosely coupled*). Event-driven architecture memungkinkan satu service untuk memberi tahu service lain tentang adanya perubahan data (mengirimkan "Event") tanpa perlu tahu siapa penerimanya dan tanpa harus menunggu respon secara langsung. Komunikasi ini difasilitasi oleh perantara pesan (*Message Broker* seperti Apache Kafka).

* **Keunggulan dibanding Komunikasi Sinkron (seperti HTTP/REST langsung)**:
  1. **Non-blocking (Tidak Mengunci Proses)**: Pada komunikasi sinkron, jika `Order Service` memanggil `Kitchen Service` via HTTP, ia harus menunggu respons jaringan sebelum bisa melanjutkan tugas. Pada model asinkron event-driven, `Order Service` cukup mengirim event "Pesanan Dibuat" ke Kafka, lalu langsung bebas melayani request pengguna berikutnya.
  2. **Ketahanan Sistem (Resilience)**: Jika `Kitchen Service` sedang mati saat pesanan masuk, event pesanan tersebut tidak hilang melainkan tetap tersimpan aman di dalam broker Kafka. Begitu `Kitchen Service` aktif kembali, ia akan membaca antrean event tersebut dan memprosesnya.
  3. **Kemudahan Integrasi Baru**: Jika di masa depan kita ingin menambahkan layanan baru (misalnya *Notification Service* untuk mengirim SMS ke pelanggan), kita hanya perlu membuat service tersebut mendengarkan event yang sama di Kafka tanpa perlu mengubah satu baris kode pun di `Order Service`.

---

### 14. Jelaskan konsep Saga Pattern pada FTGO dan alasan pemilihannya dibanding distributed transaction (2PC)!

* **Saga Pattern**:
  Pola koordinasi transaksi terdistribusi yang memecah satu alur transaksi bisnis besar menjadi serangkaian transaksi lokal di masing-masing service. Setiap langkah transaksi lokal akan langsung memperbarui database internal milik service tersebut. Jika salah satu langkah gagal, Saga akan memicu rangkaian **transaksi kompensasi** (*compensating transactions*) untuk membatalkan perubahan yang telah dilakukan pada langkah-langkah sebelumnya.

* **Mengapa Memilih Saga dibanding Distributed Transaction 2-Phase Commit (2PC)**:
  1. **Ketiadaan Penguncian Data (No Locking)**: Protokol 2PC secara sinkron mengunci baris data di semua database yang terlibat hingga seluruh proses selesai. Di lingkungan cloud terdistribusi, penguncian ini menyebabkan antrean transaksi (*bottleneck*) yang parah dan menurunkan performa sistem secara drastis. Saga tidak melakukan penguncian global sehingga performanya sangat cepat.
  2. **Toleransi Kegagalan Jaringan**: Pada 2PC, jika satu service mengalami gangguan jaringan saat transaksi berlangsung, seluruh transaksi akan langsung dibatalkan secara sinkron. Saga lebih fleksibel karena mendukung penyelesaian transaksi secara bertahap (*eventual consistency*) dan lebih toleran terhadap kegagalan jaringan sementara.

---

### 15. Jelaskan mekanisme kompensasi Saga ketika Order berhasil dibuat, kredit berhasil direservasi, tetapi Kitchen Service gagal membuat ticket!

Mekanisme transaksi kompensasi bekerja secara mundur untuk mengembalikan kondisi sistem ke keadaan semula apabila ada langkah transaksi di tengah jalan yang gagal:

1. **Langkah Asli (Sukses di awal)**:
   * **Langkah 1**: `Order Service` membuat data pesanan baru dengan status `APPROVAL_PENDING` (Transaksi Lokal Sukses).
   * **Langkah 2**: `Accounting Service` berhasil memvalidasi limit kredit pelanggan dan melakukan reservasi/pemblokiran saldo kredit sebesar harga makanan (Transaksi Lokal Sukses).
2. **Langkah Kegagalan**:
   * **Langkah 3**: `Kitchen Service` mencoba membuat tiket persiapan makanan di dapur, namun gagal (misalnya karena restoran mendadak tutup atau stok menu habis).
3. **Pemberlakuan Transaksi Kompensasi (Rollback Bertahap)**:
   * Kegagalan di `Kitchen Service` memicu event "Pembuatan Tiket Gagal".
   * **Kompensasi pada Accounting Service**: Mendengar event gagal tersebut, ia menjalankan fungsi kompensasi untuk membatalkan reservasi kredit pelanggan dan mengembalikan saldo kredit ke kondisi semula.
   * **Kompensasi pada Order Service**: Mengubah status pesanan dari `APPROVAL_PENDING` menjadi `REJECTED` atau `FAILED` untuk menginformasikan kegagalan pemesanan kepada pelanggan.

---

### 16. Identifikasi tiga tantangan utama penerapan microservices pada cloud dan berikan solusi yang sesuai!

1. **Tantangan 1: Konsistensi Data Lintas Database Terpisah**.
   * *Deskripsi*: Sulit menjamin data tetap sinkron tanpa transaksi ACID global.
   * *Solusi*: Menerapkan **Saga Pattern** (baik berbasis Orchestration maupun Choreography) untuk mengelola alur transaksi dengan transaksi kompensasi otomatis.
2. **Tantangan 2: Pemantauan dan Pelacakan Kesalahan (Observability)**.
   * *Deskripsi*: Alur proses transaksi melewati banyak service melalui jaringan, sehingga sulit melacak di mana letak terjadinya bug atau keterlambatan performa (*latency*).
   * *Solusi*: Menerapkan **Distributed Tracing** (menggunakan alat seperti Jaeger, Zipkin, atau AWS X-Ray) yang menyisipkan `Correlation ID` unik pada setiap request sejak pertama kali masuk ke API Gateway.
3. **Tantangan 3: Penemuan Layanan (Service Discovery) & Jaringan**.
   * *Deskripsi*: Alamat IP instance microservices selalu berubah secara dinamis di cloud karena proses autoscaling dan pemulihan otomatis.
   * *Solusi*: Menggunakan mekanisme **Service Registry & Discovery** bawaan Kubernetes DNS atau Service Mesh (seperti Istio) untuk memetakan alamat komunikasi antar layanan secara otomatis.

---

### 17. Jika FTGO dimigrasikan ke server tunggal dengan sumber daya terbatas, apakah microservices masih tepat? Berikan argumentasi teknis!

* **Jawaban**: **Tidak Tepat (Kurang Direkomendasikan)**.
* **Argumentasi Teknis**:
  1. **Overhead Penggunaan Memori (Memory Footprint)**: Setiap microservice membutuhkan runtime environment tersendiri. Jika kita menjalankan 5 microservices berbasis Java Spring Boot, kita harus menjalankan 5 instance JVM (Java Virtual Machine) secara bersamaan. Hal ini memakan kapasitas RAM yang sangat besar dibandingkan satu aplikasi monolitik yang hanya membutuhkan 1 instance JVM.
  2. **Latensi Komunikasi Antar-Proses (IPC vs Network)**: Pada microservices, komunikasi antar layanan harus melalui protokol jaringan (HTTP/gRPC atau Message Broker) meskipun dijalankan di mesin yang sama. Hal ini membebani CPU karena harus melakukan proses serialisasi data dan manajemen port jaringan lokal, sedangkan pada monolitik komunikasi dilakukan langsung di dalam memori komputer (*in-memory call*) yang kecepatannya instan.
  3. **Kompleksitas Tanpa Manfaat**: Manfaat utama microservices (seperti skalabilitas independen di cloud dan otonomi rilis tim besar) menjadi tidak relevan pada server tunggal yang terbatas. Struktur **Modular Monolith** (satu aplikasi besar tetapi dengan pembagian modul kode yang rapi) jauh lebih efisien untuk kasus ini.

---

### 18. Sebagai Cloud Architect FTGO, rekomendasikan tiga peningkatan arsitektur untuk meningkatkan reliability sistem!

1. **Penerapan Circuit Breaker Pattern**:
   Menggunakan pustaka seperti *Resilience4j* atau konfigurasi *Service Mesh*. Jika sebuah layanan (misal `Delivery Service`) melambat atau mengalami crash, Circuit Breaker akan memutus koneksi sementara ke layanan tersebut dan segera mengembalikan respon alternatif (fallback) instan kepada layanan pemanggil. Hal ini mencegah efek domino di mana kegagalan satu service merembet dan melumpuhkan service lainnya.
2. **Penyebaran Multi-Availability Zone (Multi-AZ) & Multi-Region**:
   Mendeploy pod aplikasi dan kluster database di beberapa zona pusat data AWS yang terpisah secara geografis. Dipadukan dengan layanan penyeimbang lalu lintas pintar (seperti Amazon Route 53), sistem akan otomatis mengarahkan trafik pengguna ke pusat data cadangan jika salah satu pusat data utama AWS mengalami mati listrik total.
3. **Penerapan Antrean Pesan Gagal (Dead Letter Queue - DLQ)**:
   Mengonfigurasi broker Kafka agar pesan event yang gagal diproses (misalnya karena kesalahan data) setelah dicoba beberapa kali secara otomatis dipindahkan ke antrean khusus (DLQ). Hal ini mencegah antrean utama macet sekaligus memudahkan developer memeriksa masalah data secara terpisah tanpa menghentikan kelancaran alur transaksi lainnya.

---

### 19. FTGO mengalami peningkatan trafik dari 500 menjadi 50.000 transaksi per jam. Identifikasi bottleneck dan strategi scaling yang sesuai!

* **Identifikasi Bottleneck (Titik Kemacetan)**:
  1. **Database Relasional (MySQL/PostgreSQL)**: Tingginya operasi pembacaan dan penulisan (I/O) secara bersamaan yang dapat memicu antrean kueri dan kehabisan jumlah koneksi (*connection pool exhaustion*).
  2. **Message Broker (Kafka)**: Peningkatan jumlah antrean pesan jika kecepatan menulis event (*producing*) jauh lebih cepat dibanding kecepatan memproses event (*consuming*).
  3. **Kapasitas CPU/Memori Pod**: Pod-pod utama seperti `Order Service` dan `API Gateway` yang kehabisan memori JVM atau mengalami pembatasan daya CPU (*CPU throttling*) oleh Kubernetes.

* **Strategi Scaling yang Sesuai**:
  1. **Autoscaling Pod secara Horizontal**: Gunakan HPA di Kubernetes untuk menduplikasi pod `Order Service` dan `API Gateway` secara dinamis sesuai beban CPU.
  2. **Database Read Replicas & Caching**: Gunakan Amazon Aurora MySQL yang mendukung replika baca otomatis untuk membagi beban kueri. Letakkan lapisan *Redis Cache* di depan database untuk mempercepat pengambilan data yang jarang berubah (seperti daftar menu restoran).
  3. **Pemisahan Database (Sharding/Partitioning)**: Membagi data database secara horizontal berdasarkan wilayah geografi pembeli, sehingga satu server database hanya fokus melayani transaksi di wilayahnya sendiri.

---

### 20. Jelaskan perbedaan Vertical Scaling dan Horizontal Scaling. Mana yang lebih sesuai untuk FTGO?

* **Vertical Scaling (Scale-Up)**:
  Meningkatkan kapasitas sistem dengan cara menambah spesifikasi perangkat keras (seperti mengupgrade kapasitas RAM, CPU, atau kapasitas SSD) pada satu mesin server yang sama.
  * *Keterbatasan*: Memiliki batas maksimal spesifikasi perangkat keras fisik yang bisa ditampung oleh satu server dan biasanya membutuhkan waktu mati (*downtime*) selama proses upgrade perangkat keras dilakukan.

* **Horizontal Scaling (Scale-Out)**:
  Meningkatkan kapasitas sistem dengan cara menambah jumlah unit mesin server atau pod aplikasi secara paralel di bawah satu penyeimbang beban (Load Balancer).
  * *Kelebihan*: Tidak memiliki batas maksimal kapasitas karena kita bisa terus menambah jumlah server secara teoritis tanpa batas, serta prosesnya bisa dilakukan secara otomatis tanpa mengganggu jalannya aplikasi (*zero downtime*).

* **Mana yang Sesuai untuk FTGO**: **Horizontal Scaling**.
  Karena FTGO dibangun menggunakan arsitektur microservices berbasis kontainer yang bersifat *stateless* (tidak menyimpan data sesi pengguna di dalam memori server lokal), sangat mudah bagi Kubernetes untuk memperbanyak jumlah pod aplikasi secara dinamis saat trafik melonjak dan mematikannya kembali saat trafik menurun demi efisiensi biaya.

---

### 21. Mengapa hanya Order Service yang dapat di-scale tanpa harus melakukan scaling seluruh aplikasi? Bandingkan dengan monolitik!

* **Pada Microservices FTGO**:
  `Order Service` berjalan sebagai proses yang sepenuhnya terisolasi dan mandiri dalam container Docker-nya sendiri. Jika terjadi lonjakan transaksi pemesanan (misalnya saat promosi diskon besar-besaran), hanya `Order Service` yang mendeteksi lonjakan beban tersebut. Kubernetes akan memperbanyak jumlah pod `Order Service` saja. Layanan lain yang bebannya tetap normal (seperti `Consumer Service` atau `Accounting Service`) tidak akan di-scale, sehingga penggunaan sumber daya cloud menjadi sangat efisien.

* **Bandingkan dengan Monolitik**:
  Pada aplikasi monolitik, seluruh fitur (pemesanan, pembayaran, pendaftaran pengguna) dikompilasi menjadi satu kesatuan aplikasi. Jika fitur pemesanan mengalami lonjakan beban, kita tidak bisa menduplikasi fitur pemesanannya saja. Kita terpaksa harus menduplikasi seluruh aplikasi monolitik tersebut ke server baru. Hal ini sangat boros karena modul-modul lain yang sedang menganggur ikut memakan porsi RAM dan CPU server baru tersebut.

---

### 22. Deployment memiliki replicas=5 namun response time tetap meningkat. Jelaskan minimal tiga kemungkinan penyebabnya!

Meskipun aplikasi telah menduplikasi diri menjadi 5 replika pod, kecepatan respon tetap lambat karena adanya hambatan eksternal atau konfigurasi internal berikut:

1. **Bottleneck pada Database Utama**:
   Kelima replika pod tersebut tetap terhubung ke satu database yang sama. Jika database tersebut kehabisan kapasitas performa (CPU 100% atau disk I/O penuh), kueri dari kelima pod tersebut akan mengantre di tingkat database, menyebabkan waktu tunggu aplikasi secara keseluruhan menjadi lama.
2. **Kehabisan Batas Koneksi (Connection Pool Exhaustion)**:
   Masing-masing pod memiliki batas jumlah koneksi simultan ke database. Jika batas kueri aktif terlampaui karena kueri database berjalan lambat, pod-pod tersebut akan tertahan (*blocking*) menunggu giliran mendapatkan koneksi database yang kosong.
3. **Ketergantungan Layanan Pihak Ketiga (External Dependency)**:
   FTGO mungkin melakukan panggilan sinkron ke API luar (seperti sistem gerbang pembayaran bank atau API peta). Jika layanan luar tersebut mengalami perlambatan, pod FTGO akan menunggu respon jaringan luar tersebut selesai, sehingga waktu respon aplikasi ikut merambat naik.

---

### 23. Bagaimana autoscaling Kubernetes membantu FTGO menghadapi trafik fluktuatif?

* **Penyediaan Sumber Daya Dinamis (Elasticity)**:
  Trafik pemesanan makanan memiliki pola fluktuatif yang sangat kontras (sangat sibuk di jam makan siang/malam, namun sangat sepi di larut malam).
* **Cara Kubernetes Membantu**:
  1. Ketika trafik mulai meningkat menjelang makan siang, *Horizontal Pod Autoscaler* (HPA) mendeteksi kenaikan beban CPU pod dan segera menambah jumlah pod secara otomatis (misal dari 2 pod menjadi 8 pod) dalam hitungan detik untuk menjaga performa aplikasi tetap stabil.
  2. Jika kapasitas server fisik (Node/EC2) di dalam kluster sudah penuh untuk menampung pod baru tersebut, *Cluster Autoscaler* (CA) akan otomatis menyewa server baru ke provider cloud (seperti AWS) untuk memperbesar kapasitas kluster.
  3. Setelah jam sibuk berlalu, Kubernetes akan mematikan pod-pod tambahan tersebut secara perlahan dan melepas server cloud sewaan tadi untuk meminimalkan tagihan biaya operasional cloud perusahaan.

---

### 24. Mengapa penambahan replica tidak selalu meningkatkan throughput? Jelaskan dengan konsep bottleneck architecture?

* **Konsep Bottleneck Architecture (Hambatan Aliran)**:
  Dalam sistem terdistribusi, performa keseluruhan ditentukan oleh komponen yang memiliki kapasitas paling lambat dalam rantai pemrosesan data (biasanya berupa database relasional atau jaringan sinkron).

* **Penjelasan Teknis (Hukum Amdahl)**:
  Peningkatan performa melalui paralelisasi (menambah replika pod) dibatasi oleh porsi kode program yang harus dieksekusi secara berurutan (*serial*).
  *Contoh*: Jika proses pembuatan pesanan menuntut aplikasi untuk mengunci (*lock*) baris data stok makanan di database secara berurutan demi mencegah pemesanan ganda, maka menambahkan jumlah pod tidak akan mempercepat proses penulisan. Pod-pod baru tersebut justru akan berebut kunci database yang sama, menyebabkan antrean semakin panjang dan tidak meningkatkan jumlah transaksi sukses per detik (*throughput*).

---

### 25. Apakah seluruh service FTGO perlu memiliki jumlah replica yang sama? Berikan argumentasi?

* **Jawaban**: **Tidak Perlu**.
* **Argumentasi**:
  1. **Perbedaan Karakteristik Beban Kerja**: Setiap service melayani jenis tugas yang berbeda. `Order Service` dan `API Gateway` bersentuhan langsung dengan pengguna akhir yang menuntut respon cepat dan konkurensi tinggi, sehingga memerlukan replika yang banyak (misal 5 replika).
  2. **Efisiensi Sumber Daya**: Service seperti `Consumer Service` (untuk mengelola profil pelanggan) atau `Order History Service` (yang hanya bekerja di latar belakang secara asinkron) memiliki beban kerja yang jauh lebih rendah. Menyamakan jumlah replikanya dengan `Order Service` adalah pemborosan memori dan biaya server cloud. Tiap service harus dikonfigurasi dengan aturan autoscaling (HPA) yang mandiri sesuai kebutuhan real-time-nya masing-masing.

---

### 26. Bagaimana prinsip Single Responsibility meningkatkan maintainability FTGO?

* **Single Responsibility Principle (SRP) dalam Microservices**:
  Menyatakan bahwa setiap layanan (service) harus fokus hanya pada satu tanggung jawab bisnis tunggal yang jelas dan didefinisikan dengan baik.

* **Dampaknya terhadap Maintainability (Kemudahan Pemeliharaan)**:
  1. **Isolasi Perubahan (High Cohesion)**: Ketika ada pembaruan aturan bisnis dapur (misalnya perubahan status waktu tunggu makanan), developer hanya perlu merubah kode di dalam `Kitchen Service`. Perubahan ini dijamin tidak akan merusak atau mengacaukan kode kalkulasi pembayaran di `Accounting Service`.
  2. **Kode Lebih Mudah Dipahami**: Karena ukuran basis kode (*codebase*) setiap service berukuran kecil dan hanya fokus pada satu topik, developer baru dapat memahami alur kerja layanan tersebut dengan jauh lebih cepat dibanding harus membaca proyek monolitik raksasa.

---

### 27. Bandingkan maintainability Monolithic FTGO dan FTGO berbasis microservices!

| Karakteristik Pemeliharaan | Monolithic FTGO | Microservices FTGO |
| :--- | :--- | :--- |
| **Kemudahan Membaca Kode** | Sulit, karena jutaan baris kode dari berbagai modul saling berkaitan erat di dalam satu proyek. | Mudah, basis kode terbagi menjadi repositori-repositori kecil yang terfokus. |
| **Ketergantungan Antar Fitur** | Sangat tinggi (*tight coupling*). Perubahan kecil di satu modul berisiko merusak modul lainnya. | Sangat rendah (*loose coupling*). Interaksi dibatasi oleh kontrak API yang jelas dan terstandarisasi. |
| **Kecepatan Build & Uji Coba** | Lambat. Menjalankan pengujian otomatis memerlukan waktu lama karena seluruh sistem diuji sekaligus. | Cepat. Pengujian hanya dijalankan pada service yang mengalami perubahan kode saja. |
| **Pembaruan Teknologi** | Sangat sulit. Seluruh aplikasi terkunci pada satu versi bahasa pemrograman dan framework yang sama. | Sangat mudah. Setiap tim bebas mengupgrade framework service-nya tanpa mengganggu service lain. |

---

### 28. Restaurant Service perlu ditambah fitur promo menu. Jelaskan langkah perubahan dan service yang terdampak!

* **Langkah Perubahan internal pada `Restaurant Service`**:
  1. Modifikasi skema database restoran untuk menambahkan kolom harga promosi (`promo_price`) dan tanggal masa berlaku promo.
  2. Perbarui model entitas Java dan sesuaikan logika bisnis pengembalian menu makanan.
  3. Perbarui endpoint REST API (misal `/restaurants/{id}/menu`) agar menampilkan informasi harga diskon tersebut.

* **Service yang Terdampak & Penanganannya**:
  1. **Order Service**: Layanan ini perlu mengetahui jika ada harga promo ketika pelanggan membuat pesanan baru agar perhitungan total tagihan akurat. Developer harus menyesuaikan kode panggilan API `Order Service` ke `Restaurant Service` untuk membaca kolom harga baru ini.
  2. **Order History Service**: Jika service ini menyimpan salinan menu untuk mempercepat penampilan riwayat transaksi, ia harus diperbarui agar dapat menerima event perubahan harga promo yang dipublikasikan oleh `Restaurant Service` melalui Kafka.

---

### 29. Mengapa maintainability dapat menurun jika jumlah service terlalu banyak?

Membagi sistem menjadi service-service yang terlalu kecil (disebut **Nanoservices**) justru dapat merusak kemudahan pemeliharaan karena alasan berikut:

1. **Biaya Kompleksitas Jaringan (Network Overhead & Debugging)**:
   Melacak satu bug sederhana menjadi sangat melelahkan karena aliran data harus melompat melewati belasan service melalui jaringan. Developer harus membuka banyak log file yang terpisah untuk mencari sumber kesalahan.
2. **Ketergantungan API yang Rumit (Dependency Hell)**:
   Meskipun teorinya *loose coupling*, jika pembagian service salah, perubahan kecil di satu service dapat memicu efek domino yang mengharuskan kita memperbarui kontrak API di sepuluh service lainnya secara bersamaan.
3. **Fragmentasi Pengetahuan**:
   Setiap developer hanya memahami bagian kecil dari sistem, sehingga tidak ada lagi anggota tim yang memahami bagaimana sistem FTGO bekerja secara menyeluruh (kehilangan perspektif holistik).

---

### 30. Apa yang dimaksud loosely coupling dan bagaimana dampaknya terhadap maintainability?

* **Loosely Coupling (Kelonggaran Hubungan)**:
  Prinsip desain di mana komponen-komponen penyusun sistem dirancang sedemikian rupa sehingga ketergantungan antar komponen tersebut sangat minim. Setiap service berinteraksi hanya melalui kontrak antarmuka (API) publik yang disepakati bersama tanpa perlu tahu bagaimana logika internal service lain ditulis.

* **Dampaknya terhadap Maintainability**:
  Sangat positif. Loosely coupling memberikan kebebasan bagi developer untuk merombak total logika internal, mengganti pustaka framework, atau mendesain ulang database di dalam `Accounting Service` secara mandiri. Selama input dan output API yang dihasilkan tetap sesuai kontrak asli, service lain yang memanggilnya tidak akan mengalami error dan tidak membutuhkan perubahan kode sama sekali.

---

### 31. Bagaimana API Gateway membantu maintainability sistem?

API Gateway bertindak sebagai pintu masuk tunggal (*reverse proxy*) yang menyembunyikan arsitektur microservices internal dari aplikasi klien (Mobile/Web):

1. **Abstraksi Lokasi Jaringan**:
   Klien tidak perlu tahu alamat IP asli atau port dari masing-masing microservice internal. Klien hanya memanggil satu alamat domain gateway (misal `api.ftgo.com`). Hal ini mempermudah pemeliharaan karena jika kita memindahkan, membagi, atau menggabungkan service internal di belakang layar, kita tidak perlu memperbarui kode di aplikasi mobile pengguna.
2. **Sentralisasi Fitur Keamanan**:
   Tugas-tugas umum seperti verifikasi token keamanan (JWT), pembatasan akses (*rate limiting*), dan logging lalu lintas dipusatkan di tingkat gateway. Developer microservice internal bisa fokus menulis logika bisnis murni tanpa perlu mengulang-ulang penulisan kode keamanan di setiap service.

---

### 32. Bagaimana versioning API menjaga maintainability dan kompatibilitas sistem?

* **Versioning API**:
  Praktik memberikan tanda versi pada alamat akses API (misalnya mengubah `/v1/orders` menjadi `/v2/orders` ketika terjadi perubahan struktur data yang besar).

* **Menjaga Kompatibilitas**:
  1. Menghindari kerusakan sistem (*breaking changes*) pada aplikasi klien. Ketika kita merilis fitur baru yang mengubah format input pembuatan pesanan, kita meluncurkan endpoint `/v2/orders`.
  2. Aplikasi mobile versi lama milik pelanggan yang belum diupdate di Play Store/App Store tetap dapat bertransaksi menggunakan alamat `/v1/orders` secara normal.
  3. Hal ini memberi waktu bagi tim bisnis untuk menghentikan dukungan versi lama secara bertahap (*deprecation period*) tanpa mengganggu kelangsungan operasional transaksi harian.

---

### 33. Jelaskan peran OpenAPI/Swagger dalam maintainability FTGO!

* **Penyedia Dokumentasi Interaktif**:
  OpenAPI (Swagger) menyediakan spesifikasi standar untuk mendokumentasikan RESTful API secara otomatis langsung dari kode program Java.

* **Peran OpenAPI dalam Maintainability**:
  1. **Dokumentasi Sebagai Kontrak Kerja**: Menjadi satu-satunya sumber kebenaran (*single source of truth*) yang mendefinisikan parameter input, tipe data, dan format respon dari setiap service. Hal ini meminimalkan kesalahpahaman komunikasi antartim developer.
  2. **Pembuatan Kode Otomatis (Code Generation)**: Pengembang lain dapat menggunakan file spesifikasi Swagger untuk menghasilkan kode pemanggil API (*client SDK*) secara otomatis di berbagai bahasa pemrograman, mengurangi kesalahan pengetikan manual.
  3. **Uji Coba Langsung**: Menyediakan antarmuka web (Swagger UI) bagi tim tester untuk menguji fungsionalitas API secara langsung tanpa perlu menulis script pengujian tambahan.

---

### 34. Jelaskan perbedaan Continuous Integration, Continuous Delivery, dan Continuous Deployment!

* **Continuous Integration (CI - Integrasi Berkelanjutan)**:
  Fokus pada otomatisasi pengujian kode. Setiap kali developer mengunggah kode baru ke repositori Git, sistem otomatis akan melakukan kompilasi (*build*) dan menjalankan serangkaian pengujian (*unit testing*) untuk memastikan tidak ada kode baru yang merusak fitur lama.
* **Continuous Delivery (CD - Pengiriman Berkelanjutan)**:
  Kelanjutan dari CI. Setelah kode lolos pengujian otomatis, sistem akan mengemas aplikasi (misal membuat Docker Image) dan menyiapkannya ke lingkungan yang siap dirilis ke server produksi. Namun, proses pemindahan aktual ke server produksi tetap membutuhkan persetujuan manual (menekan tombol tombol "Deploy" oleh tim operasi).
* **Continuous Deployment (CD - Penerapan Berkelanjutan)**:
  Langkah otomatisasi penuh tanpa campur tangan manusia. Setiap kode yang berhasil lolos dari seluruh tahapan pengujian di pipeline CI secara otomatis langsung dideploy ke server produksi aktif saat itu juga.

---

### 35. Mengapa CI/CD lebih penting pada microservices dibanding monolitik?

* **Jumlah Komponen yang Sangat Banyak**:
  Pada monolitik, kita hanya mengelola satu siklus build dan satu proses deployment. Pada microservices FTGO, kita memiliki banyak service terpisah dengan siklus hidupnya masing-masing. Melakukan build, pengujian integrasi, pembungkusan ke kontainer, dan deployment secara manual untuk setiap service akan menghabiskan waktu kerja tim dan sangat rawan kesalahan penulisan perintah.
* **Otonomi Rilis Tim**:
  CI/CD otomatis mempermudah tim pengembang `Kitchen Service` untuk meluncurkan perbaikan bug mereka sendiri ke server produksi dalam hitungan menit tanpa harus menunggu atau berkoordinasi dengan tim `Order Service` yang sedang mengerjakan fitur lain.

---

### 36. Gambarkan alur CI/CD ideal FTGO dari commit hingga deployment Kubernetes!

```mermaid
graph TD
    A[Developer Push Kode ke Git] -->|Trigger Webhook| B(CI Server: GitHub Actions / Jenkins)
    B --> C{Linter & Unit Test}
    C -->|Gagal| D[Kirim Notifikasi Error ke Slack/Developer]
    C -->|Sukses| E(Kompilasi File .jar Java)
    E --> F(Build Docker Image Baru)
    F --> G(Push Image ke Amazon ECR Registry)
    G --> H{Jalankan Integration & Contract Test}
    H -->|Sukses| I[Update File Manifest Kubernetes / GitOps Repositori]
    I --> J(GitOps Tool: ArgoCD mendeteksi perubahan manifest)
    J --> K[ArgoCD melakukan Rolling Update ke Kubernetes Cluster]
    K --> L[Jalankan Smoke Test & Aktifkan Monitoring Grafana]
```

---

### 37. Bagaimana pipeline CI/CD memastikan perubahan pada Kitchen Service tidak merusak service lain?

Pipeline CI/CD menggunakan beberapa lapis pengujian otomatis untuk menjamin keamanan integrasi:

1. **Contract Testing (Pengujian Kontrak)**:
   Menggunakan alat seperti *Pact*. Sebelum `Kitchen Service` selesai dibuild, pipeline menguji apakah respon API versi terbaru dari `Kitchen Service` masih sesuai dengan struktur data yang diharapkan oleh layanan konsumennya (seperti `Order Service`). Jika ada perubahan struktur yang merusak (*breaking change*), build akan otomatis digagalkan.
2. **Integration Testing di Lingkungan Staging**:
   Pipeline secara otomatis mendeploy image baru `Kitchen Service` ke lingkungan replika staging (yang terhubung dengan database tiruan dan Kafka) lalu menjalankan skenario transaksi end-to-end (simulasi alur pemesanan lengkap) untuk memverifikasi kelancaran alur komunikasi data antar layanan.

---

### 38. Apa fungsi automated testing dalam pipeline CI/CD FTGO?

* **Uji Kelayakan Rilis yang Objektif**:
  Bertindak sebagai gerbang pengawas kualitas otomatis yang mencegah kode cacat/bug masuk ke lingkungan produksi.
* **Kecepatan Feedback**:
  Developer langsung mengetahui jika kode baru yang mereka tulis merusak fitur lain hanya dalam waktu hitungan menit setelah melakukan push ke Git (*fail-fast*), tanpa perlu menunggu laporan dari tim QA manual.
* **Dokumentasi Perilaku Aplikasi**:
  Kumpulan tes otomatis juga berfungsi sebagai dokumentasi hidup yang menjelaskan bagaimana fitur aplikasi seharusnya berperilaku saat menerima berbagai jenis input data.

---

### 39. Jelaskan tujuan tahapan Commit, Build, Unit Test, Container Build, Integration Test, Deploy Staging, dan Deploy Production!

1. **Commit**: Menyimpan perubahan kode sumber lokal ke repositori Git pusat untuk mencatat riwayat perubahan dan kolaborasi tim.
2. **Build**: Menerjemahkan kode sumber Java menjadi file biner siap pakai (seperti file `.jar`) serta memeriksa kesalahan penulisan kode (*syntax error*).
3. **Unit Test**: Menguji fungsi-fungsi kode terkecil secara terisolasi (menggunakan *mocking* untuk database/jaringan) guna memastikan logika matematika dan logika bisnis dasar di dalam satu fungsi berjalan dengan benar.
4. **Container Build**: Mengemas file biner hasil kompilasi beserta runtime Java ke dalam sebuah Docker Image agar siap dijalankan di platform mana pun secara konsisten.
5. **Integration Test**: Menguji apakah modul-modul internal dapat bekerja sama dengan baik saat berinteraksi dengan infrastruktur eksternal seperti database MySQL asli atau pengiriman pesan lewat Kafka.
6. **Deploy Staging**: Menerapkan kontainer aplikasi ke lingkungan replika produksi (Staging/Sandbox) agar tim QA atau pemilik produk dapat melakukan pengujian akhir.
7. **Deploy Production**: Meluncurkan versi aplikasi terbaru ke server produksi utama agar bisa langsung dinikmati oleh pelanggan nyata.

---

### 40. Apa risiko deployment manual tanpa pipeline CI/CD?

1. **Kesalahan Manusia (Human Error)**:
   Developer atau tim operasi rawan melakukan kesalahan ketik perintah shell, lupa mengatur variabel lingkungan (*environment variables*), atau salah menyalin file konfigurasi database yang bisa menyebabkan aplikasi crash seketika saat diluncurkan.
2. **Inkonsistensi Antar Lingkungan**:
   Aplikasi berjalan sukses di laptop developer tetapi gagal di server produksi karena perbedaan kecil dalam sistem operasi, versi Java, atau konfigurasi folder yang luput dari pemeriksaan manual.
3. **Waktu Pemulihan yang Lambat**:
   Jika terjadi masalah saat rilis di tengah malam, proses pencarian kesalahan dan pengembalian ke versi lama (*rollback*) secara manual membutuhkan waktu yang sangat lama, memperpanjang durasi mati sistem (*downtime*) yang merugikan bisnis.

---

### 41. Jelaskan penerapan Blue-Green Deployment pada FTGO beserta kelebihan dan kekurangannya!

* **Penerapan**:
  Menyediakan dua lingkungan produksi yang identik secara fisik: **Blue** (versi aktif saat ini yang melayani trafik pengguna) dan **Green** (versi baru yang akan dideploy).
  1. Rilis versi terbaru FTGO ke lingkungan **Green**.
  2. Lakukan pengujian akhir di lingkungan Green secara internal.
  3. Setelah dinyatakan aman, ubah arah lalu lintas jaringan pada penyeimbang beban (*Load Balancer*) dari Blue ke Green secara instan.
  4. Lingkungan Blue dimatikan atau disimpan sebagai cadangan untuk rilis berikutnya.

* **Kelebihan**:
  * **Zero Downtime**: Pengalihan trafik terjadi seketika, sehingga pengguna tidak merasakan adanya gangguan layanan saat proses update dilakukan.
  * **Rollback Instan**: Jika terdeteksi bug pada versi Green pasca peralihan, kita tinggal mengarahkan kembali Load Balancer ke lingkungan Blue yang masih menyala.

* **Kekurangan**:
  * **Biaya Infrastruktur Tinggi**: Membutuhkan kapasitas server dua kali lipat selama proses deployment berlangsung karena kedua lingkungan harus aktif secara bersamaan.

---

### 42. Jelaskan penggunaan Canary Deployment saat upgrade Order Service!

* **Penerapan**:
  Merilis versi terbaru `Order Service` (v2) secara bertahap kepada sebagian kecil kelompok pengguna terlebih dahulu sebelum diluncurkan ke seluruh sistem.

* **Mekanisme Kerja**:
  1. Awalnya, Kubernetes Load Balancer dikonfigurasi untuk mengarahkan 95% trafik pengguna ke pod `Order Service` versi lama (v1) dan 5% trafik ke pod versi baru (v2).
  2. Sistem pemantauan secara intensif menganalisis metrik kesehatan pod v2 (memantau apakah ada lonjakan error rate HTTP 5xx atau penggunaan memori berlebih).
  3. Jika pod v2 terbukti berjalan stabil dan tidak memicu error bagi 5% pengguna tersebut, persentase trafik secara bertahap dinaikkan (misal menjadi 25%, 50%, lalu 100%).
  4. Setelah seluruh trafik beralih ke v2, pod v1 dinonaktifkan sepenuhnya. Metode ini membatasi dampak kegagalan jika ternyata versi baru memiliki bug tersembunyi.

---

### 43. Mengapa rollback otomatis penting pada deployment FTGO?

* **Mengurangi Dampak Finansial**:
  FTGO adalah aplikasi transaksi langsung. Setiap menit aplikasi mengalami gangguan (misal pengguna gagal membayar makanan karena bug rilis), perusahaan akan langsung kehilangan pendapatan nyata dan merusak reputasi di mata pelanggan serta restoran mitra.
* **Kecepatan Tindakan Pemulihan**:
  Deteksi masalah secara manual dan keputusan rapat tim untuk melakukan rollback membutuhkan waktu yang berharga. Rollback otomatis yang dijalankan oleh mesin (misalnya dipicu oleh deteksi metrik kegagalan di Kubernetes) dapat mengembalikan aplikasi ke versi stabil sebelumnya dalam hitungan detik tanpa perlu menunggu kehadiran manusia.

---

### 44. Bagaimana CI/CD dan observability digunakan untuk mendeteksi peningkatan error rate?

* **Kolaborasi Otomatis**:
  1. Selama proses deployment baru berlangsung, sistem **CI/CD** (misalnya ArgoCD) mendeploy pod baru dan memberi label versi unik pada metrik aplikasi.
  2. Alat **Observability** (seperti Prometheus dan Grafana) memantau metrik kesehatan aplikasi secara real-time, khususnya rasio kegagalan HTTP (*HTTP error rate*).
  3. Jika setelah proses rilis versi baru terdeteksi adanya lonjakan error rate melebihi ambang batas toleransi (misalnya tingkat kegagalan HTTP > 1% dari total request), sistem pemantauan akan mengirimkan sinyal tanda bahaya melalui *webhook* ke sistem CD.
  4. Sistem CD merespons sinyal tersebut dengan membatalkan deployment baru yang sedang berjalan dan langsung melakukan *auto-rollback* ke versi stabil sebelumnya.

---

### 45. Rancang strategi scalability FTGO untuk menangani trafik 10 kali lipat dalam dua tahun!

1. **Modernisasi Database Relasional**:
   Migrasi database lokal ke solusi cloud terkelola seperti **Amazon Aurora** yang mendukung penyesuaian spesifikasi otomatis (*Aurora Serverless*) dan pembuatan replika baca (*Read Replicas*) secara instan untuk mendistribusikan beban kueri.
2. **Optimalisasi Lapisan Caching Multi-Level**:
   Gunakan CDN (seperti Amazon CloudFront) untuk mengamankan data statis (gambar restoran, file web frontend). Pasang kluster **Redis** di depan database microservices untuk menyimpan data yang berulang kali diakses namun jarang berubah (seperti daftar menu makanan dan profil restoran).
3. **Penerapan Event-Driven Skala Tinggi**:
   Pastikan seluruh komunikasi transaksi penting (seperti status pengantaran dan pembaruan dapur) dialirkan secara asinkron melalui kluster **Apache Kafka** yang dipartisi dengan baik agar tidak membebani transaksi database utama secara sinkron.
4. **Kubernetes Autoscaling Berbasis Event**:
   Konfigurasikan **KEDA** (Kubernetes Event-driven Autoscaling) pada kluster Kubernetes. KEDA memungkinkan pod aplikasi untuk di-scale secara dinamis berdasarkan metrik eksternal (seperti jumlah antrean pesan pesanan di Kafka), bukan hanya mendeteksi beban CPU server host.

---

### 46. Evaluasi trade-off antara Scalability, Maintainability, dan Operational Complexity!

* **Scalability (Skalabilitas)**:
  Menuntut sistem dipecah menjadi banyak komponen mandiri (microservices) dan datanya didesentralisasikan agar beban kerja dapat didistribusikan ke banyak server. Hal ini memberikan kemampuan skala sistem yang sangat tinggi.
* **Maintainability (Kemudahan Pemeliharaan)**:
  Di satu sisi terbantu karena basis kode tiap layanan menjadi kecil dan fokus domainnya jelas. Namun, kemudahan pemeliharaan dapat menurun jika jumlah service terlalu banyak (*nanoservices*) karena sulitnya melacak aliran data dan mengelola versi integrasi.
* **Operational Complexity (Kompleksitas Operasional)**:
  Meningkat secara drastis. Kita harus mengelola banyak database terpisah, jaringan komunikasi antar layanan, konfigurasi orkestrasi Kubernetes, pipeline CI/CD yang banyak, serta sistem observabilitas terdistribusi. Hal ini menuntut adanya tim operasi (DevOps) khusus dan biaya infrastruktur cloud yang lebih mahal.
* **Kesimpulan Trade-off**:
  Untuk mendapatkan skalabilitas yang sangat tinggi demi melayani jutaan transaksi, kita harus rela menukarnya dengan peningkatan kompleksitas operasional di awal serta kedisiplinan tinggi dalam menjaga batas-batas rancangan microservices agar kemudahan pemeliharaan tetap terjaga.

---

### 47. Apakah microservices dan Kubernetes tepat untuk startup kecil dengan 5 developer dan 1.000 pengguna aktif?

* **Jawaban**: **Tidak Tepat**.
* **Argumentasi Teknis**:
  1. **Pemborosan Waktu Tim (Overhead Fokus)**: Dengan hanya 5 developer, fokus utama startup haruslah pada penemuan bentuk produk (*product-market fit*) dan kecepatan merilis fitur baru ke pasar. Menggunakan Kubernetes dan microservices akan memaksa tim menghabiskan 50% waktu kerjanya hanya untuk mengelola konfigurasi infrastruktur cloud, jaringan, pipeline CI/CD, dan sinkronisasi database.
  2. **Biaya Finansial yang Tidak Perlu**: Kluster Kubernetes minimal membutuhkan beberapa server master dan pekerja (*node*) agar dapat berjalan dengan andal. Biaya ini jauh lebih mahal dibandingkan menyewa satu server virtual kecil (VPS) untuk menjalankan aplikasi monolitik tunggal.
  3. **Rekomendasi Terbaik**: Mulailah dengan arsitektur **Modular Monolith** (satu aplikasi terpadu tetapi struktur kodenya dibagi dalam modul-modul yang rapi). Ketika pengguna telah mencapai ratusan ribu dan tim developer telah bertambah besar, barulah modul-modul tersebut dipisahkan menjadi microservices.

---

### 48. Atribut kualitas apa yang paling meningkat setelah migrasi ke microservices? Berikan justifikasi!

* **Atribut Kualitas Utama**: **Deployability (Kemudahan Rilis)** dan **Modifiability (Kemudahan Modifikasi)**.
* **Justifikasi**:
  * **Deployability**:
    Setiap tim pengembang memiliki kebebasan untuk merilis perbaikan bug kecil atau fitur tambahan pada layanan miliknya secara mandiri kapan saja ke server produksi. Proses deployment ini terisolasi dan tidak menuntut aplikasi secara keseluruhan untuk dimatikan atau dideploy ulang, mempercepat siklus rilis dari hitungan bulan menjadi beberapa kali dalam sehari.
  * **Modifiability**:
    Pemisahan kode berdasarkan domain bisnis yang jelas (*Bounded Context*) membatasi ruang lingkup modifikasi program. Pengembang dapat mendesain ulang skema database restoran atau memperbarui versi framework di dalam `Restaurant Service` secara bebas tanpa khawatir memicu kegagalan sistem pada fitur pembayaran di `Accounting Service`.

---

### 49. Rancang pipeline DevOps lengkap yang mendukung testing, deployment, rollback, dan monitoring.

Alur kerja pipeline DevOps FTGO yang terintegrasi dirancang sebagai berikut:

1. **Pilar Pengujian (Testing)**:
   * Setiap *developer* melakukan push kode ke Git, memicu pipeline di GitHub Actions.
   * Pipeline menjalankan pemeriksaan penulisan kode (*Linter*), pengujian unit (*Unit Test*), dan analisis kualitas kode (SonarQube).
   * Menjalankan *Contract Test* (menggunakan Pact) untuk menjamin kompatibilitas API antar service.
2. **Pilar Penyebaran (Deployment)**:
   * Jika seluruh tes lolos, pipeline secara otomatis mengompilasi kode Java dan membungkusnya menjadi Docker Image, lalu mendorongnya ke Amazon ECR.
   * Menggunakan model **GitOps** dengan alat **ArgoCD**. Perubahan konfigurasi versi image pada repositori manifes Kubernetes akan memicu ArgoCD untuk melakukan deployment baru secara otomatis ke kluster Amazon EKS menggunakan strategi *Canary Deployment* (mengarahkan trafik awal sebesar 5%).
3. **Pilar Pemantauan (Monitoring)**:
   * Layanan Prometheus mengumpulkan metrik performa aplikasi secara real-time, dipadukan dengan Grafana untuk visualisasi dashboard dan Jaeger untuk pelacakan transaksi terdistribusi.
4. **Pilar Pembatalan (Rollback)**:
   * Jika dashboard Grafana mendeteksi adanya lonjakan error rate (misal HTTP 5xx melebihi 1%) selama masa pemantauan Canary, webhook dari Grafana Alerts akan mengirimkan instruksi ke ArgoCD untuk otomatis membatalkan peluncuran dan mengembalikan (*rollback*) versi pod ke rilis stabil sebelumnya dalam hitungan detik.

---

### 50. Apakah manfaat microservices FTGO sebanding dengan kompleksitas tambahan yang muncul?

* **Jawaban**: **Ya, Sebanding (dengan Syarat Skala Bisnis Telah Memadai)**.
* **Penjelasan**:
  * Jika FTGO adalah aplikasi berskala nasional dengan jutaan transaksi harian, ribuan restoran mitra, dan dikembangkan oleh tim besar berisi puluhan atau ratusan developer, maka kompleksitas tambahan ini **sangat sebanding**. Otonomi tim untuk merilis kode secara mandiri, ketahanan aplikasi terhadap crash lokal (*fault isolation*), dan fleksibilitas scaling secara horizontal sangat krusial untuk mempertahankan kelangsungan bisnis skala besar.
  * Namun, jika aplikasi FTGO masih berskala kecil, penggunanya sedikit, dan dikembangkan oleh tim developer kecil, maka kompleksitas microservices ini **tidak sebanding** dan justru akan menjadi beban operasional yang memperlambat inovasi produk. Untuk skala kecil, arsitektur monolitik jauh lebih efisien.
