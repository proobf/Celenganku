package id.abin.celenganku;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.hardware.fingerprint.FingerprintManager;
import android.os.Build;
import android.os.SystemClock;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.Uri;
import android.text.TextUtils;
import android.view.ViewOutlineProvider;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;
import android.provider.Settings;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;

/**
 * Celenganku — tracker uang offline-first.
 * Tanpa AI, tanpa library tambahan: hanya framework Android, supaya ringan
 * di HP lama. Data tersimpan terenkripsi (AES-256-GCM, kunci di Android
 * Keystore) di perangkat ini dan selalu bisa dipakai offline. Login online
 * (Supabase) bersifat opsional: hanya akun/transaksi/tabungan dan
 * kategori kustom yang disinkronkan; PIN, sidik jari, foto, dan
 * setting tetap lokal. Aplikasi
 * bisa dikunci PIN + sidik jari (sekali sentuh langsung terbuka, seperti
 * passkey; passkey WebAuthn asli butuh server, jadi untuk kunci lokal
 * padanannya adalah sidik jari/PIN ini).
 */
public class MainActivity extends Activity {

    // ---------- warna: minimalis elegan, gelap/terang/sistem ----------
    // Referensi tone: hitam lembut, kartu abu gelap, aksen pastel
    // ungu-biru-oranye tipis, tombol utama putih (gelap) / hitam (terang).
    // Diimprove: aksen hanya di kartu saldo & status, sisanya netral.
    boolean darkTheme = true;
    int BG = Color.rgb(11, 11, 15);
    int BG2 = Color.rgb(18, 18, 24);
    int CARD = Color.rgb(23, 23, 30);
    int CARD2 = Color.rgb(31, 31, 39);
    int BORDER = Color.rgb(58, 58, 72);
    int BLUE = Color.rgb(167, 139, 250);      // aksen pastel ungu (sentinel primer)
    int BLUE_DARK = Color.rgb(124, 108, 214);
    int TEAL = Color.rgb(125, 211, 252);
    int TEXT = Color.rgb(245, 245, 247);
    int MUTED = Color.rgb(167, 167, 179);
    int FAINT = Color.rgb(142, 142, 154);
    int GREEN = Color.rgb(110, 231, 183);
    int RED = Color.rgb(252, 165, 165);
    int GOLD = Color.rgb(252, 211, 106);
    int PURPLE = Color.rgb(196, 181, 253);
    int PRIMARY = Color.WHITE;                 // tombol utama
    int ON_PRIMARY = Color.rgb(17, 17, 22);
    int BAL_TEXT = Color.WHITE;
    int BAL_MUTED = Color.rgb(214, 211, 225);

    boolean systemDark() {
        int mode = getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return mode != android.content.res.Configuration.UI_MODE_NIGHT_NO;
    }
    String themeMode() {
        return data == null ? "sistem" : data.optString("theme", "sistem");
    }
    void applyPalette() {
        String m = themeMode();
        darkTheme = "gelap".equals(m) || (!"terang".equals(m) && systemDark());
        if (darkTheme) {
            BG = Color.rgb(11, 11, 15); BG2 = Color.rgb(18, 18, 24);
            CARD = Color.rgb(23, 23, 30); CARD2 = Color.rgb(31, 31, 39);
            BORDER = Color.rgb(58, 58, 72);
            BLUE = Color.rgb(167, 139, 250); BLUE_DARK = Color.rgb(124, 108, 214);
            TEAL = Color.rgb(125, 211, 252);
            TEXT = Color.rgb(245, 245, 247); MUTED = Color.rgb(167, 167, 179);
            FAINT = Color.rgb(142, 142, 154);
            GREEN = Color.rgb(110, 231, 183); RED = Color.rgb(252, 165, 165);
            GOLD = Color.rgb(252, 211, 106); PURPLE = Color.rgb(196, 181, 253);
            PRIMARY = Color.WHITE; ON_PRIMARY = Color.rgb(17, 17, 22);
            BAL_TEXT = Color.WHITE; BAL_MUTED = Color.rgb(214, 211, 225);
        } else {
            BG = Color.rgb(246, 246, 248); BG2 = Color.rgb(240, 240, 244);
            CARD = Color.WHITE; CARD2 = Color.rgb(239, 239, 243);
            BORDER = Color.rgb(210, 210, 220);
            BLUE = Color.rgb(106, 88, 200); BLUE_DARK = Color.rgb(92, 74, 184);
            TEAL = Color.rgb(3, 105, 161);
            TEXT = Color.rgb(23, 23, 28); MUTED = Color.rgb(92, 92, 104);
            FAINT = Color.rgb(102, 102, 114);
            GREEN = Color.rgb(4, 120, 87); RED = Color.rgb(190, 40, 40);
            GOLD = Color.rgb(160, 70, 5); PURPLE = Color.rgb(106, 88, 200);
            PRIMARY = Color.rgb(17, 17, 22); ON_PRIMARY = Color.WHITE;
            BAL_TEXT = Color.rgb(23, 23, 28); BAL_MUTED = Color.rgb(92, 88, 110);
        }
    }
    GradientDrawable gradient3(int c1, int c2, int c3, int radiusDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{c1, c2, c3});
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) g.setStroke(Math.max(1, dp(1)), strokeColor);
        return g;
    }

    static final String[] DEFAULT_ACCOUNTS =
            {"Tunai", "BRI", "ShopeePay", "GoPay", "SeaBank", "Bank Jago", "PayPal"};
    // Pilihan cepat Tambah akun. Semua akun dan Tabungan adalah menu
    // tetap, jadi tidak ditawarkan sebagai akun baru. Akun yang sudah
    // ada disembunyikan; akun yang dihapus muncul lagi.
    static final String[] QUICK_ACCOUNTS =
            {"Tunai", "BRI", "BCA", "Mandiri", "BNI", "BSI",
             "ShopeePay", "GoPay", "DANA", "OVO", "SeaBank",
             "Bank Jago", "Jenius", "blu", "LinkAja", "PayPal"};
    static final String[] CATEGORIES =
            {"Makan", "Jajan", "Transport", "Belanja", "Kuliah", "Pulsa", "Internet",
             "Laundry", "Barbershop", "Kesehatan", "Hiburan", "Game", "Langganan",
             "Tagihan", "Sedekah", "Keluarga", "Kiriman", "Gaji", "Freelance", "Lainnya"};
    // Kategori bawaan pilihan cepat, mengikuti Keluar/Masuk.
    static final String[] OUT_CATEGORIES =
            {"Makan", "Jajan", "Transport", "Belanja", "Kuliah", "Pulsa",
             "Internet", "Laundry", "Barbershop", "Kesehatan", "Hiburan",
             "Game", "Langganan", "Tagihan", "Sedekah", "Keluarga",
             "Tabungan", "Lainnya"};
    static final String[] IN_CATEGORIES =
            {"Kiriman", "Gaji", "Freelance", "Lainnya"};
    static final String[] IN_CATEGORIES_SAVING =
            {"Kiriman", "Gaji", "Freelance", "Tabungan", "Lainnya"};

    SharedPreferences prefs;
    JSONObject data;              // {email, hide, font, accounts, tx, savings, customCategories}
    String selectedAccount = "Semua akun";
    FrameLayout root;
    ScrollView mainScroll;
    LinearLayout content;
    View savingsAnchor;
    View txAnchor;
    LinearLayout drawer;
    View scrim;
    float fontScale = 1f;
    boolean unlocked = true;
    boolean lockScreenShowing = false;
    // Jeda kunci: waktu ditinggalkan (elapsedRealtime),
    // layar sempat mati, dan receiver ACTION_SCREEN_OFF dinamis.
    long leftAtElapsed = 0;
    boolean screenOffSinceLeft = false;
    boolean wasStopped = false;
    static BroadcastReceiver screenOffReceiver;
    static boolean screenOffReceiverRegistered = false;
    static volatile boolean screenOffPending = false;
    static java.lang.ref.WeakReference<MainActivity> currentActivity;
    boolean biometricPromptShowing = false;
    boolean loadError = false;
    ScrollView drawerScroll;
    LinearLayout bottomNavView;
    String currentPage = "tx"; // tx | savings (titik dua ala versi Muse)
    String navTab = "home"; // home | tx | accounts | savings
    int txLimit = 60;
    boolean pickingFile = false;
    long pickerOpenedAt = 0;
    String pendingBackupPassword = null;
    static final int REQ_EXPORT = 42;
    static final int REQ_IMPORT = 43;
    String txQuery = "";
    static final int REQ_PHOTO = 41;
    String pendingPhoto = null;
    boolean pendingPhotoEstablished = false;
    ImageView pendingPhotoPreview;
    TextView pendingPhotoWarning;
    Button pendingPhotoSetButton;
    boolean pickingPhoto = false;
    final ArrayList<AlertDialog> openDialogs = new ArrayList<>();
    // Token gerak (skill Animate): ease-out kuat, drawer iOS-like.
    static final PathInterpolator EASE_OUT = new PathInterpolator(0.23f, 1f, 0.32f, 1f);
    static final PathInterpolator EASE_DRAWER = new PathInterpolator(0.32f, 0.72f, 0f, 1f);
    int prevPageIndex = 0;
    View pageIndicatorView;
    int pageTabWidth = 0;
    final ArrayList<View> pageDotViews = new ArrayList<>();
    final ArrayList<TextView> pageTabViews = new ArrayList<>();
    float pageDragDownX = 0f, pageDragDownY = 0f, pageDragProgress = 0f;
    float pageDragStartPos = 0f, pageDragPos = 0f;
    float pageDragLastX = 0f, pageDragVelocity = 0f;
    long pageDragLastTime = 0;
    boolean pageDragging = false;
    android.animation.ValueAnimator pageSnapAnimator;
    float pageVisualPos = 0f;
    int pageSnapTarget = 0;
    int pageDragPointerId = -1;
    android.view.VelocityTracker pageVelocityTracker;
    long pageLastMoveEventTime = -1;
    // Animasi pembuka logo: cold start saja, ketuk untuk melewati.
    boolean introActive = false, introFinishing = false;
    boolean introDeferredBiometric = false, introDeferredSync = false;
    boolean introUiRevealed = false;
    FrameLayout introOverlay;
    android.animation.ValueAnimator introAnimator;
    final ArrayList<View> introUnderlyingViews = new ArrayList<>();
    final ArrayList<int[]> introUnderlyingState = new ArrayList<>();
    boolean deletingAccount = false;
    // ---------- status sinkron online (offline-first) ----------
    volatile JSONObject session;           // {access_token,refresh_token,expires_at,user_id,email}
    volatile String syncUserId = "";       // akun pemilik data lokal terakhir
    String syncEmail = "";
    volatile long syncBaseVersion = 0;     // versi server terakhir yang cocok dgn HP
    volatile boolean syncDirty = false;    // ada perubahan lokal belum terkirim
    long syncLastAt = 0;
    String syncStatus = "";
    boolean syncRunning = false;
    boolean syncAgain = false;
    // Aksi sinkron yang diminta saat sinkron lain berjalan tidak
    // boleh hilang: antrekan jenis aksi + flag manualnya.
    String pendingSyncAction = null; // sync|forceUpload|download|downloadNew
    boolean pendingSyncManual = false;
    // Data online yang menunggu form terbuka ditutup pengguna.
    JSONObject pendingDownloadData = null;
    long pendingDownloadVersion = 0;
    String pendingDownloadLocalHash = null;
    boolean conflictPending = false;
    boolean accountChoicePending = false;
    boolean suppressDirtyMark = false;
    boolean syncStateLoaded = false;
    String lastPayloadHash = "";
    long lastAutoSyncAt = 0;
    TextView headerSubtitleView;
    TextView accountStatusView;
    TextView tokenStatusView;
    final Handler syncHandler = new Handler(Looper.getMainLooper());
    final ExecutorService syncExecutor = Executors.newSingleThreadExecutor();
    Runnable syncDebounceRunnable;
    // Callback jaringan: hanya saat foreground, memicu sinkron dirty.
    ConnectivityManager.NetworkCallback networkCallback;
    boolean networkCallbackRegistered = false;
    long lastNetworkSyncTriggerAt = 0;
    volatile long lastRecoverRequestAt = 0;
    int drawerGen = 0;
    // Bilah Urungkan non-modal sesudah swipe hapus transaksi.
    View undoBarView;
    Runnable undoBarDismiss;
    final java.util.HashMap<String, Bitmap> iconBitmapCache =
            new java.util.HashMap<>();
    final java.util.HashMap<String, Long> balanceCache = new java.util.HashMap<>();

    /** Reduced motion: skala animasi sistem 0 = gerak dikurangi, bukan dihilangkan. */
    boolean reducedMotion() {
        try {
            return Settings.Global.getFloat(getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (Exception e) { return false; }
    }

    /** Semantik kontrol custom: fokus, state terpilih, anak tidak dobel dibaca. */
    void makeControl(View v, String desc, boolean selected) {
        v.setFocusable(true);
        v.setSelected(selected);
        if (desc != null) v.setContentDescription(desc);
        v.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++)
                g.getChildAt(i).setImportantForAccessibility(
                        View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
    }

    void announce(String msg) {
        if (root != null) root.announceForAccessibility(msg);
    }

    /** Feedback tekan: scale 0.97, 120ms ease-out; lepas 160ms. Transform saja. */
    void pressFeedback(View v) {
        v.setOnTouchListener((view, ev) -> {
            if (reducedMotion()) return false;
            switch (ev.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(0.97f).scaleY(0.97f)
                            .setDuration(120).setInterpolator(EASE_OUT).start();
                    break;
                case android.view.MotionEvent.ACTION_MOVE:
                    if (ev.getX() < 0 || ev.getY() < 0
                            || ev.getX() > view.getWidth()
                            || ev.getY() > view.getHeight())
                        view.animate().scaleX(1f).scaleY(1f)
                                .setDuration(160).setInterpolator(EASE_OUT).start();
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f)
                            .setDuration(160).setInterpolator(EASE_OUT).start();
                    break;
            }
            return false; // klik + ripple tetap jalan
        });
    }
    final java.util.HashMap<String, Bitmap> photoCache = new java.util.HashMap<>();

    // ---------- penyimpanan lokal terenkripsi ----------
    static final String KEY_ALIAS = "celenganku_data_key";

    SecretKey dataKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS))
            return ((KeyStore.SecretKeyEntry) ks.getEntry(KEY_ALIAS, null)).getSecretKey();
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return kg.generateKey();
    }

    String encryptText(String plain) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, dataKey());
        byte[] iv = c.getIV();
        byte[] ct = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(iv, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(ct, Base64.NO_WRAP);
    }

    String decryptText(String stored) throws Exception {
        String[] parts = stored.split(":", 2);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, dataKey(),
                new GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)));
        return new String(c.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)),
                StandardCharsets.UTF_8);
    }

    void load() {
        prefs = getSharedPreferences("celenganku", Context.MODE_PRIVATE);
        loadError = false;
        try {
            String enc = prefs.getString("data_enc", null);
            String legacy = prefs.getString("data", null);
            if (enc != null && legacy != null)
                prefs.edit().remove("data").commit();
            if (enc != null) {
                data = new JSONObject(decryptText(enc));
            } else if (legacy != null) {
                // migrasi versi lama (teks biasa) -> terenkripsi
                data = new JSONObject(legacy);
                save();
            }
        } catch (Exception e) {
            // data terenkripsi tidak bisa dibuka (mis. kunci Keystore hilang):
            // jangan ditimpa diam-diam, tampilkan layar error + opsi hapus.
            loadError = true;
            data = null;
        }
        if (data == null && !loadError) {
            data = new JSONObject();
            try {
                JSONArray acc = new JSONArray();
                for (String n : DEFAULT_ACCOUNTS)
                    acc.put(new JSONObject().put("name", n).put("opening", 0));
                data.put("accounts", acc);
                data.put("tx", new JSONArray());
                data.put("savings", new JSONArray());
                data.put("customCategories", new JSONArray());
                data.put("deletedCategories", new JSONArray());
                data.put("email", "");
                data.put("hide", false);
                data.put("font", 1.0);
                data.put("language", "id");
                data.put("currency", "IDR");
                data.put("lockDelayMinutes", LockPolicy.DEFAULT);
            } catch (Exception ignored) {}
            save();
        }
        if (data != null) {
            normalizeData();
            applyPalette();
            fontScale = (float) Math.max(0.85, Math.min(1.25, data.optDouble("font", 1.0)));
            loadSyncState();
        }
    }

    /** Perbaiki data lama/korup sebagian supaya tidak crash: array wajib ada,
        akun duplikat digabung, nama kosong dibuang. */
    void normalizeData() {
        try {
            if (data.optJSONArray("accounts") == null) data.put("accounts", new JSONArray());
            if (data.optJSONArray("tx") == null) data.put("tx", new JSONArray());
            if (data.optJSONArray("savings") == null) data.put("savings", new JSONArray());
            if (data.optJSONArray("customCategories") == null)
                data.put("customCategories", new JSONArray());
            if (data.optJSONArray("deletedCategories") == null)
                data.put("deletedCategories", new JSONArray());
            JSONArray acc = data.optJSONArray("accounts");
            JSONArray clean = new JSONArray();
            for (int i = 0; i < acc.length(); i++) {
                JSONObject a = acc.optJSONObject(i);
                if (a == null) continue;
                String name = a.optString("name", "").trim();
                if (name.isEmpty()) continue;
                if ("Semua akun".equalsIgnoreCase(name)) name = "Semua akun (akun)";
                if ("Tabungan".equalsIgnoreCase(name)) name = "Tabungan (akun)";
                JSONObject existing = null;
                for (int j = 0; j < clean.length(); j++)
                    if (name.equalsIgnoreCase(clean.optJSONObject(j).optString("name")))
                        existing = clean.optJSONObject(j);
                long opening = Math.max(-MAX_AMOUNT,
                        Math.min(MAX_AMOUNT, a.optLong("opening", 0)));
                if (existing != null)
                    existing.put("opening", Math.max(-MAX_AMOUNT, Math.min(MAX_AMOUNT,
                            existing.optLong("opening", 0) + opening)));
                else clean.put(new JSONObject().put("name", name).put("opening", opening));
            }
            if (clean.length() == 0)
                for (String n : DEFAULT_ACCOUNTS)
                    clean.put(new JSONObject().put("name", n).put("opening", 0));
            data.put("accounts", clean);
            if (data.optBoolean("pinEnabled", false) &&
                    (data.optString("pinHash", "").isEmpty() ||
                     data.optString("pinSalt", "").isEmpty())) {
                data.put("pinEnabled", false);
                data.put("biometricEnabled", false);
            }
            // sanitasi transaksi: akun yatim dibuatkan kartu, case disamakan,
            // nominal/kind/tanggal invalid diperbaiki supaya total = jumlah kartu
            JSONArray txArr = data.optJSONArray("tx");
            JSONArray cleanTx = new JSONArray();
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
            for (int i = 0; i < txArr.length(); i++) {
                JSONObject t = txArr.optJSONObject(i);
                if (t == null) continue;
                long amt = Math.abs(t.optLong("amount", 0));
                if (amt == 0) continue;
                t.put("amount", Math.min(amt, MAX_AMOUNT));
                if (!"in".equals(t.optString("kind"))) t.put("kind", "out");
                String d = t.optString("date", "");
                boolean dateOk = false;
                try {
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
                    df.setLenient(false);
                    Date parsed = df.parse(d);
                    dateOk = parsed != null && d.equals(df.format(parsed))
                            && d.compareTo(today) <= 0;
                } catch (Exception ignored) {}
                if (!dateOk) t.put("date", today);
                String accName = t.optString("account", "").trim();
                String canonical = null;
                for (int j = 0; j < clean.length(); j++) {
                    String n = clean.optJSONObject(j).optString("name");
                    if (n.equalsIgnoreCase(accName)) canonical = n;
                }
                if (canonical == null) {
                    canonical = accName.isEmpty() ? clean.optJSONObject(0).optString("name")
                            : accName;
                    if (!accName.isEmpty())
                        clean.put(new JSONObject().put("name", canonical).put("opening", 0));
                }
                t.put("account", canonical);
                cleanTx.put(t);
            }
            data.put("accounts", clean);
            data.put("tx", cleanTx);
            JSONArray savArr = data.optJSONArray("savings");
            JSONArray cleanSav = new JSONArray();
            for (int i = 0; i < savArr.length(); i++) {
                JSONObject sv = savArr.optJSONObject(i);
                if (sv == null || sv.optLong("target", 0) <= 0) continue;
                if (sv.optString("id", "").isEmpty())
                    sv.put("id", java.util.UUID.randomUUID().toString());
                sv.put("target", Math.min(sv.optLong("target"), MAX_AMOUNT));
                sv.put("collected", Math.max(0,
                        Math.min(sv.optLong("collected", 0), MAX_AMOUNT)));
                cleanSav.put(sv);
            }
            data.put("savings", cleanSav);
            // Kategori kustom: whitelist + dedupe + turunkan dari
            // transaksi lama supaya kategori buatan pengguna yang
            // sudah pernah dipakai tetap ada di pilihan cepat.
            data.put("deletedCategories",
                    SyncPayload.deletedCategories(data));
            data.put("customCategories", SyncPayload.customCategories(data));
            // Khusus Indonesia: bahasa dan Rupiah selalu dipaksa,
            // pilihan lama dari versi sebelumnya dibersihkan.
            data.put("language", "id");
            I18n.setLanguage("id");
            data.put("currency", "IDR");
            data.remove("currencyManual");
            data.put("lockDelayMinutes", LockPolicy.normalize(
                    data.optInt("lockDelayMinutes", LockPolicy.DEFAULT)));
            if (!data.has("schemaVersion")) data.put("schemaVersion", 1);
            if (!data.has("theme")) data.put("theme", "sistem");
            if (!data.has("email")) data.put("email", "");
            // Wallpaper dihapus: bersihkan kunci lama dari data pengguna.
            data.remove("wallpaper"); data.remove("wpBlur");
            data.remove("wpContrast"); data.remove("wpBright");
        } catch (Exception ignored) {}
    }

    boolean save() {
        balanceCache.clear();
        if (data == null) return false;
        try {
            boolean ok = prefs.edit()
                    .putString("data_enc", encryptText(data.toString()))
                    .remove("data")
                    .commit();
            if (!ok) toast(t("Gagal menyimpan data"));
            else onDataSaved();
            return ok;
        } catch (Exception e) {
            toast(t("Gagal menyimpan terenkripsi"));
            return false;
        }
    }

    /** Snapshot data untuk rollback bila save() gagal di tengah ubah. */
    String snapshotData() { return data == null ? null : data.toString(); }

    void restoreData(String snapshot) {
        if (snapshot == null) return;
        try {
            data = new JSONObject(snapshot);
            normalizeData();
            balanceCache.clear();
        } catch (Exception ignored) {}
    }

    // ---------- PIN & sidik jari ----------
    boolean pinEnabled() { return data != null && data.optBoolean("pinEnabled", false); }
    boolean biometricEnabled() {
        return data != null && data.optBoolean("biometricEnabled", false);
    }

    String pinHash(String pin, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, 60000, 256);
        byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();
        return Base64.encodeToString(hash, Base64.NO_WRAP);
    }

    void setPin(String pin) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            data.put("pinSalt", Base64.encodeToString(salt, Base64.NO_WRAP));
            data.put("pinHash", pinHash(pin, salt));
            data.put("pinEnabled", true);
            data.put("pinFails", 0);
            data.put("pinLockUntil", 0); data.put("pinLockElapsed", 0); data.put("pinLockWait", 0);
            data.put("pinLockElapsed", 0);
            data.put("pinLockWait", 0);
        } catch (Exception ignored) {}
        save();
        establishLockSession();
    }

    boolean checkPin(String pin) {
        try {
            byte[] salt = Base64.decode(data.optString("pinSalt", ""), Base64.NO_WRAP);
            String expected = data.optString("pinHash", "");
            String actual = pinHash(pin, salt);
            return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    actual.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    boolean canUseBiometric() {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                BiometricManager bm = (BiometricManager)
                        getSystemService(Context.BIOMETRIC_SERVICE);
                return bm != null &&
                        (Build.VERSION.SDK_INT >= 30
                                ? bm.canAuthenticate(
                                        BiometricManager.Authenticators.BIOMETRIC_STRONG)
                                : bm.canAuthenticate())
                                == BiometricManager.BIOMETRIC_SUCCESS;
            }
            if (Build.VERSION.SDK_INT == 28) {
                if (!getPackageManager().hasSystemFeature(
                        PackageManager.FEATURE_FINGERPRINT)) return false;
                FingerprintManager fm = (FingerprintManager)
                        getSystemService(Context.FINGERPRINT_SERVICE);
                return fm != null && fm.isHardwareDetected() && fm.hasEnrolledFingerprints();
            }
        } catch (Exception ignored) {}
        return false;
    }

    CancellationSignal biometricSignal;
    void promptBiometric(final Runnable onSuccess) {
        if (introActive) { introDeferredBiometric = true; return; }
        if (biometricPromptShowing || Build.VERSION.SDK_INT < 28) return;
        biometricPromptShowing = true;
        try {
        Executor executor = command ->
                new Handler(Looper.getMainLooper()).post(command);
        BiometricPrompt.Builder builder = new BiometricPrompt.Builder(this)
                .setTitle(t("Buka Celenganku"))
                .setSubtitle(t("Sentuh sensor sidik jari"))
                .setNegativeButton(t("Pakai PIN"), executor,
                        (dialog, which) -> biometricPromptShowing = false);
        if (Build.VERSION.SDK_INT >= 30)
            builder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG);
        BiometricPrompt prompt = builder.build();
        biometricSignal = new CancellationSignal();
        prompt.authenticate(biometricSignal, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(
                            BiometricPrompt.AuthenticationResult result) {
                        biometricPromptShowing = false;
                        if (!isFinishing() && !isDestroyed()) onSuccess.run();
                    }
                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        biometricPromptShowing = false;
                        // 13 = tombol negatif ("Pakai PIN") ditekan
                        if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                                errorCode != 13)
                            toast(t("Sidik jari gagal, pakai PIN saja"));
                    }
                    @Override
                    public void onAuthenticationFailed() {
                        toast(t("Sidik jari tidak dikenali, coba lagi"));
                    }
                });
        } catch (Exception e) {
            biometricPromptShowing = false;
            toast(t("Sidik jari tidak bisa dibuka, pakai PIN saja"));
        }
    }

    JSONArray accounts() {
        JSONArray a = data == null ? null : data.optJSONArray("accounts");
        return a == null ? new JSONArray() : a;
    }
    JSONArray txs() {
        JSONArray a = data == null ? null : data.optJSONArray("tx");
        return a == null ? new JSONArray() : a;
    }
    JSONArray savings() {
        JSONArray a = data == null ? null : data.optJSONArray("savings");
        return a == null ? new JSONArray() : a;
    }
    JSONArray customCategories() {
        JSONArray a = data == null ? null : data.optJSONArray("customCategories");
        return a == null ? new JSONArray() : a;
    }
    JSONArray deletedCategories() {
        JSONArray a = data == null ? null : data.optJSONArray("deletedCategories");
        return a == null ? new JSONArray() : a;
    }
    boolean hidden() { return data.optBoolean("hide", false); }
    String email() { return data.optString("email", ""); }

    long balanceOf(String name) {
        String cacheKey = name == null ? "" : name;
        Long cached = balanceCache.get(cacheKey);
        if (cached != null) return cached;
        long total = 0;
        JSONArray acc = accounts();
        for (int i = 0; i < acc.length(); i++) {
            JSONObject a = acc.optJSONObject(i);
            if (a != null && (name == null || name.equals(a.optString("name"))))
                total += a.optLong("opening", 0);
        }
        JSONArray tx = txs();
        for (int i = 0; i < tx.length(); i++) {
            JSONObject t = tx.optJSONObject(i);
            if (t == null) continue;
            if (name != null && !name.equals(t.optString("account"))) continue;
            total += "in".equals(t.optString("kind")) ? t.optLong("amount") : -t.optLong("amount");
        }
        balanceCache.put(cacheKey, total);
        return total;
    }

    // ---------- Bahasa Indonesia & Rupiah ----------
    /** Terjemahkan teks antarmuka ke bahasa terpilih (I18n). */
    String t(String idText) { return I18n.t(idText); }

    String languageCode() {
        String lang = data == null ? "id" : data.optString("language", "id");
        return I18n.isSupported(lang) ? lang : "id";
    }

    String currencyCode() {
        String code = data == null ? "IDR" : data.optString("currency", "IDR");
        return Money.isSupported(code) ? code : "IDR";
    }

    /** Label tampil akun bawaan; nilai tersimpan tidak berubah. */
    String labelAccount(String name) { return I18n.labelAccount(name); }

    /** Label tampil kategori bawaan; nilai tersimpan tidak berubah. */
    String labelCategory(String name) { return I18n.labelCategory(name); }

    Locale uiLocale() { return I18n.locale(); }

    /** Format nominal Rupiah, 0 desimal. Nama metode lama dipertahankan. */
    String rp(long v) {
        return Money.format(currencyCode(), v, hidden());
    }

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    void autoSize(TextView t, int minDp, int maxDp) {
        try {
            t.setAutoSizeTextTypeUniformWithConfiguration(
                    Math.round(minDp * fontScale), Math.round(maxDp * fontScale), 1,
                    android.util.TypedValue.COMPLEX_UNIT_SP);
        } catch (Exception ignored) {}
    }

    // ---------- helper tampilan ----------
    TextView tv(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, size * fontScale);
        t.setTextColor(color);
        t.setTypeface(bold ? Typeface.create("sans-serif", Typeface.BOLD)
                : Typeface.create("sans-serif-medium", Typeface.NORMAL));
        try { t.setFontFeatureSettings("tnum"); } catch (Exception ignored) {}
        t.setLineSpacing(0, 1.12f);
        t.setIncludeFontPadding(false);
        return t;
    }

    GradientDrawable round(int color, int radiusDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) g.setStroke(Math.max(1, dp(1)), strokeColor);
        return g;
    }

    GradientDrawable gradient(int c1, int c2, int radiusDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) g.setStroke(Math.max(1, dp(1)), strokeColor);
        return g;
    }

    Drawable ripple(Drawable content, int radiusDp) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(darkTheme
                        ? Color.argb(48, 255, 255, 255) : Color.argb(36, 0, 0, 0)),
                content, mask);
    }

    /** Latar dengan indikator fokus keyboard/D-pad yang terlihat. */
    Drawable focusedBackground(Drawable normal, int radiusDp) {
        android.graphics.drawable.StateListDrawable states =
                new android.graphics.drawable.StateListDrawable();
        GradientDrawable focused = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{CARD2, CARD2});
        focused.setCornerRadius(dp(radiusDp));
        focused.setStroke(Math.max(2, dp(2)), PRIMARY);
        states.addState(new int[]{android.R.attr.state_focused},
                ripple(focused, radiusDp));
        states.addState(new int[]{}, normal);
        return states;
    }

    GradientDrawable appBackground() {
        // Latar polos minimalis elegan seperti referensi, tanpa wallpaper.
        return round(BG, 0, 0);
    }

    /** Semua scrollbar disembunyikan total, scroll tetap jalan. */
    static void hideScrollbars(View v) {
        v.setVerticalScrollBarEnabled(false);
        v.setHorizontalScrollBarEnabled(false);
        v.setScrollbarFadingEnabled(false);
        v.setOverScrollMode(View.OVER_SCROLL_NEVER);
    }

    Button btn(String s, int bg, int fg) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14.5f * fontScale);
        b.setTextColor(fg);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(dp(48));
        b.setStateListAnimator(null);
        b.setElevation(0);
        boolean primary = (bg == BLUE);
        if (primary) b.setTextColor(ON_PRIMARY);
        Drawable d = primary
                ? round(PRIMARY, 16, 0)
                : round(bg, 16, bg == CARD2 ? BORDER : 0);
        b.setBackground(focusedBackground(ripple(d, 16), 16));
        b.setPadding(dp(16), dp(11), dp(16), dp(11));
        pressFeedback(b);
        return b;
    }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(ripple(gradient(CARD, CARD, 20, BORDER), 20));
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setElevation(dp(2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(12));
        c.setLayoutParams(lp);
        return c;
    }

    EditText input(String hint, boolean number, boolean emailType) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(emailType ? 254 : 80)});
        e.setTextColor(TEXT);
        e.setHintTextColor(FAINT);
        e.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15 * fontScale);
        e.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        e.setBackground(focusedBackground(round(CARD2, 14, BORDER), 14));
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        e.setMinHeight(dp(52));
        if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (emailType) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        e.setLayoutParams(lp);
        return e;
    }

    Spinner spinner(String[] items, String preselect) {
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_dropdown_item, items) {
            @Override public View getView(int pos, View v, ViewGroup parent) {
                TextView t = (TextView) super.getView(pos, v, parent);
                t.setTextColor(TEXT);
                t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15 * fontScale);
                t.setPadding(dp(4), dp(6), dp(4), dp(6));
                return t;
            }
            @Override public View getDropDownView(int pos, View v, ViewGroup parent) {
                TextView t = (TextView) super.getDropDownView(pos, v, parent);
                t.setTextColor(TEXT);
                t.setBackgroundColor(CARD2);
                t.setPadding(dp(14), dp(14), dp(14), dp(14));
                t.setMinimumHeight(dp(48));
                return t;
            }
        };
        sp.setAdapter(ad);
        sp.setBackground(round(CARD2, 14, BORDER));
        sp.setPadding(dp(10), dp(8), dp(10), dp(8));
        sp.setMinimumHeight(dp(52));
        if (preselect != null)
            for (int i = 0; i < items.length; i++)
                if (items[i].equals(preselect)) sp.setSelection(i);
        return sp;
    }

    AlertDialog.Builder dialogBuilder() {
        // Tema aktivitas gelap (bukan Dialog_Alert terang): teks putih di atas
        // kartu gelap, konsisten dengan aplikasi dan nyaman di mata.
        return new AlertDialog.Builder(this) {
            @Override public AlertDialog.Builder setView(View view) {
                ScrollView scroll = new ScrollView(MainActivity.this);
                hideScrollbars(scroll);
                scroll.setFillViewport(false);
                scroll.addView(view);
                return super.setView(scroll);
            }
            @Override public AlertDialog show() {
                AlertDialog d = super.show();
                openDialogs.add(d);
                d.setOnDismissListener(dialog -> {
                    openDialogs.remove(d);
                    maybeApplyPendingDownload();
                });
                try {
                    if (d.getWindow() != null) {
                        d.getWindow().setBackgroundDrawable(round(CARD, 24, BORDER));
                        if (pinEnabled() || (data != null && hidden()))
                            d.getWindow().addFlags(
                                android.view.WindowManager.LayoutParams.FLAG_SECURE);
                    }
                    TextView title = d.findViewById(android.R.id.title);
                    if (title != null) title.setTextColor(TEXT);
                    TextView msg = d.findViewById(android.R.id.message);
                    if (msg != null) { msg.setTextColor(MUTED); msg.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14 * fontScale); }
                    for (int which : new int[]{AlertDialog.BUTTON_POSITIVE,
                            AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
                        Button b = d.getButton(which);
                        if (b != null) {
                            b.setTextColor(which == AlertDialog.BUTTON_POSITIVE ? TEXT : MUTED);
                            b.setAllCaps(false);
                            b.setMinHeight(dp(48));
                        }
                    }
                } catch (Exception ignored) {}
                return d;
            }
        };
    }

    void styleCheck(CheckBox c) {
        c.setButtonTintList(ColorStateList.valueOf(BLUE));
        c.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14 * fontScale);
        c.setPadding(0, dp(8), 0, dp(8));
        c.setMinimumHeight(dp(48));
    }

    /** Ikon garis sederhana digambar Canvas: tajam, tanpa emoji, tanpa file gambar. */
    class IconView extends View {
        String kind;
        int color;
        void setKindColor(String newKind, int newColor) {
            kind = newKind; color = newColor;
            paint.setColor(newColor);
            invalidate();
        }
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        IconView(String kind, int color) {
            super(MainActivity.this);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            this.kind = kind;
            this.color = color;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float u = Math.min(w, h) / 24f;
            paint.setStrokeWidth(Math.max(1.6f, 1.9f * u));
            float cx = w / 2f, cy = h / 2f;
            Path p = new Path();
            switch (kind) {
                case "menu":
                    cv.drawLine(cx - 7*u, cy - 5*u, cx + 7*u, cy - 5*u, paint);
                    cv.drawLine(cx - 7*u, cy, cx + 7*u, cy, paint);
                    cv.drawLine(cx - 7*u, cy + 5*u, cx + 7*u, cy + 5*u, paint);
                    break;
                case "eye": case "eyeoff":
                    p.moveTo(cx - 9*u, cy);
                    p.quadTo(cx, cy - 8*u, cx + 9*u, cy);
                    p.quadTo(cx, cy + 8*u, cx - 9*u, cy);
                    cv.drawPath(p, paint);
                    cv.drawCircle(cx, cy, 3.2f*u, paint);
                    if ("eyeoff".equals(kind))
                        cv.drawLine(cx - 8*u, cy + 8*u, cx + 8*u, cy - 8*u, paint);
                    break;
                case "wallet":
                    cv.drawRoundRect(new RectF(cx-9*u, cy-6*u, cx+9*u, cy+7*u), 3*u, 3*u, paint);
                    p.moveTo(cx + 2*u, cy - 2*u); p.lineTo(cx + 9*u, cy - 2*u);
                    p.lineTo(cx + 9*u, cy + 3*u); p.lineTo(cx + 2*u, cy + 3*u);
                    p.close(); cv.drawPath(p, paint);
                    paint.setStyle(Paint.Style.FILL);
                    cv.drawCircle(cx + 5.5f*u, cy + 0.5f*u, 1.3f*u, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    break;
                case "bank":
                    p.moveTo(cx - 9*u, cy - 4*u); p.lineTo(cx, cy - 9*u);
                    p.lineTo(cx + 9*u, cy - 4*u); cv.drawPath(p, paint);
                    cv.drawLine(cx - 8*u, cy - 1*u, cx + 8*u, cy - 1*u, paint);
                    for (int i = -1; i <= 1; i++)
                        cv.drawLine(cx + i*5.5f*u, cy + 1*u, cx + i*5.5f*u, cy + 6*u, paint);
                    cv.drawLine(cx - 8*u, cy + 8*u, cx + 8*u, cy + 8*u, paint);
                    break;
                case "cash":
                    cv.drawRoundRect(new RectF(cx-9*u, cy-6*u, cx+9*u, cy+6*u), 2*u, 2*u, paint);
                    cv.drawCircle(cx, cy, 3.4f*u, paint);
                    break;
                case "phone":
                    cv.drawRoundRect(new RectF(cx-5.5f*u, cy-9*u, cx+5.5f*u, cy+9*u), 2.5f*u, 2.5f*u, paint);
                    cv.drawLine(cx - 2*u, cy + 6*u, cx + 2*u, cy + 6*u, paint);
                    break;
                case "card":
                    cv.drawRoundRect(new RectF(cx-9*u, cy-6*u, cx+9*u, cy+6*u), 2.5f*u, 2.5f*u, paint);
                    cv.drawLine(cx - 9*u, cy - 2*u, cx + 9*u, cy - 2*u, paint);
                    break;
                case "target":
                    cv.drawCircle(cx, cy, 8*u, paint);
                    cv.drawCircle(cx, cy, 4.5f*u, paint);
                    paint.setStyle(Paint.Style.FILL);
                    cv.drawCircle(cx, cy, 1.6f*u, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    break;
                case "receipt":
                    cv.drawRoundRect(new RectF(cx-6*u, cy-9*u, cx+6*u, cy+9*u), 2*u, 2*u, paint);
                    cv.drawLine(cx - 3*u, cy - 4*u, cx + 3*u, cy - 4*u, paint);
                    cv.drawLine(cx - 3*u, cy, cx + 3*u, cy, paint);
                    cv.drawLine(cx - 3*u, cy + 4*u, cx + 1*u, cy + 4*u, paint);
                    break;
                case "plus":
                    cv.drawLine(cx, cy - 7*u, cx, cy + 7*u, paint);
                    cv.drawLine(cx - 7*u, cy, cx + 7*u, cy, paint);
                    break;
                case "trash":
                    cv.drawLine(cx - 8*u, cy - 6*u, cx + 8*u, cy - 6*u, paint);
                    cv.drawLine(cx - 3*u, cy - 6*u, cx - 3*u, cy - 9*u, paint);
                    cv.drawLine(cx + 3*u, cy - 6*u, cx + 3*u, cy - 9*u, paint);
                    cv.drawLine(cx - 3*u, cy - 9*u, cx + 3*u, cy - 9*u, paint);
                    p.moveTo(cx - 6*u, cy - 6*u); p.lineTo(cx - 5*u, cy + 8*u);
                    p.lineTo(cx + 5*u, cy + 8*u); p.lineTo(cx + 6*u, cy - 6*u);
                    cv.drawPath(p, paint);
                    cv.drawLine(cx - 2*u, cy - 2*u, cx - 2*u, cy + 5*u, paint);
                    cv.drawLine(cx + 2*u, cy - 2*u, cx + 2*u, cy + 5*u, paint);
                    break;
                case "check":
                    p.moveTo(cx - 7*u, cy + 1*u);
                    p.lineTo(cx - 2*u, cy + 6*u);
                    p.lineTo(cx + 7*u, cy - 6*u);
                    cv.drawPath(p, paint);
                    break;
                case "home":
                    p.moveTo(cx - 8*u, cy + 1*u); p.lineTo(cx, cy - 8*u);
                    p.lineTo(cx + 8*u, cy + 1*u); cv.drawPath(p, paint);
                    p.reset();
                    p.moveTo(cx - 5.5f*u, cy - 1*u); p.lineTo(cx - 5.5f*u, cy + 8*u);
                    p.lineTo(cx + 5.5f*u, cy + 8*u); p.lineTo(cx + 5.5f*u, cy - 1*u);
                    cv.drawPath(p, paint);
                    break;
                case "list":
                    for (int i = -1; i <= 1; i++) {
                        paint.setStyle(Paint.Style.FILL);
                        cv.drawCircle(cx - 7*u, cy + i*5.5f*u, 1.3f*u, paint);
                        paint.setStyle(Paint.Style.STROKE);
                        cv.drawLine(cx - 3*u, cy + i*5.5f*u, cx + 8*u, cy + i*5.5f*u, paint);
                    }
                    break;
                case "settings":
                    cv.drawCircle(cx, cy, 3.2f*u, paint);
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4;
                        cv.drawLine(cx + (float)Math.cos(a)*6*u, cy + (float)Math.sin(a)*6*u,
                                cx + (float)Math.cos(a)*8.5f*u, cy + (float)Math.sin(a)*8.5f*u, paint);
                    }
                    break;
                case "lock":
                    cv.drawRoundRect(new RectF(cx-6.5f*u, cy-1*u, cx+6.5f*u, cy+8*u), 2*u, 2*u, paint);
                    cv.drawArc(new RectF(cx-4.5f*u, cy-9*u, cx+4.5f*u, cy+2*u), 180, 180, false, paint);
                    paint.setStyle(Paint.Style.FILL);
                    cv.drawCircle(cx, cy + 3.5f*u, 1.5f*u, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    break;
                case "mail":
                    cv.drawRoundRect(new RectF(cx-9*u, cy-6*u, cx+9*u, cy+6*u), 2*u, 2*u, paint);
                    p.moveTo(cx - 9*u, cy - 4*u); p.lineTo(cx, cy + 2*u);
                    p.lineTo(cx + 9*u, cy - 4*u); cv.drawPath(p, paint);
                    break;
                case "info":
                    cv.drawCircle(cx, cy, 8.5f*u, paint);
                    paint.setStyle(Paint.Style.FILL);
                    cv.drawCircle(cx, cy - 4*u, 1.4f*u, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    cv.drawLine(cx, cy - 1*u, cx, cy + 5*u, paint);
                    break;
                case "shield":
                    p.moveTo(cx, cy - 9*u); p.lineTo(cx + 7*u, cy - 6*u);
                    p.lineTo(cx + 7*u, cy + 1*u);
                    p.quadTo(cx + 7*u, cy + 7*u, cx, cy + 9.5f*u);
                    p.quadTo(cx - 7*u, cy + 7*u, cx - 7*u, cy + 1*u);
                    p.lineTo(cx - 7*u, cy - 6*u); p.close();
                    cv.drawPath(p, paint);
                    p.reset();
                    p.moveTo(cx - 3.5f*u, cy); p.lineTo(cx - 1*u, cy + 3*u);
                    p.lineTo(cx + 4*u, cy - 3*u); cv.drawPath(p, paint);
                    break;
                case "bag":
                    p.moveTo(cx - 6*u, cy - 3*u); p.lineTo(cx + 6*u, cy - 3*u);
                    p.lineTo(cx + 7*u, cy + 8*u); p.lineTo(cx - 7*u, cy + 8*u);
                    p.close(); cv.drawPath(p, paint);
                    cv.drawArc(new RectF(cx-3.5f*u, cy-9*u, cx+3.5f*u, cy-1*u), 180, 180, false, paint);
                    break;
                case "bowl":
                    cv.drawArc(new RectF(cx-9*u, cy-6*u, cx+9*u, cy+8*u), 0, 180, false, paint);
                    cv.drawLine(cx - 9*u, cy + 1*u, cx + 9*u, cy + 1*u, paint);
                    cv.drawLine(cx - 3*u, cy - 8*u, cx - 3*u, cy - 4*u, paint);
                    cv.drawLine(cx + 3*u, cy - 8*u, cx + 3*u, cy - 4*u, paint);
                    break;
                case "book":
                    p.moveTo(cx, cy - 7*u);
                    p.quadTo(cx - 4*u, cy - 9*u, cx - 8*u, cy - 7*u);
                    p.lineTo(cx - 8*u, cy + 7*u);
                    p.quadTo(cx - 4*u, cy + 5*u, cx, cy + 7*u);
                    p.quadTo(cx + 4*u, cy + 5*u, cx + 8*u, cy + 7*u);
                    p.lineTo(cx + 8*u, cy - 7*u);
                    p.quadTo(cx + 4*u, cy - 9*u, cx, cy - 7*u);
                    cv.drawPath(p, paint);
                    cv.drawLine(cx, cy - 7*u, cx, cy + 7*u, paint);
                    break;
                case "chart":
                    cv.drawLine(cx - 8*u, cy + 8*u, cx + 8*u, cy + 8*u, paint);
                    cv.drawLine(cx - 4*u, cy + 8*u, cx - 4*u, cy + 1*u, paint);
                    cv.drawLine(cx + 1*u, cy + 8*u, cx + 1*u, cy - 4*u, paint);
                    cv.drawLine(cx + 6*u, cy + 8*u, cx + 6*u, cy - 8*u, paint);
                    break;
                case "chevron":
                    p.moveTo(cx - 3*u, cy - 6*u); p.lineTo(cx + 3*u, cy);
                    p.lineTo(cx - 3*u, cy + 6*u); cv.drawPath(p, paint);
                    break;
                case "car":
                    p.moveTo(cx-8*u,cy+5*u); p.lineTo(cx-6*u,cy-2*u); p.lineTo(cx-3*u,cy-6*u);
                    p.lineTo(cx+4*u,cy-6*u); p.lineTo(cx+7*u,cy-2*u); p.lineTo(cx+8*u,cy+5*u);
                    p.close(); cv.drawPath(p,paint);
                    paint.setStyle(Paint.Style.FILL);
                    cv.drawCircle(cx-4.5f*u,cy+5*u,1.7f*u,paint);
                    cv.drawCircle(cx+4.5f*u,cy+5*u,1.7f*u,paint);
                    paint.setStyle(Paint.Style.STROKE);
                    break;
                case "heart":
                    p.moveTo(cx,cy+8*u);
                    p.cubicTo(cx-11*u,cy, cx-7*u,cy-9*u, cx,cy-4*u);
                    p.cubicTo(cx+7*u,cy-9*u, cx+11*u,cy, cx,cy+8*u);
                    cv.drawPath(p,paint);
                    break;
                case "game":
                    cv.drawRoundRect(new RectF(cx-9*u,cy-5*u,cx+9*u,cy+6*u),5*u,5*u,paint);
                    cv.drawLine(cx-5*u,cy-1*u,cx-5*u,cy+3*u,paint);
                    cv.drawLine(cx-7*u,cy+1*u,cx-3*u,cy+1*u,paint);
                    paint.setStyle(Paint.Style.FILL);
                    cv.drawCircle(cx+4*u,cy-1*u,1.3f*u,paint);
                    cv.drawCircle(cx+6.5f*u,cy+2*u,1.3f*u,paint);
                    paint.setStyle(Paint.Style.STROKE);
                    break;
                case "scissors":
                    cv.drawCircle(cx-5*u,cy+6*u,3*u,paint);
                    cv.drawCircle(cx+5*u,cy+6*u,3*u,paint);
                    cv.drawLine(cx-3*u,cy+4*u,cx+7*u,cy-8*u,paint);
                    cv.drawLine(cx+3*u,cy+4*u,cx-7*u,cy-8*u,paint);
                    break;
                case "film":
                    cv.drawRoundRect(new RectF(cx-9*u,cy-7*u,cx+9*u,cy+7*u),2*u,2*u,paint);
                    cv.drawLine(cx-4*u,cy-7*u,cx-4*u,cy+7*u,paint);
                    cv.drawLine(cx+4*u,cy-7*u,cx+4*u,cy+7*u,paint);
                    cv.drawLine(cx-9*u,cy-2*u,cx-4*u,cy-2*u,paint);
                    cv.drawLine(cx+4*u,cy-2*u,cx+9*u,cy-2*u,paint);
                    break;
                case "people":
                    cv.drawCircle(cx-4*u,cy-4*u,3.5f*u,paint);
                    cv.drawCircle(cx+5*u,cy-4*u,3*u,paint);
                    cv.drawArc(new RectF(cx-9*u,cy,cx+1*u,cy+10*u),180,180,false,paint);
                    cv.drawArc(new RectF(cx+1*u,cy+1*u,cx+10*u,cy+10*u),180,180,false,paint);
                    break;
                case "shirt":
                    p.moveTo(cx-3*u,cy-8*u); p.lineTo(cx-9*u,cy-4*u); p.lineTo(cx-6*u,cy+1*u);
                    p.lineTo(cx-6*u,cy+8*u); p.lineTo(cx+6*u,cy+8*u); p.lineTo(cx+6*u,cy+1*u);
                    p.lineTo(cx+9*u,cy-4*u); p.lineTo(cx+3*u,cy-8*u);
                    p.quadTo(cx,cy-5*u,cx-3*u,cy-8*u); cv.drawPath(p,paint);
                    break;
                case "fingerprint":
                    for (int i=1;i<=3;i++)
                        cv.drawArc(new RectF(cx-i*3*u,cy-i*3.4f*u,cx+i*3*u,cy+i*3.8f*u),200,300,false,paint);
                    cv.drawLine(cx,cy+2*u,cx,cy+8*u,paint);
                    break;
                case "person":
                    cv.drawCircle(cx,cy-4*u,4*u,paint);
                    cv.drawArc(new RectF(cx-8*u,cy+1*u,cx+8*u,cy+12*u),180,180,false,paint);
                    break;
                case "search":
                    cv.drawCircle(cx-2*u,cy-2*u,6*u,paint);
                    cv.drawLine(cx+2.5f*u,cy+2.5f*u,cx+8*u,cy+8*u,paint);
                    break;
                case "cloud":
                    p.moveTo(cx-7*u,cy+6*u);
                    p.arcTo(new RectF(cx-10*u,cy-1*u,cx-3*u,cy+6*u),90,180,false);
                    p.arcTo(new RectF(cx-6*u,cy-7*u,cx+3*u,cy+2*u),180,180,false);
                    p.arcTo(new RectF(cx+2*u,cy-3*u,cx+10*u,cy+6*u),270,180,false);
                    p.close(); cv.drawPath(p,paint);
                    break;
                case "chat":
                    cv.drawRoundRect(new RectF(cx-9*u,cy-7*u,cx+9*u,cy+5*u),4*u,4*u,paint);
                    p.moveTo(cx-4*u,cy+5*u); p.lineTo(cx-4*u,cy+9*u); p.lineTo(cx+2*u,cy+5*u);
                    cv.drawPath(p,paint);
                    break;
                default:
                    cv.drawCircle(cx, cy, 7*u, paint);
            }
        }
    }

    View iconCircle(String kind, int color, int sizeDp, int iconDp) {
        FrameLayout f = new FrameLayout(this);
        f.setBackground(round(Color.argb(48, Color.red(color), Color.green(color),
                Color.blue(color)), 999, Color.argb(76, Color.red(color),
                Color.green(color), Color.blue(color))));
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        IconView iv = new IconView(kind, color);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(iconDp), dp(iconDp),
                Gravity.CENTER);
        iv.setLayoutParams(lp);
        f.addView(iv);
        return f;
    }


    /** Ikon gambar kiriman Abin (siluet hitam transparan), di-tint warna
        akun/kategori supaya terbaca di tema gelap dan terang. */
    View imageIconCircle(String resName, int color, int sizeDp, int iconDp) {
        FrameLayout f = new FrameLayout(this);
        f.setBackground(round(Color.argb(48, Color.red(color), Color.green(color),
                Color.blue(color)), 999, Color.argb(76, Color.red(color),
                Color.green(color), Color.blue(color))));
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        ImageView iv = new ImageView(this);
        Bitmap icon = iconBitmap(resName);
        if (icon != null) iv.setImageBitmap(icon);
        iv.setColorFilter(color);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        iv.setLayoutParams(new FrameLayout.LayoutParams(dp(iconDp), dp(iconDp),
                Gravity.CENTER));
        f.addView(iv);
        return f;
    }

    /** Decode ikon siluet dari data teks IconAssets (alfa zlib+Base64). */
    Bitmap iconBitmap(String resName) {
        Bitmap cached = iconBitmapCache.get(resName);
        if (cached != null) return cached;
        String encoded = IconAssets.base64For(resName);
        if (encoded == null) return null;
        try {
            byte[] compressed = Base64.decode(encoded, Base64.NO_WRAP);
            java.util.zip.Inflater inflater = new java.util.zip.Inflater();
            inflater.setInput(compressed);
            byte[] alpha = new byte[IconAssets.SIZE * IconAssets.SIZE];
            int produced = inflater.inflate(alpha);
            inflater.end();
            if (produced != alpha.length) return null;
            int[] pixels = new int[alpha.length];
            for (int i = 0; i < alpha.length; i++)
                pixels[i] = (alpha[i] & 0xff) << 24; // hitam, alfa asli
            Bitmap bmp = Bitmap.createBitmap(pixels, IconAssets.SIZE,
                    IconAssets.SIZE, Bitmap.Config.ARGB_8888);
            iconBitmapCache.put(resName, bmp);
            return bmp;
        } catch (Exception e) {
            return null;
        }
    }

    String accountImageRes(String name) {
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        if (n.equals("semua akun")) return "ic_semua_akun";
        if (n.equals("tabungan")) return "ic_tabungan";
        if (n.contains("tunai") || n.contains("cash")) return "ic_tunai";
        if (n.contains("shopee") || n.contains("gopay") || n.contains("seabank")
                || n.contains("jago") || n.contains("paypal")
                || n.contains("dana") || n.contains("ovo")
                || n.contains("linkaja") || n.contains("jenius")
                || n.equals("blu") || n.contains("pay"))
            return "ic_ewallet";
        if (n.contains("bri") || n.contains("bca") || n.contains("mandiri")
                || n.contains("bni") || n.contains("bsi") || n.contains("bank"))
            return "ic_bank";
        // Akun kustom lain (mis. Amazon): kantong uang generik,
        // bukan logo resmi merek.
        return "ic_semua_akun";
    }

    String categoryImageRes(String cat) {
        String n = cat == null ? "" : cat.toLowerCase(Locale.ROOT);
        if (n.contains("tabungan")) return "ic_tabungan";
        if (n.contains("makan") || n.contains("jajan") || n.contains("minum")
                || n.contains("kopi") || n.contains("teh")) return "ic_makan";
        if (n.contains("transport") || n.contains("bensin")
                || n.contains("parkir") || n.contains("ojek")
                || n.contains("kereta")) return "ic_transport";
        if (n.contains("belanja") || n.contains("amazon")
                || n.contains("shop") || n.contains("toko")
                || n.contains("market")) return "ic_belanja";
        if (n.contains("gaji") || n.contains("kiriman")
                || n.contains("freelance")) return "ic_tunai";
        return null;
    }

    View accountIconView(String name, int color, int sizeDp, int iconDp) {
        return imageIconCircle(accountImageRes(name), color, sizeDp, iconDp);
    }

    View categoryIconView(String cat, int color, int sizeDp, int iconDp) {
        String res = categoryImageRes(cat);
        return res != null
                ? imageIconCircle(res, color, sizeDp, iconDp)
                : iconCircle(categoryIconKind(cat), color, sizeDp, iconDp);
    }

    View iconButton(String kind, String desc, View.OnClickListener click) {
        FrameLayout f = new FrameLayout(this);
        f.setContentDescription(desc);
        f.setBackground(ripple(round(CARD, 999, BORDER), 999));
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        f.setClickable(true);
        f.setFocusable(true);
        IconView iv = new IconView(kind, TEXT);
        iv.setLayoutParams(new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        f.addView(iv);
        f.setOnClickListener(click);
        pressFeedback(f);
        return f;
    }

    TextView chip(String s, int color) {
        TextView t = tv(s, 11.5f, color, true);
        t.setBackground(round(Color.argb(48, Color.red(color), Color.green(color),
                Color.blue(color)), 999, 0));
        t.setPadding(dp(10), dp(5), dp(10), dp(5));
        return t;
    }

    LinearLayout sectionHeader(String title, String subtitle) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(10));
        box.setLayoutParams(lp);
        TextView heading = tv(title, 17.5f, TEXT, true);
        heading.setAccessibilityHeading(true);
        box.addView(heading);
        if (subtitle != null) {
            TextView sub = tv(subtitle, 12.5f, MUTED, false);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.setMargins(0, dp(3), 0, 0);
            sub.setLayoutParams(slp);
            box.addView(sub);
        }
        return box;
    }

    View emptyCard(String kind, int color, String title, String subtitle) {
        return emptyCard(kind, color, title, subtitle, null, null);
    }

    View emptyCard(String kind, int color, String title, String subtitle,
                   String ctaLabel, View.OnClickListener ctaClick) {
        LinearLayout c = card();
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.addView(iconCircle(kind, color, 46, 24));
        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(14), 0, 0, 0);
        txt.setLayoutParams(lp);
        txt.addView(tv(title, 14.5f, TEXT, true));
        TextView sub = tv(subtitle, 12.5f, MUTED, false);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(3), 0, 0);
        sub.setLayoutParams(slp);
        txt.addView(sub);
        if (ctaLabel != null && ctaClick != null) {
            Button cta = btn(ctaLabel, BLUE, Color.WHITE);
            LinearLayout.LayoutParams ctaLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(48));
            ctaLp.setMargins(0, dp(12), 0, 0);
            cta.setLayoutParams(ctaLp);
            cta.setOnClickListener(ctaClick);
            txt.addView(cta);
        }
        c.addView(txt);
        return c;
    }

    String accountIconKind(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.contains("tunai") || n.contains("cash")) return "cash";
        if (n.contains("pay") || n.contains("dana") || n.contains("ovo")
                || n.contains("jago") || n.contains("seabank")) return "phone";
        if (n.contains("bri") || n.contains("bca") || n.contains("mandiri")
                || n.contains("bni") || n.contains("bsi") || n.contains("bank"))
            return "bank";
        if (n.contains("amazon") || n.contains("shop") || n.contains("toko")
                || n.contains("market")) return "bag";
        return "wallet";
    }

    int accountColor(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (darkTheme) {
            if (n.equals("semua akun")) return Color.rgb(196, 181, 253);
            if (n.contains("tunai")) return Color.rgb(167, 243, 208);
            if (n.contains("bri")) return Color.rgb(147, 197, 253);
            if (n.contains("shopee")) return Color.rgb(253, 186, 116);
            if (n.contains("gopay")) return Color.rgb(103, 232, 249);
            if (n.contains("seabank")) return Color.rgb(125, 211, 252);
            if (n.contains("jago")) return Color.rgb(252, 211, 106);
            if (n.contains("paypal")) return Color.rgb(196, 181, 253);
            if (n.contains("tabungan")) return Color.rgb(253, 224, 171);
        } else {
            if (n.equals("semua akun")) return Color.rgb(106, 88, 200);
            if (n.contains("tunai")) return Color.rgb(4, 120, 87);
            if (n.contains("bri")) return Color.rgb(37, 99, 235);
            if (n.contains("shopee")) return Color.rgb(194, 65, 12);
            if (n.contains("gopay")) return Color.rgb(14, 116, 144);
            if (n.contains("seabank")) return Color.rgb(2, 132, 199);
            if (n.contains("jago")) return Color.rgb(180, 83, 9);
            if (n.contains("paypal")) return Color.rgb(109, 40, 217);
            if (n.contains("tabungan")) return Color.rgb(180, 83, 9);
        }
        int[] palette = {BLUE, TEAL, GOLD, PURPLE, GREEN};
        return palette[(name.hashCode() & 0x7fffffff) % palette.length];
    }

    String categoryIconKind(String cat) {
        String n = cat == null ? "" : cat.toLowerCase(Locale.ROOT);
        if (n.contains("makan") || n.contains("jajan") || n.contains("minum")
                || n.contains("kopi") || n.contains("teh") || n.contains("cafe")
                || n.contains("kafe")) return "bowl";
        if (n.contains("transport") || n.contains("bensin") || n.contains("parkir")
                || n.contains("ojek") || n.contains("kereta")) return "car";
        if (n.contains("belanja") || n.contains("amazon") || n.contains("shop")
                || n.contains("toko") || n.contains("market")) return "bag";
        if (n.contains("kuliah") || n.contains("buku") || n.contains("sekolah")
                || n.contains("kursus")) return "book";
        if (n.contains("pulsa") || n.contains("internet") || n.contains("hp")
                || n.contains("gadget")) return "phone";
        if (n.contains("laundry")) return "shirt";
        if (n.contains("barbershop")) return "scissors";
        if (n.contains("kesehatan")) return "heart";
        if (n.contains("hiburan")) return "film";
        if (n.contains("game")) return "game";
        if (n.contains("sedekah")) return "heart";
        if (n.contains("keluarga")) return "people";
        if (n.contains("gaji") || n.contains("kiriman") || n.contains("freelance"))
            return "cash";
        if (n.contains("tabungan")) return "target";
        if (n.contains("tagihan") || n.contains("langganan")) return "receipt";
        return "wallet";
    }

    int categoryColor(String cat) {
        String n = cat == null ? "" : cat.toLowerCase(Locale.ROOT);
        if (darkTheme) {
            if (n.contains("makan") || n.contains("jajan") || n.contains("minum"))
                return Color.rgb(253, 186, 116);
            if (n.contains("transport")) return Color.rgb(147, 197, 253);
            if (n.contains("belanja")) return Color.rgb(249, 168, 212);
            if (n.contains("kuliah") || n.contains("buku")) return Color.rgb(196, 181, 253);
            if (n.contains("pulsa") || n.contains("internet")) return Color.rgb(103, 232, 249);
            if (n.contains("kesehatan") || n.contains("sedekah")) return Color.rgb(110, 231, 183);
            if (n.contains("hiburan") || n.contains("game")) return Color.rgb(252, 211, 106);
            if (n.contains("tabungan")) return Color.rgb(253, 224, 171);
            if (n.contains("gaji") || n.contains("kiriman") || n.contains("freelance"))
                return Color.rgb(110, 231, 183);
            if (n.contains("tagihan") || n.contains("langganan")) return Color.rgb(252, 165, 165);
        } else {
            if (n.contains("makan") || n.contains("jajan") || n.contains("minum"))
                return Color.rgb(194, 65, 12);
            if (n.contains("transport")) return Color.rgb(37, 99, 235);
            if (n.contains("belanja")) return Color.rgb(190, 24, 93);
            if (n.contains("kuliah") || n.contains("buku")) return Color.rgb(109, 40, 217);
            if (n.contains("pulsa") || n.contains("internet")) return Color.rgb(14, 116, 144);
            if (n.contains("kesehatan") || n.contains("sedekah")) return Color.rgb(4, 120, 87);
            if (n.contains("hiburan") || n.contains("game")) return Color.rgb(180, 83, 9);
            if (n.contains("tabungan")) return Color.rgb(161, 98, 7);
            if (n.contains("gaji") || n.contains("kiriman") || n.contains("freelance"))
                return Color.rgb(4, 120, 87);
            if (n.contains("tagihan") || n.contains("langganan")) return Color.rgb(190, 40, 40);
        }
        int[] palette = {BLUE, TEAL, GOLD, PURPLE, GREEN};
        return palette[(n.hashCode() & 0x7fffffff) % palette.length];
    }

    void styleWindow() {
        applyPalette();
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        try {
            int flags = getWindow().getDecorView().getSystemUiVisibility();
            if (darkTheme) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 27) {
                if (darkTheme) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                else flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            getWindow().getDecorView().setSystemUiVisibility(flags);
        } catch (Exception ignored) {}
        if (pinEnabled() || (data != null && hidden()))
            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        else
            getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
    }

    String[] accountNames() {
        JSONArray acc = accounts();
        String[] names = new String[acc.length()];
        for (int i = 0; i < acc.length(); i++) {
            JSONObject a = acc.optJSONObject(i);
            names[i] = a == null ? t("Akun") : a.optString("name", t("Akun"));
        }
        return names;
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    // ---------- layar utama ----------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        currentActivity = new java.lang.ref.WeakReference<>(this);
        registerScreenOffReceiver();
        if (savedInstanceState != null) {
            selectedAccount = savedInstanceState.getString("selectedAccount", "Semua akun");
            currentPage = savedInstanceState.getString("currentPage", "tx");
            navTab = savedInstanceState.getString("navTab", "home");
            txQuery = savedInstanceState.getString("txQuery", "");
        }
        load();
        if (loadError) { buildLoadError(); return; }
        // Sesi jeda kunci tersimpan terenkripsi: menutup aplikasi
        // lalu membuka lagi dalam jeda tidak meminta PIN/sidik jari.
        // Layar mati, HP restart, jeda lewat, atau tanpa sesi tetap kunci.
        unlocked = restoreLockSession();
        if (unlocked) {
            build();
            if (savedInstanceState == null) introDeferredSync = true;
            else requestSync("buka", false);
        }
        else buildLock();
        if (savedInstanceState == null) showIntroLogo();
    }


    /**
     * Animasi pembuka logo (disetujui Abin dari video pratinjau):
     * logo koin Rp zoom overshoot -> goyang/getar makin kuat ->
     * koin uang keluar menyebar -> fade ke background tema pengguna
     * dan UI. Tanpa tulisan. Total 1.200ms, ketuk untuk melewati,
     * sentuhan tidak tembus. Reduced motion: fade kecil 420ms saja.
     * Hanya cold start; sidik jari/sinkron ditunda sampai selesai.
     */
    void showIntroLogo() {
        if (root == null || introActive) return;
        applyPalette();
        introActive = true;
        introFinishing = false;
        introUiRevealed = false;
        introUnderlyingViews.clear();
        introUnderlyingState.clear();
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            introUnderlyingViews.add(child);
            introUnderlyingState.add(new int[]{
                    child.getImportantForAccessibility(),
                    child instanceof ViewGroup
                        ? ((ViewGroup) child).getDescendantFocusability()
                        : ViewGroup.FOCUS_AFTER_DESCENDANTS});
            child.setAlpha(0f);
            if (!reducedMotion()) child.setTranslationY(dp(14));
            // UI bawah (bottom nav/FAB) disembunyikan dari TalkBack
            // dan fokus selama intro berjalan.
            child.setImportantForAccessibility(
                    View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            if (child instanceof ViewGroup)
                ((ViewGroup) child).setDescendantFocusability(
                        ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        }
        final FrameLayout overlay = new FrameLayout(this);
        introOverlay = overlay;
        overlay.setBackgroundColor(BG); // background tema pengguna
        overlay.setClickable(true);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setElevation(dp(24)); // di atas bottom nav/FAB
        overlay.setContentDescription(
                t("Animasi pembuka Celenganku. Ketuk untuk melewati."));
        overlay.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        final IntroLogoView stage = new IntroLogoView(reducedMotion());
        stage.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        overlay.addView(stage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.setOnClickListener(v -> skipIntro());
        root.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.bringToFront();
        overlay.requestFocus();
        final long total = reducedMotion() ? 420L : 1200L;
        android.animation.ValueAnimator anim =
                android.animation.ValueAnimator.ofFloat(0f, (float) total);
        introAnimator = anim;
        anim.setDuration(total);
        anim.setInterpolator(new android.view.animation.LinearInterpolator());
        anim.addUpdateListener(a -> {
            float elapsed = (Float) a.getAnimatedValue();
            stage.setElapsed(elapsed);
            float fadeStart = reducedMotion() ? 280f : 1020f;
            if (elapsed >= fadeStart) {
                float p = Math.min(1f, (elapsed - fadeStart)
                        / Math.max(1f, total - fadeStart));
                overlay.setAlpha(1f - p);
                revealIntroUi(reducedMotion() ? 140L : 180L);
            }
        });
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator a) {
                if (!introFinishing) finishIntro();
            }
        });
        anim.start();
    }

    void revealIntroUi(long durationMs) {
        if (introUiRevealed) return;
        introUiRevealed = true;
        for (View child : introUnderlyingViews) {
            child.animate().cancel();
            child.animate().alpha(1f).translationY(0f)
                    .setDuration(durationMs).setInterpolator(EASE_OUT).start();
        }
    }

    void skipIntro() {
        if (!introActive || introFinishing) return;
        introFinishing = true;
        if (introAnimator != null) introAnimator.cancel();
        revealIntroUi(reducedMotion() ? 120L : 160L);
        if (introOverlay != null) {
            introOverlay.animate().cancel();
            introOverlay.animate().alpha(0f)
                    .setDuration(reducedMotion() ? 120L : 160L)
                    .setInterpolator(EASE_OUT)
                    .withEndAction(this::finishIntro).start();
        } else finishIntro();
    }

    /** Selesaikan intro sekali saja, pulihkan UI, jalankan tertunda. */
    void finishIntro() {
        if (!introActive && introOverlay == null) return;
        introActive = false;
        introFinishing = false;
        if (introAnimator != null) {
            introAnimator.removeAllUpdateListeners();
            introAnimator.removeAllListeners();
            introAnimator = null;
        }
        if (introOverlay != null) {
            introOverlay.animate().cancel();
            ViewGroup parent = (ViewGroup) introOverlay.getParent();
            if (parent != null) parent.removeView(introOverlay);
            introOverlay = null;
        }
        for (int i = 0; i < introUnderlyingViews.size(); i++) {
            View child = introUnderlyingViews.get(i);
            int[] state = i < introUnderlyingState.size()
                    ? introUnderlyingState.get(i) : null;
            child.animate().cancel();
            child.setAlpha(1f);
            child.setTranslationY(0f);
            child.setImportantForAccessibility(state == null
                    ? View.IMPORTANT_FOR_ACCESSIBILITY_AUTO : state[0]);
            if (child instanceof ViewGroup)
                ((ViewGroup) child).setDescendantFocusability(state == null
                        ? ViewGroup.FOCUS_AFTER_DESCENDANTS : state[1]);
        }
        introUnderlyingViews.clear();
        introUnderlyingState.clear();
        introUiRevealed = false;
        boolean doBiometric = introDeferredBiometric;
        boolean doSync = introDeferredSync;
        introDeferredBiometric = false;
        introDeferredSync = false;
        if (isFinishing() || isDestroyed()) return;
        if (doBiometric && lockScreenShowing
                && biometricEnabled() && canUseBiometric())
            promptBiometric(this::unlockSuccess);
        else if (doSync && unlocked && !lockScreenShowing)
            requestSync("buka", false);
    }

    /** Rotasi/ganti tema di tengah intro: tutup tanpa memutar ulang. */
    void cancelIntroForRebuild() {
        if (!introActive) return;
        introFinishing = true;
        if (introAnimator != null) introAnimator.cancel();
        finishIntro();
    }

    /**
     * Panggung animasi pembuka: satu View Canvas, tanpa aset gambar,
     * partikel tetap (30 koin, 14 bintang) supaya ringan di HP lama.
     */
    class IntroLogoView extends View {
        final boolean reduced;
        float elapsed = 0f;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();
        final float[] coinJitterX = new float[30];
        final float[] coinJitterY = new float[30];
        final float[] coinDelay = new float[30];
        final float[] coinSpin = new float[30];

        IntroLogoView(boolean reducedMotion) {
            super(MainActivity.this);
            reduced = reducedMotion;
            textPaint.setTypeface(Typeface.create(
                    "sans-serif-medium", Typeface.BOLD));
            textPaint.setTextAlign(Paint.Align.CENTER);
            for (int i = 0; i < 30; i++) {
                coinJitterX[i] = ((i * 37) % 11 - 5) / 5f;
                coinJitterY[i] = ((i * 53) % 11 - 5) / 5f;
                coinDelay[i] = (i % 6) * 12f;
                coinSpin[i] = ((i * 29) % 9 - 4) * 14f;
            }
        }

        void setElapsed(float ms) { elapsed = ms; invalidate(); }
        float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }
        float lerp(float a, float b, float p) { return a + (b - a) * p; }
        float easeOut(float p) {
            p = clamp01(p);
            return 1f - (1f - p) * (1f - p) * (1f - p);
        }
        float easeInOut(float p) {
            p = clamp01(p);
            return p < 0.5f ? 2f * p * p
                    : 1f - (float) Math.pow(-2f * p + 2f, 2) / 2f;
        }
        float easeOutBack(float p) {
            p = clamp01(p);
            float c = 1.9f, q = p - 1f;
            return 1f + (c + 1f) * q * q * q + c * q * q;
        }

        @Override protected void onDraw(Canvas cv) {
            super.onDraw(cv);
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f, cy = h * 0.44f;
            float u = Math.min(dp(84), w * 0.24f);
            if (reduced) {
                float alpha = elapsed < 120f ? easeOut(elapsed / 120f)
                        : elapsed > 280f
                            ? 1f - clamp01((elapsed - 280f) / 140f) : 1f;
                drawShadow(cv, cx, cy, u, 1f, alpha);
                drawLogo(cv, cx, cy, u, 1f, 1f, 0f, alpha);
                return;
            }
            float t = elapsed;
            // Cepat: zoom 0-220, goyang 220-520, getar 520-800,
            // koin keluar 800-1020, fade 1020-1200.
            if (t < 800f) {
                float scaleX, scaleY, rot = 0f, dx = 0f, dy = 0f, alpha = 1f;
                if (t < 220f) {
                    float sc = lerp(0.18f, 1f, easeOutBack(t / 220f));
                    scaleX = sc; scaleY = sc;
                    alpha = clamp01(t / 110f);
                    dy = lerp(dp(22), 0f, easeOut(t / 220f));
                } else if (t < 520f) {
                    float p = (t - 220f) / 300f;
                    double wave = Math.sin(p * Math.PI * 4.0);
                    dy = (float) wave * dp(12) * (1f - p * 0.35f);
                    scaleX = 1f + (float) wave * 0.05f;
                    scaleY = 1f - (float) wave * 0.065f;
                    rot = (float) Math.sin(p * Math.PI * 2.0) * 3f;
                } else {
                    float p = (t - 520f) / 280f;
                    float amp = lerp(dp(2), dp(8), p * p);
                    dx = (float) Math.sin(t * 0.14) * amp;
                    dy = (float) Math.cos(t * 0.16) * amp * 0.8f;
                    float pulse = 1f + (float) Math.sin(t * 0.11) * 0.04f * p;
                    scaleX = pulse; scaleY = 2f - pulse;
                    rot = (float) Math.sin(t * 0.13) * lerp(1f, 5f, p);
                }
                float shadowScale = clamp01(scaleX)
                        * (1f - Math.abs(dy) / dp(90));
                drawShadow(cv, cx + dx, cy, u,
                        Math.max(0.35f, shadowScale), alpha);
                drawLogo(cv, cx + dx, cy + dy, u, scaleX, scaleY, rot, alpha);
            } else {
                float burstT = t - 800f;
                if (burstT < 130f) {
                    float p = burstT / 130f;
                    drawLogo(cv, cx, cy, u, lerp(1f, 1.24f, p),
                            lerp(1f, 1.24f, p), 0f, 1f - p);
                }
                drawRing(cv, cx, cy, burstT);
                drawStars(cv, cx, cy, u, burstT);
                drawCoins(cv, cx, cy, w, h, burstT);
            }
        }

        void drawShadow(Canvas cv, float cx, float cy, float u,
                        float scale, float alpha) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(Math.round(52 * alpha), 0, 0, 0));
            float rw = u * 0.92f * scale;
            cv.drawOval(new RectF(cx - rw, cy + u * 0.92f,
                    cx + rw, cy + u * 1.10f), paint);
        }

        /** Logo Celenganku: koin Rp emas cincin biru, tanpa tulisan. */
        void drawLogo(Canvas cv, float cx, float cy, float u,
                      float scaleX, float scaleY, float rot, float alpha) {
            if (alpha <= 0f) return;
            int a = Math.round(255 * clamp01(alpha));
            cv.save();
            cv.translate(cx, cy);
            cv.rotate(rot);
            cv.scale(scaleX, scaleY);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(a, 37, 99, 235));
            cv.drawCircle(0f, 0f, u, paint);
            paint.setColor(Color.argb(a, 245, 197, 66));
            cv.drawCircle(0f, 0f, u * 0.80f, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(u * 0.045f);
            paint.setColor(Color.argb(a, 180, 119, 9));
            cv.drawCircle(0f, 0f, u * 0.68f, paint);
            textPaint.setTextSize(u * 0.72f);
            textPaint.setColor(Color.argb(a, 89, 54, 4));
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            cv.drawText("Rp", 0f, -(fm.ascent + fm.descent) / 2f, textPaint);
            cv.restore();
        }

        void drawRing(Canvas cv, float cx, float cy, float burstT) {
            float p = clamp01(burstT / 300f);
            if (p >= 1f) return;
            float radius = lerp(dp(50),
                    Math.max(getWidth(), getHeight()) * 0.62f, easeOut(p));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(lerp(dp(7), dp(1), p));
            int ring = darkTheme ? TEAL : BLUE;
            paint.setColor(Color.argb(Math.round(190 * (1f - p)),
                    Color.red(ring), Color.green(ring), Color.blue(ring)));
            cv.drawCircle(cx, cy, radius, paint);
        }

        void drawStars(Canvas cv, float cx, float cy, float u, float burstT) {
            float p = clamp01(burstT / 320f);
            if (p >= 1f) return;
            float e = easeOut(p);
            for (int i = 0; i < 14; i++) {
                double angle = Math.PI * 2 * i / 14.0 + 0.12;
                float dist = lerp(u * 0.45f, u * (1.7f + (i % 4) * 0.28f), e);
                float x = cx + (float) Math.cos(angle) * dist;
                float y = cy + (float) Math.sin(angle) * dist;
                float s = dp(7 + (i % 3) * 3) * (1f - p * 0.45f);
                int col = i % 3 == 0 ? GOLD : i % 3 == 1 ? TEAL : PURPLE;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.argb(Math.round(235 * (1f - p)),
                        Color.red(col), Color.green(col), Color.blue(col)));
                path.reset();
                path.moveTo(x, y - s);
                path.quadTo(x, y, x + s, y);
                path.quadTo(x, y, x, y + s);
                path.quadTo(x, y, x - s, y);
                path.quadTo(x, y, x, y - s);
                path.close();
                cv.drawPath(path, paint);
            }
        }

        /** Koin uang keluar menyebar menutup layar sebentar. */
        void drawCoins(Canvas cv, float cx, float cy, float w, float h,
                       float burstT) {
            float cellW = w / 5f, cellH = h / 6f;
            float endR = Math.max(cellW, cellH) * 0.66f;
            for (int i = 0; i < 30; i++) {
                float p = clamp01((burstT - coinDelay[i]) / 220f);
                if (p <= 0f) continue;
                float e = easeInOut(p);
                int col = i % 5, row = i / 5;
                float endX = cellW * (col + 0.5f)
                        + coinJitterX[i] * cellW * 0.16f;
                float endY = cellH * (row + 0.5f)
                        + coinJitterY[i] * cellH * 0.16f;
                float midX = (cx + endX) / 2f + coinJitterY[i] * dp(24);
                float midY = (cy + endY) / 2f
                        - dp(30) * (1f - Math.abs(coinJitterX[i]));
                float q = 1f - e;
                float x = q * q * cx + 2f * q * e * midX + e * e * endX;
                float y = q * q * cy + 2f * q * e * midY + e * e * endY;
                float r = lerp(dp(11), endR, easeOut(p));
                drawCoin(cv, x, y, r, coinSpin[i] * e, clamp01(p * 3f));
            }
        }

        void drawCoin(Canvas cv, float x, float y, float r,
                      float rot, float alpha) {
            int a = Math.round(255 * clamp01(alpha));
            cv.save();
            cv.translate(x, y);
            cv.rotate(rot);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(a, 245, 197, 66));
            cv.drawCircle(0f, 0f, r, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, r * 0.055f));
            paint.setColor(Color.argb(a, 180, 119, 9));
            cv.drawCircle(0f, 0f, r * 0.96f, paint);
            paint.setStrokeWidth(Math.max(1f, r * 0.035f));
            paint.setColor(Color.argb(Math.round(a * 0.8f), 201, 138, 18));
            cv.drawCircle(0f, 0f, r * 0.78f, paint);
            if (r > dp(24)) {
                textPaint.setTextSize(r * 0.62f);
                textPaint.setColor(Color.argb(a, 89, 54, 4));
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                cv.drawText("Rp", 0f,
                        -(fm.ascent + fm.descent) / 2f, textPaint);
            }
            cv.restore();
        }
    }

    int lockDelayMinutes() {
        return data == null ? LockPolicy.DEFAULT
                : LockPolicy.normalize(data.optInt(
                        "lockDelayMinutes", LockPolicy.DEFAULT));
    }

    int bootCount() {
        try {
            return Settings.Global.getInt(getContentResolver(),
                    Settings.Global.BOOT_COUNT, -1);
        } catch (Exception e) { return -1; }
    }

    // Sesi terbuka persisten (hanya flag + waktu, bukan data keuangan):
    // dibuat sejak PIN/sidik jari berhasil, bukan baru saat aplikasi
    // ditinggalkan. Jadi close/recents/ganti aplikasi, bahkan proses
    // dibunuh Android selagi layar hidup, tidak meminta PIN lagi pada
    // jeda "Sampai layar dimatikan". Sesi gugur hanya oleh layar mati,
    // HP restart, jeda menit lewat, "Langsung", atau Kunci sekarang.
    // Batas jujur: bila proses sudah benar-benar dibunuh SEBELUM layar
    // dimatikan, Android tidak memberi riwayat layar mati ke aplikasi
    // tanpa layanan latar berat, jadi layar mati sesudah itu bisa
    // tidak tercatat. Itu batas platform, bukan janji mutlak.
    void establishLockSession() {
        screenOffSinceLeft = false;
        screenOffPending = false;
        leftAtElapsed = 0;
        if (prefs == null) return;
        if (!pinEnabled() || lockDelayMinutes() == 0) {
            prefs.edit().putBoolean("lock_session_valid", false)
                    .putBoolean("lock_screen_off", false).commit();
            return;
        }
        if (prefs.getBoolean("lock_session_valid", false)
                && !prefs.getBoolean("lock_screen_off", false)
                && prefs.getLong("lock_session_left_elapsed", 0) == 0
                && prefs.getInt("lock_session_boot", -2) == bootCount())
            return;
        prefs.edit()
                .putBoolean("lock_session_valid", true)
                .putBoolean("lock_screen_off", false)
                .putInt("lock_session_boot", bootCount())
                .putLong("lock_session_unlocked_elapsed",
                        SystemClock.elapsedRealtime())
                .putLong("lock_session_left_elapsed", 0)
                .commit();
    }

    /** Catat ditinggalkan tanpa menggugurkan sesi (layar masih hidup). */
    void persistLockSession() {
        if (prefs == null || !pinEnabled()) return;
        if (lockDelayMinutes() == 0) { clearLockSession(false); return; }
        boolean screenOff = screenOffSinceLeft || screenOffPending
                || prefs.getBoolean("lock_screen_off", false);
        prefs.edit()
                .putBoolean("lock_session_valid", !screenOff)
                .putBoolean("lock_screen_off", screenOff)
                .putInt("lock_session_boot", bootCount())
                .putLong("lock_session_left_elapsed", leftAtElapsed)
                .commit();
    }

    void clearLockSession(boolean persist) {
        leftAtElapsed = 0;
        screenOffSinceLeft = false;
        screenOffPending = false;
        if (prefs != null) prefs.edit()
                .putBoolean("lock_session_valid", false)
                .remove("lock_screen_off")
                .remove("lock_session_boot")
                .remove("lock_session_unlocked_elapsed")
                .remove("lock_session_left_elapsed").commit();
        boolean had = data != null && (data.has("lockLeftElapsed")
                || data.has("lockBootCount") || data.has("lockScreenOff"));
        if (data != null) {
            data.remove("lockLeftElapsed");
            data.remove("lockBootCount");
            data.remove("lockScreenOff");
        }
        if (persist && had) save();
    }

    boolean restoreLockSession() {
        leftAtElapsed = 0;
        screenOffSinceLeft = false;
        if (!pinEnabled()) {
            clearLockSession(false);
            return true;
        }
        if (lockDelayMinutes() == 0) {
            clearLockSession(false);
            return false;
        }
        if (prefs == null) return false;
        boolean valid = prefs.getBoolean("lock_session_valid", false);
        long unlockedElapsed =
                prefs.getLong("lock_session_unlocked_elapsed", 0);
        leftAtElapsed = prefs.getLong("lock_session_left_elapsed", 0);
        int savedBoot = prefs.getInt("lock_session_boot", -2);
        screenOffSinceLeft = screenOffPending
                || prefs.getBoolean("lock_screen_off", false);
        // Migrasi sesi versi lama (terenkripsi di data): hanya bila
        // belum ada sesi baru dan layar belum pernah mati.
        if (!valid && data != null && data.has("lockLeftElapsed")
                && !data.optBoolean("lockScreenOff", false)
                && !screenOffSinceLeft) {
            valid = true;
            leftAtElapsed = data.optLong("lockLeftElapsed", 0);
            unlockedElapsed = leftAtElapsed;
            savedBoot = data.optInt("lockBootCount", -2);
        }
        int nowBoot = bootCount();
        long nowElapsed = SystemClock.elapsedRealtime();
        // Restart: boot count berubah, atau elapsedRealtime mundur
        // (reset sesudah reboot) dibanding waktu sesi dibuat.
        boolean bootChanged = (savedBoot >= 0 && nowBoot >= 0
                && savedBoot != nowBoot)
                || (unlockedElapsed > 0 && nowElapsed < unlockedElapsed)
                || (leftAtElapsed > 0 && nowElapsed < leftAtElapsed);
        boolean due = LockPolicy.shouldLock(lockDelayMinutes(),
                leftAtElapsed, nowElapsed, screenOffSinceLeft,
                valid, bootChanged);
        if (due) {
            clearLockSession(true);
            return false;
        }
        // Sesi tetap hidup (tidak dibersihkan): close/ganti aplikasi
        // berikutnya selagi layar hidup tetap tanpa PIN.
        screenOffSinceLeft = false;
        prefs.edit().putBoolean("lock_session_valid", true)
                .putBoolean("lock_screen_off", false)
                .putInt("lock_session_boot", nowBoot)
                .putLong("lock_session_unlocked_elapsed",
                        unlockedElapsed > 0 ? unlockedElapsed : nowElapsed)
                .putLong("lock_session_left_elapsed", 0).commit();
        leftAtElapsed = 0;
        return true;
    }

    /** Layar dimatikan/dikunci selalu mengunci, berapa pun jedanya. */
    void registerScreenOffReceiver() {
        if (screenOffReceiverRegistered) return;
        // Receiver tingkat proses (applicationContext) tetap hidup
        // sesudah Activity ditutup selama proses masih ada, jadi
        // layar mati sesudah close tetap menggugurkan sesi. Hanya
        // flag sesi di prefs yang disentuh, tidak menulis data
        // keuangan dari Activity lama yang mungkin sudah hancur.
        screenOffReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
                    screenOffPending = true;
                    try {
                        context.getSharedPreferences("celenganku",
                                Context.MODE_PRIVATE).edit()
                                .putBoolean("lock_session_valid", false)
                                .putBoolean("lock_screen_off", true).commit();
                    } catch (Exception ignored) {}
                    MainActivity a = currentActivity == null
                            ? null : currentActivity.get();
                    if (a != null) {
                        a.screenOffSinceLeft = true;
                        a.unlocked = false;
                    }
                }
            }
        };
        try {
            getApplicationContext().registerReceiver(screenOffReceiver,
                    new IntentFilter(Intent.ACTION_SCREEN_OFF));
            screenOffReceiverRegistered = true;
        } catch (Exception ignored) {
            screenOffReceiverRegistered = false;
        }
    }

    void unregisterScreenOffReceiver() {
        // Sengaja tidak dilepas saat Activity hancur: receiver proses
        // menjaga catatan layar mati selama proses masih hidup.
    }

    /** true bila jeda kunci sudah lewat / layar sempat mati. */
    boolean lockDueNow() {
        if (!pinEnabled() || !unlocked) return false;
        boolean screenOff = screenOffSinceLeft || screenOffPending
                || (prefs != null
                    && prefs.getBoolean("lock_screen_off", false));
        if (screenOff) return true;
        // Di depan / belum ditinggalkan bukan alasan mengunci.
        if (!wasStopped && leftAtElapsed <= 0) return false;
        return LockPolicy.shouldLock(lockDelayMinutes(), leftAtElapsed,
                SystemClock.elapsedRealtime(), false, true, false);
    }

    @Override
    protected void onDestroy() {
        if (introAnimator != null) introAnimator.cancel();
        introActive = false;
        introOverlay = null;
        unregisterScreenOffReceiver();
        unregisterNetworkCallback();
        if (undoBarDismiss != null)
            syncHandler.removeCallbacks(undoBarDismiss);
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("selectedAccount", selectedAccount);
        outState.putString("currentPage", currentPage);
        outState.putString("navTab", navTab);
        outState.putString("txQuery", txQuery);
    }

    @Override
    public void onConfigurationChanged(
            android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        cancelIntroForRebuild();
        applyPalette();
        if (data == null || loadError) return;
        if (pinEnabled() && !unlocked) buildLock(); else build();
    }

    @Override
    public void onBackPressed() {
        if (introActive) { skipIntro(); return; }
        if (drawerScroll != null && drawerScroll.getVisibility() == View.VISIBLE) {
            closeDrawer();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerNetworkCallback();
    }

    /** Daftarkan pemantau jaringan default (foreground saja).
     *  Saat jaringan kembali dan ada perubahan belum terkirim,
     *  sinkron dijadwalkan lewat debounce yang sudah ada.
     *  Throttle 15 detik mencegah spam saat jaringan berayun;
     *  konflik/akun berganti tetap diblokir requestSync otomatis.
     *  ACCESS_NETWORK_STATE adalah izin normal (tanpa prompt),
     *  hanya untuk tahu jaringan tersedia, bukan membaca SSID/lokasi. */
    void registerNetworkCallback() {
        if (networkCallbackRegistered) return;
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            if (networkCallback == null) {
                networkCallback =
                        new ConnectivityManager.NetworkCallback() {
                    @Override public void onAvailable(Network network) {
                        // Callback dipanggil di main Handler di bawah.
                        if (session == null || !syncDirty || !unlocked
                                || lockScreenShowing) return;
                        long now = System.currentTimeMillis();
                        if (now - lastNetworkSyncTriggerAt < 15000) return;
                        lastNetworkSyncTriggerAt = now;
                        scheduleSyncDebounced();
                    }
                };
            }
            cm.registerDefaultNetworkCallback(networkCallback, syncHandler);
            networkCallbackRegistered = true;
        } catch (Exception ignored) {
            // Tanpa callback pun sinkron resume/manual tetap jalan.
            networkCallbackRegistered = false;
        }
    }

    void unregisterNetworkCallback() {
        if (!networkCallbackRegistered || networkCallback == null) return;
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) cm.unregisterNetworkCallback(networkCallback);
        } catch (Exception ignored) {
        } finally {
            networkCallbackRegistered = false;
        }
    }

    @Override
    protected void onStop() {
        wasStopped = true;
        unregisterNetworkCallback();
        super.onStop();
        // Catat waktu ditinggalkan; kunci ditentukan jeda pilihan
        // pengguna (bawaan: sampai layar dimatikan).
        // Picker foto/file tidak dikecualikan dari jeda ini.
        if (pinEnabled() && unlocked && !biometricPromptShowing) {
            if (lockDelayMinutes() == 0) {
                unlocked = false;
                clearLockSession(true);
            } else {
                leftAtElapsed = SystemClock.elapsedRealtime();
                screenOffSinceLeft = false;
                persistLockSession();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pickingPhoto || pickingFile) {
            pickingPhoto = false; pickingFile = false;
            pickerOpenedAt = 0;
            // Picker mengikuti jeda kunci yang sama: di luar jeda
            // atau layar sempat mati, kembali harus membuka kunci.
            if (lockDueNow() || (pinEnabled() && !unlocked)) {
                unlocked = false;
                buildLock();
            } else {
                establishLockSession();
            }
            wasStopped = false;
            return;
        }
        if (screenOffPending || (prefs != null
                && prefs.getBoolean("lock_screen_off", false)))
            screenOffSinceLeft = true;
        if (lockDueNow()) unlocked = false;
        wasStopped = false;
        if (unlocked) {
            // Kembali dalam jeda/layar hidup: langsung terbuka tanpa
            // PIN/sidik jari, sesi persisten diperbarui (bukan dihapus)
            // supaya close/ganti aplikasi berikutnya juga tanpa PIN.
            establishLockSession();
        }
        if (data != null && pinEnabled() && !unlocked && !lockScreenShowing)
            buildLock();
        else if (data != null && pinEnabled() && !unlocked && lockScreenShowing
                && biometricEnabled() && canUseBiometric())
            promptBiometric(this::unlockSuccess);
        else if (data != null && unlocked && !lockScreenShowing)
            requestSync("resume", false);
    }

    void unlockSuccess() {
        if (screenOffPending || screenOffSinceLeft) {
            unlocked = false;
            buildLock();
            return;
        }
        unlocked = true;
        lockScreenShowing = false;
        wasStopped = false;
        establishLockSession();
        try {
            data.put("pinFails", 0);
            data.put("pinLockUntil", 0); data.put("pinLockElapsed", 0); data.put("pinLockWait", 0);
        } catch (Exception ignored) {}
        save();
        build();
        requestSync("unlock", false);
        if (content != null) {
            content.setAlpha(0f);
            if (!reducedMotion()) content.setTranslationY(dp(8));
            content.animate().alpha(1f).translationY(0)
                    .setDuration(reducedMotion() ? 120 : 180)
                    .setInterpolator(EASE_OUT).start();
        }
    }

    LinearLayout centeredCard() {
        LinearLayout c = card();
        c.setPadding(dp(24), dp(26), dp(24), dp(24));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c.setLayoutParams(lp);
        return c;
    }

    ImageView logoView(int sizeDp) {
        ImageView logo = new ImageView(this);
        int logoId = getResources().getIdentifier("ic_launcher", "mipmap", getPackageName());
        if (logoId != 0) logo.setImageResource(logoId);
        logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        logo.setClipToOutline(true);
        logo.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        logo.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return logo;
    }

    FrameLayout screenRoot() {
        styleWindow();
        FrameLayout r = new FrameLayout(this);
        r.setBackground(appBackground());
        return r;
    }

    void buildLoadError() {
        dismissOpenDialogs();
        lockScreenShowing = true;
        root = screenRoot();
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setGravity(Gravity.CENTER);
        outer.setPadding(dp(24), dp(24), dp(24), dp(24));
        LinearLayout box = centeredCard();
        LinearLayout iconRow = new LinearLayout(this);
        iconRow.setGravity(Gravity.CENTER);
        iconRow.addView(iconCircle("lock", RED, 64, 32));
        box.addView(iconRow);
        TextView t = tv(t("Data tidak bisa dibuka"), 20, TEXT, true);
        t.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(0, dp(16), 0, dp(8));
        t.setLayoutParams(tlp);
        box.addView(t);
        TextView sub = tv(t("Data terenkripsi di HP ini tidak bisa didekripsi (kunci keamanannya hilang/berubah). Datanya tidak ditimpa. Pulihkan dari file backup, atau hapus data dan mulai baru."), 13.5f, MUTED, false);
        sub.setGravity(Gravity.CENTER);
        box.addView(sub);
        Button wipe = btn(t("Hapus data & mulai baru"), Color.rgb(127, 29, 29), Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.setMargins(0, dp(20), 0, 0);
        wipe.setLayoutParams(lp);
        wipe.setOnClickListener(v -> markDestructive(dialogBuilder()
                .setTitle(t("Hapus data & mulai baru?"))
                .setMessage(t("Semua akun, saldo, transaksi, tabungan, email, dan PIN di HP ini dihapus permanen. Tidak bisa dikembalikan."))
                .setPositiveButton(t("Hapus semua"), (d, w) -> wipeAllData())
                .setNegativeButton(t("Batal"), null).show()));
        box.addView(wipe);
        Button restore = btn(t("Pulihkan dari backup"), BLUE, Color.WHITE);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        rlp.setMargins(0, dp(10), 0, 0);
        restore.setLayoutParams(rlp);
        restore.setOnClickListener(v -> dialogBackup());
        box.addView(restore);
        outer.addView(box);
        ScrollView lockScroll = new ScrollView(this);
        hideScrollbars(lockScroll);
        lockScroll.setFillViewport(true);
        lockScroll.addView(outer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(lockScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

        void wipeAllData() {
        if (syncDebounceRunnable != null)
            syncHandler.removeCallbacks(syncDebounceRunnable);
        session = null;
        syncUserId = ""; syncEmail = ""; syncBaseVersion = 0;
        syncDirty = false; syncLastAt = 0; syncStatus = "";
        conflictPending = false; accountChoicePending = false;
        syncStateLoaded = false; lastPayloadHash = "";
        prefs.edit().clear().commit();
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            if (ks.containsAlias(KEY_ALIAS)) ks.deleteEntry(KEY_ALIAS);
        } catch (Exception ignored) {}
        data = null;
        selectedAccount = "Semua akun";
        unlocked = true;
        lockScreenShowing = false;
        load();
        build();
        toast(t("Semua data terhapus"));
    }

    void dismissOpenDialogs() {
        for (AlertDialog d : new ArrayList<>(openDialogs)) {
            try { d.dismiss(); } catch (Exception ignored) {}
        }
        openDialogs.clear();
    }

    long pinLockLeftMs() {
        long wait = data.optLong("pinLockWait", 0);
        long elapsedUntil = data.optLong("pinLockElapsed", 0);
        if (wait > 0 && elapsedUntil > 0) {
            long left = elapsedUntil - android.os.SystemClock.elapsedRealtime();
            // elapsedRealtime reset setelah reboot: left > wait berarti boot
            // baru, jatuh ke wall-clock capped di bawah (jangan kunci permanen).
            if (left > 0 && left <= wait) return left;
        }
        long left = data.optLong("pinLockUntil", 0) - System.currentTimeMillis();
        return Math.max(0, Math.min(left, 300000L));
    }

    void buildLock() {
        dismissOpenDialogs();
        lockScreenShowing = true;
        root = screenRoot();
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setGravity(Gravity.CENTER);
        outer.setPadding(dp(24), dp(24), dp(24), dp(24));
        LinearLayout box = centeredCard();
        LinearLayout logoRow = new LinearLayout(this);
        logoRow.setGravity(Gravity.CENTER);
        logoRow.addView(logoView(68));
        box.addView(logoRow);
        TextView t = tv(t("Celenganku terkunci"), 21, TEXT, true);
        t.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(0, dp(16), 0, dp(6));
        t.setLayoutParams(tlp);
        box.addView(t);
        boolean bioReady = biometricEnabled() && canUseBiometric();
        TextView sub = tv(bioReady
                ? t("Sekali sentuh sidik jari langsung terbuka, seperti passkey. PIN hanya cadangan.")
                : t("Masukkan PIN buat membuka."), 13.5f, MUTED, false);
        sub.setGravity(Gravity.CENTER);
        box.addView(sub);

        EditText pin = input(t("PIN"), true, false);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setGravity(Gravity.CENTER);
        pin.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(8)});
        pin.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 20 * fontScale);
        pin.setLetterSpacing(0.2f);
        LinearLayout.LayoutParams pinLp = (LinearLayout.LayoutParams) pin.getLayoutParams();
        pinLp.setMargins(0, dp(20), 0, dp(4));
        box.addView(pin);
        TextView error = tv("", 13, RED, false);
        error.setGravity(Gravity.CENTER);
        box.addView(error);

        Button open = btn(t("Buka"), BLUE, Color.WHITE);
        open.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16 * fontScale);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        lp.setMargins(0, dp(14), 0, 0);
        open.setLayoutParams(lp);
        open.setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            long lockLeft = pinLockLeftMs();
            if (lockLeft > 0) {
                error.setText(t("Terlalu banyak PIN salah. Coba lagi ") +
                        ((lockLeft + 999) / 1000) + t(" detik lagi."));
                return;
            }
            if (checkPin(pin.getText().toString())) {
                unlockSuccess();
            } else {
                int fails = data.optInt("pinFails", 0) + 1;
                try {
                    data.put("pinFails", fails);
                    if (fails >= 5) {
                        long wait = Math.min(300000L, 30000L * (fails - 4));
                        data.put("pinLockUntil", now + wait);
                        data.put("pinLockElapsed",
                                android.os.SystemClock.elapsedRealtime() + wait);
                        data.put("pinLockWait", wait);
                    }
                } catch (Exception ignored) {}
                save();
                pin.setText("");
                error.setText(fails >= 5
                        ? t("PIN salah. Tunggu ") +
                          (Math.min(300, 30 * (fails - 4))) + t(" detik sebelum coba lagi.")
                        : t("PIN salah (") + fails + "x)");
            }
        });
        box.addView(open);

        if (bioReady) {
            Button bio = btn(t("Buka dengan sidik jari"), CARD2, TEXT);
            LinearLayout.LayoutParams blp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            blp2.setMargins(0, dp(10), 0, 0);
            bio.setLayoutParams(blp2);
            bio.setOnClickListener(v -> promptBiometric(this::unlockSuccess));
            box.addView(bio);
            box.post(() -> promptBiometric(this::unlockSuccess));
        }
        outer.addView(box);
        TextView foot = tv(t("Data tersimpan terenkripsi di HP ini"), 11.5f, FAINT, false);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.setMargins(0, dp(16), 0, 0);
        foot.setLayoutParams(flp);
        outer.addView(foot);
        ScrollView lockScroll = new ScrollView(this);
        hideScrollbars(lockScroll);
        lockScroll.setFillViewport(true);
        lockScroll.addView(outer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(lockScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

        void build() {
        lockScreenShowing = false;
        root = screenRoot();

        mainScroll = new ScrollView(this);
        hideScrollbars(mainScroll);
        mainScroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(18), dp(20), dp(116));
        mainScroll.addView(content);
        root.addView(mainScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        render();
        bottomNavView = (LinearLayout) bottomNav();
        root.addView(bottomNavView);

        // scrim + drawer kanan (menu hamburger)
        scrim = new View(this);
        scrim.setBackgroundColor(Color.argb(165, 2, 6, 16));
        scrim.setVisibility(View.GONE);
        scrim.setOnClickListener(v -> closeDrawer());
        root.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        drawer = new LinearLayout(this);
        drawer.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable drawerBg = gradient(CARD, CARD, 0, 0);
        float rr = dp(24);
        drawerBg.setCornerRadii(new float[]{rr, rr, 0, 0, 0, 0, rr, rr});
        drawer.setBackground(drawerBg);
        drawer.setPadding(dp(20), dp(20), dp(20), dp(20));
        int screenDp = (int) (getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density);
        drawerScroll = new ScrollView(this);
        hideScrollbars(drawerScroll);
        drawerScroll.setFillViewport(true);
        drawerScroll.setElevation(dp(16));
        drawerScroll.addView(drawer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
                dp(Math.min(308, Math.max(264, screenDp - 56))),
                ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END);
        drawerScroll.setLayoutParams(dlp);
        drawerScroll.setVisibility(View.GONE);
        root.addView(drawerScroll);

        setContentView(root);
    }

    void scrollToAnchor(View anchor) {
        if (mainScroll == null) return;
        mainScroll.post(() -> {
            int target = anchor == null ? 0
                    : Math.max(0, anchor.getTop() - dp(14));
            int dist = Math.abs(target - mainScroll.getScrollY());
            if (reducedMotion() || dist > mainScroll.getHeight() * 3 / 2)
                mainScroll.scrollTo(0, target);
            else mainScroll.smoothScrollTo(0, target);
        });
    }

    View navItem(String kind, String label, boolean active, View.OnClickListener click) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(0, dp(7), 0, dp(7));
        item.setMinimumHeight(dp(48));
        item.setBackground(ripple(round(active
                ? Color.argb(34, Color.red(PRIMARY), Color.green(PRIMARY),
                        Color.blue(PRIMARY)) : Color.TRANSPARENT, 16, 0), 16));
        item.setClickable(true);
        if ("tabungan".equals(kind) || "akun".equals(kind)) {
            ImageView iv = new ImageView(this);
            Bitmap icon = iconBitmap("akun".equals(kind)
                    ? "ic_semua_akun" : "ic_tabungan");
            if (icon != null) iv.setImageBitmap(icon);
            iv.setColorFilter(active ? TEXT : MUTED);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImportantForAccessibility(
                    View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            iv.setLayoutParams(new LinearLayout.LayoutParams(dp(25), dp(25)));
            item.addView(iv);
        } else {
            IconView iv = new IconView(kind, active ? TEXT : MUTED);
            iv.setLayoutParams(new LinearLayout.LayoutParams(dp(23), dp(23)));
            item.addView(iv);
        }
        // Label nav tidak boleh di bawah 11sp efektif walau font dikecilkan.
        TextView t = tv(label, 11f / Math.min(1f, fontScale),
                active ? TEXT : MUTED, active);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        autoSize(t, 9, 11);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(0, dp(3), 0, 0);
        t.setLayoutParams(tlp);
        item.addView(t);
        item.setContentDescription(label + (active ? t(", terpilih") : ""));
        makeControl(item, label + (active ? t(", terpilih") : ""), active);
        item.setOnClickListener(click);
        pressFeedback(item);
        item.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return item;
    }

    View bottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setBackground(gradient(CARD, CARD, 24, BORDER));
        nav.setPadding(dp(8), dp(6), dp(8), dp(6));
        nav.setElevation(dp(14));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        lp.setMargins(dp(16), 0, dp(16), dp(14));
        nav.setLayoutParams(lp);

        nav.addView(navItem("home", t("Beranda"), "home".equals(navTab), v -> {
            if ("home".equals(navTab)) { scrollToAnchor(null); return; }
            navTab = "home"; currentPage = "tx"; render(); refreshBottomNav();
            scrollToAnchor(null);
        }));
        nav.addView(navItem("receipt", t("Transaksi"), "tx".equals(navTab), v -> {
            if ("tx".equals(navTab)) { scrollToAnchor(txAnchor); return; }
            navTab = "tx"; currentPage = "tx"; render(); refreshBottomNav();
            scrollToAnchor(txAnchor);
        }));

        FrameLayout fabWrap = new FrameLayout(this);
        fabWrap.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout fab = new FrameLayout(this);
        fab.setContentDescription(t("Catat transaksi"));
        fab.setBackground(ripple(round(PRIMARY, 999, 0), 999));
        fab.setElevation(dp(8));
        fab.setClickable(true);
        IconView plus = new IconView("plus", ON_PRIMARY);
        plus.setLayoutParams(new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
        fab.addView(plus);
        fab.setOnClickListener(v -> dialogTransaksi());
        pressFeedback(fab);
        fabWrap.addView(fab, new FrameLayout.LayoutParams(dp(50), dp(50), Gravity.CENTER));
        nav.addView(fabWrap);

        nav.addView(navItem("akun", t("Akun"), "accounts".equals(navTab), v -> {
            if ("accounts".equals(navTab)) { scrollToAnchor(null); return; }
            navTab = "accounts"; render(); refreshBottomNav();
            scrollToAnchor(null);
            announce(t("Halaman akun"));
        }));
        nav.addView(navItem("tabungan", t("Tabungan"), "savings".equals(navTab), v -> {
            if ("savings".equals(navTab)) { scrollToAnchor(savingsAnchor); return; }
            navTab = "savings"; currentPage = "savings"; render(); refreshBottomNav();
            scrollToAnchor(savingsAnchor);
        }));
        return nav;
    }

        void render() {
        if (pageSnapAnimator != null) { pageSnapAnimator.cancel(); pageSnapAnimator = null; }
        content.removeAllViews();

        // header ramping: logo, judul satu baris, avatar email + hamburger 48dp
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(logoView(44));
        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tbLp.setMargins(dp(12), 0, dp(8), 0);
        titleBox.setLayoutParams(tbLp);
        TextView title = tv("Celenganku", 21, TEXT, true);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        autoSize(title, 16, 21);
        titleBox.addView(title);
        TextView subtitle = tv(syncStatusShort(), 12, MUTED, false);
        headerSubtitleView = subtitle;
        subtitle.setSingleLine(true);
        subtitle.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.setMargins(0, dp(2), 0, 0);
        subtitle.setLayoutParams(subLp);
        titleBox.addView(subtitle);
        header.addView(titleBox);
        if (!email().isEmpty()) {
            TextView avatar = tv(email().substring(0, 1).toUpperCase(Locale.ROOT),
                    16, ON_PRIMARY, true);
            avatar.setGravity(Gravity.CENTER);
            avatar.setBackground(ripple(round(PRIMARY, 999, 0), 999));
            avatar.setContentDescription(t("Profil, buka menu"));
            avatar.setClickable(true);
            avatar.setOnClickListener(v -> openDrawer());
            avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
            header.addView(avatar);
        }
        View burger = iconButton("menu", t("Buka menu"), v -> openDrawer());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(48), dp(48));
        blp.setMargins(dp(9), 0, 0, 0);
        burger.setLayoutParams(blp);
        header.addView(burger);
        content.addView(header);

        if ("accounts".equals(navTab)) {
            renderAccountsPage();
            content.addView(footerNote());
            return;
        }

        // kartu saldo gradasi biru-teal halus
        LinearLayout total = card();
        total.setBackground(darkTheme
                ? gradient3(Color.rgb(38, 34, 54), Color.rgb(27, 36, 54),
                        Color.rgb(46, 36, 32), 24, BORDER)
                : gradient3(Color.rgb(233, 228, 255), Color.rgb(221, 235, 255),
                        Color.rgb(255, 232, 214), 24, BORDER));
        total.setPadding(dp(20), dp(18), dp(20), dp(18));
        LinearLayout.LayoutParams tlp = (LinearLayout.LayoutParams) total.getLayoutParams();
        tlp.setMargins(0, dp(18), 0, dp(20));
        LinearLayout totalTop = new LinearLayout(this);
        totalTop.setOrientation(LinearLayout.HORIZONTAL);
        totalTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView totalLabel = tv(t("Total uangmu"), 13, BAL_MUTED, true);
        totalTop.addView(totalLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout eyeBtn = new FrameLayout(this);
        eyeBtn.setContentDescription(hidden() ? t("Tampilkan saldo") : t("Sembunyikan saldo"));
        eyeBtn.setBackground(ripple(round(darkTheme
                ? Color.argb(52, 255, 255, 255) : Color.argb(36, 0, 0, 0), 999,
                BORDER), 999));
        eyeBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        eyeBtn.setClickable(true);
        IconView eyeIcon = new IconView(hidden() ? "eyeoff" : "eye", BAL_TEXT);
        eyeIcon.setLayoutParams(new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
        eyeBtn.addView(eyeIcon);
        eyeBtn.setOnClickListener(v -> {
            try { data.put("hide", !hidden()); } catch (Exception ignored) {}
            save(); render();
            announce(hidden() ? t("Saldo disembunyikan") : t("Saldo ditampilkan"));
        });
        pressFeedback(eyeBtn);
        totalTop.addView(eyeBtn);
        total.addView(totalTop);
        long totalBalance = balanceOf(null);
        TextView amount = tv(rp(totalBalance), 32,
                totalBalance < 0 ? RED : BAL_TEXT, true);
        amount.setSingleLine(true);
        amount.setEllipsize(TextUtils.TruncateAt.END);
        autoSize(amount, 20, 32);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.setMargins(0, dp(8), 0, dp(16));
        amount.setLayoutParams(alp);
        total.addView(amount);
        long in = 0, out = 0;
        JSONArray tx = txs();
        String monthPrefix = new SimpleDateFormat("yyyy-MM", Locale.ROOT).format(new Date());
        for (int i = 0; i < tx.length(); i++) {
            JSONObject t = tx.optJSONObject(i);
            if (t == null || !t.optString("date").startsWith(monthPrefix)) continue;
            if ("in".equals(t.optString("kind"))) in += t.optLong("amount");
            else out += t.optLong("amount");
        }
        long collectedAll = 0;
        JSONArray savForTotal = savings();
        for (int i = 0; i < savForTotal.length(); i++) {
            JSONObject sv = savForTotal.optJSONObject(i);
            if (sv != null) collectedAll += sv.optLong("collected");
        }
        if (collectedAll > 0) {
            TextView savLine = tv(t("Tabungan terkumpul ") + rp(collectedAll) +
                    t(" (di luar saldo akun di atas)"), 12, BAL_MUTED, false);
            LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp2.setMargins(0, 0, 0, dp(12));
            savLine.setLayoutParams(slp2);
            total.addView(savLine);
        }
        TextView flowLabel = tv(t("Arus uang bulan ini"), 12, BAL_MUTED, true);
        LinearLayout.LayoutParams flp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp2.setMargins(0, 0, 0, dp(8));
        flowLabel.setLayoutParams(flp2);
        total.addView(flowLabel);
        LinearLayout flow = new LinearLayout(this);
        flow.setOrientation(LinearLayout.HORIZONTAL);
        flow.addView(flowPanel(t("Masuk"), rp(in), GREEN));
        View gap = new View(this);
        gap.setLayoutParams(new LinearLayout.LayoutParams(dp(10), 1));
        flow.addView(gap);
        flow.addView(flowPanel(t("Keluar"), rp(out), RED));
        total.addView(flow);
        content.addView(total);

        // Pintasan akun: daftar lengkap ada di menu Akun bawah,
        // beranda tidak lagi geser samping.
        LinearLayout akunShortcut = card();
        akunShortcut.setOrientation(LinearLayout.HORIZONTAL);
        akunShortcut.setGravity(Gravity.CENTER_VERTICAL);
        akunShortcut.setPadding(dp(16), dp(13), dp(16), dp(13));
        LinearLayout.LayoutParams asLp =
                (LinearLayout.LayoutParams) akunShortcut.getLayoutParams();
        asLp.setMargins(0, 0, 0, dp(18));
        akunShortcut.addView(accountIconView("Semua akun",
                accountColor("Semua akun"), 44, 29));
        LinearLayout akunTxt = new LinearLayout(this);
        akunTxt.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams atLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        atLp.setMargins(dp(13), 0, dp(8), 0);
        akunTxt.setLayoutParams(atLp);
        akunTxt.addView(tv(t("Akun"), 15, TEXT, true));
        TextView akunSub = tv("Semua akun".equals(selectedAccount)
                ? accounts().length() + t(" akun · tap untuk lihat semua")
                : t("Filter: ") + labelAccount(selectedAccount)
                        + t(" · tap untuk ganti"),
                12.5f, MUTED, false);
        akunSub.setSingleLine(true);
        akunSub.setEllipsize(TextUtils.TruncateAt.END);
        akunTxt.addView(akunSub);
        akunShortcut.addView(akunTxt);
        IconView akunChev = new IconView("chevron", FAINT);
        akunChev.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
        akunShortcut.addView(akunChev);
        akunShortcut.setClickable(true);
        makeControl(akunShortcut,
                t("Akun, buka daftar semua akun"), false);
        akunShortcut.setOnClickListener(v -> {
            navTab = "accounts"; render(); refreshBottomNav();
            scrollToAnchor(null);
        });
        pressFeedback(akunShortcut);
        content.addView(akunShortcut);

        // Catat transaksi lewat tombol + di navigasi bawah (satu aksi utama, tidak dobel)

        // titik dua: Catatan transaksi | Tabungan (ala versi Muse, tap titik/label)
        content.addView(pageSwitcher());
        if ("savings".equals(currentPage)) {
            savingsAnchor = sectionHeader(t("Tabungan target"),
                    t("Kumpulkan pelan-pelan buat barang impianmu"));
            content.addView(savingsAnchor);
            JSONArray sav = savings();
            if (sav.length() == 0)
                content.addView(emptyCard("target", GOLD, t("Belum ada target"),
                        t("Tambahkan barang impianmu, lalu setor sedikit demi sedikit."),
                        t("+ Tambah target"), v -> dialogTabungan(null, -1)));
            for (int i = 0; i < sav.length(); i++) {
                JSONObject sv = sav.optJSONObject(i);
                if (sv != null) content.addView(savingCard(sv, i));
            }
            Button addSav = btn(t("+  Tambah tabungan baru"), CARD2, TEXT);
            addSav.setVisibility(sav.length() == 0 ? View.GONE : View.VISIBLE);
            LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            addLp.setMargins(0, dp(2), 0, dp(24));
            addSav.setLayoutParams(addLp);
            addSav.setOnClickListener(v -> dialogTabungan(null, -1));
            content.addView(addSav);
        } else {
            txAnchor = sectionHeader(t("Catatan transaksi") +
                    ("Semua akun".equals(selectedAccount) ? ""
                            : " · " + labelAccount(selectedAccount)),
                    t("Tap untuk ubah · geser ke kiri atau tahan untuk hapus"));
            content.addView(txAnchor);
            // cari transaksi
            LinearLayout searchRow = new LinearLayout(this);
            searchRow.setOrientation(LinearLayout.HORIZONTAL);
            searchRow.setGravity(Gravity.CENTER_VERTICAL);
            EditText search = input(t("Cari catatan, kategori, akun…"), false, false);
            search.setText(txQuery);
            search.setSingleLine(true);
            search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
            LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            searchLp.setMargins(0, 0, dp(8), dp(10));
            search.setLayoutParams(searchLp);
            searchRow.addView(search);
            Button searchBtn = btn(t("Cari"), CARD2, TEXT);
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(52));
            sbLp.setMargins(0, 0, dp(8), dp(10));
            searchBtn.setLayoutParams(sbLp);
            searchBtn.setOnClickListener(v -> {
                txQuery = search.getText().toString().trim(); txLimit = 60;
                render();
            });
            searchRow.addView(searchBtn);
            if (!txQuery.isEmpty()) {
                Button clearBtn = btn("×", CARD2, RED);
                clearBtn.setContentDescription(t("Reset pencarian"));
                LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(dp(52), dp(52));
                cbLp.setMargins(0, 0, 0, dp(10));
                clearBtn.setLayoutParams(cbLp);
                clearBtn.setOnClickListener(v -> { txQuery = ""; txLimit = 60; render(); });
                searchRow.addView(clearBtn);
            }
            search.setOnEditorActionListener((v, actionId, event) -> {
                txQuery = search.getText().toString().trim(); txLimit = 60;
                render();
                return true;
            });
            content.addView(searchRow);

            ArrayList<JSONObject> list = new ArrayList<>();
            String q = txQuery.toLowerCase(Locale.ROOT);
            for (int i = tx.length() - 1; i >= 0; i--) {
                JSONObject t = tx.optJSONObject(i);
                if (t == null) continue;
                if (!"Semua akun".equals(selectedAccount)
                        && !selectedAccount.equals(t.optString("account"))) continue;
                if (!q.isEmpty() && !(t.optString("note") + " " + t.optString("category")
                        + " " + I18n.labelCategory(t.optString("category")) + " " + t.optString("account")
                        + " " + labelAccount(t.optString("account"))).toLowerCase(Locale.ROOT).contains(q))
                    continue;
                list.add(t);
            }
            list.sort((a, b) -> b.optString("date").compareTo(a.optString("date")));
            if (list.isEmpty())
                content.addView(emptyCard("receipt", BLUE,
                        q.isEmpty() ? t("Belum ada transaksi") : t("Tidak ketemu"),
                        q.isEmpty() ? t("Mulai catat dari tombol + di navigasi bawah.")
                                : t("Coba kata kunci lain atau reset pencarian."),
                        q.isEmpty() ? t("+ Catat transaksi") : null,
                        q.isEmpty() ? v -> dialogTransaksi() : null));
            String lastDate = "";
            int shown = 0;
            for (JSONObject t : list) {
                if (shown >= txLimit) break;
                String d = t.optString("date");
                if (!d.equals(lastDate)) {
                    lastDate = d;
                    TextView dh = tv(prettyDate(d), 12, FAINT, true);
                    dh.setLetterSpacing(0.06f);
                    LinearLayout.LayoutParams dhLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    dhLp.setMargins(dp(4), dp(10), 0, dp(8));
                    dh.setLayoutParams(dhLp);
                    content.addView(dh);
                }
                content.addView(txRow(t));
                shown++;
            }
            if (list.size() > shown) {
                TextView more = tv(t("Menampilkan ") + shown + t(" transaksi terbaru dari ") +
                        list.size() + ".",
                        12, MUTED, false);
                more.setGravity(Gravity.CENTER);
                content.addView(more);
                Button loadMore = btn(t("Muat 60 lagi"), CARD2, TEXT);
                LinearLayout.LayoutParams lmLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
                lmLp.setMargins(0, dp(10), 0, dp(8));
                loadMore.setLayoutParams(lmLp);
                loadMore.setOnClickListener(v -> { txLimit += 60; render(); });
                content.addView(loadMore);
            }
        }

        content.addView(footerNote());
    }


    View footerNote() {
        LinearLayout foot = new LinearLayout(this);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.setMargins(0, dp(14), 0, 0);
        foot.setLayoutParams(flp);
        IconView lock = new IconView("shield", FAINT);
        lock.setLayoutParams(new LinearLayout.LayoutParams(dp(16), dp(16)));
        foot.addView(lock);
        foot.addView(tv(t("  Data tersimpan terenkripsi di HP ini"),
                12, FAINT, false));
        return foot;
    }

    void renderAccountsPage() {
        content.addView(sectionHeader(t("Akun"),
                t("Tap untuk menyaring transaksi · tahan untuk ubah saldo awal")));
        ArrayList<View> cards = new ArrayList<>();
        cards.add(accountCard("Semua akun", balanceOf(null), true));
        long savedTotal = 0;
        JSONArray savAll = savings();
        for (int i = 0; i < savAll.length(); i++) {
            JSONObject sv = savAll.optJSONObject(i);
            if (sv != null) savedTotal += sv.optLong("collected");
        }
        View savCard = accountCard("Tabungan", savedTotal, true);
        savCard.setContentDescription(t("Tabungan, terkumpul ")
                + rp(savedTotal) + t(", tap untuk membuka target tabungan"));
        savCard.setOnClickListener(v -> {
            navTab = "savings"; currentPage = "savings";
            render(); refreshBottomNav(); scrollToAnchor(savingsAnchor);
        });
        savCard.setOnLongClickListener(null);
        cards.add(savCard);
        JSONArray acc = accounts();
        for (int i = 0; i < acc.length(); i++) {
            JSONObject a = acc.optJSONObject(i);
            if (a == null) continue;
            String name = a.optString("name");
            if (!name.isEmpty())
                cards.add(accountCard(name, balanceOf(name), true));
        }
        for (int i = 0; i < cards.size(); i += 2) {
            LinearLayout gridRow = new LinearLayout(this);
            gridRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.setMargins(0, 0, 0, dp(11));
            gridRow.setLayoutParams(rowLp);
            gridRow.addView(cards.get(i));
            View gap = new View(this);
            gap.setLayoutParams(new LinearLayout.LayoutParams(dp(11), 1));
            gridRow.addView(gap);
            if (i + 1 < cards.size()) {
                gridRow.addView(cards.get(i + 1));
            } else {
                View spacer = new View(this);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(
                        0, 1, 1f));
                gridRow.addView(spacer);
            }
            content.addView(gridRow);
        }
        Button addAcc = btn(t("+  Tambah akun"), CARD2, TEXT);
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        addLp.setMargins(0, dp(2), 0, dp(10));
        addAcc.setLayoutParams(addLp);
        addAcc.setContentDescription(t("Tambah akun baru"));
        addAcc.setOnClickListener(v -> dialogTambahAkun(null));
        content.addView(addAcc);
    }

    String prettyDate(String iso) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(iso);
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
            String yesterday = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
                    .format(new Date(System.currentTimeMillis() - 86400000L));
            if (iso.equals(today)) return t("HARI INI");
            if (iso.equals(yesterday)) return t("KEMARIN");
            return new SimpleDateFormat("d MMM yyyy", uiLocale())
                    .format(d).toUpperCase(Locale.ROOT);
        } catch (Exception e) { return iso; }
    }


    int mixColor(int a, int b, float f) {
        f = Math.max(0f, Math.min(1f, f));
        return Color.argb(255,
                Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * f),
                Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * f),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f));
    }

    void paintPageDrag(float pagePos) {
        pageVisualPos = pagePos;
        // Indikator mengikuti jari 1:1; sedikit overshoot teredam di tepi.
        if (pageIndicatorView != null && pageTabWidth > 0)
            pageIndicatorView.setTranslationX(dp(5) + pagePos * pageTabWidth);
        float pos = Math.max(0f, Math.min(1f, pagePos));
        for (int i = 0; i < pageTabViews.size(); i++) {
            float closeness = 1f - Math.abs(pos - i);
            pageTabViews.get(i).setTextColor(mixColor(MUTED, ON_PRIMARY, closeness));
        }
        for (int i = 0; i < pageDotViews.size(); i++) {
            View dot = pageDotViews.get(i);
            float closeness = 1f - Math.abs(pos - i);
            int width = dp(Math.round(8 + 14 * closeness));
            FrameLayout.LayoutParams lp =
                    (FrameLayout.LayoutParams) dot.getLayoutParams();
            if (lp.width != width) {
                lp.width = width;
                dot.setLayoutParams(lp);
            }
            dot.setBackground(round(mixColor(MUTED, TEXT, closeness), 999, 0));
        }
    }

    void snapPageTo(final int target, float fromPos) {
        pageSnapTarget = target;
        final int cur = "savings".equals(currentPage) ? 1 : 0;
        if (pageSnapAnimator != null) pageSnapAnimator.cancel();
        Runnable finish = () -> {
            pageSnapAnimator = null;
            if (target != cur) {
                prevPageIndex = target;
                currentPage = target == 0 ? "tx" : "savings";
                navTab = currentPage;
                render(); refreshBottomNav();
                announce(target == 0
                        ? t("Halaman catatan transaksi")
                        : t("Halaman tabungan"));
            } else {
                paintPageDrag(target);
            }
        };
        if (reducedMotion() || Math.abs(fromPos - target) < 0.001f) {
            paintPageDrag(target);
            finish.run();
            return;
        }
        android.animation.ValueAnimator anim =
                android.animation.ValueAnimator.ofFloat(fromPos, target);
        pageSnapAnimator = anim;
        // Jarak jauh/lemparan cepat tetap terasa responsif, bukan lambat.
        anim.setDuration(Math.round(140 + 110 * Math.abs(target - fromPos)));
        anim.setInterpolator(EASE_OUT);
        anim.addUpdateListener(a -> paintPageDrag((Float) a.getAnimatedValue()));
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            boolean cancelled = false;
            @Override public void onAnimationCancel(android.animation.Animator a) {
                cancelled = true;
            }
            @Override public void onAnimationEnd(android.animation.Animator a) {
                if (!cancelled) finish.run();
            }
        });
        anim.start();
    }

    boolean handlePageDrag(android.view.MotionEvent ev, View host) {
        int cur = "savings".equals(currentPage) ? 1 : 0;
        switch (ev.getActionMasked()) {
            case android.view.MotionEvent.ACTION_DOWN:
                boolean wasSnapping = pageSnapAnimator != null;
                if (pageSnapAnimator != null) pageSnapAnimator.cancel();
                pageDragPointerId = ev.getPointerId(0);
                pageLastMoveEventTime = -1;
                if (pageVelocityTracker != null) pageVelocityTracker.recycle();
                pageVelocityTracker = android.view.VelocityTracker.obtain();
                pageVelocityTracker.addMovement(ev);
                pageDragDownX = ev.getRawX();
                pageDragDownY = ev.getRawY();
                pageDragLastX = ev.getRawX();
                pageDragLastTime = ev.getEventTime();
                pageDragVelocity = 0f;
                pageDragging = false;
                // Tangkap posisi visual hanya bila snap benar-benar berjalan;
                // selain itu halaman aktif adalah posisi yang benar.
                pageDragStartPos = wasSnapping
                        ? Math.max(0f, Math.min(1f, pageVisualPos)) : cur;
                pageVisualPos = pageDragStartPos;
                pageDragPos = pageDragStartPos;
                pageDragProgress = 0f;
                return false; // tap label/titik tetap jalan
            case android.view.MotionEvent.ACTION_MOVE: {
                if (ev.getEventTime() == pageLastMoveEventTime && pageDragging) return true;
                pageLastMoveEventTime = ev.getEventTime();
                if (pageVelocityTracker != null) pageVelocityTracker.addMovement(ev);
                float dx = ev.getRawX() - pageDragDownX;
                float dy = ev.getRawY() - pageDragDownY;
                if (!pageDragging) {
                    if (Math.abs(dx) > dp(6)
                            && Math.abs(dx) > Math.abs(dy) * 1.15f) {
                        pageDragging = true;
                        if (pageIndicatorView != null && !reducedMotion())
                            pageIndicatorView.animate().scaleX(1.02f).scaleY(1.12f)
                                    .setDuration(120).setInterpolator(EASE_OUT).start();
                        if (host != null && host.getParent() != null)
                            host.getParent().requestDisallowInterceptTouchEvent(true);
                    } else {
                        return false;
                    }
                }
                float travel = pageTabWidth > 0 ? pageTabWidth : dp(160);
                float effectiveDx = dx - Math.signum(dx) * Math.min(Math.abs(dx), dp(6));
                float rawPos = pageDragStartPos + effectiveDx / travel;
                // Di dalam rel: persis mengikuti jari. Lewat tepi: rubber-band terbatas.
                if (rawPos < 0f) pageDragPos = -0.06f * (1f - 1f / (1f - rawPos * 3f));
                else if (rawPos > 1f) pageDragPos = 1f + 0.06f * (1f - 1f / (1f + (rawPos - 1f) * 3f));
                else pageDragPos = rawPos;
                pageDragProgress = pageDragPos - cur;
                paintPageDrag(pageDragPos);
                return true;
            }
            case android.view.MotionEvent.ACTION_UP:
            case android.view.MotionEvent.ACTION_CANCEL: {
                if (pageVelocityTracker != null) {
                    pageVelocityTracker.addMovement(ev);
                    pageVelocityTracker.computeCurrentVelocity(1000);
                    pageDragVelocity = pageVelocityTracker.getXVelocity(pageDragPointerId);
                    pageVelocityTracker.recycle();
                    pageVelocityTracker = null;
                }
                if (!pageDragging) {
                    // Tap di tengah snap: lanjutkan snap, jangan tinggalkan di tengah.
                    if (Math.abs(pageVisualPos - cur) > 0.001f
                            && Math.abs(pageVisualPos - pageSnapTarget) > 0.001f)
                        snapPageTo(pageSnapTarget, pageVisualPos);
                    return false;
                }
                pageDragging = false;
                if (pageIndicatorView != null)
                    pageIndicatorView.animate().scaleX(1f).scaleY(1f)
                            .setDuration(160).setInterpolator(EASE_OUT).start();
                if (host != null && host.getParent() != null)
                    host.getParent().requestDisallowInterceptTouchEvent(false);
                int target;
                if (ev.getActionMasked() == android.view.MotionEvent.ACTION_CANCEL) {
                    target = cur; // batal = kembali, bukan commit pilihan
                } else if (pageDragVelocity > dp(650)) {
                    target = 1; // lempar cepat ke kanan
                } else if (pageDragVelocity < -dp(650)) {
                    target = 0; // lempar cepat ke kiri
                } else {
                    float travel = pageTabWidth > 0 ? pageTabWidth : dp(160);
                    float projected = pageDragPos
                            + (pageDragVelocity / travel) * 0.16f;
                    target = projected >= 0.5f ? 1 : 0; // snap sisi terdekat
                }
                snapPageTo(target, pageDragPos);
                pageDragProgress = 0f;
                pageDragVelocity = 0f;
                return true;
            }
            case android.view.MotionEvent.ACTION_POINTER_DOWN:
            case android.view.MotionEvent.ACTION_POINTER_UP:
                return pageDragging;
            default:
                return pageDragging;
        }
    }

    class PageDotsLayout extends LinearLayout {
        PageDotsLayout() { super(MainActivity.this); }
        @Override public boolean onInterceptTouchEvent(
                android.view.MotionEvent ev) {
            return handlePageDrag(ev, this)
                    || super.onInterceptTouchEvent(ev);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent ev) {
            return handlePageDrag(ev, this) || super.onTouchEvent(ev);
        }
    }

    class PagePillLayout extends FrameLayout {
        PagePillLayout() { super(MainActivity.this); }
        @Override public boolean onInterceptTouchEvent(
                android.view.MotionEvent ev) {
            return handlePageDrag(ev, this)
                    || super.onInterceptTouchEvent(ev);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent ev) {
            return handlePageDrag(ev, this) || super.onTouchEvent(ev);
        }
    }

    View pageSwitcher() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout pillWrap = new PagePillLayout();
        pillWrap.setBackground(round(CARD, 999, BORDER));
        pillWrap.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        View indicator = new View(this);
        pageIndicatorView = indicator;
        indicator.setBackground(round(PRIMARY, 999, 0));
        indicator.setLayoutParams(new FrameLayout.LayoutParams(dp(10), dp(10)));
        pillWrap.addView(indicator);
        pageTabViews.clear();
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setPadding(dp(5), dp(5), dp(5), dp(5));
        pill.addView(pageTab(t("Catatan transaksi"), !"savings".equals(currentPage), () -> {
            if (!"savings".equals(currentPage)) return;
            navTab = "tx"; currentPage = "tx"; render(); refreshBottomNav();
        }));
        pill.addView(pageTab(t("Tabungan"), "savings".equals(currentPage), () -> {
            if ("savings".equals(currentPage)) return;
            navTab = "savings"; currentPage = "savings"; render(); refreshBottomNav();
        }));
        pillWrap.addView(pill);
        final int curPage = "savings".equals(currentPage) ? 1 : 0;
        pillWrap.post(() -> {
            int tabW = (pillWrap.getWidth() - dp(10)) / 2;
            if (tabW <= 0) return;
            pageTabWidth = tabW;
            FrameLayout.LayoutParams ilp =
                    (FrameLayout.LayoutParams) indicator.getLayoutParams();
            ilp.width = tabW;
            ilp.height = pillWrap.getHeight() - dp(10);
            ilp.topMargin = dp(5);
            indicator.setLayoutParams(ilp);
            indicator.setTranslationX(dp(5) + prevPageIndex * tabW);
            if (prevPageIndex != curPage && !reducedMotion())
                indicator.animate().translationX(dp(5) + curPage * tabW)
                        .setDuration(200).setInterpolator(EASE_OUT).start();
            else indicator.setTranslationX(dp(5) + curPage * tabW);
            prevPageIndex = curPage;
            pageVisualPos = curPage;
            pageSnapTarget = curPage;
        });
        wrap.addView(pillWrap);
        LinearLayout dots = new PageDotsLayout();
        pageDotViews.clear();
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dotsLp.setMargins(0, dp(2), 0, dp(8));
        dots.setLayoutParams(dotsLp);
        for (int i = 0; i < 2; i++) {
            final int pageIndex = i;
            boolean active = (i == 1) == "savings".equals(currentPage);
            FrameLayout dotWrap = new FrameLayout(this);
            dotWrap.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
            dotWrap.setClickable(true);
            dotWrap.setFocusable(false);
            dotWrap.setImportantForAccessibility(
                    View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            dotWrap.setOnClickListener(v -> {
                if (pageIndex == ("savings".equals(currentPage) ? 1 : 0)) return;
                currentPage = pageIndex == 0 ? "tx" : "savings";
                navTab = currentPage;
                render(); refreshBottomNav();
            });
            View dot = new View(this);
            dot.setBackground(round(active ? TEXT : MUTED, 999, 0));
            dot.setLayoutParams(new FrameLayout.LayoutParams(
                    dp(active ? 22 : 8), dp(8), Gravity.CENTER));
            dotWrap.addView(dot);
            pageDotViews.add(dot);
            dots.addView(dotWrap);
        }
        wrap.addView(dots);
        return wrap;
    }

    View pageTab(String label, boolean active, Runnable action) {
        TextView t = tv(label, 13.5f, active ? ON_PRIMARY : MUTED, true);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setPadding(dp(10), dp(11), dp(10), dp(11));
        t.setMinimumHeight(dp(48));
        t.setBackground(ripple(round(Color.TRANSPARENT, 999, 0), 999));
        t.setClickable(true);
        t.setContentDescription(label + (active ? t(", terpilih") : ""));
        makeControl(t, label + (active ? t(", terpilih") : ""), active);
        t.setOnClickListener(v -> action.run());
        pageTabViews.add(t);
        pressFeedback(t);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return t;
    }

    View flowPanel(String label, String value, int color) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(round(darkTheme
                ? Color.argb(40, 255, 255, 255) : Color.argb(90, 255, 255, 255), 16,
                BORDER));
        panel.setPadding(dp(14), dp(11), dp(14), dp(11));
        panel.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout labelRow = new LinearLayout(this);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(this);
        dot.setBackground(round(color, 999, 0));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(8), dp(8));
        dlp.setMargins(0, 0, dp(7), 0);
        dot.setLayoutParams(dlp);
        labelRow.addView(dot);
        labelRow.addView(tv(label, 12, BAL_MUTED, true));
        panel.addView(labelRow);
        TextView v = tv(value, 14.5f, color, true);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        autoSize(v, 11, 14);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.setMargins(0, dp(5), 0, 0);
        v.setLayoutParams(vlp);
        panel.addView(v);
        return panel;
    }

        View accountCard(String name, long balance) {
        return accountCard(name, balance, false);
    }

        View accountCard(String name, long balance, boolean grid) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        boolean sel = name.equals(selectedAccount);
        int color = accountColor(name);
        c.setBackground(ripple(sel
                ? gradient(CARD2, CARD2, 20, TEXT)
                : gradient(CARD, CARD, 20, BORDER), 20));
        c.setPadding(dp(15), dp(15), dp(15), dp(15));
        c.setElevation(dp(2));
        c.setClickable(true);
        c.setContentDescription(labelAccount(name) + t(", saldo ") + rp(balance) +
                (sel ? t(", terpilih") : ""));
        LinearLayout.LayoutParams lp = grid
                ? new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                : new LinearLayout.LayoutParams(
                        dp(Math.round(132 + (fontScale
                                * getResources().getConfiguration().fontScale
                                - 1f) * 72)),
                        ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, grid ? 0 : dp(11), 0);
        c.setLayoutParams(lp);
        c.setMinimumHeight(dp(112));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(accountIconView(name, color, 42, 27));
        if (sel) {
            View spacer = new View(this);
            top.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
            View dot = new View(this);
            dot.setBackground(round(TEXT, 999, 0));
            dot.setLayoutParams(new LinearLayout.LayoutParams(dp(9), dp(9)));
            top.addView(dot);
        }
        c.addView(top);
        TextView nameView = tv(labelAccount(name), 14.5f, TEXT, true);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.setMargins(0, dp(12), 0, dp(3));
        nameView.setLayoutParams(nlp);
        c.addView(nameView);
        TextView bal = tv(rp(balance), 13, sel ? TEXT : MUTED, false);
        bal.setSingleLine(true);
        bal.setEllipsize(TextUtils.TruncateAt.END);
        autoSize(bal, 10, 13);
        c.addView(bal);

        c.setOnClickListener(v -> {
            selectedAccount = name; txLimit = 60;
            if ("accounts".equals(navTab)) {
                navTab = "tx"; currentPage = "tx";
                render(); refreshBottomNav(); scrollToAnchor(txAnchor);
            } else {
                render();
            }
            announce(t("Filter ") + labelAccount(name));
        });
        if (!"Semua akun".equals(name))
            c.setOnLongClickListener(v -> { dialogSaldoAwal(name); return true; });
        makeControl(c, labelAccount(name) + t(", saldo ") + rp(balance)
                + (sel ? t(", terpilih") : "")
                + ("Semua akun".equals(name) || "Tabungan".equals(name)
                        ? "" : t(", tahan untuk ubah saldo awal")), sel);
        return c;
    }

        View savingCard(JSONObject s, int index) {
        LinearLayout c = card();
        String photo = s.optString("photo", "");
        if (!photo.isEmpty()) {
            try {
                String cacheKey = photo.length() + ":" + photo.hashCode();
                Bitmap bmp = photoCache.get(cacheKey);
                if (bmp == null) {
                    byte[] bytes = Base64.decode(photo, Base64.NO_WRAP);
                    bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    if (bmp != null) {
                        if (photoCache.size() > 12) photoCache.clear();
                        photoCache.put(cacheKey, bmp);
                    }
                }
                if (bmp != null) {
                    ImageView img = new ImageView(this);
                    img.setImageBitmap(bmp);
                    img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    img.setClipToOutline(true);
                    img.setOutlineProvider(new ViewOutlineProvider() {
                        @Override public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(16));
                        }
                    });
                    img.setContentDescription(t("Foto ") + s.optString("name") + t(", tap untuk ganti"));
                    img.setClickable(true);
                    img.setOnClickListener(v -> dialogTabungan(s, index));
                    LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(150));
                    imgLp.setMargins(0, 0, 0, dp(14));
                    img.setLayoutParams(imgLp);
                    c.addView(img);
                }
            } catch (Throwable ignored) {}
        }
        c.setOnLongClickListener(v -> { dialogTabungan(s, index); return true; });
        long target = s.optLong("target"), got = s.optLong("collected");
        int pct = target > 0 ? (int) Math.min(100, got * 100 / target) : 0;
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(imageIconCircle("ic_tabungan", GOLD, 44, 29));
        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMargins(dp(13), 0, dp(8), 0);
        txt.setLayoutParams(tlp);
        TextView name = tv(s.optString("name"), 16, TEXT, true);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        txt.addView(name);
        TextView sub = tv(rp(got) + t(" dari ") + rp(target), 12.5f, MUTED, false);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(3), 0, 0);
        sub.setLayoutParams(slp);
        txt.addView(sub);
        head.addView(txt);
        head.addView(chip(pct + "%", GOLD));
        c.addView(head);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100);
        pb.setProgress(pct);
        pb.setContentDescription(t("Progress ") + s.optString("name")
                + " " + pct + t(" persen"));
        pb.setProgressTintList(ColorStateList.valueOf(GOLD));
        pb.setProgressBackgroundTintList(ColorStateList.valueOf(CARD2));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        plp.setMargins(0, dp(15), 0, dp(7));
        pb.setLayoutParams(plp);
        c.addView(pb);
        long remaining = Math.max(0, target - got);
        c.addView(tv(remaining > 0 ? t("Kurang ") + rp(remaining) + t(" lagi") : t("Target tercapai"),
                12.5f, remaining > 0 ? MUTED : GREEN, remaining <= 0));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, dp(14), 0, 0);
        row.setLayoutParams(rowLp);
        Button setor = btn(remaining > 0 ? t("Setor") : t("Setor lagi"), BLUE, Color.WHITE);
        setor.setContentDescription(t("Setor ke ") + s.optString("name"));
        setor.setOnClickListener(v -> dialogSetor(s));
        row.addView(setor, new LinearLayout.LayoutParams(0, dp(48), 1f));
        Button tarik = btn(t("Tarik"), CARD2, TEXT);
        tarik.setContentDescription(t("Tarik dari ") + s.optString("name"));
        LinearLayout.LayoutParams tlp3 = new LinearLayout.LayoutParams(0, dp(48), 1f);
        tlp3.setMargins(dp(8), 0, 0, 0);
        tarik.setLayoutParams(tlp3);
        tarik.setOnClickListener(v -> dialogTarik(s));
        row.addView(tarik);
        c.addView(row);
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams row2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        row2Lp.setMargins(0, dp(8), 0, 0);
        row2.setLayoutParams(row2Lp);
        Button edit = btn(t("Edit"), CARD2, TEXT);
        edit.setContentDescription(t("Edit target ") + s.optString("name"));
        edit.setOnClickListener(v -> dialogTabungan(s, index));
        row2.addView(edit, new LinearLayout.LayoutParams(0, dp(48), 1f));
        Button reset = btn(t("Hapus"), CARD2, RED);
        reset.setContentDescription(t("Hapus target ") + s.optString("name"));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        rlp.setMargins(dp(8), 0, 0, 0);
        reset.setLayoutParams(rlp);
        reset.setOnClickListener(v -> dialogHapusTabungan(s, index));
        row2.addView(reset);
        c.addView(row2);
        return c;
    }


    /**
     * Hapus transaksi: tahan lalu geser ke kiri melewati ambang
     * memunculkan konfirmasi yakin hapus (batal = baris kembali,
     * yakin = hapus + bilah Urungkan). Tahan/TalkBack juga konfirmasi.
     */
    void confirmHapusTransaksi(final JSONObject t, final String noteText,
                               final Runnable onCancel,
                               final Runnable onDeleted) {
        confirmHapusTransaksi(t, noteText, onCancel, onDeleted, false);
    }

    void confirmHapusTransaksi(final JSONObject t, final String noteText,
                               final Runnable onCancel,
                               final Runnable onDeleted,
                               final boolean undoAfterDelete) {
        AlertDialog dialog = dialogBuilder()
                .setTitle(t("Hapus transaksi?"))
                .setMessage(t("Yakin ingin menghapus transaksi ini?\n\n")
                        + noteText + " " + rp(t.optLong("amount"))
                        + " · " + labelCategory(t.optString("category"))
                        + " · " + labelAccount(t.optString("account")))
                .setPositiveButton(t("Hapus"), (d, w) ->
                        deleteTransaksi(t, noteText, onCancel, onDeleted, undoAfterDelete))
                .setNegativeButton(t("Batal"), (d, w) -> {
                    if (onCancel != null) onCancel.run();
                })
                .setOnCancelListener(d -> {
                    if (onCancel != null) onCancel.run();
                })
                .show();
        markDestructive(dialog);
    }

    void deleteTransaksi(final JSONObject t, final String noteText,
                         final Runnable onCancel,
                         final Runnable onDeleted, boolean undoBar) {
        JSONArray tx = txs();
        int removedAt = -1;
        for (int i = 0; i < tx.length(); i++)
            if (tx.optJSONObject(i) == t) {
                removedAt = i; tx.remove(i); break;
            }
        if (removedAt < 0) {
            if (onCancel != null) onCancel.run();
            return;
        }
        final int at = removedAt;
        adjustSaving(t.optString("savingId", ""),
                -savingDelta(t.optString("kind"), t.optLong("amount")));
        if (!save()) {
            // Gagal simpan: kembalikan transaksi + tabungan.
            restoreTransaksi(t, at);
            if (onCancel != null) onCancel.run();
            render();
            return;
        }
        if (onDeleted != null) onDeleted.run();
        render();
        announce(t("Transaksi dihapus"));
        if (undoBar) {
            showUndoBar(noteText + " " + rp(t.optLong("amount"))
                    + t(" dihapus"), () -> {
                restoreTransaksi(t, at);
                if (save()) render();
            });
        }
    }

    void restoreTransaksi(JSONObject t, int at) {
        try {
            JSONArray cur = txs();
            JSONArray restored = new JSONArray();
            for (int i = 0; i < cur.length(); i++) {
                if (i == at) restored.put(t);
                restored.put(cur.optJSONObject(i));
            }
            if (at >= cur.length()) restored.put(t);
            data.put("tx", restored);
            adjustSaving(t.optString("savingId", ""),
                    savingDelta(t.optString("kind"), t.optLong("amount")));
        } catch (Exception ignored) {}
    }

    /** Bilah Urungkan non-modal di atas navigasi bawah, hilang sendiri. */
    void showUndoBar(String message, Runnable undo) {
        dismissUndoBar();
        if (root == null) return;
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(round(darkTheme
                ? Color.rgb(38, 38, 48) : Color.rgb(28, 28, 34), 16, BORDER));
        bar.setPadding(dp(16), dp(6), dp(8), dp(6));
        bar.setElevation(dp(16));
        TextView text = tv(message, 13.5f, Color.WHITE, false);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(text, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button undoBtn = btn(t("Urungkan"), Color.TRANSPARENT,
                Color.rgb(252, 211, 106));
        undoBtn.setContentDescription(t("Urungkan hapus transaksi"));
        undoBtn.setOnClickListener(v -> {
            dismissUndoBar();
            undo.run();
            announce(t("Transaksi dikembalikan"));
        });
        bar.addView(undoBtn);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        lp.setMargins(dp(16), 0, dp(16), dp(92));
        bar.setLayoutParams(lp);
        root.addView(bar);
        undoBarView = bar;
        if (!reducedMotion()) {
            bar.setAlpha(0f);
            bar.setTranslationY(dp(12));
            bar.animate().alpha(1f).translationY(0)
                    .setDuration(180).setInterpolator(EASE_OUT).start();
        }
        undoBarDismiss = this::dismissUndoBar;
        syncHandler.postDelayed(undoBarDismiss, 6000);
    }

    void dismissUndoBar() {
        if (undoBarDismiss != null) {
            syncHandler.removeCallbacks(undoBarDismiss);
            undoBarDismiss = null;
        }
        if (undoBarView != null && undoBarView.getParent() != null)
            ((ViewGroup) undoBarView.getParent()).removeView(undoBarView);
        undoBarView = null;
    }

    /** Tombol positif dialog destruktif berwarna merah. */
    void markDestructive(AlertDialog dialog) {
        try {
            Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (positive != null) positive.setTextColor(RED);
        } catch (Exception ignored) {}
    }

        View txRow(JSONObject t) {
        LinearLayout c = card();
        c.setPadding(dp(15), dp(14), dp(15), dp(14));
        LinearLayout.LayoutParams clp = (LinearLayout.LayoutParams) c.getLayoutParams();
        clp.setMargins(0, 0, 0, 0);
        boolean isIn = "in".equals(t.optString("kind"));
        int color = isIn ? GREEN : RED;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(categoryIconView(t.optString("category"), color, 44, 28));
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        llp.setMargins(dp(13), 0, dp(10), 0);
        left.setLayoutParams(llp);
        String rawNote = t.optString("note", "").trim();
        String rawNoteText = rawNote.isEmpty()
                ? t.optString("category", "Transaksi") : rawNote;
        // Catatan bawaan yang sama dengan kategori bawaan ditampilkan
        // sesuai bahasa; catatan tulisan pengguna apa adanya.
        final String noteText = rawNoteText.equalsIgnoreCase(
                t.optString("category"))
                ? labelCategory(rawNoteText) : rawNoteText;
        TextView note = tv(noteText, 15, TEXT, true);
        note.setSingleLine(true);
        note.setEllipsize(TextUtils.TruncateAt.END);
        left.addView(note);
        TextView meta = tv(labelCategory(t.optString("category"))
                + " · " + labelAccount(t.optString("account")),
                12, MUTED, false);
        meta.setSingleLine(true);
        meta.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.setMargins(0, dp(3), 0, 0);
        meta.setLayoutParams(mlp);
        left.addView(meta);
        row.addView(left);
        TextView amt = tv((isIn ? "+" : "−") + rp(t.optLong("amount")),
                15, isIn ? GREEN : RED, true);
        amt.setSingleLine(true);
        amt.setEllipsize(TextUtils.TruncateAt.END);
        autoSize(amt, 11, 15);
        row.addView(amt);
        c.addView(row);
        c.setClickable(true);
        makeControl(c, (isIn ? t("Masuk, ") : t("Keluar, ")) + noteText + ", "
                + labelCategory(t.optString("category")) + ", "
                + labelAccount(t.optString("account"))
                + ", " + prettyDate(t.optString("date")) + ", "
                + rp(t.optLong("amount"))
                + t(", tap untuk ubah, geser ke kiri atau tahan untuk hapus"),
                false);
        // Lapisan hapus di belakang kartu: area merah + ikon tong
        // sampah Canvas muncul mengikuti geseran ke kiri.
        FrameLayout wrap = new FrameLayout(this);
        LinearLayout.LayoutParams wrapLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        wrapLp.setMargins(0, 0, 0, dp(10));
        wrap.setLayoutParams(wrapLp);
        LinearLayout deleteLayer = new LinearLayout(this);
        deleteLayer.setOrientation(LinearLayout.HORIZONTAL);
        deleteLayer.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        deleteLayer.setPadding(dp(18), dp(14), dp(20), dp(14));
        deleteLayer.setBackground(gradient(
                darkTheme ? Color.rgb(127, 29, 29) : Color.rgb(220, 38, 38),
                darkTheme ? Color.rgb(153, 27, 27) : Color.rgb(185, 28, 28),
                20, 0));
        deleteLayer.setAlpha(0f);
        deleteLayer.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        TextView deleteText = tv(t("Hapus"), 14, Color.WHITE, true);
        LinearLayout.LayoutParams deleteTextLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        deleteTextLp.setMargins(0, 0, dp(10), 0);
        deleteText.setLayoutParams(deleteTextLp);
        deleteLayer.addView(deleteText);
        IconView trash = new IconView("trash", Color.WHITE);
        trash.setLayoutParams(new LinearLayout.LayoutParams(dp(26), dp(26)));
        deleteLayer.addView(trash);
        wrap.addView(deleteLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        wrap.addView(c, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        final float[] down = {0f, 0f};
        final boolean[] dragging = {false};
        final boolean[] crossed = {false};
        final long[] suppressClickUntil = {0L};
        Runnable snapBack = () -> {
            crossed[0] = false;
            if (reducedMotion()) {
                c.setTranslationX(0f);
                deleteLayer.setAlpha(0f);
            } else {
                c.animate().translationX(0f).setDuration(200)
                        .setInterpolator(EASE_OUT).start();
                deleteLayer.animate().alpha(0f).setDuration(160)
                        .setInterpolator(EASE_OUT).start();
            }
        };
        c.setOnTouchListener((view, ev) -> {
            float threshold = Math.max(dp(96), view.getWidth() * 0.35f);
            switch (ev.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    down[0] = ev.getRawX(); down[1] = ev.getRawY();
                    dragging[0] = false; crossed[0] = false;
                    view.animate().cancel();
                    return false;
                case android.view.MotionEvent.ACTION_MOVE: {
                    float dx = ev.getRawX() - down[0];
                    float dy = ev.getRawY() - down[1];
                    if (!dragging[0]) {
                        if (dx < -dp(12) && Math.abs(dx) > Math.abs(dy) * 1.2f) {
                            dragging[0] = true;
                            if (view.getParent() != null)
                                view.getParent()
                                        .requestDisallowInterceptTouchEvent(true);
                        } else {
                            return false;
                        }
                    }
                    float tx = Math.max(-view.getWidth() * 0.55f,
                            Math.min(0f, dx));
                    view.setTranslationX(tx);
                    float progress = Math.min(1f, -tx / threshold);
                    deleteLayer.setAlpha(progress);
                    float scale = 0.85f + 0.15f * progress;
                    trash.setScaleX(scale); trash.setScaleY(scale);
                    if (progress >= 1f && !crossed[0]) {
                        crossed[0] = true;
                        view.performHapticFeedback(
                                android.view.HapticFeedbackConstants.CLOCK_TICK);
                    } else if (progress < 1f) {
                        crossed[0] = false;
                    }
                    return true;
                }
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL: {
                    if (!dragging[0]) return false;
                    dragging[0] = false;
                    suppressClickUntil[0] =
                            System.currentTimeMillis() + 350;
                    if (view.getParent() != null)
                        view.getParent()
                                .requestDisallowInterceptTouchEvent(false);
                    boolean shouldDelete =
                            ev.getActionMasked()
                                    == android.view.MotionEvent.ACTION_UP
                                    && view.getTranslationX() <= -threshold;
                    if (shouldDelete) {
                        if (reducedMotion()) {
                            view.setTranslationX(-threshold);
                        } else {
                            view.animate().translationX(-threshold)
                                    .setDuration(140)
                                    .setInterpolator(EASE_OUT).start();
                        }
                        confirmHapusTransaksi(t, noteText, snapBack, () -> {
                            if (!reducedMotion()) {
                                view.animate()
                                        .translationX(-view.getWidth())
                                        .alpha(0f).setDuration(180)
                                        .setInterpolator(EASE_OUT).start();
                            }
                        }, true);
                    } else {
                        snapBack.run();
                    }
                    return true;
                }
                default:
                    return dragging[0];
            }
        });
        c.setOnClickListener(v -> {
            if (System.currentTimeMillis() < suppressClickUntil[0]) return;
            dialogTransaksi(t);
        });
        c.setOnLongClickListener(v -> {
            if (dragging[0]) return true;
            confirmHapusTransaksi(t, noteText, null, null);
            return true;
        });
        // Jalur TalkBack tanpa gestur: aksi kustom Hapus transaksi.
        c.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(
                    View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(
                        AccessibilityNodeInfo.ACTION_LONG_CLICK,
                        t("Hapus transaksi")));
            }
            @Override public boolean performAccessibilityAction(
                    View host, int action, android.os.Bundle args) {
                if (action == AccessibilityNodeInfo.ACTION_LONG_CLICK) {
                    confirmHapusTransaksi(t, noteText, null, null);
                    return true;
                }
                return super.performAccessibilityAction(host, action, args);
            }
        });
        return wrap;
    }

        // ---------- drawer / menu hamburger ----------
    View menuRow(String kind, int color, String label, String badge,
                 View.OnClickListener click) {
        return menuRow(kind, color, label, badge, null, click);
    }

    View menuRow(String kind, int color, String label, String badge,
                 String desc, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(9), dp(8), dp(9));
        row.setMinimumHeight(dp(58));
        row.setContentDescription(label + (desc == null ? "" : ", " + desc)
                + (badge == null ? "" : ", " + badge));
        row.setBackground(ripple(round(Color.TRANSPARENT, 16, 0), 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(2));
        row.setLayoutParams(lp);
        if (kind.startsWith("img:"))
            row.addView(imageIconCircle(kind.substring(4), color, 40, 27));
        else
            row.addView(iconCircle(kind, color, 40, 22));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = tv(label, 15.5f, click == null ? MUTED : TEXT, false);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(t);
        if (desc != null) {
            TextView d = tv(desc, 12, MUTED, false);
            d.setSingleLine(true);
            d.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(d);
        }
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMargins(dp(13), 0, dp(8), 0);
        texts.setLayoutParams(tlp);
        row.addView(texts);
        if (badge != null) row.addView(chip(badge, MUTED));
        else {
            IconView chev = new IconView("chevron", FAINT);
            chev.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
            row.addView(chev);
        }
        if (click != null) {
            row.setClickable(true);
            makeControl(row, label + (desc == null ? "" : ", " + desc)
                    + (badge == null ? "" : ", " + badge), false);
            row.setOnClickListener(click);
        }
        return row;
    }

    void openDrawer() {
        drawer.removeAllViews();
        String em = email();

        // profil email di pojok kanan atas drawer
        LinearLayout profile = new LinearLayout(this);
        profile.setOrientation(LinearLayout.HORIZONTAL);
        profile.setGravity(Gravity.CENTER_VERTICAL);
        profile.setBackground(ripple(gradient(CARD2, CARD2, 20, BORDER), 20));
        profile.setPadding(dp(15), dp(15), dp(15), dp(15));
        profile.setClickable(true);
        profile.setContentDescription(t("Profil, buka akun online"));
        profile.setOnClickListener(v -> { closeDrawer(true); dialogAkunOnline(); });
        TextView avatar = tv(em.isEmpty() ? "" :
                em.substring(0, 1).toUpperCase(Locale.ROOT), 19, ON_PRIMARY, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(round(PRIMARY, 999, 0));
        avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        if (em.isEmpty()) {
            FrameLayout avatarWrap = new FrameLayout(this);
            avatarWrap.setBackground(round(PRIMARY, 999, 0));
            avatarWrap.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
            IconView person = new IconView("person", ON_PRIMARY);
            person.setLayoutParams(new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
            avatarWrap.addView(person);
            profile.addView(avatarWrap);
        } else profile.addView(avatar);
        LinearLayout ptxt = new LinearLayout(this);
        ptxt.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        plp.setMargins(dp(13), 0, dp(6), 0);
        ptxt.setLayoutParams(plp);
        String onlineEmail = session == null ? "" : session.optString("email", "");
        TextView emView = tv(!onlineEmail.isEmpty() ? onlineEmail
                : (em.isEmpty() ? t("Belum login") : em), 14.5f, TEXT, true);
        emView.setSingleLine(true);
        emView.setEllipsize(TextUtils.TruncateAt.END);
        ptxt.addView(emView);
        TextView emSub = tv(!SyncConfig.isConfigured()
                        ? t("Online belum dikonfigurasi · data lokal")
                        : session != null ? syncStatusShort()
                        : t("Belum login online · data lokal saja"),
                12, MUTED, false);
        LinearLayout.LayoutParams eslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        eslp.setMargins(0, dp(3), 0, 0);
        emSub.setLayoutParams(eslp);
        ptxt.addView(emSub);
        profile.addView(ptxt);
        IconView chev = new IconView("chevron", MUTED);
        chev.setLayoutParams(new LinearLayout.LayoutParams(dp(19), dp(19)));
        profile.addView(chev);
        LinearLayout drawerTop = new LinearLayout(this);
        drawerTop.setOrientation(LinearLayout.HORIZONTAL);
        drawerTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView drawerTitle = tv(t("Menu"), 17, TEXT, true);
        drawerTop.addView(drawerTitle, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout closeBtn = new FrameLayout(this);
        closeBtn.setContentDescription(t("Tutup menu"));
        closeBtn.setBackground(ripple(round(CARD, 999, BORDER), 999));
        closeBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        closeBtn.setClickable(true);
        IconView closeIcon = new IconView("plus", TEXT);
        closeIcon.setRotation(45);
        closeIcon.setLayoutParams(new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        closeBtn.addView(closeIcon);
        closeBtn.setOnClickListener(v -> closeDrawer());
        drawerTop.addView(closeBtn);
        LinearLayout.LayoutParams dtLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dtLp.setMargins(0, 0, 0, dp(12));
        drawerTop.setLayoutParams(dtLp);
        drawer.addView(drawerTop);
        makeControl(profile, t("Profil, buka akun online"), false);
        drawer.addView(profile);
        if (session != null) {
            Button profileDelete = btn(t("Hapus akun"),
                    Color.rgb(153, 27, 27), Color.WHITE);
            profileDelete.setContentDescription(t("Hapus akun"));
            LinearLayout.LayoutParams pdLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            pdLp.setMargins(0, dp(10), 0, 0);
            profileDelete.setLayoutParams(pdLp);
            profileDelete.setOnClickListener(v -> {
                closeDrawer(true);
                dialogHapusAkun();
            });
            drawer.addView(profileDelete);
        }

        TextView menuLabel = tv(t("MENU"), 11, FAINT, true);
        menuLabel.setLetterSpacing(0.14f);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.setMargins(dp(8), dp(22), 0, dp(8));
        menuLabel.setLayoutParams(mlp);
        drawer.addView(menuLabel);

        drawer.addView(menuRow("cloud", TEAL, t("Login & sinkron online"),
                !SyncConfig.isConfigured() ? t("Belum aktif")
                        : session == null ? null
                        : syncDirty || conflictPending
                                || accountChoicePending ? t("Perlu sinkron") : t("Online"),
                t("Simpan online, bisa pindah HP"),
                v -> { closeDrawer(true); dialogAkunOnline(); }));
                drawer.addView(menuRow("settings", PURPLE, t("Setting"), null,
                t("Kunci, tema, ukuran huruf"),
                v -> { closeDrawer(true); dialogSetting(); }));
        drawer.addView(menuRow("img:ic_bank", TEAL, t("Kelola akun"), null,
                t("Tambah atau hapus bank dan e-wallet"),
                v -> { closeDrawer(true); dialogAkun(); }));
        drawer.addView(menuRow("chat", GREEN, t("Asisten WhatsApp"), null,
                t("Catat uang lewat chat"),
                v -> { closeDrawer(true); dialogWhatsApp(); }));
        drawer.addView(menuRow("img:ic_semua_akun", TEAL, t("Backup & pulihkan"), null,
                t("Simpan atau pulihkan data"),
                v -> { closeDrawer(true); dialogBackup(); }));
        drawer.addView(menuRow("shield", GREEN, t("Privasi"), null,
                t("Kunci dan keamanan data"),
                v -> { closeDrawer(true); dialogPrivasi(); }));
        drawer.addView(menuRow("info", GOLD, t("About"), null,
                t("Tentang aplikasi ini"),
                v -> { closeDrawer(true); dialogAbout(); }));

        View spacer = new View(this);
        drawer.addView(spacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout foot = new LinearLayout(this);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPadding(dp(8), dp(10), dp(8), 0);
        foot.addView(logoView(30));
        TextView footText = tv(t("  Celenganku 1.0\n  © 2026 Abin"), 11.5f, FAINT, false);
        foot.addView(footText);
        drawer.addView(foot);

        drawerGen++;
        boolean wasVisible = drawerScroll.getVisibility() == View.VISIBLE;
        drawerScroll.animate().cancel();
        scrim.animate().cancel();
        scrim.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (mainScroll != null) mainScroll.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        if (bottomNavView != null) bottomNavView.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        scrim.setVisibility(View.VISIBLE);
        drawerScroll.setVisibility(View.VISIBLE);
        int dw = drawerScroll.getLayoutParams().width;
        if (reducedMotion()) {
            drawerScroll.setTranslationX(0);
            drawerScroll.setAlpha(0f);
            drawerScroll.animate().alpha(1f).setDuration(120)
                    .setInterpolator(EASE_OUT).start();
            scrim.setAlpha(0f);
            scrim.animate().alpha(1f).setDuration(120)
                    .setInterpolator(EASE_OUT).start();
        } else {
            drawerScroll.setAlpha(1f);
            if (!wasVisible)
                drawerScroll.setTranslationX(dw > 0 ? dw : dp(308));
            drawerScroll.animate().translationX(0).setDuration(260)
                    .setInterpolator(EASE_DRAWER).withLayer().start();
            if (!wasVisible) scrim.setAlpha(0f);
            scrim.animate().alpha(1f).setDuration(200)
                    .setInterpolator(EASE_OUT).start();
        }
        closeBtn.post(() -> closeBtn.requestFocus());
    }

    TextView menuItem(String s, View.OnClickListener click) {
        TextView t = tv(s, 15.5f, TEXT, false);
        t.setPadding(dp(8), dp(13), dp(8), dp(13));
        t.setBackground(ripple(round(Color.TRANSPARENT, 14, 0), 14));
        if (click != null) {
            t.setClickable(true);
            t.setOnClickListener(click);
        }
        return t;
    }

        void closeDrawer() { closeDrawer(false); }

    void closeDrawer(boolean instant) {
        if (drawerScroll == null
                || drawerScroll.getVisibility() != View.VISIBLE) return;
        final int gen = ++drawerGen;
        int dw = drawerScroll.getLayoutParams().width;
        Runnable hide = () -> {
            if (gen != drawerGen) return; // dibuka lagi di tengah jalan
            drawerScroll.setVisibility(View.GONE);
            drawerScroll.setAlpha(1f);
            drawerScroll.setTranslationX(0);
            scrim.setVisibility(View.GONE);
            scrim.setAlpha(1f);
            if (mainScroll != null) mainScroll.setImportantForAccessibility(
                    View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
            if (bottomNavView != null)
                bottomNavView.setImportantForAccessibility(
                        View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        };
        drawerScroll.animate().cancel();
        scrim.animate().cancel();
        if (instant) { hide.run(); return; }
        if (reducedMotion()) {
            drawerScroll.animate().alpha(0f).setDuration(120)
                    .setInterpolator(EASE_OUT).withEndAction(hide).start();
            scrim.animate().alpha(0f).setDuration(120)
                    .setInterpolator(EASE_OUT).start();
        } else {
            drawerScroll.animate().translationX(dw > 0 ? dw : dp(308))
                    .setDuration(200).setInterpolator(EASE_DRAWER)
                    .withEndAction(hide).start();
            scrim.animate().alpha(0f).setDuration(160)
                    .setInterpolator(EASE_OUT).start();
        }
    }

    void refreshBottomNav() {
        if (root == null || bottomNavView == null) return;
        int idx = root.indexOfChild(bottomNavView);
        if (idx < 0) return;
        root.removeView(bottomNavView);
        bottomNavView = (LinearLayout) bottomNav();
        root.addView(bottomNavView, idx);
    }

    // ---------- dialog ----------
    LinearLayout dialogBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(10), dp(22), dp(6));
        return box;
    }

    /** Baris tombol cepat 000 / 0000 untuk kolom nominal. */
    LinearLayout quickZeros(EditText amount) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (String z : new String[]{"000", "0000"}) {
            Button b = btn("+" + z, CARD2, TEXT);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dp(8), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                String cur = amount.getText().toString().trim()
                        .replace(String.valueOf(
                                Money.groupingSep(currencyCode())), "");
                String next = cur.isEmpty() || "0".equals(cur) ? z
                        : "-0".equals(cur) ? "-" + z : cur + z;
                amount.setText(next);
                amount.setSelection(amount.getText().length());
                amount.requestFocus();
            });
            row.addView(b);
        }
        return row;
    }

    static final long MAX_AMOUNT = 999999999999L;

    /**
     * Parse nominal satuan utuh mengikuti format mata uang terpilih.
     * Desimal ditolak (sentinel di luar batas), bukan dibuang, supaya
     * nilai tidak bergeser diam-diam. Lihat Money.parse.
     */
    long parseAmount(EditText e) {
        try {
            return Money.parse(currencyCode(), e.getText().toString());
        } catch (Exception ex) { return Money.INVALID; }
    }

    /** Pesan masalah nominal yang spesifik, atau null bila sah. */
    String amountProblem(EditText e, boolean allowZeroOrNegative) {
        String raw = e.getText().toString().trim();
        if (raw.isEmpty())
            return allowZeroOrNegative ? null
                    : t("Nominalnya isi dulu ya.");
        if (Money.hasDecimal(currencyCode(), raw))
            return t("Nominal harus bilangan bulat tanpa desimal, mis. ")
                    + Money.example(currencyCode()) + ".";
        long value = parseAmount(e);
        if (Math.abs(value) > MAX_AMOUNT)
            return t("Nominal tidak valid atau terlalu besar. Tulis mis. ")
                    + Money.example(currencyCode()) + ".";
        if (!allowZeroOrNegative && value <= 0)
            return t("Nominalnya isi dulu ya.");
        return null;
    }

    boolean amountValid(long amt) { return amt > 0 && amt <= MAX_AMOUNT; }


    // ---------- pilihan cepat kategori & akun ----------
    // Pengganti dropdown di dialog transaksi: grid ubin berikon Canvas
    // yang sudah ada di aplikasi, tanpa emoji/simbol aneh/logo resmi.
    // Ubin terpilih ditandai latar tint + garis tepi berwarna + tanda
    // centang Canvas, dan dibaca TalkBack sebagai terpilih.
    class QuickPicker {
        final boolean accountMode;
        final TextView summary;
        final Runnable onAdd;
        final LinearLayout container = new LinearLayout(MainActivity.this);
        final ArrayList<String> values = new ArrayList<>();
        final ArrayList<String> visible = new ArrayList<>();
        final ArrayList<View> tiles = new ArrayList<>();
        final ArrayList<View> checks = new ArrayList<>();
        final ArrayList<TextView> labels = new ArrayList<>();
        String selected = "";
        boolean expanded = false;
        String categoryKind = "out";
        boolean savingLinked = false;
        String existingValue = null;

        QuickPicker(boolean accountMode, TextView summary, Runnable onAdd) {
            this.accountMode = accountMode;
            this.summary = summary;
            this.onAdd = onAdd;
            container.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(6), 0, dp(2));
            container.setLayoutParams(lp);
        }

        String canonical(String value) {
            if (value != null)
                for (String v : values)
                    if (v.equalsIgnoreCase(value.trim())) return v;
            return null;
        }

        void setOptions(ArrayList<String> options, String preferred,
                        boolean animate) {
            values.clear();
            values.addAll(options);
            String keep = canonical(preferred);
            selected = keep != null ? keep
                    : (values.isEmpty() ? "" : values.get(0));
            rebuild();
            if (animate) {
                // Fade saja: tinggi grid berubah saat ganti arah, jadi
                // geseran vertikal hanya memberi arah palsu. Alpha mulai
                // dari nilai berjalan supaya toggle cepat tidak patah.
                float from = Math.max(0.35f, Math.min(1f,
                        container.getAlpha() < 1f
                                ? container.getAlpha() : 0.35f));
                container.setAlpha(from);
                container.animate().alpha(1f)
                        .setDuration(reducedMotion() ? 120 : 180)
                        .setInterpolator(EASE_OUT).start();
            }
        }

        void computeVisible() {
            visible.clear();
            int limit = accountMode ? Integer.MAX_VALUE : 8;
            if (expanded || values.size() <= limit) {
                visible.addAll(values);
                return;
            }
            for (int i = 0; i < limit; i++) visible.add(values.get(i));
            if (!visible.contains(selected) && !selected.isEmpty())
                visible.set(visible.size() - 1, selected);
        }

        void rebuild() {
            computeVisible();
            container.removeAllViews();
            tiles.clear(); checks.clear(); labels.clear();
            int total = visible.size() + 1; // + ubin Tambah
            for (int start = 0; start < total; start += 3) {
                LinearLayout row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setMeasureWithLargestChildEnabled(true);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                rowLp.setMargins(0, 0, 0, dp(8));
                row.setLayoutParams(rowLp);
                for (int col = 0; col < 3; col++) {
                    int idx = start + col;
                    View tile;
                    if (idx < visible.size())
                        tile = makeTile(visible.get(idx), false);
                    else if (idx == visible.size())
                        tile = makeTile("", true);
                    else {
                        tile = new View(MainActivity.this);
                        tile.setImportantForAccessibility(
                                View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    }
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    lp.gravity = Gravity.FILL_VERTICAL;
                    if (col < 2) lp.setMargins(0, 0, dp(8), 0);
                    tile.setLayoutParams(lp);
                    row.addView(tile);
                }
                container.addView(row);
            }
            if (!accountMode && values.size() > 8) {
                Button toggle = btn(expanded
                        ? t("Tutup daftar kategori")
                        : t("Lihat semua kategori (") + values.size() + ")",
                        CARD2, TEXT);
                toggle.setContentDescription(expanded
                        ? t("Tutup daftar kategori")
                        : t("Lihat semua ") + values.size() + t(" kategori"));
                LinearLayout.LayoutParams toggleLp =
                        new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
                toggleLp.setMargins(0, 0, 0, dp(4));
                toggle.setLayoutParams(toggleLp);
                toggle.setOnClickListener(v -> {
                    expanded = !expanded;
                    rebuild();
                    announce(expanded ? t("Semua kategori ditampilkan")
                            : t("Daftar kategori ditutup"));
                });
                container.addView(toggle);
            }
            container.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override public void onInitializeAccessibilityNodeInfo(
                        View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    int rows = (visible.size() + 1 + 2) / 3;
                    info.setCollectionInfo(
                            AccessibilityNodeInfo.CollectionInfo.obtain(
                                    rows, 3, false));
                }
            });
            paintAll();
        }

        GradientDrawable tileBackground(int color, boolean isSelected,
                                        boolean addTile) {
            GradientDrawable g = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    isSelected
                            ? new int[]{Color.argb(darkTheme ? 86 : 52,
                                            Color.red(color), Color.green(color),
                                            Color.blue(color)),
                                        CARD2}
                            : new int[]{CARD2, CARD2});
            g.setCornerRadius(dp(18));
            if (addTile) {
                g.setStroke(Math.max(1, dp(1)), BLUE, dp(5), dp(4));
            } else if (isSelected) {
                g.setStroke(Math.max(2, dp(2)), color);
            } else {
                g.setStroke(Math.max(1, dp(1)), Color.argb(150,
                        Color.red(MUTED), Color.green(MUTED),
                        Color.blue(MUTED)));
            }
            return g;
        }

        View makeTile(final String value, final boolean addTile) {
            int color = addTile ? BLUE
                    : accountMode ? accountColor(value) : categoryColor(value);
            FrameLayout tile = new FrameLayout(MainActivity.this);
            tile.setClickable(true);
            tile.setFocusable(true);
            tile.setMinimumHeight(dp(accountMode ? 84 : 72));
            LinearLayout content = new LinearLayout(MainActivity.this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setGravity(Gravity.CENTER);
            content.setPadding(dp(6), dp(6), dp(6), dp(6));
            if (addTile) {
                content.addView(iconCircle("plus", color,
                        accountMode ? 36 : 34, 20));
            } else if (accountMode) {
                content.addView(accountIconView(value, color, 36, 24));
            } else {
                content.addView(categoryIconView(value, color, 34, 23));
            }
            TextView label = tv(addTile
                            ? (accountMode ? t("Tambah akun") : t("Tambah kategori"))
                            : (accountMode ? labelAccount(value)
                                    : labelCategory(value)),
                    accountMode ? 13 : 12.5f, TEXT, true);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            label.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            labelLp.setMargins(dp(2), dp(6), dp(2), 0);
            label.setLayoutParams(labelLp);
            content.addView(label);
            if (accountMode && !addTile) {
                TextView bal = tv(rp(balanceOf(value)), 11, MUTED, false);
                bal.setGravity(Gravity.CENTER);
                bal.setMaxLines(2);
                bal.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams balLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                balLp.setMargins(dp(2), dp(2), dp(2), 0);
                bal.setLayoutParams(balLp);
                content.addView(bal);
            }
            tile.addView(content, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            FrameLayout badge = new FrameLayout(MainActivity.this);
            badge.setBackground(round(PRIMARY, 999, 0));
            IconView check = new IconView("check", ON_PRIMARY);
            badge.addView(check, new FrameLayout.LayoutParams(
                    dp(14), dp(14), Gravity.CENTER));
            FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                    dp(22), dp(22), Gravity.TOP | Gravity.END);
            badgeLp.setMargins(0, dp(6), dp(6), 0);
            badge.setLayoutParams(badgeLp);
            badge.setVisibility(View.GONE);
            tile.addView(badge);
            if (!addTile) {
                tiles.add(tile); checks.add(badge); labels.add(label);
            }
            tile.setOnClickListener(v -> {
                if (addTile) { if (onAdd != null) onAdd.run(); }
                else select(value, true, false);
            });
            if (!addTile && !accountMode) {
                tile.setOnLongClickListener(v -> {
                    if (!isCustomCategory(value, categoryKind)) return false;
                    dialogKelolaKategori(value, this);
                    return true;
                });
            }
            pressFeedback(tile);
            return tile;
        }

        void paintTile(int i, boolean animateBadge) {
            String value = visible.get(i);
            boolean isSelected = value.equals(selected);
            int color = accountMode ? accountColor(value)
                    : categoryColor(value);
            View tile = tiles.get(i);
            tile.setBackground(focusedBackground(
                    ripple(tileBackground(color, isSelected, false), 18), 18));
            View badge = checks.get(i);
            boolean wasVisible = badge.getVisibility() == View.VISIBLE;
            badge.setVisibility(isSelected ? View.VISIBLE : View.GONE);
            if (animateBadge && isSelected && !wasVisible
                    && !reducedMotion()) {
                badge.setScaleX(0.9f); badge.setScaleY(0.9f);
                badge.setAlpha(0f);
                badge.animate().scaleX(1f).scaleY(1f).alpha(1f)
                        .setDuration(120).setInterpolator(EASE_OUT).start();
            }
            labels.get(i).setTextColor(isSelected ? TEXT : MUTED);
            String desc = (accountMode ? t("Akun ") : t("Kategori "))
                    + (accountMode ? labelAccount(value)
                            : labelCategory(value))
                    + (accountMode ? t(", saldo ") + rp(balanceOf(value)) : "")
                    + (isSelected ? t(", terpilih") : "")
                    + (!accountMode && isCustomCategory(value, categoryKind)
                            ? t(", tahan untuk ubah atau hapus kategori") : "");
            makeControl(tile, desc, isSelected);
            final int row = i / 3, col = i % 3;
            tile.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override public void onInitializeAccessibilityNodeInfo(
                        View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName("android.widget.Button");
                    info.setCheckable(true);
                    info.setChecked(value.equals(selected));
                    info.setCollectionItemInfo(
                            AccessibilityNodeInfo.CollectionItemInfo.obtain(
                                    row, 1, col, 1, false, value.equals(selected)));
                }
            });
        }

        void paintAll() {
            for (int i = 0; i < visible.size(); i++) paintTile(i, false);
            View addTile = findAddTile();
            if (addTile != null) {
                addTile.setBackground(focusedBackground(
                        ripple(tileBackground(BLUE, false, true), 18), 18));
                makeControl(addTile, accountMode
                        ? t("Tambah akun baru") : t("Tambah kategori baru"), false);
            }
            if (summary != null)
                summary.setText((accountMode ? t("Akun") : t("Kategori"))
                        + (selected.isEmpty() ? "" : "  ·  "
                                + (accountMode ? labelAccount(selected)
                                        : labelCategory(selected))));
        }

        View findAddTile() {
            int idx = visible.size();
            int rowIdx = idx / 3, col = idx % 3;
            if (rowIdx >= container.getChildCount()) return null;
            ViewGroup row = (ViewGroup) container.getChildAt(rowIdx);
            return col < row.getChildCount() ? row.getChildAt(col) : null;
        }

        void select(String value, boolean announceIt, boolean focusIt) {
            String keep = canonical(value);
            if (keep == null) return;
            String previous = selected;
            selected = keep;
            if (!visible.contains(selected)) {
                rebuild();
            } else {
                int oldIdx = visible.indexOf(previous);
                int newIdx = visible.indexOf(selected);
                if (oldIdx >= 0 && oldIdx != newIdx) paintTile(oldIdx, false);
                if (newIdx >= 0) paintTile(newIdx, true);
                if (summary != null)
                    summary.setText((accountMode ? t("Akun") : t("Kategori"))
                            + "  ·  " + (accountMode
                                    ? labelAccount(selected)
                                    : labelCategory(selected)));
            }
            if (announceIt)
                announce((accountMode ? t("Akun ") : t("Kategori "))
                        + (accountMode ? labelAccount(selected)
                                : labelCategory(selected))
                        + t(" terpilih"));
            if (focusIt) {
                int i = visible.indexOf(selected);
                if (i >= 0 && i < tiles.size()) {
                    final View tile = tiles.get(i);
                    tile.post(() -> {
                        tile.requestFocus();
                        tile.performAccessibilityAction(
                                AccessibilityNodeInfo
                                        .ACTION_ACCESSIBILITY_FOCUS, null);
                        tile.requestRectangleOnScreen(new android.graphics.Rect(
                                0, 0, tile.getWidth(), tile.getHeight()),
                                true);
                    });
                }
            }
        }
    }

    ArrayList<String> categoryOptions(String kind, String existingCategory,
                                      boolean savingLinked) {
        ArrayList<String> opts = new ArrayList<>();
        String[] defaults = "in".equals(kind)
                ? (savingLinked ? IN_CATEGORIES_SAVING : IN_CATEGORIES)
                : OUT_CATEGORIES;
        for (String d : defaults) opts.add(d);
        // Kategori kustom pengguna untuk arah ini, sebelum Lainnya.
        JSONArray custom = customCategories();
        for (int i = 0; i < custom.length(); i++) {
            JSONObject c = custom.optJSONObject(i);
            if (c == null) continue;
            if (!kind.equals(c.optString("kind", "out"))) continue;
            String name = c.optString("name", "").trim();
            if (name.isEmpty() || SyncPayload.isBuiltinCategory(name)) continue;
            boolean dup = false;
            for (String o : opts) if (o.equalsIgnoreCase(name)) dup = true;
            if (!dup) opts.add(Math.max(0, opts.size() - 1), name);
        }
        // Kategori transaksi lama yang tidak ada di daftar tetap muncul.
        if (existingCategory != null && !existingCategory.trim().isEmpty()) {
            String name = existingCategory.trim();
            boolean present = false;
            for (String o : opts) if (o.equalsIgnoreCase(name)) present = true;
            if (!present) opts.add(Math.max(0, opts.size() - 1), name);
        }
        return opts;
    }

    ArrayList<String> accountOptions(String existingAccount) {
        ArrayList<String> opts = new ArrayList<>();
        for (String n : accountNames()) opts.add(n);
        if (existingAccount != null && !existingAccount.trim().isEmpty()) {
            boolean present = false;
            for (String o : opts)
                if (o.equalsIgnoreCase(existingAccount.trim())) present = true;
            if (!present) opts.add(existingAccount.trim());
        }
        return opts;
    }


    boolean isCustomCategory(String name, String kind) {
        JSONArray custom = customCategories();
        for (int i = 0; i < custom.length(); i++) {
            JSONObject c = custom.optJSONObject(i);
            if (c != null && kind.equals(c.optString("kind", "out"))
                    && name.equalsIgnoreCase(c.optString("name", "")))
                return true;
        }
        return false;
    }

    String categoryNameProblem(String n, String kind, String ignoreName) {
        if (n.isEmpty()) return t("Nama kategori isi dulu ya.");
        if (n.length() > 30) return t("Nama kategori maksimal 30 karakter.");
        if ("Semua akun".equalsIgnoreCase(n))
            return t("Nama itu sudah dipakai menu.");
        if ("Tabungan".equalsIgnoreCase(n))
            return t("Tabungan adalah kategori khusus tabungan, pakai nama lain ya.");
        if (SyncPayload.isBuiltinCategory(n))
            return t("Kategori itu sudah ada di pilihan cepat.");
        JSONArray custom = customCategories();
        for (int i = 0; i < custom.length(); i++) {
            JSONObject c = custom.optJSONObject(i);
            if (c != null && kind.equals(c.optString("kind", "out"))
                    && n.equalsIgnoreCase(c.optString("name", ""))
                    && !n.equalsIgnoreCase(ignoreName == null ? "" : ignoreName))
                return t("Kategori ") + n + t(" sudah ada.");
        }
        return null;
    }

    /** Tahan ubin kategori kustom: ubah nama atau hapus dari pilihan. */
    void dialogKelolaKategori(final String name, final QuickPicker picker) {
        final String kind = picker.categoryKind;
        dialogBuilder()
                .setTitle(name)
                .setMessage(t("Kategori kustom untuk ")
                        + ("in".equals(kind) ? t("Masuk") : t("Keluar")) + ".")
                .setPositiveButton(t("Ubah nama"), (d, w) -> {
                    LinearLayout box = dialogBox();
                    TextView label = tv(t("Nama kategori"), 12, MUTED, true);
                    label.setPadding(0, dp(10), 0, dp(2));
                    box.addView(label);
                    EditText input = input(t("Nama kategori"), false, false);
                    input.setSingleLine(true);
                    input.setText(name);
                    input.setSelection(name.length());
                    input.setFilters(new android.text.InputFilter[]{
                            new android.text.InputFilter.LengthFilter(30)});
                    input.setId(View.generateViewId());
                    label.setLabelFor(input.getId());
                    box.addView(input);
                    TextView error = tv("", 13, RED, false);
                    error.setAccessibilityLiveRegion(
                            View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
                    error.setVisibility(View.INVISIBLE);
                    error.setMinimumHeight(dp(20));
                    box.addView(error);
                    AlertDialog rename = dialogBuilder()
                            .setTitle(t("Ubah nama kategori"))
                            .setView(box)
                            .setPositiveButton(t("Simpan"), null)
                            .setNegativeButton(t("Batal"), null)
                            .show();
                    input.requestFocus();
                    rename.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setOnClickListener(v -> {
                        String n = input.getText().toString().trim();
                        String problem = categoryNameProblem(n, kind, name);
                        if (problem != null) {
                            error.setText(problem);
                            error.setVisibility(View.VISIBLE);
                            input.setError(problem);
                            input.requestFocus();
                            return;
                        }
                        String snapshot = snapshotData();
                        JSONArray custom = customCategories();
                        for (int i = 0; i < custom.length(); i++) {
                            JSONObject c = custom.optJSONObject(i);
                            if (c != null && kind.equals(
                                    c.optString("kind", "out"))
                                    && name.equalsIgnoreCase(
                                            c.optString("name", ""))) {
                                try { c.put("name", n); }
                                catch (Exception ignored) {}
                            }
                        }
                        JSONArray tx = txs();
                        for (int i = 0; i < tx.length(); i++) {
                            JSONObject t = tx.optJSONObject(i);
                            if (t != null && kind.equals(t.optString("kind"))
                                    && name.equalsIgnoreCase(
                                            t.optString("category", ""))) {
                                try {
                                    t.put("category", n);
                                    if (name.equalsIgnoreCase(
                                            t.optString("note", "")))
                                        t.put("note", n);
                                } catch (Exception ignored) {}
                            }
                        }
                        // Nama baru tidak boleh terblokir tombstone lama.
                        JSONArray deleted = deletedCategories();
                        for (int i = deleted.length() - 1; i >= 0; i--) {
                            JSONObject c = deleted.optJSONObject(i);
                            if (c != null && kind.equals(
                                    c.optString("kind", "out"))
                                    && n.equalsIgnoreCase(
                                            c.optString("name", "")))
                                deleted.remove(i);
                        }
                        if (!save()) { restoreData(snapshot); return; }
                        rename.dismiss();
                        // Nama lama jangan muncul lagi lewat existingValue
                        // form edit yang sedang terbuka.
                        if (picker.existingValue != null
                                && name.equalsIgnoreCase(picker.existingValue))
                            picker.existingValue = n;
                        picker.setOptions(categoryOptions(kind,
                                picker.existingValue, picker.savingLinked),
                                n, true);
                        picker.select(n, true, true);
                        toast(t("Kategori diganti jadi ") + n);
                    });
                })
                .setNeutralButton(t("Hapus kategori"), (d, w) ->
                        dialogBuilder()
                                .setTitle(t("Hapus kategori ") + name + "?")
                                .setMessage(t("Kategori ini hilang dari pilihan cepat dan ikut terhapus online. Transaksi lama yang memakainya tidak berubah."))
                                .setPositiveButton(t("Hapus"), (d2, w2) -> {
                                    String snapshot = snapshotData();
                                    String previousSelected = picker.selected;
                                    JSONArray custom = customCategories();
                                    for (int i = custom.length() - 1; i >= 0; i--) {
                                        JSONObject c = custom.optJSONObject(i);
                                        if (c != null && kind.equals(
                                                c.optString("kind", "out"))
                                                && name.equalsIgnoreCase(
                                                        c.optString("name", "")))
                                            custom.remove(i);
                                    }
                                    try {
                                        if (data.optJSONArray(
                                                "deletedCategories") == null)
                                            data.put("deletedCategories",
                                                    new JSONArray());
                                        data.optJSONArray("deletedCategories")
                                                .put(new JSONObject()
                                                        .put("name", name)
                                                        .put("kind", kind));
                                    } catch (Exception ignored) {}
                                    if (!save()) {
                                        restoreData(snapshot);
                                        return;
                                    }
                                    if (picker.existingValue != null
                                            && name.equalsIgnoreCase(
                                                    picker.existingValue))
                                        picker.existingValue = null;
                                    boolean wasSelected = name.equalsIgnoreCase(
                                            previousSelected);
                                    ArrayList<String> options =
                                            categoryOptions(kind,
                                                    picker.existingValue,
                                                    picker.savingLinked);
                                    String preferred = wasSelected
                                            ? (options.isEmpty() ? null
                                                    : options.get(0))
                                            : previousSelected;
                                    picker.setOptions(options, preferred, true);
                                    if (wasSelected && preferred != null) {
                                        // Pilihan form berubah: katakan
                                        // terang-terangan, jangan diam-diam.
                                        String msg = t("Kategori ") + name
                                                + t(" dihapus. Pilihan diganti ke ")
                                                + labelCategory(preferred) + ".";
                                        announce(msg);
                                        toast(msg);
                                    } else {
                                        announce(t("Kategori ") + name
                                                + t(" dihapus"));
                                        toast(t("Kategori ") + name
                                                + t(" dihapus"));
                                    }
                                })
                                .setNegativeButton(t("Batal"), null)
                                .show())
                .setNegativeButton(t("Batal"), null)
                .show();
    }

    void dialogTambahKategori(final String kind, final QuickPicker picker,
                              final boolean savingLinked) {
        LinearLayout box = dialogBox();
        box.addView(tv(t("Kategori baru muncul di pilihan cepat ")
                + ("in".equals(kind) ? t("Masuk") : t("Keluar"))
                + t(" dan ikut sinkron kalau kamu login online."),
                13, MUTED, false));
        LinearLayout preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.HORIZONTAL);
        preview.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewLp.setMargins(0, dp(14), 0, dp(4));
        preview.setLayoutParams(previewLp);
        final FrameLayout previewIcon = new FrameLayout(this);
        previewIcon.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        final TextView previewName = tv(t("Kategori baru"), 15, TEXT, true);
        previewName.setSingleLine(true);
        previewName.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams previewNameLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        previewNameLp.setMargins(dp(12), 0, 0, 0);
        previewName.setLayoutParams(previewNameLp);
        Runnable paintPreview = () -> {
            String name = previewName.getText().toString();
            previewIcon.removeAllViews();
            previewIcon.addView(categoryIconView(name, categoryColor(name),
                    44, 29), new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        };
        paintPreview.run();
        preview.addView(previewIcon);
        preview.addView(previewName);
        preview.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        box.addView(preview);
        TextView nameLabel = tv(t("Nama kategori"), 12, MUTED, true);
        nameLabel.setPadding(0, dp(10), 0, dp(2));
        box.addView(nameLabel);
        EditText name = input(t("Nama kategori, mis. Minuman"), false, false);
        name.setSingleLine(true);
        name.setImeOptions(android.view.inputmethod.EditorInfo
                .IME_ACTION_DONE);
        name.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(30)});
        name.setId(View.generateViewId());
        nameLabel.setLabelFor(name.getId());
        box.addView(name);
        TextView error = tv("", 13, RED, false);
        error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
        error.setVisibility(View.INVISIBLE);
        error.setMinimumHeight(dp(20));
        box.addView(error);
        name.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a,
                    int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a,
                    int b, int c) {
                String n = s.toString().trim();
                previewName.setText(n.isEmpty() ? t("Kategori baru") : n);
                paintPreview.run();
                error.setVisibility(View.INVISIBLE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        AlertDialog dialog = dialogBuilder()
                .setTitle(t("Tambah kategori"))
                .setView(box)
                .setPositiveButton(t("Tambah kategori"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        name.requestFocus();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String problem = categoryNameProblem(n, kind, null);
            boolean hasTombstone = false;
            JSONArray deletedNow = deletedCategories();
            for (int i = 0; i < deletedNow.length(); i++) {
                JSONObject c = deletedNow.optJSONObject(i);
                if (c != null && kind.equals(c.optString("kind", "out"))
                        && n.equalsIgnoreCase(c.optString("name", "")))
                    hasTombstone = true;
            }
            if (problem == null && !hasTombstone
                    && customCategories().length()
                    + deletedCategories().length() >= 500)
                problem = t("Kategori kustom sudah mencapai batas 500.");
            if (problem != null) {
                error.setText(problem);
                error.setVisibility(View.VISIBLE);
                name.setError(problem);
                name.requestFocus();
                return;
            }
            String snapshot = snapshotData();
            try {
                // Kategori yang pernah dihapus lalu ditambah lagi:
                // tombstone-nya harus dicabut, kalau tidak kategori
                // akan terhapus lagi saat sinkron/normalisasi.
                JSONArray deleted = deletedCategories();
                for (int i = deleted.length() - 1; i >= 0; i--) {
                    JSONObject c = deleted.optJSONObject(i);
                    if (c != null && kind.equals(c.optString("kind", "out"))
                            && n.equalsIgnoreCase(c.optString("name", "")))
                        deleted.remove(i);
                }
                if (data.optJSONArray("customCategories") == null)
                    data.put("customCategories", new JSONArray());
                data.optJSONArray("customCategories")
                        .put(new JSONObject().put("name", n).put("kind", kind));
            } catch (Exception ignored) {}
            if (!save()) { restoreData(snapshot); return; }
            dialog.dismiss();
            picker.setOptions(categoryOptions(kind, picker.existingValue,
                    savingLinked), n, true);
            picker.select(n, true, true);
            toast(t("Kategori ") + n + t(" ditambahkan"));
        });
    }

    void dialogTambahAkun(final QuickPicker picker) {
        dialogTambahAkun(picker, false);
    }

    void dialogTambahAkun(final QuickPicker picker,
                          final boolean returnToKelola) {
        LinearLayout box = dialogBox();
        box.addView(tv(t("Pilih akun cepat di bawah atau tulis nama sendiri. Akun yang sudah ada tidak ditampilkan lagi. Saldo akun lama tidak berubah."),
                13, MUTED, false));
        LinearLayout quickBox = new LinearLayout(this);
        quickBox.setOrientation(LinearLayout.VERTICAL);
        box.addView(quickBox);
        LinearLayout preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.HORIZONTAL);
        preview.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewLp.setMargins(0, dp(14), 0, dp(4));
        preview.setLayoutParams(previewLp);
        final FrameLayout previewIcon = new FrameLayout(this);
        previewIcon.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        final TextView previewName = tv(t("Akun baru"), 15, TEXT, true);
        previewName.setSingleLine(true);
        previewName.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams previewNameLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        previewNameLp.setMargins(dp(12), 0, 0, 0);
        previewName.setLayoutParams(previewNameLp);
        Runnable paintPreview = () -> {
            String name = previewName.getText().toString();
            previewIcon.removeAllViews();
            previewIcon.addView(accountIconView(name, accountColor(name),
                    44, 29), new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        };
        paintPreview.run();
        preview.addView(previewIcon);
        preview.addView(previewName);
        preview.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        box.addView(preview);
        TextView nameLabel = tv(t("Nama akun"), 12, MUTED, true);
        nameLabel.setPadding(0, dp(10), 0, dp(2));
        box.addView(nameLabel);
        EditText name = input(t("Nama akun, mis. Amazon"), false, false);
        name.setSingleLine(true);
        name.setImeOptions(android.view.inputmethod.EditorInfo
                .IME_ACTION_NEXT);
        name.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(30)});
        name.setId(View.generateViewId());
        nameLabel.setLabelFor(name.getId());
        box.addView(name);
        TextView nameError = tv("", 13, RED, false);
        nameError.setAccessibilityLiveRegion(
                View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
        nameError.setVisibility(View.INVISIBLE);
        nameError.setMinimumHeight(dp(20));
        box.addView(nameError);
        TextView openingLabel = tv(t("Saldo awal") + " (" + Money.symbol(currencyCode()) + ")", 12, MUTED, true);
        openingLabel.setPadding(0, dp(10), 0, dp(2));
        box.addView(openingLabel);
        EditText opening = input(t("Saldo awal, boleh 0"), true, false);
        opening.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_SIGNED
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        opening.setSelectAllOnFocus(true);
        opening.setImeOptions(android.view.inputmethod.EditorInfo
                .IME_ACTION_DONE);
        opening.setId(View.generateViewId());
        openingLabel.setLabelFor(opening.getId());
        box.addView(opening);
        box.addView(quickZeros(opening));
        TextView openingError = tv("", 13, RED, false);
        openingError.setAccessibilityLiveRegion(
                View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
        openingError.setVisibility(View.INVISIBLE);
        openingError.setMinimumHeight(dp(20));
        box.addView(openingError);
        ArrayList<String> quickOptions = new ArrayList<>();
        for (String q : QUICK_ACCOUNTS) {
            boolean exists = false;
            for (String existingName : accountNames())
                if (q.equalsIgnoreCase(existingName)) exists = true;
            if (!exists) quickOptions.add(q);
        }
        TextView quickLabel = tv(t("Pilihan cepat"), 12, MUTED, true);
        quickLabel.setPadding(0, dp(12), 0, dp(4));
        quickBox.addView(quickLabel);
        ArrayList<Button> quickButtons = new ArrayList<>();
        if (quickOptions.isEmpty()) {
            quickBox.addView(tv(t("Semua akun cepat sudah ada di daftarmu."),
                    13, MUTED, false));
        } else {
            Runnable paintQuick = () -> {
                String chosen = name.getText().toString().trim();
                for (Button b : quickButtons) {
                    boolean sel = b.getText().toString().equalsIgnoreCase(chosen);
                    b.setBackground(focusedBackground(ripple(sel
                            ? round(PRIMARY, 16, 0)
                            : round(CARD2, 16, BORDER), 16), 16));
                    b.setTextColor(sel ? ON_PRIMARY : TEXT);
                    b.setSelected(sel);
                    b.setContentDescription(t("Pilih akun cepat ")
                            + b.getText() + (sel ? t(", terpilih") : ""));
                }
            };
            for (int i = 0; i < quickOptions.size(); i += 3) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                int count = Math.min(3, quickOptions.size() - i);
                for (int j = 0; j < count; j++) {
                    final String q = quickOptions.get(i + j);
                    Button b = btn(q, CARD2, TEXT);
                    b.setSingleLine(false);
                    b.setGravity(Gravity.CENTER);
                    b.setPadding(dp(6), dp(8), dp(6), dp(8));
                    LinearLayout.LayoutParams blp =
                            new LinearLayout.LayoutParams(0,
                                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    blp.setMargins(j == 0 ? 0 : dp(6), dp(3), 0, dp(3));
                    b.setLayoutParams(blp);
                    b.setOnClickListener(v -> {
                        name.setText(q);
                        name.setSelection(q.length());
                        paintQuick.run();
                        opening.requestFocus();
                        announce(t("Akun cepat ") + q + t(" terpilih"));
                    });
                    quickButtons.add(b);
                    row.addView(b);
                }
                for (int j = count; j < 3; j++) {
                    View spacer = new View(this);
                    LinearLayout.LayoutParams slp =
                            new LinearLayout.LayoutParams(0, dp(1), 1f);
                    slp.setMargins(dp(6), 0, 0, 0);
                    spacer.setLayoutParams(slp);
                    row.addView(spacer);
                }
                quickBox.addView(row);
            }
            quickBox.setTag(paintQuick);
            paintQuick.run();
        }
        name.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a,
                    int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a,
                    int b, int c) {
                String n = s.toString().trim();
                previewName.setText(n.isEmpty() ? t("Akun baru") : n);
                paintPreview.run();
                Object paintQuick = quickBox.getTag();
                if (paintQuick instanceof Runnable)
                    ((Runnable) paintQuick).run();
                nameError.setVisibility(View.INVISIBLE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        opening.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a,
                    int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a,
                    int b, int c) {
                openingError.setVisibility(View.INVISIBLE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        AlertDialog dialog = dialogBuilder()
                .setTitle(t("Tambah akun"))
                .setView(box)
                .setPositiveButton(t("Tambah akun"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        if (!quickButtons.isEmpty()) quickButtons.get(0).requestFocus();
        else name.requestFocus();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String problem = null;
            long openingValue = 0;
            if (n.isEmpty()) problem = t("Nama akun isi dulu ya.");
            else if (n.length() > 30) problem = t("Nama akun maksimal 30 karakter.");
            else if ("Semua akun".equalsIgnoreCase(n)
                    || "Tabungan".equalsIgnoreCase(n))
                problem = t("Nama itu sudah dipakai menu.");
            else {
                for (String existingName : accountNames())
                    if (n.equalsIgnoreCase(existingName))
                        problem = t("Akun ") + n + t(" sudah ada.");
            }
            if (problem == null && accounts().length() >= 500)
                problem = t("Akun sudah mencapai batas 500.");
            boolean openingProblem = false;
            if (problem == null) {
                problem = amountProblem(opening, true);
                openingProblem = problem != null;
                if (problem == null) openingValue = parseAmount(opening);
            }
            if (problem != null) {
                TextView targetError = openingProblem
                        ? openingError : nameError;
                EditText targetField = openingProblem ? opening : name;
                targetError.setText(problem);
                targetError.setVisibility(View.VISIBLE);
                targetField.setError(problem);
                targetField.requestFocus();
                return;
            }
            JSONObject added = null;
            try {
                added = new JSONObject().put("name", n)
                        .put("opening", openingValue);
                accounts().put(added);
            } catch (Exception ignored) {}
            if (!save()) {
                JSONArray acc = accounts();
                for (int i = acc.length() - 1; i >= 0; i--)
                    if (acc.optJSONObject(i) == added) acc.remove(i);
                return;
            }
            dialog.dismiss();
            if (picker != null) {
                picker.setOptions(accountOptions(picker.existingValue),
                        n, true);
                picker.select(n, true, true);
            } else if (returnToKelola) {
                render();
                dialogAkun();
            } else {
                selectedAccount = n;
                render();
            }
            toast(t("Akun ") + n + t(" ditambahkan"));
        });
    }

    void dialogTransaksi() { dialogTransaksi(null); }

    void dialogTransaksi(JSONObject existing) {
        LinearLayout box = dialogBox();
        final String[] kind = {existing != null && "in".equals(existing.optString("kind"))
                ? "in" : "out"};
        LinearLayout kinds = new LinearLayout(this);
        kinds.setOrientation(LinearLayout.HORIZONTAL);
        Button keluar = btn(t("Keluar"), CARD2, TEXT);
        Button masuk = btn(t("Masuk"), CARD2, TEXT);
        Runnable paintKinds = () -> {
            boolean out = "out".equals(kind[0]);
            keluar.setBackground(focusedBackground(ripple(out
                    ? round(PRIMARY, 14, 0)
                    : round(CARD2, 14, BORDER), 14), 14));
            keluar.setTextColor(out ? ON_PRIMARY : TEXT);
            keluar.setSelected(out);
            keluar.setContentDescription(t("Keluar") + (out ? t(", terpilih") : ""));
            masuk.setBackground(focusedBackground(ripple(!out
                    ? round(PRIMARY, 14, 0)
                    : round(CARD2, 14, BORDER), 14), 14));
            masuk.setTextColor(!out ? ON_PRIMARY : TEXT);
            masuk.setSelected(!out);
            masuk.setContentDescription(t("Masuk") + (!out ? t(", terpilih") : ""));
        };
        paintKinds.run();
        kinds.addView(keluar, new LinearLayout.LayoutParams(0, dp(48), 1f));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        mlp.setMargins(dp(8), 0, 0, 0);
        masuk.setLayoutParams(mlp);
        kinds.addView(masuk);
        box.addView(kinds);

        TextView amtLabel = tv(t("Nominal") + " (" + Money.symbol(currencyCode()) + ")", 12, MUTED, true);
        amtLabel.setPadding(0, dp(12), 0, dp(2));
        box.addView(amtLabel);
        EditText amount = input(t("Nominal, mis. 12000"), true, false);
        amount.setSingleLine(true);
        amount.setId(View.generateViewId());
        amtLabel.setLabelFor(amount.getId());
        if (existing != null) amount.setText(String.valueOf(existing.optLong("amount")));
        box.addView(amount);
        box.addView(quickZeros(amount));
        TextView amountError = tv("", 13, RED, false);
        amountError.setAccessibilityLiveRegion(
                View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
        amountError.setVisibility(View.INVISIBLE);
        amountError.setMinimumHeight(dp(20));
        box.addView(amountError);
        amount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a,
                    int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a,
                    int b, int c) {
                amountError.setVisibility(View.INVISIBLE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        TextView noteLabel = tv(t("Nama tempat / catatan"), 12, MUTED, true);
        noteLabel.setPadding(0, dp(10), 0, dp(2));
        box.addView(noteLabel);
        EditText note = input(t("Nama tempat / catatan, mis. Nasi sayur"), false, false);
        note.setSingleLine(true);
        note.setId(View.generateViewId());
        noteLabel.setLabelFor(note.getId());
        note.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(80)});
        if (existing != null) note.setText(existing.optString("note"));
        box.addView(note);

        final boolean savingLinked = existing != null
                && !existing.optString("savingId", "").isEmpty();
        // Akun di atas kategori: ringkasan akun terlihat lebih awal,
        // grid kategori yang panjang bisa dilipat.
        TextView accLabel = tv(t("Akun"), 12, MUTED, true);
        accLabel.setPadding(0, dp(12), 0, dp(2));
        accLabel.setAccessibilityHeading(true);
        box.addView(accLabel);
        final QuickPicker[] accPicker = new QuickPicker[1];
        accPicker[0] = new QuickPicker(true, accLabel, () ->
                dialogTambahAkun(accPicker[0]));
        String preferredAccount = existing != null
                ? existing.optString("account")
                : ("Semua akun".equals(selectedAccount)
                        || "Tabungan".equals(selectedAccount)
                        ? null : selectedAccount);
        accPicker[0].existingValue = preferredAccount;
        accPicker[0].setOptions(accountOptions(preferredAccount),
                preferredAccount, false);
        box.addView(accPicker[0].container);

        TextView catLabel = tv(t("Kategori"), 12, MUTED, true);
        catLabel.setPadding(0, dp(12), 0, dp(2));
        catLabel.setAccessibilityHeading(true);
        box.addView(catLabel);
        final QuickPicker[] catPicker = new QuickPicker[1];
        catPicker[0] = new QuickPicker(false, catLabel, () ->
                dialogTambahKategori(kind[0], catPicker[0], savingLinked));
        catPicker[0].categoryKind = kind[0];
        catPicker[0].savingLinked = savingLinked;
        catPicker[0].existingValue = existing == null ? null
                : existing.optString("category");
        catPicker[0].setOptions(
                categoryOptions(kind[0],
                        existing == null ? null : existing.optString("category"),
                        savingLinked),
                existing == null ? null : existing.optString("category"),
                false);
        box.addView(catPicker[0].container);
        TextView catHint = tv(
                t("Tahan kategori buatanmu untuk ubah nama atau hapus."),
                12, MUTED, false);
        LinearLayout.LayoutParams catHintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        catHintLp.setMargins(0, dp(2), 0, dp(4));
        catHint.setLayoutParams(catHintLp);
        box.addView(catHint);
        // Kategori mengikuti Keluar/Masuk dan mengingat pilihan
        // terakhir tiap arah, supaya tidak reset diam-diam.
        final String[] lastCategory = {
                "out".equals(kind[0]) ? catPicker[0].selected : null,
                "in".equals(kind[0]) ? catPicker[0].selected : null};
        java.util.function.Consumer<String> switchKind = target -> {
            if (kind[0].equals(target)) return;
            lastCategory["in".equals(kind[0]) ? 1 : 0] = catPicker[0].selected;
            kind[0] = target;
            paintKinds.run();
            catPicker[0].categoryKind = target;
            catPicker[0].expanded = false;
            String preferred = lastCategory["in".equals(target) ? 1 : 0];
            catPicker[0].setOptions(
                    categoryOptions(target, null, savingLinked),
                    preferred, true);
            announce(t("Kategori ")
                    + labelCategory(catPicker[0].selected) + t(" terpilih"));
        };
        keluar.setOnClickListener(v -> switchKind.accept("out"));
        masuk.setOnClickListener(v -> switchKind.accept("in"));
        final String[] txDate = {existing == null
                ? new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date())
                : existing.optString("date",
                        new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date()))};
        Button dateBtn = btn(t("Tanggal: ") + prettyDate(txDate[0]), CARD2, TEXT);
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        dateLp.setMargins(0, dp(10), 0, 0);
        dateBtn.setLayoutParams(dateLp);
        dateBtn.setOnClickListener(v -> {
            try {
                Date cur = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(txDate[0]);
                java.util.Calendar cal = java.util.Calendar.getInstance();
                if (cur != null) cal.setTime(cur);
                android.app.DatePickerDialog picker = new android.app.DatePickerDialog(this,
                        android.R.style.Theme_Material_Dialog,
                        (view, year, month, day) -> {
                            txDate[0] = String.format(Locale.ROOT, "%04d-%02d-%02d",
                                    year, month + 1, day);
                            dateBtn.setText(t("Tanggal: ") + prettyDate(txDate[0]));
                        },
                        cal.get(java.util.Calendar.YEAR),
                        cal.get(java.util.Calendar.MONTH),
                        cal.get(java.util.Calendar.DAY_OF_MONTH));
                picker.getDatePicker().setMaxDate(System.currentTimeMillis());
                openDialogs.add(picker);
                picker.setOnDismissListener(d -> openDialogs.remove(picker));
                picker.show();
            } catch (Exception ignored) {}
        });
        box.addView(dateBtn);

        AlertDialog dialog = dialogBuilder()
                .setTitle(existing == null ? t("Catat transaksi") : t("Ubah transaksi"))
                .setView(box)
                .setPositiveButton(t("Simpan"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        final boolean[] committed = {false};
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (committed[0]) { dialog.dismiss(); return; }
            long amt = parseAmount(amount);
            if (!amountValid(amt)) {
                String problem = amountProblem(amount, false);
                if (problem == null)
                    problem = t("Nominalnya isi dulu ya.");
                amountError.setText(problem);
                amountError.setVisibility(View.VISIBLE);
                amount.setError(problem);
                amount.requestFocus();
                return;
            }
            committed[0] = true;
            String oldSavingId = existing == null ? "" : existing.optString("savingId", "");
            long oldDelta = existing == null ? 0
                    : savingDelta(existing.optString("kind"), existing.optLong("amount"));
            try {
                JSONObject t = existing == null ? new JSONObject() : existing;
                t.put("kind", kind[0]);
                t.put("amount", amt);
                String noteText = note.getText().toString().trim();
                if (noteText.length() > 80) noteText = noteText.substring(0, 80);
                t.put("note", noteText.isEmpty()
                        ? catPicker[0].selected : noteText);
                t.put("category", catPicker[0].selected);
                t.put("account", accPicker[0].selected);
                t.put("date", txDate[0]);
                if (!oldSavingId.isEmpty()) {
                    if ("Tabungan".equals(catPicker[0].selected)) {
                        t.put("savingId", oldSavingId);
                        adjustSaving(oldSavingId,
                                savingDelta(kind[0], amt) - oldDelta);
                    } else {
                        t.remove("savingId");
                        adjustSaving(oldSavingId, -oldDelta);
                    }
                }
                if (existing == null) txs().put(t);
            } catch (Exception ignored) {}
            if (!save()) { committed[0] = false; return; }
            render();
            dialog.dismiss();
            toast(existing == null ? t("Tercatat") : t("Transaksi diperbarui"));
        });
    }

    void pickPhoto() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            pickingPhoto = true; pickerOpenedAt = System.currentTimeMillis();
            startActivityForResult(intent, REQ_PHOTO);
        } catch (Exception e) {
            pickingPhoto = false;
            toast(t("Galeri tidak bisa dibuka di HP ini"));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent dataIntent) {
        super.onActivityResult(requestCode, resultCode, dataIntent);
        // Hasil picker tidak boleh melewati jeda kunci: bila jeda
        // sudah lewat atau layar sempat mati, buang hasilnya dan
        // kunci (layar kunci ditampilkan onResume berikutnya).
        if (lockDueNow()) {
            unlocked = false;
            pendingBackupPassword = null;
            pendingPhoto = null;
            pendingPhotoEstablished = false;
            return;
        }
        if (requestCode == REQ_EXPORT || requestCode == REQ_IMPORT) {
            if (resultCode == RESULT_OK && dataIntent != null
                    && dataIntent.getData() != null) {
                handleBackupResult(requestCode, dataIntent.getData());
            } else {
                pendingBackupPassword = null;
                toast(t("Backup dibatalkan"));
            }
            return;
        }
        if (requestCode != REQ_PHOTO || resultCode != RESULT_OK
                || dataIntent == null || dataIntent.getData() == null) return;
        try {
            Uri uri = dataIntent.getData();
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 560)
                sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bmp;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                bmp = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bmp == null) { toast(t("Foto tidak bisa dibaca")); return; }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 72, out);
            pendingPhoto = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
            pendingPhotoEstablished = false;
            if (pendingPhotoPreview != null) {
                pendingPhotoPreview.setImageBitmap(bmp);
                pendingPhotoPreview.setVisibility(View.VISIBLE);
            }
            if (pendingPhotoSetButton != null)
                pendingPhotoSetButton.setVisibility(View.VISIBLE);
            if (pendingPhotoWarning != null) {
                pendingPhotoWarning.setText(t("Foto belum ditetapkan"));
                pendingPhotoWarning.setTextColor(GOLD);
                pendingPhotoWarning.setVisibility(View.VISIBLE);
            }
        } catch (Throwable e) {
            toast(t("Foto tidak bisa dibaca"));
        }
    }

    void dialogTabungan(JSONObject existing, int index) {
        LinearLayout box = dialogBox();
        EditText name = input(t("Nama barang, mis. HP baru"), false, false);
        name.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(60)});
        if (existing != null) name.setText(existing.optString("name"));
        box.addView(name);
        EditText target = input(t("Harga target, mis. 500000"), true, false);
        if (existing != null) target.setText(String.valueOf(existing.optLong("target")));
        box.addView(target);
        box.addView(quickZeros(target));

        pendingPhoto = existing == null ? null : existing.optString("photo", "");
        if (pendingPhoto != null && pendingPhoto.isEmpty()) pendingPhoto = null;
        pendingPhotoEstablished = pendingPhoto != null;
        TextView photoLabel = tv(t("Foto barang (opsional)"), 12, MUTED, true);
        photoLabel.setPadding(0, dp(12), 0, dp(4));
        box.addView(photoLabel);
        FrameLayout previewFrame = new FrameLayout(this);
        previewFrame.setBackground(round(CARD2, 16, BORDER));
        LinearLayout.LayoutParams frameLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(140));
        previewFrame.setLayoutParams(frameLp);
        LinearLayout placeholder = new LinearLayout(this);
        placeholder.setOrientation(LinearLayout.VERTICAL);
        placeholder.setGravity(Gravity.CENTER);
        IconView photoIcon = new IconView("target", MUTED);
        photoIcon.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
        placeholder.addView(photoIcon);
        TextView placeholderText = tv(t("Tap untuk pilih foto dari galeri"), 13, MUTED, false);
        placeholderText.setGravity(Gravity.CENTER);
        placeholder.addView(placeholderText);
        previewFrame.addView(placeholder, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        ImageView preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        preview.setClipToOutline(true);
        preview.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(16));
            }
        });
        preview.setContentDescription(t("Foto barang, tap untuk pilih dari galeri"));
        preview.setClickable(true);
        preview.setOnClickListener(v -> pickPhoto());
        preview.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (pendingPhoto != null) {
            try {
                byte[] bytes = Base64.decode(pendingPhoto, Base64.NO_WRAP);
                preview.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.length));
            } catch (Exception ignored) {}
        }
        previewFrame.addView(preview);
        box.addView(previewFrame);
        pendingPhotoPreview = preview;

        LinearLayout photoRow = new LinearLayout(this);
        photoRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.setMargins(0, dp(8), 0, 0);
        photoRow.setLayoutParams(prLp);
        Button choose = btn(pendingPhoto == null ? t("Pilih foto") : t("Ganti gambar"), CARD2, TEXT);
        choose.setOnClickListener(v -> pickPhoto());
        photoRow.addView(choose, new LinearLayout.LayoutParams(0, dp(48), 1f));
        Button setPhoto = btn(t("Tetapkan gambar"), BLUE, Color.WHITE);
        LinearLayout.LayoutParams setLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        setLp.setMargins(dp(8), 0, 0, 0);
        setPhoto.setLayoutParams(setLp);
        setPhoto.setVisibility(pendingPhoto != null && !pendingPhotoEstablished
                ? View.VISIBLE : View.GONE);
        photoRow.addView(setPhoto);
        Button removePhoto = btn(t("Hapus gambar"), CARD2, RED);
        LinearLayout.LayoutParams remLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        remLp.setMargins(dp(8), 0, 0, 0);
        removePhoto.setLayoutParams(remLp);
        removePhoto.setOnClickListener(v -> {
            pendingPhoto = null;
            pendingPhotoEstablished = false;
            preview.setImageBitmap(null);
            setPhoto.setVisibility(View.GONE);
            if (pendingPhotoWarning != null) pendingPhotoWarning.setVisibility(View.GONE);
        });
        photoRow.addView(removePhoto);
        box.addView(photoRow);
        pendingPhotoSetButton = setPhoto;

        TextView warning = tv("", 13, RED, true);
        warning.setVisibility(View.GONE);
        LinearLayout.LayoutParams warnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        warnLp.setMargins(0, dp(8), 0, 0);
        warning.setLayoutParams(warnLp);
        box.addView(warning);
        pendingPhotoWarning = warning;
        setPhoto.setOnClickListener(v -> {
            pendingPhotoEstablished = true;
            setPhoto.setVisibility(View.GONE);
            warning.setVisibility(View.GONE);
            toast(t("Gambar ditetapkan"));
        });

        AlertDialog dialog = dialogBuilder()
                .setTitle(existing == null ? t("Tambah tabungan baru") : t("Ubah tabungan"))
                .setView(box)
                .setPositiveButton(existing == null ? t("Tambah tabungan") : t("Simpan"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (pendingPhoto != null && !pendingPhotoEstablished) {
                warning.setText(t("tetapkan gambar terlebih dahulu"));
                warning.setTextColor(RED);
                warning.setVisibility(View.VISIBLE);
                return;
            }
            String n = name.getText().toString().trim();
            if (n.isEmpty() || !amountValid(parseAmount(target))) {
                toast(t("Nama dan harga target isi dulu ya"));
                return;
            }
            if (n.length() > 60) n = n.substring(0, 60);
            try {
                JSONObject sv = existing == null ? new JSONObject() : existing;
                sv.put("name", n);
                sv.put("target", parseAmount(target));
                if (existing == null) {
                    sv.put("collected", 0);
                    sv.put("id", java.util.UUID.randomUUID().toString());
                }
                if (pendingPhoto == null) sv.remove("photo");
                else sv.put("photo", pendingPhoto);
                if (existing == null) savings().put(sv);
            } catch (Exception ignored) {}
            if (!save()) return;
            render();
            dialog.dismiss();
        });
    }

    void dialogHapusTabungan(JSONObject s, int index) {
        long got = s.optLong("collected");
        if (got <= 0) {
            markDestructive(dialogBuilder()
                    .setTitle(t("Hapus target tabungan?"))
                    .setMessage(t("Target \"") + s.optString("name") +
                            t("\" dihapus. Target lain tidak berubah."))
                    .setPositiveButton(t("Hapus target"), (d, w) -> {
                        savings().remove(index); save(); render();
                    })
                    .setNegativeButton(t("Batal"), null).show());
            return;
        }
        LinearLayout box = dialogBox();
        box.addView(tv(t("Masih ada ") + rp(got) + t(" terkumpul. Kembalikan ke akun mana sebelum target dihapus?"), 13, MUTED, false));
        String[] destNames = accountNames();
        String[] destLabels = new String[destNames.length];
        for (int i = 0; i < destNames.length; i++)
            destLabels[i] = labelAccount(destNames[i]);
        Spinner dest = spinner(destLabels, destLabels[0]);
        box.addView(dest);
        AlertDialog dialog = dialogBuilder()
                .setTitle(t("Hapus \"") + s.optString("name") + "\"?")
                .setView(box)
                .setPositiveButton(t("Kembalikan & hapus"), null)
                .setNeutralButton(t("Hapus tanpa kembali"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                JSONObject t = new JSONObject();
                t.put("kind", "in");
                t.put("amount", got);
                t.put("note", t("Tabungan \"") + s.optString("name") + t("\" dikembalikan"));
                t.put("category", "Tabungan");
                t.put("account", destNames[dest.getSelectedItemPosition()]);
                t.put("date", new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
                        .format(new Date()));
                txs().put(t);
            } catch (Exception ignored) {}
            savings().remove(index);
            if (!save()) return;
            render();
            dialog.dismiss();
            toast(t("Uang tabungan dikembalikan"));
        });
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            savings().remove(index);
            if (!save()) return;
            render();
            dialog.dismiss();
        });
    }

    JSONObject findSaving(String id) {
        if (id == null || id.isEmpty()) return null;
        JSONArray sav = savings();
        for (int i = 0; i < sav.length(); i++) {
            JSONObject sv = sav.optJSONObject(i);
            if (sv != null && id.equals(sv.optString("id"))) return sv;
        }
        return null;
    }
    void adjustSaving(String id, long delta) {
        JSONObject sv = findSaving(id);
        if (sv == null) return;
        try {
            sv.put("collected", Math.max(0, Math.min(MAX_AMOUNT,
                    sv.optLong("collected") + delta)));
        } catch (Exception ignored) {}
    }
    long savingDelta(String kind, long amt) {
        return "out".equals(kind) ? amt : -amt;
    }

    void dialogSetor(JSONObject s) {
        LinearLayout box = dialogBox();
        box.addView(tv(t("Terkumpul ") + rp(s.optLong("collected")) + t(" dari ") +
                rp(s.optLong("target")), 13, MUTED, false));
        EditText amount = input(t("Nominal setor"), true, false);
        box.addView(amount);
        box.addView(quickZeros(amount));
        TextView srcLabel = tv(t("Sumber dana"), 12, MUTED, true);
        srcLabel.setPadding(0, dp(10), 0, dp(2));
        box.addView(srcLabel);
        String[] names = accountNames();
        String[] sources = new String[names.length + 1];
        for (int i = 0; i < names.length; i++)
            sources[i] = labelAccount(names[i]);
        sources[names.length] = t("Tanpa mengurangi saldo (catat progress saja)");
        Spinner source = spinner(sources, sources[0]);
        box.addView(source);
        box.addView(tv(t("Kalau pilih akun, saldo akun itu berkurang dan tercatat sebagai transaksi keluar kategori Tabungan."), 12, MUTED, false));
        AlertDialog dialog = dialogBuilder()
                .setTitle(t("Setor ke ") + s.optString("name"))
                .setView(box)
                .setPositiveButton(t("Setor"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        final boolean[] committed = {false};
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (committed[0]) { dialog.dismiss(); return; }
            long amt = parseAmount(amount);
            if (!amountValid(amt)) {
                toast(t("Nominal setor isi dulu ya"));
                return;
            }
            if (s.optLong("collected") + amt > MAX_AMOUNT) {
                toast(t("Setoran terlalu besar"));
                return;
            }
            boolean noSaldo = source.getSelectedItemPosition() == names.length;
            String src = noSaldo ? "" : names[source.getSelectedItemPosition()];
            Runnable doSetor = () -> {
                if (committed[0]) return;
                committed[0] = true;
                try {
                    s.put("collected", Math.min(MAX_AMOUNT,
                            s.optLong("collected") + amt));
                    if (!noSaldo) {
                        JSONObject t = new JSONObject();
                        t.put("kind", "out");
                        t.put("amount", amt);
                        t.put("note", t("Setor tabungan ") + s.optString("name"));
                        t.put("category", "Tabungan");
                        t.put("savingId", s.optString("id"));
                        t.put("account", src);
                        t.put("date", new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
                                .format(new Date()));
                        txs().put(t);
                    }
                } catch (Exception ignored) {}
                if (!save()) { committed[0] = false; return; }
                toast(t("Setoran tercatat"));
                render();
                dialog.dismiss();
            };
            if (!noSaldo && amt > balanceOf(src)) {
                dialogBuilder()
                        .setTitle(t("Melebihi saldo ") + labelAccount(src))
                        .setMessage(t("Setoran ") + rp(amt) + t(" lebih besar dari saldo ") +
                                labelAccount(src) + " (" + rp(balanceOf(src)) + t("). Tetap setor?"))
                        .setPositiveButton(t("Tetap setor"), (d, w) -> doSetor.run())
                        .setNegativeButton(t("Batal"), null).show();
            } else doSetor.run();
        });
    }

    void dialogTarik(JSONObject s) {
        if (s.optLong("collected") <= 0) {
            toast(t("Belum ada uang terkumpul di target ini"));
            return;
        }
        LinearLayout box = dialogBox();
        box.addView(tv(t("Terkumpul ") + rp(s.optLong("collected")) + t(" dari ") +
                rp(s.optLong("target")), 13, MUTED, false));
        EditText amount = input(t("Nominal tarik"), true, false);
        box.addView(amount);
        box.addView(quickZeros(amount));
        TextView dstLabel = tv(t("Masuk ke akun"), 12, MUTED, true);
        dstLabel.setPadding(0, dp(10), 0, dp(2));
        box.addView(dstLabel);
        String[] names = accountNames();
        String[] dests = new String[names.length + 1];
        for (int i = 0; i < names.length; i++)
            dests[i] = labelAccount(names[i]);
        dests[names.length] = t("Tanpa menambah saldo (catat progress saja)");
        Spinner dest = spinner(dests, dests[0]);
        box.addView(dest);
        box.addView(tv(t("Kalau pilih akun, saldo akun itu bertambah dan tercatat ") +
                t("sebagai transaksi masuk kategori Tabungan."), 12, MUTED, false));
        AlertDialog dialog = dialogBuilder()
                .setTitle(t("Tarik dari ") + s.optString("name"))
                .setView(box)
                .setPositiveButton(t("Tarik"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        final boolean[] committed = {false};
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (committed[0]) { dialog.dismiss(); return; }
            long amt = parseAmount(amount);
            if (!amountValid(amt)) { toast(t("Nominal tarik isi dulu ya")); return; }
            if (amt > s.optLong("collected")) {
                toast(t("Melebihi uang terkumpul ") + rp(s.optLong("collected")));
                return;
            }
            committed[0] = true;
            boolean noSaldo = dest.getSelectedItemPosition() == names.length;
            String dst = noSaldo ? "" : names[dest.getSelectedItemPosition()];
            try {
                s.put("collected", s.optLong("collected") - amt);
                if (!noSaldo) {
                    JSONObject t = new JSONObject();
                    t.put("kind", "in");
                    t.put("amount", amt);
                    t.put("note", t("Tarik tabungan ") + s.optString("name"));
                    t.put("category", "Tabungan");
                    t.put("savingId", s.optString("id"));
                    t.put("account", dst);
                    t.put("date", new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
                            .format(new Date()));
                    txs().put(t);
                }
            } catch (Exception ignored) {}
            if (!save()) { committed[0] = false; return; }
            toast(t("Penarikan tercatat"));
            render();
            dialog.dismiss();
        });
    }

    void confirmDeleteAccount(String name, Runnable after) {
        JSONArray acc = accounts();
        if (acc.length() <= 1) {
            toast(t("Minimal satu akun harus ada"));
            return;
        }
        int txCount = 0, savingTxCount = 0;
        JSONArray tx = txs();
        for (int i = 0; i < tx.length(); i++) {
            JSONObject tr = tx.optJSONObject(i);
            if (tr != null && name.equals(tr.optString("account"))) {
                txCount++;
                if (!tr.optString("savingId", "").isEmpty()) savingTxCount++;
            }
        }
        boolean quick = false;
        for (String q : QUICK_ACCOUNTS)
            if (q.equalsIgnoreCase(name)) quick = true;
        String message = t("Saldo ") + name + t(" sekarang ")
                + rp(balanceOf(name)) + t(".\n\n")
                + (txCount == 0
                    ? t("Tidak ada transaksi di akun ini. ")
                    : txCount + t(" transaksi di akun ini ikut dihapus. "))
                + t("Total uangmu berubah sebesar saldo akun ini. ")
                + t("Akun lain dan transaksinya tetap aman. ")
                + (savingTxCount > 0
                    ? t("Uang terkumpul tabungan yang terhubung ke transaksi akun ini ikut disesuaikan. ")
                    : "")
                + t("Tidak bisa dikembalikan. ")
                + (quick
                    ? t("Sesudah dihapus, ") + name
                      + t(" muncul lagi di pilihan cepat Tambah akun.")
                    : t("Kamu bisa menambahkannya lagi lewat Tambah akun."));
        markDestructive(dialogBuilder()
                .setTitle(t("Hapus akun ") + name + "?")
                .setMessage(message)
                .setPositiveButton(t("Hapus akun ini"), (d, w) -> {
                    String snapshot = snapshotData();
                    JSONArray accountsNow = accounts();
                    JSONArray txNow = txs();
                    for (int i = accountsNow.length() - 1; i >= 0; i--) {
                        JSONObject a = accountsNow.optJSONObject(i);
                        if (a != null && name.equals(a.optString("name")))
                            accountsNow.remove(i);
                    }
                    for (int i = txNow.length() - 1; i >= 0; i--) {
                        JSONObject tr = txNow.optJSONObject(i);
                        if (tr != null && name.equals(tr.optString("account"))) {
                            adjustSaving(tr.optString("savingId", ""),
                                    -savingDelta(tr.optString("kind"),
                                            tr.optLong("amount")));
                            txNow.remove(i);
                        }
                    }
                    if (name.equals(selectedAccount))
                        selectedAccount = "Semua akun";
                    if (!save()) {
                        restoreData(snapshot);
                        render();
                        return;
                    }
                    render();
                    toast(t("Akun ") + name + t(" dihapus"));
                    announce(t("Akun ") + name + t(" dihapus"));
                    if (after != null) after.run();
                })
                .setNegativeButton(t("Batal"), null).show());
    }

    void dialogSaldoAwal(String name) {
        LinearLayout box = dialogBox();
        box.addView(tv(t("Saldo awal ") + name + t(" (sebelum transaksi tercatat). ") +
                t("Saldo sekarang ") + rp(balanceOf(name)) + ".", 13, MUTED, false));
        EditText amount = input(t("Saldo awal"), true, false);
        amount.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_SIGNED
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        JSONArray acc = accounts();
        for (int i = 0; i < acc.length(); i++) {
            JSONObject a = acc.optJSONObject(i);
            if (a != null && name.equals(a.optString("name")))
                amount.setText(String.valueOf(a.optLong("opening", 0)));
        }
        box.addView(amount);
        box.addView(quickZeros(amount));
        AlertDialog dialog = dialogBuilder()
                .setTitle(name)
                .setView(box)
                .setPositiveButton(t("Simpan"), null)
                .setNeutralButton(t("Hapus akun ini"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String problem = amountProblem(amount, true);
            if (problem != null) { toast(problem); return; }
            long amt = parseAmount(amount);
            String snapshot = snapshotData();
            for (int i = 0; i < acc.length(); i++) {
                JSONObject a = acc.optJSONObject(i);
                if (a != null && name.equals(a.optString("name"))) {
                    try { a.put("opening", amt); } catch (Exception ignored) {}
                }
            }
            if (!save()) {
                restoreData(snapshot);
                render();
                return;
            }
            render(); dialog.dismiss();
        });
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v ->
                confirmDeleteAccount(name, () -> dialog.dismiss()));
    }

    void dialogAkun() {
        LinearLayout box = dialogBox();
        box.addView(tv(t("Tap nama akun buat ubah saldo awal. Tombol Hapus di kanan buat menghapus akun. Semua akun dan Tabungan adalah menu tetap."),
                13, MUTED, false));
        JSONArray acc = accounts();
        AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < acc.length(); i++) {
            JSONObject a = acc.optJSONObject(i);
            if (a == null) continue;
            String name = a.optString("name");
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView item = menuItem(labelAccount(name) + "\n"
                    + rp(balanceOf(name)), v -> {
                if (holder[0] != null) holder[0].dismiss();
                dialogSaldoAwal(name);
            });
            item.setMinimumHeight(dp(52));
            item.setContentDescription(t("Akun ") + name
                    + t(", saldo ") + rp(balanceOf(name))
                    + t(". Tap untuk ubah saldo awal"));
            row.addView(item, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button delete = btn(t("Hapus"), CARD2, RED);
            delete.setContentDescription(t("Hapus akun ") + name);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(48));
            dlp.setMargins(dp(8), 0, 0, 0);
            delete.setLayoutParams(dlp);
            delete.setOnClickListener(v -> confirmDeleteAccount(name, () -> {
                if (holder[0] != null) holder[0].dismiss();
                dialogAkun();
            }));
            row.addView(delete);
            box.addView(row);
        }
        Button add = fullButton(t("Tambah akun"), BLUE, Color.WHITE, 14);
        add.setContentDescription(t("Tambah akun baru"));
        box.addView(add);
        add.setOnClickListener(v -> {
            if (holder[0] != null) holder[0].dismiss();
            dialogTambahAkun(null, true);
        });
        holder[0] = dialogBuilder()
                .setTitle(t("Kelola akun"))
                .setView(box)
                .setNegativeButton(t("Tutup"), null)
                .show();
    }

    void dialogWhatsApp() {
        LinearLayout box = dialogBox();
        AlertDialog[] holder = new AlertDialog[1];
        if (!SyncConfig.isConfigured()) {
            box.addView(tv(t("Catat uang lewat chat asisten (mis. WhatsApp) butuh ")
                    + t("akun online + token asisten.\n\n")
                    + t("Di versi aplikasi ini server online belum ")
                    + t("dikonfigurasi, jadi fitur itu belum aktif. ")
                    + t("Catat manual di aplikasi tetap jalan penuh offline."),
                    13.5f, MUTED, false));
        } else if (session == null) {
            box.addView(tv(t("Catat uang tanpa membuka aplikasi ini:\n\n")
                    + t("1. Masuk/daftar di menu Login & sinkron online.\n")
                    + t("2. Hubungkan ke Muse pakai QR di menu ini, lalu ")
                    + t("kirim QR/tokennya hanya ke Muse kamu sendiri.\n")
                    + t("3. Chat asistennya, mis. \"Saya beli makan nasi ")
                    + t("sayur seharga 12rb pakai BRI\".\n")
                    + t("4. Transaksi masuk ke data online akunmu dan ")
                    + t("muncul di HP ini saat sinkron berikutnya.\n\n")
                    + t("Offline pun kamu tetap bisa catat manual di ")
                    + t("aplikasi; sinkron menyusul saat online."),
                    13.5f, MUTED, false));
        } else {
            box.addView(tv(t("Kamu sudah masuk sebagai ")
                    + session.optString("email", "") + ".\n\n"
                    + t("Hubungkan Muse kamu dengan QR: token asisten baru ")
                    + t("dibuat, lalu kirim QR-nya hanya ke Muse kamu ")
                    + t("sendiri. Sesudah itu chat asistennya, mis. ")
                    + t("\"Saya beli makan nasi sayur seharga 12rb pakai BRI\".\n\n")
                    + t("Transaksi yang dicatat asisten masuk ke data ")
                    + t("online dan muncul di HP ini saat aplikasi dibuka/")
                    + t("sinkron. Kalau HP juga punya perubahan belum ")
                    + t("terkirim, aplikasi akan memintamu memilih data ")
                    + t("yang dipakai — tidak ditimpa diam-diam."),
                    13.5f, MUTED, false));
        }
        Button qrBtn = fullButton(t("Hubungkan ke Muse pakai QR"),
                BLUE, Color.WHITE, 16);
        qrBtn.setEnabled(SyncConfig.isConfigured());
        box.addView(qrBtn);
        qrBtn.setOnClickListener(v -> {
            if (session == null) {
                if (holder[0] != null) holder[0].dismiss();
                toast(t("Masuk dulu, lalu hubungkan ke Muse pakai QR"));
                dialogAkunOnline();
                return;
            }
            dialogBuilder()
                    .setTitle(t("Buat QR Muse baru?"))
                    .setMessage(t("Token lama (kalau ada) langsung tidak berlaku. ")
                            + t("QR baru berisi token rahasia dan hanya tampil sekali; ")
                            + t("kirim hanya ke Muse kamu sendiri."))
                    .setPositiveButton(t("Buat QR"), (d, w) -> {
                        if (holder[0] != null) holder[0].dismiss();
                        createAssistantToken(true);
                    })
                    .setNegativeButton(t("Batal"), null).show();
        });
        Button accountBtn = fullButton(t("Buka login & sinkron online"),
                CARD2, TEXT, 8);
        box.addView(accountBtn);
        accountBtn.setOnClickListener(v -> {
            if (holder[0] != null) holder[0].dismiss();
            dialogAkunOnline();
        });
        box.addView(tv(t("QR/token bersifat rahasia seperti password: ")
                + t("siapa pun yang memegangnya bisa membaca dan mengubah ")
                + t("data keuangan akun ini lewat asisten. Cabut atau ganti ")
                + t("token kapan pun di menu Login & sinkron online."),
                12, MUTED, false));
        holder[0] = dialogBuilder()
                .setTitle(t("Asisten WhatsApp"))
                .setView(box)
                .setNegativeButton(t("Tutup"), null)
                .show();
        tagSecureDialog(holder[0], "account");
    }

    LinearLayout chipRow(String[] labels, int selected, java.util.function.IntConsumer onPick) {
        return chipRow(labels, selected, onPick, 48, 13f);
    }

    LinearLayout chipRow(String[] labels, int selected,
                         java.util.function.IntConsumer onPick, int heightDp, float textSp) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        ArrayList<Button> buttons = new ArrayList<>();
        Runnable[] paint = new Runnable[1];
        final int[] current = {selected};
        paint[0] = () -> {
            for (int i = 0; i < buttons.size(); i++) {
                boolean sel = i == current[0];
                Drawable chipBg = ripple(sel
                        ? round(PRIMARY, 16, 0)
                        : round(CARD2, 16, BORDER), 16);
                if (heightDp < 48) {
                    int inset = dp((48 - heightDp) / 2);
                    chipBg = new android.graphics.drawable.InsetDrawable(
                            chipBg, 0, inset, 0, inset);
                }
                buttons.get(i).setBackground(chipBg);
                buttons.get(i).setTextColor(sel ? ON_PRIMARY : TEXT);
                buttons.get(i).setSelected(sel);
                buttons.get(i).setContentDescription(
                        buttons.get(i).getText() + (sel ? t(", terpilih") : ""));
            }
        };
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = btn(labels[i], i == selected ? BLUE : CARD2,
                    i == selected ? Color.WHITE : TEXT);
            b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, textSp * fontScale);
            b.setMinimumHeight(dp(heightDp));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, dp(Math.max(48, heightDp)), 1f);
            lp.setMargins(0, dp(4), i == labels.length - 1 ? 0 : dp(6), dp(8));
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                current[0] = idx;
                paint[0].run();
                onPick.accept(idx);
            });
            buttons.add(b);
            row.addView(b);
        }
        paint[0].run();
        row.setTag(buttons);
        return row;
    }

    @SuppressWarnings("unchecked")
    void setChipRowSelected(LinearLayout row, int selected) {
        if (row == null || !(row.getTag() instanceof ArrayList)) return;
        ArrayList<Button> buttons = (ArrayList<Button>) row.getTag();
        for (int i = 0; i < buttons.size(); i++) {
            boolean sel = i == selected;
            buttons.get(i).setBackground(ripple(sel
                    ? round(PRIMARY, 16, 0)
                    : round(CARD2, 16, BORDER), 16));
            buttons.get(i).setTextColor(sel ? ON_PRIMARY : TEXT);
            buttons.get(i).setSelected(sel);
            buttons.get(i).setContentDescription(
                    buttons.get(i).getText() + (sel ? t(", terpilih") : ""));
        }
    }


    // ---------- backup terenkripsi (SAF, tanpa izin storage/internet) ----------
    SecretKey backupKey(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 60000, 256);
        byte[] raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();
        return new javax.crypto.spec.SecretKeySpec(raw, "AES");
    }

    void dialogBackup() {
        LinearLayout box = dialogBox();
        box.addView(tv(t("Backup berisi akun, saldo, transaksi, tabungan, dan setting. ") +
                t("File-nya terenkripsi password kamu. PIN dan sidik jari tidak ikut ") +
                t("dibackup. Simpan file + passwordnya di tempat aman; tanpa password ") +
                t("backup tidak bisa dibuka."), 13, MUTED, false));
        TextView pwLabel = tv(t("Password backup"), 12, MUTED, true);
        pwLabel.setPadding(0, dp(12), 0, dp(2));
        box.addView(pwLabel);
        EditText password = input(t("Password backup (min. 6 karakter)"), false, false);
        password.setInputType(InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD);
        box.addView(password);
        Button exportBtn = btn(t("Export backup"), BLUE, Color.WHITE);
        LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        eLp.setMargins(0, dp(12), 0, 0);
        exportBtn.setLayoutParams(eLp);
        box.addView(exportBtn);
        Button importBtn = btn(t("Pulihkan dari backup"), CARD2, TEXT);
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        iLp.setMargins(0, dp(8), 0, 0);
        importBtn.setLayoutParams(iLp);
        box.addView(importBtn);
        box.addView(tv(t("Memulihkan akan menimpa data sekarang. PIN/sidik jari ") +
                t("yang aktif di HP ini tetap dipakai."), 12, MUTED, false));
        AlertDialog dialog = dialogBuilder()
                .setTitle(t("Backup & pulihkan"))
                .setView(box)
                .setNegativeButton(t("Tutup"), null)
                .show();
        exportBtn.setOnClickListener(v -> {
            String pw = password.getText().toString();
            if (pw.length() < 6) { toast(t("Password backup minimal 6 karakter")); return; }
            pendingBackupPassword = pw;
            try {
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.setType("application/octet-stream");
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.putExtra(Intent.EXTRA_TITLE, "celenganku-backup.json");
                pickingFile = true; pickerOpenedAt = System.currentTimeMillis();
                dialog.dismiss();
                startActivityForResult(intent, REQ_EXPORT);
            } catch (Exception e) {
                pickingFile = false;
                toast(t("Penyimpanan file tidak bisa dibuka di HP ini"));
            }
        });
        importBtn.setOnClickListener(v -> {
            String pw = password.getText().toString();
            if (pw.length() < 6) { toast(t("Password backup minimal 6 karakter")); return; }
            pendingBackupPassword = pw;
            try {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.setType("*/*");
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                pickingFile = true; pickerOpenedAt = System.currentTimeMillis();
                dialog.dismiss();
                startActivityForResult(intent, REQ_IMPORT);
            } catch (Exception e) {
                pickingFile = false;
                toast(t("File backup tidak bisa dibuka di HP ini"));
            }
        });
    }

    String makeBackupText(String password) throws Exception {
        JSONObject copy = new JSONObject(data.toString());
        copy.remove("pinHash"); copy.remove("pinSalt");
        copy.remove("pinEnabled"); copy.remove("biometricEnabled");
        copy.remove("pinFails"); copy.remove("pinLockUntil");
        copy.remove("pinLockElapsed"); copy.remove("pinLockWait");
        copy.remove("lockDelayMinutes");
        copy.remove("lockLeftElapsed"); copy.remove("lockBootCount");
        copy.remove("lockScreenOff"); copy.remove("language");
        copy.remove("currency"); copy.remove("currencyManual");
        // Session online + meta sinkron + token tidak pernah ikut backup.
        copy.remove("session"); copy.remove("access_token");
        copy.remove("refresh_token"); copy.remove("syncMeta");
        copy.remove("assistantToken"); copy.remove("token_hash");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, backupKey(password, salt));
        byte[] iv = c.getIV();
        byte[] ct = c.doFinal(copy.toString().getBytes(StandardCharsets.UTF_8));
        JSONObject env = new JSONObject();
        env.put("app", "Celenganku");
        env.put("schemaVersion", 1);
        env.put("kdf", "PBKDF2WithHmacSHA256-60000");
        env.put("salt", Base64.encodeToString(salt, Base64.NO_WRAP));
        env.put("iv", Base64.encodeToString(iv, Base64.NO_WRAP));
        env.put("ct", Base64.encodeToString(ct, Base64.NO_WRAP));
        return env.toString();
    }

    JSONObject readBackupText(String text, String password) throws Exception {
        JSONObject env = new JSONObject(text);
        if (!"Celenganku".equals(env.optString("app")))
            throw new Exception(t("bukan backup Celenganku"));
        byte[] salt = Base64.decode(env.getString("salt"), Base64.NO_WRAP);
        byte[] iv = Base64.decode(env.getString("iv"), Base64.NO_WRAP);
        byte[] ct = Base64.decode(env.getString("ct"), Base64.NO_WRAP);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, backupKey(password, salt),
                new GCMParameterSpec(128, iv));
        JSONObject restored = new JSONObject(
                new String(c.doFinal(ct), StandardCharsets.UTF_8));
        if (restored.optJSONArray("accounts") == null
                || restored.optJSONArray("tx") == null
                || restored.optJSONArray("savings") == null)
            throw new Exception(t("isi backup tidak lengkap"));
        return restored;
    }

    void handleBackupResult(int requestCode, Uri uri) {
        String pw = pendingBackupPassword;
        pendingBackupPassword = null;
        if (pw == null) { toast(t("Password backup hilang, ulangi dari menu Backup")); return; }
        try {
            if (requestCode == REQ_EXPORT) {
                String text = makeBackupText(pw);
                try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                    if (out == null) throw new Exception("stream kosong");
                    out.write(text.getBytes(StandardCharsets.UTF_8));
                }
                toast(t("Backup tersimpan"));
                return;
            }
            StringBuilder sb = new StringBuilder();
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new Exception("stream kosong");
                byte[] buf = new byte[8192];
                int n, total = 0;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > 20 * 1024 * 1024) throw new Exception("file terlalu besar");
                    sb.append(new String(buf, 0, n, StandardCharsets.UTF_8));
                }
            }
            JSONObject restored = readBackupText(sb.toString(), pw);
            int accCount = restored.optJSONArray("accounts").length();
            int txCount = restored.optJSONArray("tx").length();
            int savCount = restored.optJSONArray("savings").length();
            dialogBuilder()
                    .setTitle(t("Pulihkan backup ini?"))
                    .setMessage(t("Isi backup: ") + accCount + t(" akun, ") + txCount +
                            t(" transaksi, ") + savCount + t(" target tabungan.\n\n") +
                            t("Data sekarang ditimpa. PIN/sidik jari di HP ini tetap dipakai.") +
                            (session != null
                                    ? t(" Kalau akun online aktif, data hasil ") +
                                      t("pulihkan ini akan disinkronkan ke akun itu.")
                                    : ""))
                    .setPositiveButton(t("Pulihkan"), (d, w) -> {
                        try {
                            String prev = prefs.getString("data_enc", null);
                            if (prev != null)
                                prefs.edit().putString("data_enc_prev", prev).commit();
                            if (data == null) data = new JSONObject();
                            // pertahankan kunci HP ini
                            for (String k : new String[]{"pinHash", "pinSalt",
                                    "pinEnabled", "biometricEnabled",
                                    "pinFails", "pinLockUntil",
                                    "pinLockElapsed", "pinLockWait",
                                    "lockDelayMinutes"}) {
                                if (data.has(k)) restored.put(k, data.opt(k));
                                else restored.remove(k);
                            }
                            restored.remove("lockLeftElapsed");
                            restored.remove("lockBootCount");
                            restored.remove("lockScreenOff");
                            data = restored;
                            normalizeData();
                            applyPalette();
                            fontScale = (float) Math.max(0.85, Math.min(1.25,
                                    data.optDouble("font", 1.0)));
                            selectedAccount = "Semua akun";
                            txQuery = "";
                            if (!save()) { load(); build(); return; }
                            prefs.edit().remove("data_enc_prev").commit();
                            photoCache.clear();
                            loadError = false;
                            unlocked = true;
                            lockScreenShowing = false;
                            establishLockSession();
                            build();
                            toast(t("Backup dipulihkan"));
                            if (!syncStateLoaded) loadSyncState();
                            requestSync("restore", false);
                        } catch (Exception e) {
                            toast(t("Backup gagal dipulihkan"));
                        }
                    })
                    .setNegativeButton(t("Batal"), null).show();
        } catch (Exception e) {
            toast(requestCode == REQ_EXPORT
                    ? t("Backup gagal disimpan")
                    : t("Backup tidak bisa dibuka (password/file salah?)"));
        }
    }

    String lockDelayLabel(int minutes) {
        switch (minutes) {
            case LockPolicy.UNTIL_SCREEN_OFF:
                return t("Sampai layar dimatikan");
            case 0: return t("Langsung");
            case 1: return t("1 menit");
            case 5: return t("5 menit");
            case 30: return t("30 menit");
            default: return t("Sampai layar dimatikan");
        }
    }

    void dialogSetting() {
        LinearLayout box = dialogBox();
        AlertDialog[] holder = new AlertDialog[1];
        Runnable reopen = () -> {
            save();
            if (holder[0] != null) holder[0].dismiss();
            build();
            dialogSetting();
        };

        // 1) Kunci PIN & sidik jari paling atas, di atas tema.
        Button pinBtn = btn(pinEnabled()
                ? t("Kunci PIN aktif. Ubah di Privasi")
                : t("Buat kunci PIN & sidik jari"), CARD2, TEXT);
        pinBtn.setSingleLine(false);
        pinBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams plp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        pinBtn.setLayoutParams(plp2);
        pinBtn.setOnClickListener(v -> {
            if (holder[0] != null) holder[0].dismiss();
            dialogPrivasi();
        });
        box.addView(pinBtn);

        // Jeda kunci ringkasan; pilihan lengkapnya di Privasi.
        // Teks dua baris, tinggi mengikuti isi, tanpa tanda pisah.
        Button lockBtn = btn(t("Jeda kunci\n")
                + lockDelayLabel(lockDelayMinutes())
                + t("\nUbah di Privasi"), CARD2, TEXT);
        lockBtn.setSingleLine(false);
        lockBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        lockBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
        lockBtn.setLineSpacing(0, 1.15f);
        lockBtn.setContentDescription(t("Jeda kunci, ")
                + lockDelayLabel(lockDelayMinutes())
                + t(". Ubah di Privasi"));
        LinearLayout.LayoutParams lockLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lockLp.setMargins(0, dp(14), 0, 0);
        lockBtn.setLayoutParams(lockLp);
        lockBtn.setOnClickListener(v -> {
            if (holder[0] != null) holder[0].dismiss();
            dialogPrivasi();
        });
        box.addView(lockBtn);
        TextView lockDesc = tv(t("Kapan PIN diminta lagi"), 12, MUTED, false);
        LinearLayout.LayoutParams ldLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ldLp.setMargins(dp(4), dp(4), 0, 0);
        lockDesc.setLayoutParams(ldLp);
        box.addView(lockDesc);

        // 2) Tema, tombolnya dikecilkan sedikit.
        TextView themeLabel = tv(t("Tema"), 14, TEXT, true);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tl.setMargins(0, dp(18), 0, dp(2));
        themeLabel.setLayoutParams(tl);
        box.addView(themeLabel);
        box.addView(tv(t("Warna tampilan aplikasi"), 12, MUTED, false));
        String[] themeKeys = {"sistem", "gelap", "terang"};
        int themeSel = 0;
        for (int i = 0; i < themeKeys.length; i++)
            if (themeKeys[i].equals(themeMode())) themeSel = i;
        box.addView(chipRow(new String[]{t("Sistem"), t("Gelap"), t("Terang")},
                themeSel, idx -> {
                    try { data.put("theme", themeKeys[idx]); } catch (Exception ignored) {}
                    applyPalette();
                    reopen.run();
                }, 42, 12.5f));

        // 3) Ukuran font pakai slider (85%-125%), label persen hidup,
        // diterapkan saat slider dilepas supaya dialog tidak berkedip.
        LinearLayout fontHead = new LinearLayout(this);
        fontHead.setOrientation(LinearLayout.HORIZONTAL);
        fontHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams fhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fhLp.setMargins(0, dp(14), 0, 0);
        fontHead.setLayoutParams(fhLp);
        fontHead.addView(tv(t("Ukuran font"), 14, TEXT, true),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView fontPct = tv(Math.round(fontScale * 100) + "%", 13, MUTED, true);
        fontHead.addView(fontPct);
        box.addView(fontHead);
        box.addView(tv(t("Besar kecil huruf di aplikasi"), 12, MUTED, false));
        SeekBar fontSlider = new SeekBar(this);
        fontSlider.setMax(40);
        fontSlider.setProgress(Math.max(0, Math.min(40,
                Math.round((fontScale - 0.85f) * 100))));
        fontSlider.setContentDescription(t("Slider ukuran font, ")
                + Math.round(fontScale * 100) + t(" persen"));
        fontSlider.setMinimumHeight(dp(48));
        fontSlider.setProgressTintList(ColorStateList.valueOf(BLUE));
        fontSlider.setThumbTintList(ColorStateList.valueOf(PRIMARY));
        LinearLayout.LayoutParams fsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fsLp.setMargins(0, dp(2), 0, 0);
        fontSlider.setLayoutParams(fsLp);
        TextView fontPreview = tv(t("Contoh teks Celenganku"), 14, MUTED, false);
        fontSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                float scale = 0.85f + progress / 100f;
                fontPct.setText(Math.round(scale * 100) + "%");
                sb.setContentDescription(t("Slider ukuran font, ")
                        + Math.round(scale * 100) + t(" persen"));
                if (!fromUser) { // TalkBack/keyboard: terapkan + simpan
                    try { data.put("font", (double) scale); } catch (Exception ignored) {}
                    fontScale = scale;
                    save();
                }
                fontPreview.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP,
                        14 * scale);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {
                float scale = 0.85f + sb.getProgress() / 100f;
                if (Math.abs(scale - fontScale) < 0.001f) return;
                try { data.put("font", (double) scale); } catch (Exception ignored) {}
                fontScale = scale;
                reopen.run();
            }
        });
        box.addView(fontSlider);
        LinearLayout fontEnds = new LinearLayout(this);
        fontEnds.setOrientation(LinearLayout.HORIZONTAL);
        fontEnds.addView(tv(t("Kecil"), 11.5f, FAINT, false),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView big = tv(t("Besar"), 11.5f, FAINT, false);
        big.setGravity(Gravity.END);
        fontEnds.addView(big, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(fontEnds);
        LinearLayout.LayoutParams fpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fpLp.setMargins(0, dp(10), 0, dp(4));
        fontPreview.setLayoutParams(fpLp);
        box.addView(fontPreview);

        holder[0] = dialogBuilder()
                .setTitle(t("Setting"))
                .setView(box)
                .setPositiveButton(t("Tutup"), null)
                .show();
    }

    void dialogPrivasi() {
        LinearLayout box = dialogBox();
        // Sembunyikan saldo cukup dari mata di dashboard.
        AlertDialog[] holder = new AlertDialog[1];
        box.addView(tv(t("\nKunci aplikasi"), 15, TEXT, true));
        box.addView(tv(pinEnabled()
                ? t("PIN aktif. Jeda kunci: ")
                        + lockDelayLabel(lockDelayMinutes()) + ". "
                        + t("Sesudah layar dimatikan, PIN diminta lagi. ") + t("Kalau mau paling ketat, pilih jeda Langsung.")
                : t("PIN belum dibuat. Buat PIN biar orang lain tidak bisa membuka tracker ini."),
                13, MUTED, false));
        Button pinBtn = btn(pinEnabled() ? t("Ubah PIN") : t("Buat PIN"), BLUE, Color.WHITE);
        LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pinLp.setMargins(0, dp(8), 0, 0);
        pinBtn.setLayoutParams(pinLp);
        pinBtn.setOnClickListener(v -> {
            if (holder[0] != null) holder[0].dismiss();
            dialogSetPin();
        });
        box.addView(pinBtn);
        if (pinEnabled()) {
            Button offBtn = btn(t("Matikan PIN"), CARD2, RED);
            LinearLayout.LayoutParams offLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            offLp.setMargins(0, dp(8), 0, 0);
            offBtn.setLayoutParams(offLp);
            offBtn.setOnClickListener(v -> {
                if (holder[0] != null) holder[0].dismiss();
                dialogDisablePin();
            });
            box.addView(offBtn);
        }
        CheckBox bioBox = new CheckBox(this);
        bioBox.setText(t("Buka dengan sidik jari (sekali sentuh, seperti passkey)"));
        bioBox.setTextColor(TEXT);
        bioBox.setChecked(biometricEnabled());
        bioBox.setEnabled(canUseBiometric());
        styleCheck(bioBox);
        bioBox.setOnCheckedChangeListener((b, checked) -> {
            if (checked && !pinEnabled()) {
                toast(t("Buat PIN dulu, sidik jari butuh PIN cadangan"));
                b.setChecked(false);
                return;
            }
            try { data.put("biometricEnabled", checked); } catch (Exception ignored) {}
            save();
        });
        box.addView(bioBox);
        if (!canUseBiometric())
            box.addView(tv(t("Sidik jari belum tersedia di HP ini (belum ada sidik jari ") +
                    t("terdaftar / perangkat tidak mendukung). PIN tetap bisa dipakai."),
                    12, MUTED, false));
        if (pinEnabled()) {
            TextView delayLabel = tv(t("\nJeda kunci"), 15, TEXT, true);
            box.addView(delayLabel);
            box.addView(tv(t("Keluar aplikasi lalu masuk lagi dalam jeda ini ")
                    + t("langsung terbuka tanpa PIN/sidik jari. ")
                    + t("Sesudah layar dimatikan, PIN diminta lagi. ")
                    + t("Default: sampai layar dimatikan."),
                    13, MUTED, false));
            for (int option : LockPolicy.OPTIONS) {
                boolean selected = option == lockDelayMinutes();
                Button optionBtn = btn((selected ? "● " : "○ ")
                        + lockDelayLabel(option),
                        selected ? BLUE : CARD2,
                        selected ? Color.WHITE : TEXT);
                optionBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                optionBtn.setPadding(dp(16), 0, dp(16), 0);
                optionBtn.setContentDescription(lockDelayLabel(option)
                        + (selected ? t(", terpilih") : ""));
                LinearLayout.LayoutParams optionLp =
                        new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
                optionLp.setMargins(0, dp(6), 0, 0);
                optionBtn.setLayoutParams(optionLp);
                final int chosen = option;
                optionBtn.setOnClickListener(v -> {
                    try { data.put("lockDelayMinutes", chosen); }
                    catch (Exception ignored) {}
                    save();
                    if (unlocked) establishLockSession();
                    if (holder[0] != null) holder[0].dismiss();
                    dialogPrivasi();
                });
                box.addView(optionBtn);
            }
            Button lockNow = btn(t("Kunci sekarang"), CARD2, TEXT);
            LinearLayout.LayoutParams lockNowLp =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
            lockNowLp.setMargins(0, dp(10), 0, 0);
            lockNow.setLayoutParams(lockNowLp);
            lockNow.setOnClickListener(v -> {
                if (holder[0] != null) holder[0].dismiss();
                unlocked = false;
                clearLockSession(true);
                buildLock();
            });
            box.addView(lockNow);
        }
        box.addView(tv(t("\nData kamu\n• Data keuangan ini hanya punya kamu, tersimpan lokal ") +
                t("terenkripsi (AES-256, kunci di Android Keystore) di HP ini ") +
                t("dan selalu bisa dipakai offline tanpa login.\n") +
                (!SyncConfig.isConfigured()
                        ? t("• Online belum dikonfigurasi di versi ini, jadi ")
                          + t("belum ada data yang dikirim ke server mana pun.\n")
                        : t("• Kalau kamu login online, hanya akun, transaksi, ")
                          + t("tabungan (tanpa foto), dan kategori kustom yang ")
                          + t("disinkronkan ke backend Supabase bersama ")
                          + t("bawaan aplikasi ini (bukan server milikmu ")
                          + t("sendiri), supaya asisten bisa mencatat ")
                          + t("untukmu. Data tiap akun dipisah dan dijaga ")
                          + t("Row Level Security, jadi akun lain tidak bisa ")
                          + t("membaca datamu. Tanpa login, tidak ada yang ")
                          + t("dikirim.\n"))
                + t("• PIN, sidik jari, foto tabungan, tema/font, dan setting ")
                + t("tidak pernah dikirim ke server. PIN tidak disimpan ")
                + t("sebagai teks biasa, hanya sidik hash-nya di HP ini.\n")
                + t("• Sesi login online disimpan terenkripsi di HP ini, ")
                + t("tidak ikut backup. Token asisten di server hanya ")
                + t("disimpan sebagai sidik hash; token aslinya hanya ")
                + t("tampil sekali saat dibuat.\n")
                + t("• Soal passkey: passkey asli (WebAuthn) untuk login akun ")
                + t("butuh server. Untuk membuka aplikasi ini padanannya ")
                + t("adalah sidik jari sekali sentuh, PIN sebagai cadangan.\n")
                + t("• Nama bank/e-wallet ditulis sebagai teks dengan ikon ")
                + t("generik, bukan logo resmi.\n")
                + t("• Hapus semua data di bawah ini hanya menghapus data di ")
                + t("HP ini, bukan data online akunmu.\n")
                + t("• Hapus akun online tinggal pencet tombol Hapus akun ")
                + t("di menu Login & sinkron online, tanpa minta pengelola. ")
                + t("Kalau mau backend sendiri, build ")
                + t("ulang dari kode sumbernya dan ganti SyncConfig ke ")
                + t("project Supabase kamu (lihat README)."), 13, MUTED, false));
        Button wipe = btn(t("Hapus semua data"), Color.rgb(90, 25, 25), Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(14), 0, 0);
        wipe.setLayoutParams(lp);
        wipe.setOnClickListener(v -> dialogBuilder()
                .setTitle(t("Hapus semua data?"))
                .setMessage(t("Akun, saldo, transaksi, tabungan, email login, sesi online, dan PIN ") +
                        t("dihapus dari HP ini. Tidak bisa dikembalikan. ") +
                        t("Data online di server (kalau ada) tidak ikut terhapus."))
                .setPositiveButton(t("Hapus semua"), (d, w) -> {
                    if (holder[0] != null) holder[0].dismiss();
                    if (!pinEnabled()) { wipeAllData(); return; }
                    LinearLayout pinBox = dialogBox();
                    EditText pinField = pinInput(t("PIN untuk hapus semua data"));
                    pinBox.addView(pinField);
                    AlertDialog pinDialog = dialogBuilder()
                            .setTitle(t("Masukkan PIN"))
                            .setView(pinBox)
                            .setPositiveButton(t("Hapus semua"), null)
                            .setNegativeButton(t("Batal"), null)
                            .show();
                    pinDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setOnClickListener(v2 -> {
                                if (!checkPin(pinField.getText().toString())) {
                                    toast(t("PIN salah, data tidak dihapus"));
                                    return;
                                }
                                pinDialog.dismiss();
                                wipeAllData();
                            });
                })
                .setNegativeButton(t("Batal"), null).show());
        box.addView(wipe);

        holder[0] = dialogBuilder()
                .setTitle(t("Privasi"))
                .setView(box)
                .setPositiveButton(t("Tutup"), null)
                .show();
    }

    EditText pinInput(String hint) {
        EditText e = input(hint, true, false);
        e.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(8)});
        e.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        return e;
    }

    void dialogSetPin() {
        LinearLayout box = dialogBox();
        EditText current = null;
        if (pinEnabled()) {
            current = pinInput(t("PIN sekarang"));
            box.addView(current);
        }
        EditText newPin = pinInput(t("PIN baru (4-8 angka)"));
        box.addView(newPin);
        EditText confirm = pinInput(t("Ulangi PIN baru"));
        box.addView(confirm);
        box.addView(tv(t("PIN dipakai membuka aplikasi. Jangan sampai lupa: ") +
                t("tidak ada server buat memulihkannya, jalan terakhir hapus data."),
                12, MUTED, false));
        final EditText cur = current;
        AlertDialog pinDialog = dialogBuilder()
                .setTitle(pinEnabled() ? t("Ubah PIN") : t("Buat PIN"))
                .setView(box)
                .setPositiveButton(t("Simpan PIN"), null)
                .setNegativeButton(t("Batal"), (d, w) -> dialogPrivasi())
                .show();
        pinDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    if (cur != null && !checkPin(cur.getText().toString())) {
                        toast(t("PIN sekarang salah"));
                        return;
                    }
                    String p1 = newPin.getText().toString();
                    String p2 = confirm.getText().toString();
                    if (p1.length() < 4 || p1.length() > 8) {
                        toast(t("PIN harus 4-8 angka"));
                        return;
                    }
                    if (!p1.equals(p2)) {
                        toast(t("PIN ulangan tidak sama"));
                        return;
                    }
                    setPin(p1);
                    styleWindow();
                    pinDialog.dismiss();
                    toast(t("PIN tersimpan. Aktifkan sidik jari di Privasi biar buka tinggal sentuh."));
                    dialogPrivasi();
                });
    }

    void dialogDisablePin() {
        LinearLayout box = dialogBox();
        EditText current = pinInput(t("PIN sekarang"));
        box.addView(current);
        AlertDialog offDialog = dialogBuilder()
                .setTitle(t("Matikan PIN?"))
                .setView(box)
                .setPositiveButton(t("Matikan"), null)
                .setNegativeButton(t("Batal"), (d, w) -> dialogPrivasi())
                .show();
        markDestructive(offDialog);
        offDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    if (!checkPin(current.getText().toString())) {
                        toast(t("PIN salah"));
                        return;
                    }
                    try {
                        data.put("pinEnabled", false);
                        data.put("biometricEnabled", false);
                        data.remove("pinHash");
                        data.remove("pinSalt");
                        data.put("pinFails", 0);
                        data.put("pinLockUntil", 0); data.put("pinLockElapsed", 0); data.put("pinLockWait", 0);
                    } catch (Exception ignored) {}
                    clearLockSession(false);
                    save();
                    styleWindow();
                    offDialog.dismiss();
                    toast(t("PIN dimatikan"));
                    dialogPrivasi();
                });
    }

    // ---------- sinkron online (Supabase, offline-first) ----------
    // Aturan: data lokal selalu bisa dipakai offline. Yang naik hanya
    // payload whitelist SyncPayload. Session + meta sinkron disimpan
    // terenkripsi terpisah dari data (tidak ikut backup, tidak plaintext).

    void loadSyncState() {
        session = null;
        syncUserId = ""; syncEmail = ""; syncBaseVersion = 0;
        syncDirty = false; syncLastAt = 0;
        conflictPending = false; accountChoicePending = false;
        try {
            String encMeta = prefs.getString("sync_meta_enc", null);
            if (encMeta != null) {
                JSONObject m = new JSONObject(decryptText(encMeta));
                syncUserId = m.optString("user_id", "");
                syncEmail = m.optString("email", "");
                syncBaseVersion = m.optLong("baseVersion", 0);
                syncDirty = m.optBoolean("dirty", false);
                syncLastAt = m.optLong("lastSyncAt", 0);
            }
        } catch (Exception e) {
            // Meta rusak: anggap belum pernah sinkron; logika migrasi/
            // konflik di sinkron pertama melindungi data.
            syncUserId = ""; syncBaseVersion = 0; syncDirty = false;
        }
        try {
            String encSession = prefs.getString("session_enc", null);
            if (encSession != null) {
                JSONObject sess = new JSONObject(decryptText(encSession));
                if (!sess.optString("access_token", "").isEmpty()
                        && !sess.optString("refresh_token", "").isEmpty()
                        && !sess.optString("user_id", "").isEmpty())
                    session = sess;
                else prefs.edit().remove("session_enc").commit();
            }
        } catch (Exception e) {
            session = null;
            try { prefs.edit().remove("session_enc").commit(); }
            catch (Exception ignored) {}
        }
        lastPayloadHash = SyncPayload.hash(SyncPayload.build(data));
        syncStateLoaded = true;
        syncStatus = defaultSyncStatus();
    }

    void persistSyncMeta() {
        if (prefs == null) return;
        try {
            JSONObject m = new JSONObject()
                    .put("user_id", syncUserId)
                    .put("email", syncEmail)
                    .put("baseVersion", syncBaseVersion)
                    .put("dirty", syncDirty)
                    .put("lastSyncAt", syncLastAt);
            prefs.edit().putString("sync_meta_enc", encryptText(m.toString()))
                    .commit();
        } catch (Exception ignored) {}
    }

    void persistSession() {
        if (prefs == null) return;
        try {
            if (session == null)
                prefs.edit().remove("session_enc").commit();
            else
                prefs.edit().putString("session_enc",
                        encryptText(session.toString())).commit();
        } catch (Exception ignored) {}
    }

    /** Dipanggil tiap save() berhasil: tandai dirty hanya bila data
     *  finansial (payload whitelist) benar-benar berubah. Ubah tema,
     *  font, PIN, sembunyikan saldo tidak memicu sinkron. */
    void onDataSaved() {
        if (!syncStateLoaded || data == null) return;
        String h = SyncPayload.hash(SyncPayload.build(data));
        if (suppressDirtyMark) { lastPayloadHash = h; return; }
        if (!h.equals(lastPayloadHash)) {
            lastPayloadHash = h;
            if (!syncDirty) {
                syncDirty = true;
                persistSyncMeta();
            }
            updateSyncChrome();
            scheduleSyncDebounced();
        }
    }

    void scheduleSyncDebounced() {
        if (!SyncConfig.isConfigured() || session == null) return;
        if (syncDebounceRunnable != null)
            syncHandler.removeCallbacks(syncDebounceRunnable);
        syncDebounceRunnable = () -> requestSync("perubahan", false);
        syncHandler.postDelayed(syncDebounceRunnable, 2500);
    }

    String lastSyncText() {
        if (syncLastAt <= 0) return t("belum pernah sinkron");
        return t("terakhir sinkron ") + new SimpleDateFormat(
                "d MMM yyyy HH:mm", uiLocale())
                .format(new Date(syncLastAt));
    }

    String defaultSyncStatus() {
        if (!SyncConfig.isConfigured())
            return t("Online belum dikonfigurasi di versi ini. ")
                    + t("Aplikasi berjalan lokal penuh; data hanya di HP ini.");
        if (session == null)
            return syncDirty && !syncUserId.isEmpty()
                    ? t("Belum login. Ada perubahan di HP yang belum terkirim; ")
                      + t("masuk lagi untuk mengirimnya.")
                    : t("Belum login online. Data tersimpan lokal di HP ini ")
                      + t("dan tetap bisa dipakai offline.");
        if (conflictPending)
            return t("Ada konflik data HP vs online. Tap Sinkron sekarang ")
                    + t("untuk memilih data yang dipakai.");
        if (accountChoicePending)
            return t("Akun berganti. Tap Sinkron sekarang untuk memilih ")
                    + t("data HP atau data online akun baru.");
        if (syncDirty)
            return t("Ada perubahan belum terkirim (") + lastSyncText() + ").";
        return t("Tersinkron (") + lastSyncText() + ").";
    }

    String syncStatusShort() {
        if (!SyncConfig.isConfigured()) return t("Tracker uang lokal");
        if (syncRunning) return t("Menyinkronkan…");
        if (conflictPending) return t("Online · konflik, perlu dipilih");
        if (accountChoicePending) return t("Online · akun berganti, perlu dipilih");
        if (session == null)
            return syncDirty && !syncUserId.isEmpty()
                    ? t("Offline · perubahan belum terkirim")
                    : t("Tracker uang lokal");
        if (syncDirty) return t("Online · belum terkirim");
        return t("Online · tersinkron");
    }

    void setSyncStatus(String text) {
        syncStatus = text;
        updateSyncChrome();
    }

    /** Perbarui teks status yang sedang tampil tanpa render ulang
     *  (render ulang akan menggeser posisi scroll pengguna). */
    void updateSyncChrome() {
        Runnable r = () -> {
            if (headerSubtitleView != null)
                headerSubtitleView.setText(syncStatusShort());
            if (accountStatusView != null)
                accountStatusView.setText(syncStatus);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) r.run();
        else runOnUiThread(r);
    }

    /** Antrekan aksi sinkron yang diminta saat sinkron berjalan. */
    void queuePendingSync(String action, boolean manual) {
        // Aksi pilihan eksplisit (force/download) mengalahkan sinkron biasa.
        if (pendingSyncAction == null
                || "sync".equals(pendingSyncAction)
                || !"sync".equals(action))
            pendingSyncAction = action;
        pendingSyncManual = pendingSyncManual || manual;
        syncAgain = true;
    }

    /** Jalankan aksi antrean sesudah sinkron berjalan selesai. */
    void drainPendingSync() {
        syncRunning = false;
        updateSyncChrome();
        if (pendingSyncAction == null) { syncAgain = false; return; }
        String action = pendingSyncAction;
        boolean manual = pendingSyncManual;
        pendingSyncAction = null;
        pendingSyncManual = false;
        syncAgain = false;
        if (session == null) return;
        switch (action) {
            case "forceUpload": forceUploadLatest(); break;
            case "download": downloadLatest(); break;
            case "downloadNew": downloadLatestForNewAccount(); break;
            default: requestSync("lagi", manual); break;
        }
    }

    /** Dialog form/edit terbuka (selain akun & token-sekali-tampil). */
    boolean hasFormDialogOpen() {
        for (AlertDialog d : openDialogs) {
            Object tag = null;
            try {
                if (d.getWindow() != null)
                    tag = d.getWindow().getDecorView().getTag();
            } catch (Exception ignored) {}
            if (!"account".equals(tag) && !"token-once".equals(tag))
                return true;
        }
        return false;
    }

    /** Terapkan data online yang menunggu begitu form ditutup. */
    void maybeApplyPendingDownload() {
        if (pendingDownloadData == null || hasFormDialogOpen()
                || !unlocked || lockScreenShowing
                || isFinishing() || isDestroyed()) return;
        JSONObject dataToApply = pendingDownloadData;
        long version = pendingDownloadVersion;
        String localHashAtWait = pendingDownloadLocalHash;
        pendingDownloadData = null;
        pendingDownloadVersion = 0;
        pendingDownloadLocalHash = null;
        String localHashNow = data == null ? null
                : SyncPayload.hash(SyncPayload.build(data));
        if (localHashAtWait != null && !localHashAtWait.equals(localHashNow)) {
            // Data HP berubah selagi data online menunggu (mis. form
            // baru disimpan): jangan timpa. Sinkron ulang akan
            // memunculkan pilihan konflik secara eksplisit.
            syncDirty = true;
            persistSyncMeta();
            setSyncStatus(t("Ada perubahan di HP dan data online baru. Sinkron untuk memilih data yang dipakai."));
            announce(t("Perubahan HP dan data online sama-sama baru"));
            requestSync("pending-download-local-changed", true);
            return;
        }
        applyDownloaded(dataToApply, version);
    }

    void requestSync(String reason, boolean manual) {
        if (introActive) { introDeferredSync = true; return; }
        if (deletingAccount) return;
        if (data == null || loadError || !unlocked || lockScreenShowing) return;
        if (!SyncConfig.isConfigured() || session == null) {
            setSyncStatus(defaultSyncStatus());
            return;
        }
        if ((conflictPending || accountChoicePending) && !manual) return;
        long now = System.currentTimeMillis();
        if (!manual && "resume".equals(reason) && !syncDirty
                && now - lastAutoSyncAt < 20000) return;
        if (syncRunning) { queuePendingSync("sync", manual); return; }
        lastAutoSyncAt = now;
        syncRunning = true;
        setSyncStatus(t("Menyinkronkan…"));
        // Snapshot payload di thread UI: data tidak disentuh thread lain.
        final JSONObject snapshot = SyncPayload.build(data);
        final String snapshotHash = SyncPayload.hash(snapshot);
        syncExecutor.execute(() -> {
            try {
                doSync(snapshot, snapshotHash, manual);
            } catch (AuthExpired e) {
                runOnUiThread(() -> setSyncStatus(
                        t("Sesi login berakhir. Masuk lagi untuk sinkron; ")
                        + t("data di HP tetap aman.")));
            } catch (java.io.IOException e) {
                runOnUiThread(() -> setSyncStatus(
                        t("Tidak ada koneksi. Perubahan tersimpan di HP ")
                        + t("dan akan dikirim saat online lagi.")));
            } catch (Exception e) {
                runOnUiThread(() -> setSyncStatus(
                        t("Sinkron gagal. Data di HP tetap aman; coba lagi nanti.")));
            } finally {
                runOnUiThread(this::drainPendingSync);
            }
        });
    }

    static final class AuthExpired extends Exception {}

    /** Pastikan access token segar; refresh otomatis bila hampir habis. */
    void ensureFreshToken() throws Exception {
        if (session == null) throw new AuthExpired();
        long expiresAt = session.optLong("expires_at", 0);
        if (expiresAt - System.currentTimeMillis() / 1000 > 60) return;
        refreshSession();
    }

    void refreshSession() throws Exception {
        if (session == null) throw new AuthExpired();
        JSONObject body = new JSONObject().put("refresh_token",
                session.optString("refresh_token", ""));
        SupabaseClient.Result r = SupabaseClient.request("POST",
                "/auth/v1/token?grant_type=refresh_token", null, body, null);
        if (r.ok() && r.json() != null
                && !r.json().optString("access_token", "").isEmpty()) {
            adoptSession(r.json(), session.optString("email", ""));
            return;
        }
        if (r.status == 400 || r.status == 401) {
            // Refresh ditolak: minta login lagi, data lokal tidak dihapus.
            session = null;
            persistSession();
            throw new AuthExpired();
        }
        throw new java.io.IOException(SupabaseClient.friendlyError(r));
    }

    /** Bila respons Auth tidak memuat user.id, ambil dari /auth/v1/user
     *  (dipanggil di thread latar). */
    void ensureAuthUser(JSONObject auth) {
        try {
            JSONObject user = auth.optJSONObject("user");
            if (user != null && !user.optString("id", "").isEmpty()) return;
            SupabaseClient.Result r = SupabaseClient.request("GET",
                    "/auth/v1/user", auth.optString("access_token", ""),
                    null, null);
            if (r.ok() && r.json() != null
                    && !r.json().optString("id", "").isEmpty())
                auth.put("user", r.json());
        } catch (Exception ignored) {}
    }

    /** Simpan session dari respons Auth (login/daftar/refresh). */
    void adoptSession(JSONObject auth, String fallbackEmail) throws Exception {
        JSONObject user = auth.optJSONObject("user");
        String userId = user == null ? "" : user.optString("id", "");
        String em = user == null ? "" : user.optString("email", "");
        if (userId.isEmpty() && session != null)
            userId = session.optString("user_id", "");
        if (em.isEmpty()) em = fallbackEmail == null ? "" : fallbackEmail;
        long expiresAt = auth.optLong("expires_at", 0);
        if (expiresAt <= 0)
            expiresAt = System.currentTimeMillis() / 1000
                    + Math.max(60, auth.optLong("expires_in", 3600));
        // Respons refresh yang tidak memuat refresh_token baru tidak
        // boleh menghapus yang lama (session akan terbuang saat load).
        String refreshToken = auth.optString("refresh_token", "");
        if (refreshToken.isEmpty() && session != null)
            refreshToken = session.optString("refresh_token", "");
        session = new JSONObject()
                .put("access_token", auth.optString("access_token", ""))
                .put("refresh_token", refreshToken)
                .put("expires_at", expiresAt)
                .put("user_id", userId)
                .put("email", em);
        persistSession();
    }

    /** Request terautentikasi dengan satu kali refresh+ulang saat 401. */
    SupabaseClient.Result authedRequest(String method, String path,
                                        JSONObject body, String prefer)
            throws Exception {
        ensureFreshToken();
        SupabaseClient.Result r = SupabaseClient.request(method, path,
                session.optString("access_token", ""), body, prefer);
        if (r.status == 401) {
            refreshSession();
            r = SupabaseClient.request(method, path,
                    session.optString("access_token", ""), body, prefer);
            if (r.status == 401) {
                session = null;
                persistSession();
                throw new AuthExpired();
            }
        }
        return r;
    }

    String statePath() throws Exception {
        return "/rest/v1/celenganku_state?select=data,version,updated_at&user_id=eq." + java.net.URLEncoder.encode(
                        session.optString("user_id", ""), "UTF-8");
    }

    /** Baris state server milik akun ini, atau null bila belum ada. */
    JSONObject fetchServerRow() throws Exception {
        SupabaseClient.Result r = authedRequest("GET", statePath(), null, null);
        if (!r.ok()) throw new java.io.IOException(
                SupabaseClient.friendlyError(r));
        JSONArray arr = r.array();
        if (arr == null || arr.length() == 0) return null;
        return arr.optJSONObject(0);
    }

    void doSync(JSONObject snapshot, String snapshotHash, boolean manual)
            throws Exception {
        for (int attempt = 0; attempt < 3; attempt++) {
            JSONObject row = fetchServerRow();
            String sessionUser = session.optString("user_id", "");
            boolean accountMismatch = !syncUserId.isEmpty()
                    && !syncUserId.equals(sessionUser);

            if (accountMismatch) {
                // Ganti akun: jangan upload/download sebelum pilihan eksplisit.
                final JSONObject serverRow = row;
                runOnUiThread(() -> showAccountChoiceDialog(serverRow, snapshot));
                return;
            }
            if (row == null) {
                // Server kosong: upload data HP (termasuk migrasi pertama).
                if (uploadInsert(snapshot, snapshotHash)) return;
                continue; // 409: baris baru muncul, baca ulang & putuskan lagi
            }
            long serverVersion = row.optLong("version", 0);
            JSONObject serverData = row.optJSONObject("data");
            JSONObject serverPayload = serverData == null ? null
                    : SyncPayload.build(serverData);
            if (serverPayload == null
                    || SyncPayload.sanitizeDownloaded(serverData, null) == null) {
                runOnUiThread(() -> setSyncStatus(
                        t("Data online tidak terbaca/rusak, jadi tidak diterapkan. ")
                        + t("Data di HP tidak berubah.")));
                return;
            }
            boolean payloadEqual = SyncPayload.hash(serverPayload)
                    .equals(snapshotHash);

            if (payloadEqual) {
                adoptSynced(serverVersion, snapshotHash);
                return;
            }
            if (syncBaseVersion == 0) {
                // Belum pernah sinkron di HP ini untuk akun ini.
                if (SyncPayload.isDefaultEmpty(snapshot)) {
                    applyDownloaded(serverData, serverVersion);
                    return;
                }
                if (SyncPayload.isDefaultEmpty(serverPayload)) {
                    if (uploadConditional(snapshot, snapshotHash,
                            serverVersion)) return;
                    continue;
                }
                final JSONObject r2 = row;
                runOnUiThread(() -> showConflictDialog(r2, snapshot,
                        t("Data di HP dan data online sama-sama sudah ada, ")
                        + t("dan HP ini belum pernah sinkron dengan akun ini.")));
                return;
            }
            if (serverVersion == syncBaseVersion) {
                // Server tidak berubah sejak sinkron terakhir: kirim HP.
                if (uploadConditional(snapshot, snapshotHash,
                        serverVersion)) return;
                continue; // berubah di tengah jalan: baca ulang
            }
            if (serverVersion > syncBaseVersion && !syncDirty) {
                applyDownloaded(serverData, serverVersion);
                return;
            }
            // Server lebih baru + HP punya perubahan, atau versi mundur:
            // konflik, pengguna yang memilih. Tidak ada timpa diam-diam.
            final JSONObject r3 = row;
            runOnUiThread(() -> showConflictDialog(r3, snapshot,
                    serverVersion > syncBaseVersion
                            ? t("Data online berubah (mis. lewat asisten WhatsApp) ")
                              + t("dan HP ini juga punya perubahan belum terkirim.")
                            : t("Versi data online lebih lama dari yang terakhir ")
                              + t("dikenal HP ini.")));
            return;
        }
        runOnUiThread(() -> setSyncStatus(
                t("Data online berubah terus saat sinkron. Coba Sinkron sekarang lagi.")));
    }

    boolean uploadInsert(JSONObject snapshot, String snapshotHash)
            throws Exception {
        JSONObject body = new JSONObject()
                .put("user_id", session.optString("user_id", ""))
                .put("data", snapshot)
                .put("version", 1)
                .put("updated_at", SupabaseClient.isoNowUtc());
        SupabaseClient.Result r = authedRequest("POST",
                "/rest/v1/celenganku_state", body, "return=representation");
        if (r.status == 409) return false;
        if (!r.ok()) throw new java.io.IOException(
                SupabaseClient.friendlyError(r));
        adoptSynced(1, snapshotHash);
        return true;
    }

    /** Upload hanya bila versi server masih expectedVersion. */
    boolean uploadConditional(JSONObject snapshot, String snapshotHash,
                              long expectedVersion) throws Exception {
        String path = "/rest/v1/celenganku_state?user_id=eq."
                + java.net.URLEncoder.encode(
                        session.optString("user_id", ""), "UTF-8")
                + "&version=eq." + expectedVersion;
        JSONObject body = new JSONObject()
                .put("data", snapshot)
                .put("version", expectedVersion + 1)
                .put("updated_at", SupabaseClient.isoNowUtc());
        SupabaseClient.Result r = authedRequest("PATCH", path, body,
                "return=representation");
        if (!r.ok()) throw new java.io.IOException(
                SupabaseClient.friendlyError(r));
        JSONArray arr = r.array();
        if (arr == null || arr.length() == 0) return false; // versi sudah berubah
        adoptSynced(expectedVersion + 1, snapshotHash);
        return true;
    }

    /** Tandai tersinkron di thread UI; edit selama sinkron tetap dirty. */
    void adoptSynced(long newBaseVersion, String uploadedHash) {
        final String uid = session == null ? syncUserId
                : session.optString("user_id", syncUserId);
        final String em = session == null ? syncEmail
                : session.optString("email", syncEmail);
        runOnUiThread(() -> {
            syncUserId = uid;
            syncEmail = em;
            syncBaseVersion = newBaseVersion;
            syncLastAt = System.currentTimeMillis();
            String nowHash = SyncPayload.hash(SyncPayload.build(data));
            lastPayloadHash = nowHash;
            syncDirty = !nowHash.equals(uploadedHash);
            conflictPending = false;
            accountChoicePending = false;
            persistSyncMeta();
            setSyncStatus(syncDirty
                    ? t("Ada perubahan baru belum terkirim.")
                    : t("Tersinkron (") + lastSyncText() + ").");
            if (syncDirty) scheduleSyncDebounced();
        });
    }

    /** Terapkan data online ke HP, pertahankan PIN/setting/foto lokal. */
    void applyDownloaded(JSONObject serverData, long serverVersion) {
        final String uid = session == null ? syncUserId
                : session.optString("user_id", syncUserId);
        final String em = session == null ? syncEmail
                : session.optString("email", syncEmail);
        runOnUiThread(() -> {
            if (hasFormDialogOpen()) {
                // Form yang sedang diisi tidak ditutup diam-diam:
                // data online menunggu sampai form disimpan/ditutup.
                pendingDownloadData = serverData;
                pendingDownloadVersion = serverVersion;
                pendingDownloadLocalHash = data == null ? null
                        : SyncPayload.hash(SyncPayload.build(data));
                setSyncStatus(t("Data online menunggu: selesaikan form yang terbuka, lalu data online diterapkan."));
                announce(t("Data online menunggu form ditutup"));
                return;
            }
            JSONObject clean = SyncPayload.sanitizeDownloaded(
                    serverData, SyncPayload.localPhotos(data));
            if (clean == null) {
                setSyncStatus(t("Data online tidak terbaca/rusak, jadi tidak ")
                        + t("diterapkan. Data di HP tidak berubah."));
                return;
            }
            String snapshot = snapshotData();
            boolean saved = false;
            try {
                suppressDirtyMark = true;
                data.put("accounts", clean.optJSONArray("accounts"));
                data.put("tx", clean.optJSONArray("tx"));
                data.put("savings", clean.optJSONArray("savings"));
                JSONArray cleanCats = clean.optJSONArray("categories");
                data.put("customCategories",
                        cleanCats == null ? new JSONArray() : cleanCats);
                JSONArray cleanDelCats =
                        clean.optJSONArray("deletedCategories");
                data.put("deletedCategories",
                        cleanDelCats == null ? new JSONArray() : cleanDelCats);
                if (email().isEmpty() && session != null)
                    data.put("email", session.optString("email", ""));
                normalizeData();
                saved = save();
            } catch (Exception ignored) {
            } finally {
                suppressDirtyMark = false;
            }
            if (!saved) {
                // Gagal simpan: jangan tandai tersinkron, kembalikan
                // data HP dan tandai belum terkirim.
                restoreData(snapshot);
                syncDirty = true;
                lastPayloadHash = SyncPayload.hash(SyncPayload.build(data));
                persistSyncMeta();
                setSyncStatus(t("Data online gagal disimpan di HP ini. Data HP tidak berubah; coba Sinkron sekarang lagi."));
                announce(t("Data online gagal disimpan"));
                return;
            }
            selectedAccount = "Semua akun";
            syncUserId = uid;
            syncEmail = em;
            syncBaseVersion = serverVersion;
            syncLastAt = System.currentTimeMillis();
            String nowHash = SyncPayload.hash(SyncPayload.build(data));
            lastPayloadHash = nowHash;
            // Bila normalisasi mengubah isi (mis. akun bawaan ditambah),
            // tandai dirty supaya versi rapi itu terkirim balik.
            syncDirty = !nowHash.equals(
                    SyncPayload.hash(SyncPayload.build(serverData)));
            conflictPending = false;
            accountChoicePending = false;
            persistSyncMeta();
            photoCache.clear();
            // Dialog form sudah ditangani dengan penundaan di atas;
            // di sini tidak ada form yang ditutup diam-diam.
            if (!isFinishing() && !isDestroyed()) render();
            setSyncStatus(syncDirty
                    ? t("Data online diterapkan; ada penyesuaian lokal belum terkirim.")
                    : t("Tersinkron (") + lastSyncText() + ").");
            announce(t("Data online diterapkan"));
            if (syncDirty) scheduleSyncDebounced();
        });
    }

    String conflictSummaryText(JSONObject row, JSONObject snapshot) {
        JSONObject serverData = row == null ? null : row.optJSONObject("data");
        JSONObject serverPayload = serverData == null ? null
                : SyncPayload.build(serverData);
        return t("Di HP ini: ") + SyncPayload.summary(snapshot) + t(".\nOnline: ") + (serverPayload == null ? t("tidak ada data")
                        : SyncPayload.summary(serverPayload))
                + (row == null ? "" : t(", diubah ")
                        + SupabaseClient.prettyServerTime(
                                row.optString("updated_at", "")))
                + t(".\n\nFoto tabungan, PIN, sidik jari, dan setting ")
                + t("di HP ini tidak ikut berubah apa pun pilihanmu.");
    }

    void showConflictDialog(JSONObject row, JSONObject snapshot, String why) {
        if (isFinishing() || isDestroyed() || !unlocked) {
            conflictPending = true;
            setSyncStatus(defaultSyncStatus());
            return;
        }
        conflictPending = true;
        setSyncStatus(t("Ada konflik data HP vs online. Pilih data yang dipakai."));
        dialogBuilder()
                .setTitle(t("Pilih data yang dipakai"))
                .setMessage(why + "\n\n" + conflictSummaryText(row, snapshot)
                        + t("\n\nPilihan yang tidak diambil akan ditimpa."))
                .setCancelable(false)
                .setPositiveButton(t("Pakai data HP"), (d, w) -> {
                    conflictPending = false;
                    forceUploadLatest();
                })
                .setNegativeButton(t("Pakai data online"), (d, w) -> {
                    conflictPending = false;
                    downloadLatest();
                })
                .setNeutralButton(t("Batal"), (d, w) -> {
                    // Tetap dirty + pending: sinkron otomatis berhenti
                    // sampai pengguna memilih lewat Sinkron sekarang.
                    setSyncStatus(defaultSyncStatus());
                })
                .show();
    }

    void showAccountChoiceDialog(JSONObject row, JSONObject snapshot) {
        if (isFinishing() || isDestroyed() || !unlocked) {
            accountChoicePending = true;
            setSyncStatus(defaultSyncStatus());
            return;
        }
        accountChoicePending = true;
        String newEmail = session == null ? "" : session.optString("email", "");
        setSyncStatus(t("Akun berganti. Pilih data HP atau data online akun baru."));
        dialogBuilder()
                .setTitle(t("Akun online berganti"))
                .setMessage(t("Data di HP ini terakhir sinkron dengan ")
                        + (syncEmail.isEmpty() ? t("akun lain") : syncEmail)
                        + t(", sekarang kamu masuk sebagai ") + newEmail + ".\n\n"
                        + conflictSummaryText(row, snapshot)
                        + t("\n\nSupaya data akun lama tidak terkirim ke akun ")
                        + t("baru tanpa sengaja, pilih dulu:"))
                .setCancelable(false)
                .setPositiveButton(t("Pakai data online"), (d, w) -> {
                    accountChoicePending = false;
                    downloadLatestForNewAccount();
                })
                .setNegativeButton(t("Upload data HP"), (d, w) -> {
                    accountChoicePending = false;
                    forceUploadLatest();
                })
                .setNeutralButton(t("Batal & keluar"), (d, w) -> {
                    accountChoicePending = false;
                    logoutOnline(false);
                })
                .show();
    }

    /** Pilihan "pakai HP": baca versi terbaru lalu timpa bersyarat. */
    void forceUploadLatest() {
        if (deletingAccount) return;
        if (session == null) return;
        if (syncRunning) { queuePendingSync("forceUpload", true); return; }
        syncRunning = true;
        setSyncStatus(t("Mengirim data HP…"));
        final JSONObject snapshot = SyncPayload.build(data);
        final String snapshotHash = SyncPayload.hash(snapshot);
        syncExecutor.execute(() -> {
            try {
                for (int i = 0; i < 3; i++) {
                    JSONObject row = fetchServerRow();
                    boolean done = row == null
                            ? uploadInsert(snapshot, snapshotHash)
                            : uploadConditional(snapshot, snapshotHash,
                                    row.optLong("version", 0));
                    if (done) return;
                }
                runOnUiThread(() -> setSyncStatus(
                        t("Data online berubah terus. Coba Sinkron sekarang lagi.")));
            } catch (AuthExpired e) {
                runOnUiThread(() -> setSyncStatus(
                        t("Sesi login berakhir. Masuk lagi; data di HP tetap aman.")));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    markChoicePendingAgain();
                    setSyncStatus(t("Tidak ada koneksi. Pilihanmu belum ")
                            + t("terkirim; coba Sinkron sekarang saat online."));
                });
            } finally {
                runOnUiThread(this::drainPendingSync);
            }
        });
    }

    /** Pilihan "pakai online": baca ulang terbaru lalu terapkan. */
    void downloadLatest() {
        if (deletingAccount) return;
        if (session == null) return;
        if (syncRunning) { queuePendingSync("download", true); return; }
        syncRunning = true;
        setSyncStatus(t("Mengambil data online…"));
        syncExecutor.execute(() -> {
            try {
                JSONObject row = fetchServerRow();
                if (row == null) {
                    runOnUiThread(() -> setSyncStatus(
                            t("Data online ternyata kosong. Data di HP tidak berubah.")));
                } else {
                    applyDownloaded(row.optJSONObject("data"),
                            row.optLong("version", 0));
                }
            } catch (AuthExpired e) {
                runOnUiThread(() -> setSyncStatus(
                        t("Sesi login berakhir. Masuk lagi; data di HP tetap aman.")));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    markChoicePendingAgain();
                    setSyncStatus(t("Tidak ada koneksi. Data di HP tidak berubah; ")
                            + t("coba Sinkron sekarang saat online."));
                });
            } finally {
                runOnUiThread(this::drainPendingSync);
            }
        });
    }

    /** Ganti akun + pakai online: server kosong = mulai bersih akun baru. */
    void downloadLatestForNewAccount() {
        if (deletingAccount) return;
        if (session == null) return;
        if (syncRunning) { queuePendingSync("downloadNew", true); return; }
        syncRunning = true;
        setSyncStatus(t("Mengambil data online akun baru…"));
        syncExecutor.execute(() -> {
            try {
                JSONObject row = fetchServerRow();
                if (row != null) {
                    applyDownloaded(row.optJSONObject("data"),
                            row.optLong("version", 0));
                } else {
                    runOnUiThread(() -> {
                        String snapshot = snapshotData();
                        boolean saved = false;
                        try {
                            suppressDirtyMark = true;
                            JSONArray acc = new JSONArray();
                            for (String n : DEFAULT_ACCOUNTS)
                                acc.put(new JSONObject().put("name", n)
                                        .put("opening", 0));
                            data.put("accounts", acc);
                            data.put("tx", new JSONArray());
                            data.put("savings", new JSONArray());
                            data.put("customCategories", new JSONArray());
                            data.put("deletedCategories", new JSONArray());
                            if (session != null)
                                data.put("email",
                                        session.optString("email", ""));
                            normalizeData();
                            saved = save();
                        } catch (Exception ignored) {
                        } finally {
                            suppressDirtyMark = false;
                        }
                        if (!saved) {
                            restoreData(snapshot);
                            accountChoicePending = true;
                            setSyncStatus(t("Mulai bersih gagal disimpan di HP ini. Data HP tidak berubah; coba Sinkron sekarang lagi."));
                            return;
                        }
                        selectedAccount = "Semua akun";
                        syncUserId = session == null ? ""
                                : session.optString("user_id", "");
                        syncEmail = session == null ? ""
                                : session.optString("email", "");
                        syncBaseVersion = 0;
                        syncDirty = true;
                        lastPayloadHash = SyncPayload.hash(
                                SyncPayload.build(data));
                        persistSyncMeta();
                        photoCache.clear();
                        render();
                        setSyncStatus(t("Mulai bersih untuk akun baru; ")
                                + t("mengirim data awal…"));
                        requestSync("manual", true);
                    });
                }
            } catch (AuthExpired e) {
                runOnUiThread(() -> setSyncStatus(
                        t("Sesi login berakhir. Masuk lagi; data di HP tetap aman.")));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    accountChoicePending = true;
                    setSyncStatus(t("Tidak ada koneksi. Data di HP tidak berubah."));
                });
            } finally {
                runOnUiThread(this::drainPendingSync);
            }
        });
    }

    /** Setelah pilihan gagal terkirim, blokir sinkron otomatis lagi
     *  dengan jenis pending yang benar. */
    void markChoicePendingAgain() {
        String sessionUser = session == null ? ""
                : session.optString("user_id", "");
        if (!syncUserId.isEmpty() && !syncUserId.equals(sessionUser))
            accountChoicePending = true;
        else
            conflictPending = true;
    }

    void logoutOnline(boolean reopenDialog) {
        final String access = session == null ? ""
                : session.optString("access_token", "");
        session = null;
        persistSession();
        conflictPending = false;
        accountChoicePending = false;
        setSyncStatus(defaultSyncStatus());
        if (!SyncConfig.isConfigured() || access.isEmpty()) {
            toast(t("Sudah keluar. Data di HP tetap ada"));
            if (reopenDialog) dialogAkunOnline();
            return;
        }
        toast(t("Keluar… sesi di HP dihapus, data tetap ada"));
        if (reopenDialog) dialogAkunOnline();
        syncExecutor.execute(() -> {
            boolean serverOk = false;
            try {
                SupabaseClient.Result r = SupabaseClient.request(
                        "POST", "/auth/v1/logout",
                        access, new JSONObject(), null);
                serverOk = r.ok();
            } catch (Exception ignored) {}
            final boolean ok = serverOk;
            runOnUiThread(() -> Toast.makeText(this, ok
                    ? t("Sudah keluar dari server. Data di HP tetap ada")
                    : t("Sesi di HP sudah dihapus, tapi server mungkin ")
                      + t("belum mencabut sesi (tidak ada koneksi/gagal). ")
                      + t("Data di HP tetap ada"),
                    Toast.LENGTH_LONG).show());
        });
    }


    /**
     * Hapus akun tinggal pencet (tanpa minta pengelola): peringatan
     * permanen -> password sekali untuk memastikan pemiliknya ->
     * RPC delete_my_account() tanpa parameter. Server hanya bisa
     * menghapus akun pemanggil sendiri (auth.uid()); akun + data
     * online + token asisten terhapus cascade. Data di HP tetap.
     */
    void dialogHapusAkun() {
        if (session == null || deletingAccount) return;
        if (syncRunning) {
            toast(t("Sinkron sedang berjalan. Tunggu selesai, lalu coba lagi."));
            return;
        }
        LinearLayout box = dialogBox();
        box.addView(tv(t("Akun online dan semua data online kamu ")
                + t("(akun, transaksi, tabungan, kategori, token asisten) ")
                + t("dihapus permanen dari server. Tidak bisa dikembalikan. ")
                + t("Data di HP ini tetap ada dan tetap bisa dipakai offline."),
                13.5f, MUTED, false));
        box.addView(fieldLabel(t("Email akun online")));
        box.addView(tv(session.optString("email", ""), 15, TEXT, true));
        box.addView(fieldLabel(t("Password akun online")));
        EditText pw = input(t("Masukkan password kamu"), false, false);
        pw.setSingleLine(true);
        pw.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(128)});
        pw.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        pw.setContentDescription(t("Password akun online"));
        pw.setAutofillHints(View.AUTOFILL_HINT_PASSWORD);
        pw.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_YES);
        pw.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        box.addView(pw);
        TextView error = tv("", 13, RED, false);
        error.setAccessibilityLiveRegion(
                View.ACCESSIBILITY_LIVE_REGION_POLITE);
        box.addView(error);
        AlertDialog dialog = dialogBuilder()
                .setTitle(t("Hapus akun?"))
                .setView(box)
                .setPositiveButton(t("Hapus permanen"), null)
                .setNegativeButton(t("Batal"), null)
                .show();
        markDestructive(dialog);
        tagSecureDialog(dialog, "account");
        pw.setOnEditorActionListener((v, actionId, event) -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            return true;
        });
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String password = pw.getText().toString();
                    if (password.isEmpty()) {
                        error.setText(t("Isi password dulu ya."));
                        pw.requestFocus();
                        return;
                    }
                    error.setText(t("Menghapus akun…"));
                    dialog.setCancelable(false);
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setText(t("Menghapus akun…"));
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setEnabled(false);
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                            .setEnabled(false);
                    pw.setEnabled(false);
                    deleteOnlineAccount(password, dialog, error, pw);
                });
    }

    void deleteOnlineAccount(String password, AlertDialog dialog,
                             TextView error, EditText pw) {
        if (session == null || deletingAccount) return;
        deletingAccount = true;
        final String email = session.optString("email", "");
        final String expectedUser = session.optString("user_id", "");
        toast(t("Menghapus akun…"));
        syncExecutor.execute(() -> {
            String failure = null;
            boolean rpcStarted = false;
            try {
                // Pastikan password benar dan akunnya akun yang sama.
                JSONObject body = new JSONObject()
                        .put("email", email).put("password", password);
                SupabaseClient.Result auth = SupabaseClient.request(
                        "POST", "/auth/v1/token?grant_type=password",
                        null, body, null);
                if (!auth.ok() || auth.json() == null
                        || auth.json().optString("access_token", "").isEmpty()) {
                    String raw = auth.raw.toLowerCase(Locale.ROOT);
                    failure = (raw.contains("invalid") || auth.status == 400)
                        ? t("Password salah. Akun belum dihapus.")
                        : SupabaseClient.friendlyError(auth);
                } else {
                    JSONObject user = auth.json().optJSONObject("user");
                    String uid = user == null ? "" : user.optString("id", "");
                    if (!expectedUser.isEmpty() && !uid.isEmpty()
                            && !expectedUser.equals(uid)) {
                        failure = t("Akun tidak sama. Akun belum dihapus.");
                    } else {
                        rpcStarted = true;
                        SupabaseClient.Result r = SupabaseClient.request(
                                "POST", "/rest/v1/rpc/delete_my_account",
                                auth.json().optString("access_token", ""),
                                new JSONObject(), null);
                        if (!r.ok()) {
                            failure = (r.status == 404
                                    || r.raw.contains("delete_my_account"))
                                ? t("Fitur hapus akun belum aktif di server. ")
                                  + t("Akun belum dihapus; coba lagi nanti.")
                                : SupabaseClient.friendlyError(r);
                        }
                    }
                }
            } catch (Exception e) {
                failure = rpcStarted
                    ? t("Hasil belum diketahui. Coba masuk lagi untuk memeriksa apakah akun sudah terhapus.")
                    : t("Tidak bisa menghubungi server. ")
                      + t("Akun belum dihapus; cek internet lalu coba lagi.");
            }
            final String fail = failure;
            runOnUiThread(() -> {
                deletingAccount = false;
                if (isFinishing() || isDestroyed()) return;
                if (fail != null) {
                    error.setText(fail);
                    dialog.setCancelable(true);
                    dialog.setCanceledOnTouchOutside(true);
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setText(t("Hapus permanen"));
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setEnabled(true);
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                            .setEnabled(true);
                    pw.setEnabled(true);
                    pw.requestFocus();
                    return;
                }
                // Sukses: sesi lokal dibuang, data HP tetap utuh.
                session = null;
                syncUserId = "";
                syncEmail = "";
                syncBaseVersion = 0;
                conflictPending = false;
                accountChoicePending = false;
                pendingSyncAction = null;
                syncAgain = false;
                persistSession();
                persistSyncMeta();
                setSyncStatus(defaultSyncStatus());
                dialog.dismiss();
                Toast.makeText(this,
                        t("Akun online sudah dihapus permanen. ")
                        + t("Data di HP tetap ada."),
                        Toast.LENGTH_LONG).show();
                announce(t("Akun online sudah dihapus permanen"));
                if (unlocked && !lockScreenShowing) dialogAkunOnline();
            });
        });
    }

    // ---------- UI akun online ----------
    TextView fieldLabel(String text) {
        TextView t = tv(text, 13, TEXT, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(14), 0, dp(2));
        t.setLayoutParams(lp);
        return t;
    }

    Button fullButton(String text, int bg, int fg, int topMarginDp) {
        Button b = btn(text, bg, fg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.setMargins(0, dp(topMarginDp), 0, 0);
        b.setLayoutParams(lp);
        return b;
    }

    void dialogAkunOnline() {
        LinearLayout box = dialogBox();
        AlertDialog[] holder = new AlertDialog[1];

        TextView status = tv(syncStatus.isEmpty()
                ? defaultSyncStatus() : syncStatus, 13.5f, MUTED, false);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        box.addView(status);
        accountStatusView = status;

        if (!SyncConfig.isConfigured()) {
            box.addView(tv(t("\nFitur online belum dikonfigurasi di versi ")
                    + t("aplikasi ini (server belum diisi pembuat aplikasi), ")
                    + t("jadi belum bisa daftar/login/sinkron. Semua fitur ")
                    + t("lokal tetap jalan penuh, termasuk catat manual ")
                    + t("offline, PIN, dan sidik jari."), 13, MUTED, false));
            box.addView(fieldLabel(t("Email profil (lokal saja)")));
            EditText em = input(t("email@contoh.com"), false, true);
            em.setText(email());
            em.setSingleLine(true);
            em.setContentDescription(t("Email profil lokal"));
            em.setAutofillHints(View.AUTOFILL_HINT_EMAIL_ADDRESS);
            box.addView(em);
            Button saveEmail = fullButton(t("Simpan email lokal"), BLUE,
                    Color.WHITE, 10);
            box.addView(saveEmail);
            saveEmail.setOnClickListener(v -> {
                String value = em.getText().toString().trim()
                        .toLowerCase(Locale.ROOT);
                if (!value.isEmpty() && !value.matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                    toast(t("Emailnya belum benar"));
                    return;
                }
                try { data.put("email", value); } catch (Exception ignored) {}
                save(); render();
                if (holder[0] != null) holder[0].dismiss();
                toast(value.isEmpty() ? t("Email lokal dihapus")
                        : t("Email tersimpan: ") + value);
            });
            holder[0] = dialogBuilder()
                    .setTitle(t("Login & sinkron online"))
                    .setView(box)
                    .setNegativeButton(t("Tutup"), null)
                    .show();
            holder[0].setOnDismissListener(d -> {
                openDialogs.remove(holder[0]);
                accountStatusView = null;
            });
            tagSecureDialog(holder[0], "account");
            return;
        }

        if (session == null) {
            // --- belum login: daftar / masuk ---
            final boolean[] registerMode = {false};
            LinearLayout modeRow = chipRow(new String[]{t("Masuk"), t("Daftar baru")},
                    0, idx -> registerMode[0] = idx == 1);
            LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            mrLp.setMargins(0, dp(10), 0, 0);
            modeRow.setLayoutParams(mrLp);
            box.addView(modeRow);

            TextView helper = tv(t("Masuk dengan akun yang sudah terdaftar. ")
                    + t("Login tergantung pengguna, tidak wajib. Tanpa login semua fitur lokal tetap jalan penuh; login hanya untuk sinkron online."),
                    12.5f, MUTED, false);
            box.addView(helper);

            box.addView(fieldLabel(t("Email")));
            EditText em = input(t("email@contoh.com"), false, true);
            em.setSingleLine(true);
            em.setText(email());
            em.setContentDescription(t("Email akun online"));
            em.setAutofillHints(View.AUTOFILL_HINT_EMAIL_ADDRESS,
                    View.AUTOFILL_HINT_USERNAME);
            em.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_YES);
            em.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);
            box.addView(em);

            box.addView(fieldLabel(t("Password")));
            EditText pw = input(t("Password (min. 6 karakter)"), false, false);
            pw.setSingleLine(true);
            pw.setFilters(new android.text.InputFilter[]{
                    new android.text.InputFilter.LengthFilter(128)});
            pw.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            pw.setContentDescription(t("Password akun online"));
            pw.setAutofillHints(View.AUTOFILL_HINT_PASSWORD);
            pw.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_YES);
            pw.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
            box.addView(pw);

            CheckBox showPw = new CheckBox(this);
            showPw.setText(t("Tampilkan password"));
            showPw.setTextColor(TEXT);
            styleCheck(showPw);
            showPw.setOnCheckedChangeListener((b, checked) -> {
                int sel = pw.getSelectionStart();
                pw.setInputType(InputType.TYPE_CLASS_TEXT | (checked
                        ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        : InputType.TYPE_TEXT_VARIATION_PASSWORD));
                if (sel >= 0) pw.setSelection(Math.min(sel, pw.length()));
            });
            box.addView(showPw);

            TextView error = tv("", 13, RED, false);
            error.setAccessibilityLiveRegion(
                    View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE);
            error.setVisibility(View.GONE);
            box.addView(error);

            Button submit = fullButton(t("Masuk"), BLUE, Color.WHITE, 12);
            box.addView(submit);
            Button forgot = fullButton(t("Lupa password?"), CARD2, TEXT, 8);
            forgot.setContentDescription(
                    t("Lupa password, kirim email pemulihan"));
            box.addView(forgot);
            box.addView(tv(t("Yang disinkronkan hanya akun, transaksi, ")
                    + t("tabungan, dan kategori kustom. PIN, sidik jari, foto ")
                    + t("tabungan, dan setting ")
                    + t("tetap di HP ini. Temanmu bisa daftar akun sendiri; ")
                    + t("data tiap akun terpisah."), 12, MUTED, false));

            // Mode chips mengubah label + petunjuk + autofill password.
            @SuppressWarnings("unchecked")
            ArrayList<Button> modeButtons =
                    (ArrayList<Button>) modeRow.getTag();
            for (int i = 0; i < modeButtons.size(); i++) {
                final int idx = i;
                modeButtons.get(i).setOnClickListener(v -> {
                    registerMode[0] = idx == 1;
                    setChipRowSelected(modeRow, idx);
                    submit.setText(registerMode[0]
                            ? t("Daftar akun baru") : t("Masuk"));
                    helper.setText(registerMode[0]
                            ? t("Buat akun baru. Kalau konfirmasi email aktif, ")
                              + t("cek inbox lalu tap link-nya sebelum masuk.")
                            : t("Masuk dengan akun yang sudah terdaftar. ")
                              + t("Tanpa login pun aplikasi tetap bisa ")
                              + t("dipakai lokal."));
                    pw.setAutofillHints(registerMode[0]
                            ? "newPassword" : View.AUTOFILL_HINT_PASSWORD);
                    forgot.setVisibility(registerMode[0]
                            ? View.GONE : View.VISIBLE);
                    error.setVisibility(View.GONE);
                });
            }

            Runnable doSubmit = () -> {
                String value = em.getText().toString().trim()
                        .toLowerCase(Locale.ROOT);
                String password = pw.getText().toString();
                if (!value.matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                    error.setTextColor(RED);
                    error.setText(t("Emailnya belum benar. Contoh: nama@email.com"));
                    error.setVisibility(View.VISIBLE);
                    em.requestFocus();
                    return;
                }
                if (password.length() < 6) {
                    error.setTextColor(RED);
                    error.setText(t("Password minimal 6 karakter."));
                    error.setVisibility(View.VISIBLE);
                    pw.requestFocus();
                    return;
                }
                error.setVisibility(View.GONE);
                submit.setEnabled(false);
                submit.setText(registerMode[0] ? t("Mendaftar…") : t("Masuk…"));
                setSyncStatus(registerMode[0] ? t("Mendaftar…") : t("Masuk…"));
                final boolean register = registerMode[0];
                syncExecutor.execute(() -> {
                    try {
                        JSONObject body = new JSONObject()
                                .put("email", value)
                                .put("password", password);
                        SupabaseClient.Result r = SupabaseClient.request(
                                "POST",
                                register ? "/auth/v1/signup"
                                        : "/auth/v1/token?grant_type=password",
                                null, body, null);
                        final JSONObject authJson = r.json();
                        if (r.ok() && authJson != null
                                && !authJson.optString("access_token", "")
                                        .isEmpty())
                            ensureAuthUser(authJson);
                        runOnUiThread(() -> {
                            submit.setEnabled(true);
                            submit.setText(register
                                    ? t("Daftar akun baru") : t("Masuk"));
                            JSONObject auth = authJson;
                            boolean hasSession = auth != null
                                    && !auth.optString("access_token", "")
                                            .isEmpty();
                            if (r.ok() && hasSession) {
                                try {
                                    adoptSession(auth, value);
                                } catch (Exception e) {
                                    error.setText(t("Login berhasil tapi sesi ")
                                            + t("tidak bisa disimpan. Coba lagi."));
                                    error.setVisibility(View.VISIBLE);
                                    return;
                                }
                                onLoggedIn(value);
                                if (holder[0] != null) holder[0].dismiss();
                                toast(register ? t("Akun dibuat, kamu sudah masuk")
                                        : t("Sudah masuk sebagai ") + value);
                                if (!isFinishing() && !isDestroyed())
                                    dialogAkunOnline();
                                return;
                            }
                            if (r.ok() && register) {
                                // Konfirmasi email aktif / email sudah
                                // terdaftar: server tidak memberi sesi.
                                registerMode[0] = false;
                                setChipRowSelected(modeRow, 0);
                                submit.setText(t("Masuk"));
                                pw.setText("");
                                setSyncStatus(defaultSyncStatus());
                                error.setTextColor(MUTED);
                                error.setText(t("Pendaftaran diterima. Cek inbox ") + value + t(" dan tap link ")
                                        + t("konfirmasi, lalu masuk di sini. ")
                                        + t("Kalau email ini sudah pernah ")
                                        + t("daftar, langsung masuk saja."));
                                error.setVisibility(View.VISIBLE);
                                announce(t("Cek email untuk konfirmasi"));
                                return;
                            }
                            setSyncStatus(defaultSyncStatus());
                            error.setTextColor(RED);
                            error.setText(SupabaseClient.friendlyError(r));
                            error.setVisibility(View.VISIBLE);
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> {
                            submit.setEnabled(true);
                            submit.setText(register
                                    ? t("Daftar akun baru") : t("Masuk"));
                            setSyncStatus(defaultSyncStatus());
                            error.setTextColor(RED);
                            error.setText(t("Tidak ada koneksi. Cek internet, ")
                                    + t("lalu coba lagi. Data lokal tetap aman."));
                            error.setVisibility(View.VISIBLE);
                        });
                    }
                });
            };
            submit.setOnClickListener(v -> doSubmit.run());
            pw.setOnEditorActionListener((v, actionId, event) -> {
                doSubmit.run();
                return true;
            });
            forgot.setOnClickListener(v -> {
                String value = em.getText().toString().trim()
                        .toLowerCase(Locale.ROOT);
                if (!value.matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                    error.setTextColor(RED);
                    error.setText(t("Isi email akunmu dulu, lalu tap ")
                            + t("Lupa password lagi."));
                    error.setVisibility(View.VISIBLE);
                    em.requestFocus();
                    return;
                }
                long now = System.currentTimeMillis();
                if (now - lastRecoverRequestAt < 60000) {
                    error.setTextColor(MUTED);
                    error.setText(t("Email pemulihan baru saja diminta. ")
                            + t("Tunggu sebentar, cek inbox/spam dulu."));
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                dialogBuilder()
                        .setTitle(t("Kirim email pemulihan?"))
                        .setMessage(t("Kalau ") + value + t(" terdaftar, server ")
                                + t("mengirim tautan pemulihan ke email itu. ")
                                + t("Buka tautannya untuk membuat password ")
                                + t("baru (di browser, bukan di aplikasi ini), ")
                                + t("lalu masuk lagi di sini."))
                        .setPositiveButton(t("Kirim email"), (d, w) -> {
                            lastRecoverRequestAt =
                                    System.currentTimeMillis();
                            forgot.setEnabled(false);
                            forgot.setText(t("Mengirim…"));
                            syncExecutor.execute(() -> {
                                String message;
                                int color = MUTED;
                                try {
                                    JSONObject body = new JSONObject()
                                            .put("email", value);
                                    SupabaseClient.Result r =
                                            SupabaseClient.request("POST",
                                                    "/auth/v1/recover",
                                                    null, body, null);
                                    if (r.status == 429) {
                                        message = t("Terlalu banyak ")
                                                + t("permintaan pemulihan. ")
                                                + t("Tunggu beberapa menit, ")
                                                + t("lalu coba lagi.");
                                        color = RED;
                                        lastRecoverRequestAt = 0;
                                    } else if (r.status >= 500) {
                                        message = t("Server sedang ")
                                                + t("bermasalah, email ")
                                                + t("pemulihan belum tentu ")
                                                + t("terkirim. Coba lagi nanti.");
                                        color = RED;
                                        lastRecoverRequestAt = 0;
                                    } else {
                                        // Sengaja generik: tidak membocorkan
                                        // apakah email terdaftar atau tidak.
                                        message = t("Permintaan diterima. ")
                                                + t("Kalau email ini terdaftar, ")
                                                + t("tautan pemulihan dikirim ke ") + value + t(". Cek ")
                                                + t("inbox/spam, ikuti ")
                                                + t("tautannya untuk membuat ")
                                                + t("password baru, lalu masuk ")
                                                + t("lagi di sini.");
                                    }
                                } catch (Exception e) {
                                    message = t("Tidak ada koneksi, email ")
                                            + t("pemulihan belum terkirim. ")
                                            + t("Cek internet, lalu coba lagi.");
                                    color = RED;
                                    lastRecoverRequestAt = 0;
                                }
                                final String msg = message;
                                final int col = color;
                                runOnUiThread(() -> {
                                    forgot.setEnabled(true);
                                    forgot.setText(t("Lupa password?"));
                                    error.setTextColor(col);
                                    error.setText(msg);
                                    error.setVisibility(View.VISIBLE);
                                    announce(msg);
                                });
                            });
                        })
                        .setNegativeButton(t("Batal"), null).show();
            });

            holder[0] = dialogBuilder()
                    .setTitle(t("Login & sinkron online"))
                    .setView(box)
                    .setNegativeButton(t("Tutup"), null)
                    .show();
            holder[0].setOnDismissListener(d -> {
                openDialogs.remove(holder[0]);
                accountStatusView = null;
            });
            tagSecureDialog(holder[0], "account");
            return;
        }

        // --- sudah login ---
        String onlineEmail = session.optString("email", "");
        box.addView(fieldLabel(t("Email akun online")));
        TextView emailView = tv(onlineEmail, 15, TEXT, true);
        emailView.setTextIsSelectable(true);
        emailView.setContentDescription(t("Email akun online ") + onlineEmail);
        box.addView(emailView);

        Button syncNow = fullButton(t("Sinkron sekarang"), BLUE, Color.WHITE, 14);
        box.addView(syncNow);
        syncNow.setOnClickListener(v -> {
            requestSync("manual", true);
            toast(t("Sinkron dimulai"));
        });

        box.addView(tv(t("\nToken asisten (WhatsApp)"), 15, TEXT, true));
        TextView tokenStatus = tv(t("Memeriksa token asisten…"),
                13, MUTED, false);
        tokenStatus.setAccessibilityLiveRegion(
                View.ACCESSIBILITY_LIVE_REGION_POLITE);
        box.addView(tokenStatus);
        tokenStatusView = tokenStatus;
        box.addView(tv(t("Token ini yang dipakai asistenmu (mis. lewat ")
                + t("WhatsApp) untuk membaca dan mencatat transaksi ke akun ")
                + t("ini. Di server hanya sidik hash-nya yang disimpan; ")
                + t("token asli hanya tampil sekali saat dibuat."),
                12.5f, MUTED, false));
        Button tokenBtn = fullButton(t("Buat / ganti token + QR Muse"),
                CARD2, TEXT, 10);
        box.addView(tokenBtn);
        tokenBtn.setOnClickListener(v -> dialogBuilder()
                .setTitle(t("Buat token asisten baru?"))
                .setMessage(t("Token lama (kalau ada) langsung tidak berlaku. ")
                        + t("Token baru hanya tampil sekali; simpan di tempat ")
                        + t("aman dan berikan hanya ke asistenmu sendiri."))
                .setPositiveButton(t("Buat token"), (d, w) -> createAssistantToken(false))
                .setNegativeButton(t("Batal"), null).show());
        Button revokeBtn = fullButton(t("Cabut token asisten"), CARD2, RED, 8);
        box.addView(revokeBtn);
        revokeBtn.setOnClickListener(v -> markDestructive(dialogBuilder()
                .setTitle(t("Cabut token asisten?"))
                .setMessage(t("Asisten tidak bisa lagi membaca/mencatat data ")
                        + t("akun ini sampai kamu membuat token baru."))
                .setPositiveButton(t("Cabut"), (d, w) -> revokeAssistantToken())
                .setNegativeButton(t("Batal"), null).show()));
        refreshTokenStatus();

        Button logout = fullButton(t("Keluar dari akun online"), CARD2, TEXT, 16);
        box.addView(logout);
        logout.setOnClickListener(v -> dialogBuilder()
                .setTitle(t("Keluar dari akun online?"))
                .setMessage(t("Data di HP ini tetap ada dan tetap bisa dipakai ")
                        + t("offline. Perubahan berikutnya baru terkirim ")
                        + t("setelah kamu masuk lagi."))
                .setPositiveButton(t("Keluar"), (d, w) -> {
                    if (holder[0] != null) holder[0].dismiss();
                    logoutOnline(true);
                })
                .setNegativeButton(t("Batal"), null).show());

        Button deleteAccount = fullButton(t("Hapus akun"),
                Color.rgb(153, 27, 27), Color.WHITE, 24);
        deleteAccount.setContentDescription(t("Hapus akun"));
        box.addView(deleteAccount);
        deleteAccount.setOnClickListener(v -> {
            if (holder[0] != null) holder[0].dismiss();
            dialogHapusAkun();
        });

        holder[0] = dialogBuilder()
                .setTitle(t("Login & sinkron online"))
                .setView(box)
                .setNegativeButton(t("Tutup"), null)
                .show();
        holder[0].setOnDismissListener(d -> {
            openDialogs.remove(holder[0]);
            accountStatusView = null;
            tokenStatusView = null;
        });
        tagSecureDialog(holder[0], "account");
    }

    /** Tandai dialog (agar tidak ditutup sinkron) + cegah screenshot. */
    void tagSecureDialog(AlertDialog dialog, String tag) {
        try {
            if (dialog != null && dialog.getWindow() != null) {
                dialog.getWindow().getDecorView().setTag(tag);
                dialog.getWindow().addFlags(
                        android.view.WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Exception ignored) {}
    }

    void onLoggedIn(String email) {
        try { data.put("email", email); } catch (Exception ignored) {}
        save();
        conflictPending = false;
        accountChoicePending = false;
        if (syncUserId.isEmpty() && session != null) {
            syncUserId = session.optString("user_id", "");
            syncEmail = email;
            persistSyncMeta();
        }
        render();
        requestSync("login", true);
    }

    void refreshTokenStatus() {
        if (session == null) return;
        syncExecutor.execute(() -> {
            try {
                String path = "/rest/v1/celenganku_assistant_tokens?select=created_at,updated_at&user_id=eq."
                        + java.net.URLEncoder.encode(
                                session.optString("user_id", ""), "UTF-8");
                SupabaseClient.Result r = authedRequest("GET", path, null, null);
                runOnUiThread(() -> {
                    if (tokenStatusView == null) return;
                    JSONArray arr = r.ok() ? r.array() : null;
                    if (arr != null && arr.length() > 0) {
                        JSONObject row = arr.optJSONObject(0);
                        tokenStatusView.setText(t("Token asisten aktif, dibuat/diganti ") + SupabaseClient.prettyServerTime(
                                        row == null ? ""
                                                : row.optString("updated_at", ""))
                                + ".");
                    } else if (r.ok()) {
                        tokenStatusView.setText(
                                t("Belum ada token asisten untuk akun ini."));
                    } else {
                        tokenStatusView.setText(t("Status token tidak bisa diperiksa: ")
                                + SupabaseClient.friendlyError(r));
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (tokenStatusView != null)
                        tokenStatusView.setText(t("Status token tidak bisa ")
                                + t("diperiksa (tidak ada koneksi/sesi berakhir)."));
                });
            }
        });
    }

    void createAssistantToken(boolean qrMode) {
        if (session == null) { toast(t("Masuk dulu untuk membuat token")); return; }
        byte[] raw = new byte[32];
        new SecureRandom().nextBytes(raw);
        String token = "cel_" + Base64.encodeToString(raw,
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
        String hash = SyncPayload.sha256Hex(token);
        setSyncStatus(t("Membuat token asisten…"));
        syncExecutor.execute(() -> {
            try {
                JSONObject body = new JSONObject()
                        .put("user_id", session.optString("user_id", ""))
                        .put("token_hash", hash)
                        .put("updated_at", SupabaseClient.isoNowUtc());
                SupabaseClient.Result r = authedRequest("POST",
                        "/rest/v1/celenganku_assistant_tokens?on_conflict=user_id",
                        body, "resolution=merge-duplicates,return=minimal");
                runOnUiThread(() -> {
                    if (r.ok()) {
                        setSyncStatus(defaultSyncStatus());
                        showAssistantTokenOnce(token, qrMode);
                        refreshTokenStatus();
                    } else {
                        setSyncStatus(defaultSyncStatus());
                        toast(SupabaseClient.friendlyError(r));
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setSyncStatus(defaultSyncStatus());
                    toast(t("Token gagal dibuat (tidak ada koneksi/sesi ")
                            + t("berakhir). Token lama tidak berubah."));
                });
            }
        });
    }

    /** Panduan siap tempel untuk Muse; berisi token, jadi rahasia. */
    String claudeGuideText(String token) {
        return t("Halo Muse, hubungkan Celenganku saya.\n")
                + t("Token asisten Celenganku saya (rahasia, simpan di Secure Vault, jangan tampilkan atau tulis di log):\n")
                + token + "\n"
                + t("Backend Supabase: ") + SyncConfig.baseUrl() + "\n"
                + t("Pakai connector Celenganku / RPC assistant_get_state_h dan assistant_set_state_h dengan header X-Celenganku-Assistant-Token. ")
                + t("Catat transaksi yang saya laporkan lewat chat ke akun saya, dan tanyakan dulu bila ada konflik versi data.");
    }

    /** Salin teks rahasia ke clipboard dengan tanda sensitif. */
    boolean copySensitive(String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label, text);
            if (Build.VERSION.SDK_INT >= 33) {
                android.os.PersistableBundle extras =
                        new android.os.PersistableBundle();
                extras.putBoolean(
                        "android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Tampilan QR besar: modul hitam di atas putih + quiet zone. */
    class QrView extends View {
        final QrCode.Result qr;
        final Paint paint = new Paint();
        QrView(QrCode.Result qr) {
            super(MainActivity.this);
            this.qr = qr;
            setContentDescription(t("Kode QR rahasia untuk menghubungkan Muse. Kirim hanya ke Muse kamu sendiri, jangan bagikan ke orang lain."));
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int modules = qr.size() + 8; // quiet zone 4 modul tiap sisi
            float cell = Math.min(getWidth(), getHeight()) / (float) modules;
            float offsetX = (getWidth() - cell * modules) / 2f;
            float offsetY = (getHeight() - cell * modules) / 2f;
            paint.setColor(Color.WHITE);
            canvas.drawRect(offsetX, offsetY,
                    offsetX + cell * modules, offsetY + cell * modules, paint);
            paint.setColor(Color.BLACK);
            for (int y = 0; y < qr.size(); y++)
                for (int x = 0; x < qr.size(); x++)
                    if (qr.modules[y][x])
                        canvas.drawRect(offsetX + (x + 4) * cell,
                                offsetY + (y + 4) * cell,
                                offsetX + (x + 5) * cell,
                                offsetY + (y + 5) * cell, paint);
        }
    }

    void showAssistantTokenOnce(String token, boolean qrMode) {
        if (isFinishing() || isDestroyed()) {
            setSyncStatus(t("Token asisten dibuat tapi tidak sempat ")
                    + t("ditampilkan. Buat token baru untuk melihatnya."));
            return;
        }
        LinearLayout box = dialogBox();
        box.addView(tv(t("QR dan token ini rahasia, hanya tampil sekali ini. ")
                + t("Kirim hanya ke Muse kamu sendiri, jangan bagikan ")
                + t("ke orang lain. Screenshot QR ini hanya untuk ")
                + t("dikirim ke Muse kamu sendiri. Siapa pun yang ")
                + t("memegangnya bisa membaca dan mengubah data keuangan ")
                + t("akunmu lewat asisten. Aplikasi tidak menyimpan token ")
                + t("aslinya; di server hanya sidik hash-nya."),
                13, MUTED, false));
        // QR besar di tengah
        try {
            QrCode.Result qr = QrCode.encode(QrCode.claudePayload(token));
            QrView qrView = new QrView(qr);
            int screenDp = (int) (getResources().getDisplayMetrics().widthPixels
                    / getResources().getDisplayMetrics().density);
            int qrDp = Math.max(240, Math.min(320, screenDp - 88));
            LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams(
                    dp(qrDp), dp(qrDp));
            qrLp.gravity = Gravity.CENTER_HORIZONTAL;
            qrLp.setMargins(0, dp(16), 0, dp(8));
            qrView.setLayoutParams(qrLp);
            box.addView(qrView);
            TextView qrCaption = tv(
                    t("Pindai/kirim QR ini ke Muse kamu sendiri."),
                    12.5f, MUTED, false);
            qrCaption.setGravity(Gravity.CENTER);
            box.addView(qrCaption);
        } catch (Exception e) {
            box.addView(tv(t("QR tidak bisa dibuat di HP ini. Pakai salin token/panduan di bawah."),
                    13, RED, false));
        }
        TextView tokenLabel = tv(t("Token asisten baru ")
                + t("(hanya tampil sekali):"), 13, TEXT, true);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.setMargins(0, dp(14), 0, 0);
        tokenLabel.setLayoutParams(llp);
        box.addView(tokenLabel);
        TextView tokenView = tv(token, 14, TEXT, true);
        tokenView.setTextIsSelectable(true);
        tokenView.setFocusable(true);
        tokenView.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(0, dp(6), 0, dp(6));
        tokenView.setLayoutParams(tlp);
        tokenView.setBackground(round(CARD2, 14, BORDER));
        tokenView.setPadding(dp(14), dp(14), dp(14), dp(14));
        box.addView(tokenView);
        TextView copyStatus = tv("", 13, MUTED, false);
        copyStatus.setAccessibilityLiveRegion(
                View.ACCESSIBILITY_LIVE_REGION_POLITE);
        copyStatus.setVisibility(View.GONE);
        Button copy = fullButton(t("Salin token"), BLUE, Color.WHITE, 8);
        box.addView(copy);
        Button copyGuide = fullButton(t("Salin panduan buat Muse"),
                CARD2, TEXT, 8);
        box.addView(copyGuide);
        box.addView(tv(t("Panduan berisi token juga, jadi tempel hanya ke Muse kamu sendiri."),
                12, MUTED, false));
        box.addView(copyStatus);
        AlertDialog dialog = dialogBuilder()
                .setTitle(qrMode ? t("Hubungkan ke Muse")
                        : t("Token asisten baru"))
                .setView(box)
                .setPositiveButton(t("Sudah saya simpan"), null)
                .show();
        allowQrScreenshot(dialog);
        copy.setOnClickListener(v -> {
            boolean ok = copySensitive(t("Token asisten Celenganku"), token);
            copyStatus.setText(ok
                    ? t("Token tersalin. Tempel hanya ke Muse kamu sendiri.")
                    : t("Gagal menyalin. Salin manual dari teks token di atas."));
            copyStatus.setVisibility(View.VISIBLE);
            announce(ok ? t("Token tersalin") : t("Gagal menyalin token"));
            toast(ok ? t("Token tersalin. Tempel hanya ke Muse kamu")
                    : t("Gagal menyalin, salin manual dari teks di atas"));
        });
        copyGuide.setOnClickListener(v -> {
            boolean ok = copySensitive(t("Panduan Muse Celenganku"),
                    claudeGuideText(token));
            copyStatus.setText(ok
                    ? t("Panduan tersalin. Tempel hanya ke Muse kamu sendiri.")
                    : t("Gagal menyalin panduan. Salin token manual dari teks di atas."));
            copyStatus.setVisibility(View.VISIBLE);
            announce(ok ? t("Panduan tersalin")
                    : t("Gagal menyalin panduan"));
            toast(ok ? t("Panduan tersalin. Tempel hanya ke Muse kamu")
                    : t("Gagal menyalin panduan"));
        });
    }

    /**
     * Khusus dialog QR/token sekali tampil: screenshot diizinkan agar
     * QR bisa dikirim ke Muse sendiri. FLAG_SECURE dialog dan jendela
     * utama dilepas sementara, lalu dipulihkan saat dialog ditutup.
     * Layar saldo/akun online lain tetap terlindungi.
     */
    void allowQrScreenshot(AlertDialog dialog) {
        try {
            if (dialog != null && dialog.getWindow() != null) {
                dialog.getWindow().getDecorView().setTag("token-once");
                dialog.getWindow().clearFlags(
                        android.view.WindowManager.LayoutParams.FLAG_SECURE);
            }
            getWindow().clearFlags(
                    android.view.WindowManager.LayoutParams.FLAG_SECURE);
        } catch (Exception ignored) {}
        dialog.setOnDismissListener(d -> {
            openDialogs.remove(dialog);
            styleWindow();
            maybeApplyPendingDownload();
        });
    }

    void revokeAssistantToken() {
        if (session == null) { toast(t("Masuk dulu untuk mencabut token")); return; }
        setSyncStatus(t("Mencabut token asisten…"));
        syncExecutor.execute(() -> {
            try {
                // return=representation + select=user_id: server
                // mengembalikan baris yang benar-benar terhapus
                // (tanpa token_hash), jadi 0 baris tidak diklaim sukses.
                String path = "/rest/v1/celenganku_assistant_tokens?user_id=eq." + java.net.URLEncoder.encode(
                                session.optString("user_id", ""), "UTF-8")
                        + "&select=user_id";
                SupabaseClient.Result r = authedRequest("DELETE", path,
                        null, "return=representation");
                runOnUiThread(() -> {
                    setSyncStatus(defaultSyncStatus());
                    String message;
                    if (!r.ok()) {
                        message = SupabaseClient.friendlyError(r);
                    } else {
                        JSONArray deleted = r.array();
                        if (deleted != null && deleted.length() == 1)
                            message = t("Token asisten dicabut");
                        else if (deleted != null && deleted.length() == 0)
                            message = t("Tidak ada token yang terhapus di ")
                                    + t("server — mungkin sudah tidak ada ")
                                    + t("sebelumnya. Cek status token di atas.");
                        else
                            message = t("Pencabutan tidak terverifikasi ")
                                    + t("dari respons server. Cek status ")
                                    + t("token di atas.");
                    }
                    Toast.makeText(this, message,
                            Toast.LENGTH_LONG).show();
                    announce(message);
                    refreshTokenStatus();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setSyncStatus(defaultSyncStatus());
                    toast(t("Token gagal dicabut (tidak ada koneksi/sesi berakhir)"));
                });
            }
        });
    }

    void dialogAbout() {
        dialogBuilder()
                .setTitle(t("About"))
                .setMessage(t("Celenganku 1.0 — tracker uang offline-first ") +
                        t("dengan sinkron online opsional.\n\n") +
                        t("© 2026 Abin. Kode sumber berlisensi MIT: boleh ") +
                        t("dipakai, diubah, dan dibagikan sesuai lisensi itu.\n\n") +
                        t("Saya menggunakan sedikit bantuan dari asisten saya untuk ") +
                        t("mengembangkan aplikasi ini, dan saya ingin memperingan ") +
                        t("pengguna agar perangkat tidak lemot dan lag."))
                .setPositiveButton(t("Tutup"), null)
                .show();
    }
}
