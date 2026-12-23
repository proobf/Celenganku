package id.abin.celenganku;

/**
 * Kebijakan jeda kunci aplikasi: keluar aplikasi
 * lalu masuk lagi dalam jeda tidak meminta PIN/sidik jari lagi,
 * tetapi layar yang dimatikan/dikunci selalu mengunci.
 *
 * Pilihan jeda (menit): -1 = sampai layar dimatikan (bawaan, persis
 * permintaan "keluar aplikasi lalu tidak mematikan layar tetap bisa
 * kebuka"), 0 = langsung, 1, 5, 30. Sesi terbuka dibuat sejak PIN
 * dibuka dan disimpan persisten, jadi close/recents/ganti aplikasi
 * selagi layar hidup tidak meminta PIN lagi; layar mati, HP restart,
 * atau jeda lewat tetap mengunci.
 * Logika murni tanpa Android supaya bisa diuji di JVM lokal.
 */
final class LockPolicy {
    private LockPolicy() {}

    static final int UNTIL_SCREEN_OFF = -1;
    static final int[] OPTIONS = {UNTIL_SCREEN_OFF, 0, 1, 5, 30};
    static final int DEFAULT = UNTIL_SCREEN_OFF;

    static boolean isValidOption(int minutes) {
        for (int o : OPTIONS) if (o == minutes) return true;
        return false;
    }

    static int normalize(int minutes) {
        return isValidOption(minutes) ? minutes : DEFAULT;
    }

    /**
     * Apakah aplikasi harus terkunci saat kembali ke depan?
     *
     * @param delayMinutes    pilihan jeda tersimpan
     * @param leftAtElapsedMs elapsedRealtime saat aplikasi ditinggalkan,
     *                        0 bila tidak tercatat (mis. proses baru)
     * @param nowElapsedMs    elapsedRealtime sekarang
     * @param screenOffSince  layar sempat mati/dikunci sejak ditinggalkan
     */
    static boolean shouldLock(int delayMinutes, long leftAtElapsedMs,
                              long nowElapsedMs, boolean screenOffSince) {
        return shouldLock(delayMinutes, leftAtElapsedMs, nowElapsedMs,
                screenOffSince, true, false);
    }

    /**
     * @param sessionValid sesi terbuka persisten masih ada (dibuat saat
     *                     PIN/sidik jari berhasil, gugur saat layar mati)
     * @param bootChanged  HP restart sejak sesi dibuat
     */
    static boolean shouldLock(int delayMinutes, long leftAtElapsedMs,
                              long nowElapsedMs, boolean screenOffSince,
                              boolean sessionValid, boolean bootChanged) {
        if (screenOffSince || bootChanged || !sessionValid) return true;
        int delay = normalize(delayMinutes);
        // Sampai layar dimatikan: selama layar hidup tidak pernah
        // mengunci, berapa lama pun aplikasi ditutup/diganti.
        if (delay == UNTIL_SCREEN_OFF) return false;
        if (delay == 0) return true;
        // Jeda menit butuh waktu ditinggalkan yang tercatat; proses
        // dibunuh saat di depan (leftAt=0) dianggap harus kunci lagi.
        if (leftAtElapsedMs <= 0) return true;
        long awayMs = nowElapsedMs - leftAtElapsedMs;
        if (awayMs < 0) return true; // jam elapsed tidak masuk akal: kunci
        return awayMs >= delay * 60000L;
    }
}
