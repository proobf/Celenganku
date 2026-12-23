# Celenganku 1.0

Tracker uang Android offline-first yang ringan (APK sekitar 208 KB), dibuat agar HP lama tidak lemot.

## Fitur utama
- Catat transaksi keluar/masuk, tabungan target, banyak akun.
- Menu bawah: Beranda, Transaksi, +, Akun, Tabungan. Halaman Akun grid 2 kolom tanpa geser samping.
- Pilihan cepat kategori dan akun di form transaksi, lengkap ikon; tambah kategori dan akun baru langsung dari form.
- Tahan lalu geser kiri transaksi, konfirmasi yakin hapus, lalu Urungkan bila perlu; titik Catatan transaksi/Tabungan bisa digeser.
- Offline-first: catat manual tanpa internet, sinkron online menyusul. Login email opsional, data tiap akun terpisah dan dijaga RLS.
- Hubungkan ke Muse pakai QR dari menu Asisten WhatsApp. Token rahasia, hanya kirim ke Muse sendiri.
- Kunci PIN/sidik jari seperti WhatsApp: keluar aplikasi selagi layar menyala tetap terbuka sesuai jeda pilihan; layar dimatikan mengunci lagi.
- 4 bahasa penuh: Indonesia, English, Melayu, Español.
- Mata uang IDR, USD, SGD, MYR, EUR, JPY, GBP, AUD, CNY, THB, PHP, VND, KRW, SAR. Simbol saja, nominal tetap, tanpa konversi kurs.

## Install
Download `Celenganku-1.0.apk`, izinkan install aplikasi tidak dikenal sekali, lalu buka. Update menimpa versi uji sebelumnya tanpa hapus data bila tanda tangan sama.

## Catatan jujur
- Belum rilis Play Store; APK sideload debug-signed.
- Backend online bawaan adalah project Supabase Free bersama; belum ada hapus akun online dari aplikasi. Bisa self-host dengan mengganti SyncConfig.
- Foto tabungan, PIN, sidik jari, tema/font, bahasa, dan mata uang tetap lokal.
- Khusus dialog QR screenshot diizinkan untuk dikirim hanya ke Muse sendiri; layar saldo/akun online lain tetap FLAG_SECURE dan perlindungan pulih setelah dialog ditutup.

Lisensi MIT.
