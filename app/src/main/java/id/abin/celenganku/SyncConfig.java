package id.abin.celenganku;

/**
 * Konfigurasi backend online (Supabase).
 *
 * Sudah terisi project Supabase Celenganku (publishable key klien).
 * Key ini memang dirancang untuk aplikasi klien; keamanan data
 * dijaga Row Level Security di server, bukan oleh kerahasiaan key.
 * JANGAN pernah menaruh service_role / secret key di sini.
 *
 * Bila suatu saat dikosongkan/placeholder lagi, fitur online tampil
 * sebagai "belum dikonfigurasi" dan aplikasi berjalan lokal penuh
 * (offline manual) tanpa crash dan tanpa mencoba koneksi apa pun.
 */
final class SyncConfig {
    private SyncConfig() {}

    static final String SUPABASE_URL = "https://vhhhzykctevvvjmoftsz.supabase.co";
    static final String SUPABASE_ANON_KEY = "sb_publishable__Df1-FWq8d2zkXks4CWw6w_AR4di-eg";

    /** true hanya bila URL https asli + key asli sudah diisi. */
    static boolean isConfigured() {
        return SUPABASE_URL != null
                && SUPABASE_URL.startsWith("https://")
                && SUPABASE_URL.length() > "https://".length()
                && !SUPABASE_URL.contains("GANTI")
                && !SUPABASE_URL.contains(" ")
                && SUPABASE_ANON_KEY != null
                && SUPABASE_ANON_KEY.length() >= 20
                && !SUPABASE_ANON_KEY.contains("GANTI")
                && !SUPABASE_ANON_KEY.contains(" ");
    }

    /** URL tanpa garis miring akhir, siap ditempel path. */
    static String baseUrl() {
        String u = SUPABASE_URL.trim();
        while (u.endsWith("/")) u = u.substring(0, u.length() - 1);
        return u;
    }
}
