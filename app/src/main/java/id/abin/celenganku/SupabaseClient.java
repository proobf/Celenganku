package id.abin.celenganku;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Klien REST Supabase (Auth + PostgREST) memakai HttpURLConnection
 * dan org.json bawaan Android saja, tanpa library tambahan.
 *
 * Keamanan: hanya HTTPS (dari SyncConfig), timeout wajar, respons
 * dibatasi ukurannya, token/password tidak pernah ditulis ke log.
 */
final class SupabaseClient {
    private SupabaseClient() {}

    static final int CONNECT_TIMEOUT_MS = 10000;
    static final int READ_TIMEOUT_MS = 20000;
    private static final int MAX_RESPONSE_BYTES = 10 * 1024 * 1024;

    static final class Result {
        final int status;
        final String raw;
        Result(int status, String raw) {
            this.status = status;
            this.raw = raw == null ? "" : raw;
        }
        boolean ok() { return status >= 200 && status < 300; }
        JSONObject json() {
            try { return raw.isEmpty() ? null : new JSONObject(raw); }
            catch (Exception e) { return null; }
        }
        JSONArray array() {
            try { return raw.isEmpty() ? null : new JSONArray(raw); }
            catch (Exception e) { return null; }
        }
    }

    /**
     * Satu request JSON. accessToken null = pakai anon key saja
     * (signup/login/refresh). prefer boleh null.
     */
    static Result request(String method, String path, String accessToken,
                          JSONObject body, String prefer) throws IOException {
        if (!SyncConfig.isConfigured())
            throw new IOException(I18n.t("online belum dikonfigurasi"));
        HttpURLConnection conn = (HttpURLConnection)
                new URL(SyncConfig.baseUrl() + path).openConnection();
        try {
            conn.setRequestMethod(method);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("apikey", SyncConfig.SUPABASE_ANON_KEY);
            conn.setRequestProperty("Authorization", "Bearer " +
                    (accessToken == null || accessToken.isEmpty()
                            ? SyncConfig.SUPABASE_ANON_KEY : accessToken));
            conn.setRequestProperty("Accept", "application/json");
            if (prefer != null) conn.setRequestProperty("Prefer", prefer);
            if (body != null) {
                byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(bytes);
                }
            }
            int status = conn.getResponseCode();
            InputStream in = status >= 400 ? conn.getErrorStream()
                    : conn.getInputStream();
            String raw = readCapped(in);
            return new Result(status, raw);
        } finally {
            conn.disconnect();
        }
    }

    private static String readCapped(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream stream = in) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int n;
            while ((n = stream.read(chunk)) > 0) {
                if (buf.size() + n > MAX_RESPONSE_BYTES)
                    throw new IOException(I18n.t("respons server terlalu besar"));
                buf.write(chunk, 0, n);
            }
            return new String(buf.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /** Waktu sekarang ISO-8601 UTC untuk kolom updated_at. */
    static String isoNowUtc() {
        SimpleDateFormat f = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date());
    }

    /** Ubah updated_at server jadi teks lokal yang mudah dibaca. */
    static String prettyServerTime(String iso) {
        if (iso == null || iso.isEmpty()) return I18n.t("waktu tidak diketahui");
        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat in = new SimpleDateFormat(pattern, Locale.ROOT);
                if (pattern.endsWith("'Z'"))
                    in.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date d = in.parse(iso);
                if (d != null)
                    return new SimpleDateFormat("d MMM yyyy HH:mm",
                            I18n.locale()).format(d);
            } catch (Exception ignored) {}
        }
        return iso.length() > 19 ? iso.substring(0, 19).replace('T', ' ') : iso;
    }

    /**
     * Pesan error Bahasa Indonesia dari respons Auth/PostgREST.
     * Tidak pernah menyertakan token/password/kunci apa pun.
     */
    static String friendlyError(Result r) {
        if (r == null) return I18n.t("Tidak bisa menghubungi server. Cek koneksi internet, lalu coba lagi.");
        JSONObject j = r.json();
        String code = "";
        String msg = "";
        if (j != null) {
            code = j.optString("error_code", j.optString("code", ""));
            msg = j.optString("msg", j.optString("message",
                    j.optString("error_description", j.optString("error", ""))));
        }
        String both = (code + " " + msg).toLowerCase(Locale.ROOT);
        if (r.status == 429 || both.contains("rate") || both.contains("too many"))
            return I18n.t("Terlalu banyak percobaan. Tunggu sebentar, lalu coba lagi.");
        if (both.contains("invalid login") || both.contains("invalid_credentials")
                || both.contains("invalid_grant"))
            return I18n.t("Email atau password salah. Periksa lagi, atau daftar dulu kalau belum punya akun.");
        if (both.contains("email not confirmed") || both.contains("email_not_confirmed")
                || both.contains("not confirmed"))
            return I18n.t("Email belum dikonfirmasi. Buka inbox email kamu, tap link konfirmasi, lalu masuk lagi.");
        if (both.contains("already registered") || both.contains("user_already_exists")
                || both.contains("already exists"))
            return I18n.t("Email ini sudah terdaftar. Coba masuk, atau cek email untuk link konfirmasi.");
        if (both.contains("weak") || both.contains("password should")
                || both.contains("password is too"))
            return I18n.t("Password terlalu lemah. Pakai minimal 6 karakter, campur huruf dan angka.");
        if (both.contains("invalid email") || both.contains("unable to validate email")
                || both.contains("email_address_invalid"))
            return I18n.t("Alamat email tidak valid. Periksa penulisan email kamu.");
        if (both.contains("signup") && both.contains("disabled"))
            return I18n.t("Pendaftaran akun baru sedang ditutup di server. Coba lagi nanti.");
        if (r.status == 401 || r.status == 403)
            return I18n.t("Sesi login tidak berlaku lagi. Masuk lagi untuk melanjutkan sinkron; data di HP tetap aman.");
        if (r.status >= 500)
            return I18n.t("Server sedang bermasalah. Data di HP tetap aman; coba sinkron lagi nanti.");
        // Pesan mentah server tidak ditampilkan: bisa memuat detail
        // internal/sensitif. Cukup pesan generik per kelas status.
        if (r.status == 400 || r.status == 422)
            return I18n.t("Permintaan tidak bisa diproses. Periksa isian kamu, lalu coba lagi.");
        if (r.status == 404)
            return I18n.t("Layanan tidak ditemukan di server. Coba lagi nanti; data di HP tetap aman.");
        if (r.status == 409)
            return I18n.t("Data bentrok dengan versi di server. Sinkron lagi untuk memilih data yang dipakai.");
        return I18n.t("Gagal (kode ") + r.status + I18n.t("). Coba lagi sebentar lagi.");
    }
}
