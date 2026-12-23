# 🐷 Celenganku

### Tracker uang ringan buat HP lama — catat cepat, offline jalan, online nyambung.

![Versi](https://img.shields.io/badge/versi-1.0-blue)
![Android](https://img.shields.io/badge/Android-8.0%2B-green)
![Ukuran APK](https://img.shields.io/badge/APK-~185_KB-orange)
![Lisensi](https://img.shields.io/badge/lisensi-MIT-yellow)

**Celenganku** adalah aplikasi pencatat pemasukan, pengeluaran, saldo
akun, dan target tabungan untuk Android. Dibuat native dengan Java dan
hanya framework Android — tanpa library tambahan — supaya tetap ringan
di HP lama, termasuk Android 10. Ukuran APK-nya hanya sekitar 185 KB.

Banyak aplikasi keuangan terasa berat, ramai, dan memaksa pengguna
selalu online. Celenganku mengambil jalan sebaliknya: **offline-first**.
Tanpa login dan tanpa internet pun semua fitur lokal tetap jalan penuh.
Kalau kamu mau, login mengaktifkan **sinkron online opsional**, sehingga
data bisa tersambung ke asistenmu — misalnya kamu cukup bilang lewat
WhatsApp/Muse, *"beli nasi sayur 12 ribu pakai BRI"*, lalu transaksinya
muncul di aplikasi dan saldo ikut berubah.

> Saya menggunakan sedikit bantuan dari asisten saya untuk mengembangkan
> aplikasi ini, dan saya ingin memperingan pengguna agar perangkat tidak
> lemot dan lag.
>
> — Abin, © 2026

## Kenapa Celenganku?

- **Ringan beneran** — APK ~185 KB, native Java, tanpa library berat,
  animasi pembuka logo koin Rp zoom, goyang/getar, koin uang keluar
  menyebar lalu fade ke background tema pengguna, sekitar 1,2 detik
  (ketuk untuk melewati, reduced motion hanya fade kecil).
- **Offline-first** — catat transaksi dan tabungan kapan pun, bahkan
  tanpa sinyal. Perubahan dikirim menyusul saat online lagi.
- **Sinkron online opsional** — daftar akun sendiri, data tiap pengguna
  terpisah dan dijaga Row Level Security.
- **Bisa dicatat asisten** — hubungkan Muse pakai QR, lalu catat lewat
  chat/WhatsApp tanpa membuka aplikasi.
- **Aman di HP** — kunci PIN + sidik jari, data lokal
  terenkripsi AES-256-GCM, backup terenkripsi password.
- **Nyaman dipakai** — tema Sistem/Gelap/Terang, ukuran font slider,
  Bahasa Indonesia, Rupiah, aksesibilitas TalkBack, target sentuh
  ≥48dp.

## Fitur utama

| Fitur | Keterangan |
|---|---|
| 💰 Saldo & akun | Total uang, Tunai, BRI, ShopeePay, GoPay, SeaBank, Bank Jago, PayPal, plus tambah bank/e-wallet sendiri |
| 📝 Catat transaksi | Masuk/keluar, pilihan cepat kategori & akun berikon, tambah kategori/akun langsung dari form, tombol cepat 000/0000 |
| 🐷 Target tabungan | Banyak target, setor/tarik terikat transaksi, progress, foto barang opsional |
| ☁️ Sinkron online | Opsional lewat Supabase; offline tetap bisa, konflik tidak ditimpa diam-diam |
| 🤖 Asisten WhatsApp/Muse | Hubungkan pakai QR rahasia; asisten bisa mencatat dan membaca saldo sesuai izin token |
| 🔐 Kunci aplikasi | PIN 4–8 angka + sidik jari, jeda kunci |
| 🇮🇩 Bahasa & mata uang | Bahasa Indonesia dan Rupiah (Rp) |
| ⚙️ Setting | Kunci PIN dan sidik jari, jeda kunci, tema, ukuran huruf |
| 🗑️ Hapus akun | Hapus akun online tinggal pencet, data di HP tetap ada |
| 💾 Backup | Simpan atau pulihkan data lewat file terenkripsi password |

## Mulai cepat

1. **Install** APK Celenganku di HP Android 8.0 ke atas
   (lihat [Cara install](#cara-install--update-di-hp-android-10)).
2. **Langsung pakai** tanpa daftar — atur saldo awal akunmu, lalu catat
   transaksi pertama.
3. **Mau sinkron?** Buka menu hamburger → **Login & sinkron online** →
   daftar dengan email + password, konfirmasi email bila diminta, lalu
   masuk.
4. **Mau dicatat asisten?** Setelah login, buka **Asisten WhatsApp** →
   **Hubungkan ke Muse pakai QR**, lalu kirim QR/token rahasia itu
   **hanya ke Muse kamu sendiri**.

Detail lengkapnya ada di bagian-bagian di bawah: install, kunci
aplikasi, login & sinkron, QR Muse, fitur lokal,
privasi, dan build ulang.

Kode sumber berlisensi MIT (lihat [`LICENSE`](LICENSE)).

## Cara install / update di HP (Android 10)

1. Unduh file `Celenganku-1.0.apk` ke HP.
2. Buka file-nya dari notifikasi unduhan atau aplikasi Files / File
   Manager.
3. Kalau muncul "Install unknown apps / Instal aplikasi tidak dikenal",
   tap **Settings / Setelan**, nyalakan **Allow from this source /
   Izinkan dari sumber ini** untuk aplikasi yang kamu pakai membuka APK
   (mis. Chrome atau Files), lalu kembali.
4. Tap **Install / Instal**. Kalau Play Protect memberi peringatan
   karena aplikasi ini belum dari Play Store, tap **More details /
   Detail selengkapnya** lalu **Install anyway / Tetap instal**.
5. Tap **Open / Buka**. Ikon **Celenganku** (koin Rp) muncul di daftar
   aplikasi; kalau belum ada di layar utama, tahan ikonnya di daftar
   aplikasi lalu seret ke layar utama.

Update versi baru menimpa versi lama tanpa uninstall (tanda tangan
sama): data lokal, PIN, dan sidik jari tetap ada. APK ini ditandatangani
kunci debug untuk install langsung (sideload); **belum ada di Play
Store** — untuk Play Store perlu kunci rilis sendiri dan AAB.

## Bahasa & mata uang

Celenganku di GitHub ini khusus untuk pengguna Indonesia: tampilannya
Bahasa Indonesia dan nominalnya Rupiah (Rp).

## Kunci aplikasi

PIN 4–8 angka + sidik jari sekali sentuh (PIN cadangan). Di menu
**Privasi** ada **Jeda kunci**: *Sampai layar dimatikan* (default),
*Langsung*, *1 menit*, *5 menit*, *30 menit*. Keluar aplikasi lalu
masuk lagi dalam jeda itu langsung terbuka tanpa PIN/sidik jari.
Khusus *Sampai layar dimatikan*: selama layar HP masih menyala,
menutup aplikasi, membuka aplikasi lain, lalu membuka Celenganku
lagi tidak meminta PIN/sidik jari. PIN/sidik jari baru diminta
sesudah layar dimatikan/dikunci, HP restart, atau jeda menit lewat.
Catatan jujur: bila proses aplikasi sudah benar-benar dibunuh
Android sebelum layar dimatikan, Android tidak memberi riwayat
layar mati ke aplikasi ringan ini, jadi pada kasus itu layar mati
bisa tidak tercatat. Ada tombol **Kunci
sekarang**. 5x PIN salah = tunggu 30 detik, naik sampai maksimal
5 menit. PIN tidak disimpan sebagai teks biasa, hanya hash PBKDF2 +
salt di HP ini.

## Login & sinkron online

Buka menu hamburger → **Login & sinkron online** (atau tap profil di
atas). Login ini masuk ke **backend Supabase bersama bawaan aplikasi
ini** (project Supabase Celenganku, paket Free), **bukan server milikmu
sendiri**. Temanmu bisa daftar akun sendiri di backend yang sama; data
tiap akun dipisah dan dijaga **Row Level Security**, jadi akun lain
tidak bisa membaca datamu.

- **Daftar / masuk**: email + password (min. 6 karakter). Kalau
  konfirmasi email aktif di server, setelah daftar kamu harus tap link
  di inbox dulu, lalu masuk.
- **Offline tetap bisa**: catat manual kapan pun tanpa internet.
  Perubahan ditandai belum terkirim dan dikirim saat online lagi.
  Sinkron berjalan saat login, aplikasi dibuka, kembali ke aplikasi,
  beberapa detik setelah perubahan, saat jaringan kembali tersedia
  selagi aplikasi di depan, atau manual lewat tombol **Sinkron
  sekarang**.
- **Lupa password**: tombol **Lupa password?** meminta server mengirim
  email pemulihan (pesannya sengaja umum). Password baru dibuat lewat
  tautan di email itu (di browser), bukan di dalam aplikasi; setelah
  itu masuk lagi di aplikasi.
- **Yang disinkronkan hanya** akun (nama + saldo awal), transaksi,
  tabungan (tanpa foto), dan kategori kustom + penanda kategori yang
  dihapus. PIN/hash/salt, sidik jari, foto tabungan, tema/font,
  jeda kunci, sembunyikan saldo, email sebagai data, sesi
  login, password, dan token asisten asli **tidak pernah dikirim**.
- **Pertama kali login / konflik / ganti akun**: aplikasi tidak menimpa
  diam-diam. Kalau data HP dan data online sama-sama ada atau berubah
  bersamaan, muncul dialog pilihan **Pakai data HP / Pakai data online
  / Batal** dengan ringkasan jumlah data. Sinkron memakai satu baris
  data per akun dengan nomor versi (bukan gabung per transaksi).
- **Keluar (logout)** tidak menghapus data di HP.

### Hubungkan ke Muse pakai QR (Asisten WhatsApp)

Menu hamburger → **Asisten WhatsApp** → tombol **Hubungkan ke Muse
pakai QR** (harus sudah login). Aplikasi membuat token asisten baru
lewat jalur yang sama seperti token manual: QR besar tampil sekali
berisi payload `CELENGANKU_CLAUDE_TOKEN_V1` + token, lengkap dengan
peringatan rahasia, tombol **Salin token**, dan **Salin panduan buat
Muse** (panduan siap tempel yang juga berisi token). Kirim QR/token
**hanya ke Muse kamu sendiri**, jangan bagikan ke orang lain: siapa
pun yang memegangnya bisa membaca/mengubah data keuangan akun itu lewat
asisten — jaga seperti password. Di server hanya sidik SHA-256 token
yang disimpan; token asli tidak disimpan di HP, backup, atau log.
Membuat token/QR baru mencabut yang lama; tombol **Cabut token
asisten** di menu Login & sinkron online menghapusnya. Khusus dialog QR/token ini screenshot diizinkan agar QR bisa
langsung dikirim ke Muse kamu sendiri; layar saldo dan akun online
lain tetap dilindungi `FLAG_SECURE`, dan perlindungan dipulihkan
setelah dialog QR ditutup. Screenshot QR itu rahasia seperti
password, jangan kirim ke orang lain. Token yang tersalin di
clipboard juga tetap rahasia.

### Backend sendiri (self-host) & hapus akun

- **Hapus akun tinggal pencet.** Di profil menu hamburger dan menu Login & sinkron online ada
  tombol merah **Hapus akun**. Pencet, baca peringatan, masukkan
  password sekali, lalu pencet **Hapus permanen** (atau **Batal**).
  Akun dan semua data online terhapus permanen dari server tanpa
  perlu minta pengelola; data di HP tetap ada. Menghapus data di
  menu Privasi hanya menghapus data di HP ini.
- Mau backend sendiri? Build ulang dari kode sumber ini, ganti URL +
  publishable key di
  `app/src/main/java/id/abin/celenganku/SyncConfig.java` ke project
  Supabase kamu, lalu jalankan [`supabase/schema.sql`](supabase/schema.sql)
  manual di project itu (file schema tidak dijalankan otomatis oleh
  aplikasi). Publishable key memang untuk klien; **jangan** pernah
  menaruh service_role/secret key di aplikasi/repo.

## Fitur lokal

- Total uang + kartu akun/bank: Tunai, BRI, ShopeePay, GoPay,
  SeaBank, Bank Jago, PayPal (nama teks + ikon generik, bukan logo
  resmi), bisa tambah bank/e-wallet sendiri dengan saldo awal, tap
  buat menyaring transaksi, tahan buat ubah saldo awal. Tab bawah
  **Akun** dan menu **Kelola akun** adalah daftar yang sama.
  Tambah akun punya pilihan cepat Tunai, BRI, BCA, Mandiri, BNI, BSI,
  ShopeePay, GoPay, DANA, OVO, SeaBank, Bank Jago, Jenius, blu,
  LinkAja, dan PayPal. Akun yang sudah ada tidak ditampilkan lagi di
  pilihan cepat; kalau akun itu dihapus, pilihan cepatnya muncul lagi.
  Semua akun dan Tabungan adalah menu tetap. Hapus akun ada tombolnya
  di Kelola akun, dengan konfirmasi saldo, jumlah transaksi, dan
  dampaknya ke total uang; akun lain tetap aman.
- Catat transaksi masuk/keluar: nominal (+ tombol cepat 000/0000),
  catatan, kategori dan akun dipilih lewat pilihan cepat berikon.
  Di pilihan cepat ada **Tambah kategori** dan **Tambah akun**; yang
  baru langsung terpilih. Kategori buatanmu bisa diubah namanya atau
  dihapus dengan menahannya (ada petunjuknya di form). Hapus transaksi:
  tahan lalu geser ke kiri melewati ambang =
  konfirmasi yakin hapus (batal baris kembali, yakin hapus +
  bilah **Urungkan**); tahan/TalkBack = dialog konfirmasi juga. Indikator warna Catatan transaksi/Tabungan bisa
  ditahan lalu digeser mengikuti jari ke kanan/kiri, lempar cepat
  untuk pindah, lepas di tengah akan menempel ke sisi terdekat; tap
  tetap bisa. Login tergantung pengguna dan tidak wajib: tanpa login
  semua fitur lokal jalan penuh, login hanya untuk sinkron online.
- Tabungan target banyak item: nama, harga target, setor, tarik,
  progress, edit/hapus per item, foto barang opsional. Setor/tarik
  terikat ke transaksinya; hapus target bisa mengembalikan uang
  terkumpul ke akun pilihan.
- Menu hamburger dari kanan: profil + status online, Login & sinkron
  online, Setting hanya Kunci PIN dan sidik jari, Jeda kunci, Tema Sistem/Gelap/Terang, dan Ukuran font slider 85 sampai 125 persen, Kelola akun, Asisten WhatsApp, Backup & pulihkan, Privasi, About.
- Enkripsi data lokal AES-256-GCM (kunci di Android Keystore), backup
  aplikasi dimatikan (`allowBackup=false`). Ikon mata menyembunyikan
  semua nominal.
- Backup & pulihkan: export file terenkripsi password (PBKDF2 +
  AES-256-GCM) lewat pemilih file Android, tanpa izin storage.
  PIN/sidik jari/jeda kunci/sesi online/token tidak ikut backup; saat
  memulihkan, kunci HP ini tetap dipakai.

## Privasi & batasan jujur

- Tanpa login, tidak ada data yang dikirim ke mana pun. Izin INTERNET
  hanya untuk sinkron/login/token; ACCESS_NETWORK_STATE hanya untuk
  tahu jaringan kembali tersedia (tidak membaca nama Wi-Fi/SSID atau
  lokasi).
- Hapus aplikasi = data lokal ikut hilang; export backup terenkripsi
  berkala dan simpan passwordnya. Lupa PIN tidak bisa dipulihkan.
- Passkey asli (WebAuthn) untuk login akun butuh server verifikasi;
  untuk membuka aplikasi padanannya sidik jari sekali sentuh + PIN.
- Aplikasi **tidak** membaca Gmail otomatis. Email hanya identitas
  akun online / profil lokal.
- Foto tabungan tidak disinkronkan antar-HP. Versi lama 1.8 yang
  mengupload bisa membuang daftar kategori kustom dari server;
  kategori yang pernah dipakai transaksi dapat diturunkan lagi,
  yang belum pernah dipakai bisa hilang. Pakai 1.0 di semua HP.

## Build ulang

Butuh JDK 17 + Android SDK platform 34 + build-tools 34:

```bash
export JAVA_HOME=/path/ke/jdk17
export ANDROID_SDK_ROOT=/path/ke/android-sdk
./build.sh                             # menghasilkan Celenganku.apk
./build.sh build/Celenganku-1.0.apk    # APK ke path tertentu
```

Tanpa Gradle: aapt2 + javac + d8 + zipalign + apksigner. Semua file
Java di `app/src/main/java` ikut dikompilasi, termasuk encoder QR
sendiri (`QrCode.java`, byte mode, ECC level M, tanpa library).

## Aset (semua teks, repo bisa dibuild dari snapshot teks)

- Ikon launcher koin Rp: adaptive icon vector
  (`res/drawable/ic_launcher_*.xml` + `mipmap-anydpi-v26`), tanpa PNG.
- Ikon siluet akun/kategori kiriman Abin (celengan babi Tabungan,
  kantong uang Semua akun, gedung bank, uang tunai, dompet e-wallet,
  sendok garpu Makan, motor Transport, troli Belanja) tertanam sebagai
  data teks terkompresi di `IconAssets.java` dan di-decode saat tampil,
  di-tint mengikuti warna akun/kategori dan tema. Tanpa emoji dan
  tanpa logo resmi merek.
- Tanpa wallpaper; foto barang tabungan dipilih user dari galeri dan
  disimpan lokal terenkripsi bersama data.

## Lisensi

MIT — lihat [`LICENSE`](LICENSE).
