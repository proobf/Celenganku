# Celenganku 1.0 🐷

Tracker uang Android yang ringan buat HP lama — catat cepat, offline jalan, online nyambung. APK hanya sekitar 185 KB, Android 8.0 ke atas.

Saya menggunakan sedikit bantuan dari asisten saya untuk mengembangkan aplikasi ini, dan saya ingin memperingan pengguna agar perangkat tidak lemot dan lag. © 2026 Abin.

## Fitur utama
- Catat transaksi masuk/keluar, tabungan target, dan banyak akun (Tunai, BRI, ShopeePay, GoPay, SeaBank, Bank Jago, PayPal, bisa tambah sendiri).
- Menu bawah: Beranda, Transaksi, +, Akun, Tabungan.
- Pilihan cepat kategori dan akun di form transaksi, lengkap ikon; tambah kategori dan akun baru langsung dari form.
- Tambah akun cepat: Tunai, BRI, BCA, Mandiri, BNI, BSI, ShopeePay, GoPay, DANA, OVO, SeaBank, Bank Jago, Jenius, blu, LinkAja, PayPal. Yang sudah ada tidak muncul lagi; yang dihapus muncul lagi di pilihan cepat. Hapus akun dengan konfirmasi saldo dan transaksi terkait.
- Tahan lalu geser kiri transaksi untuk hapus, ada konfirmasi yakin hapus dan tombol Urungkan; titik Catatan transaksi/Tabungan bisa digeser.
- Offline-first: catat manual tanpa internet kapan pun, sinkron online menyusul saat jaringan ada. Login email opsional; data tiap akun terpisah dan dijaga Row Level Security.
- Hubungkan ke Muse pakai QR dari menu Asisten WhatsApp, jadi transaksi bisa dicatat lewat chat lalu muncul di HP. Token QR itu rahasia seperti password — hanya kirim ke Muse kamu sendiri.
- Kunci PIN/sidik jari seperti WhatsApp: keluar atau menutup aplikasi selagi layar menyala tetap terbuka sesuai jeda pilihan; layar dimatikan, HP restart, atau jeda lewat mengunci lagi.
- Bahasa Indonesia dan Rupiah (Rp), khusus untuk pengguna Indonesia.

## Cara install
1. Download `Celenganku-1.0.apk` dari aset release ini.
2. Buka file-nya dari notifikasi unduhan atau aplikasi Files.
3. Kalau muncul "Install unknown apps / Instal aplikasi tidak dikenal", tap Settings/Setelan, nyalakan "Allow from this source / Izinkan dari sumber ini", lalu kembali.
4. Tap Install/Instal. Kalau Play Protect memperingatkan karena aplikasi belum dari Play Store, tap More details/Detail selengkapnya lalu Install anyway/Tetap instal.
5. Buka aplikasinya. Tanpa daftar pun semua fitur lokal langsung jalan.

Update versi berikutnya cukup install menimpa versi lama tanpa uninstall — data, PIN, dan login online tetap ada selama tanda tangannya sama.

## Privasi & catatan jujur
- Tanpa login, tidak ada data yang dikirim ke mana pun; data lokal terenkripsi AES-256 di HP.
- Kalau login, yang disinkronkan hanya akun, transaksi, tabungan (tanpa foto), dan kategori kustom. PIN, sidik jari, foto tabungan, tema/font tetap lokal.
- Backend online bawaan adalah project Supabase Free bersama. Hapus akun tinggal pencet tombol merah Hapus akun di profil atau menu Login & sinkron online, masukkan password sekali, lalu Hapus permanen atau Batal; data di HP tetap ada. Bisa backend sendiri dari kode sumber dengan mengganti SyncConfig.
- Khusus dialog QR, screenshot diizinkan agar QR bisa dikirim ke Muse kamu sendiri; layar saldo/akun online lain tetap dilindungi FLAG_SECURE.
- Belum rilis di Play Store; APK ini sideload dan ditandatangani kunci debug.

Lisensi MIT.
