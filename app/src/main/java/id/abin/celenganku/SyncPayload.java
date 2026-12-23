package id.abin.celenganku;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Bentuk data yang boleh naik ke server (whitelist ketat) dan
 * pembersihan data yang turun dari server.
 *
 * Yang dikirim HANYA: accounts[{name,opening}],
 * tx[{kind,amount,note,category,account,date,savingId?,id?}],
 * savings[{id,name,target,collected}],
 * categories[{name,kind}] (kategori kustom pengguna) dan
 * deletedCategories[{name,kind}] (kategori kustom yang dihapus
 * pengguna, supaya tidak bangkit lagi dari transaksi lama).
 * Tidak pernah: PIN/hash/salt, sidik jari, pinFails/pinLock,
 * tema/font/hide, email, foto tabungan, session, password,
 * token asisten. Foto tetap lokal dan ditempel lagi per id
 * tabungan saat data online diterapkan.
 */
final class SyncPayload {
    private SyncPayload() {}

    private static String str(JSONObject o, String key, int maxLen) {
        String v = o == null ? "" : o.optString(key, "");
        if (v == null) v = "";
        return v.length() > maxLen ? v.substring(0, maxLen) : v;
    }

    // Kategori bawaan aplikasi. Kategori di luar daftar ini adalah
    // kategori kustom pengguna dan ikut disinkronkan sebagai
    // categories[{name,kind}] supaya pilihan cepat sama di semua HP.
    private static final String[] BUILTIN_CATEGORIES = {
            "Makan", "Jajan", "Transport", "Belanja", "Kuliah", "Pulsa",
            "Internet", "Laundry", "Barbershop", "Kesehatan", "Hiburan",
            "Game", "Langganan", "Tagihan", "Sedekah", "Keluarga",
            "Tabungan", "Kiriman", "Gaji", "Freelance", "Lainnya"};

    static boolean isBuiltinCategory(String name) {
        if (name == null) return true;
        String n = name.trim();
        for (String b : BUILTIN_CATEGORIES)
            if (b.equalsIgnoreCase(n)) return true;
        return false;
    }

    private static void putCategory(JSONArray out, Set<String> seen,
                                    String rawName, String rawKind) {
        String name = rawName == null ? "" : rawName.trim();
        if (name.length() > 60) name = name.substring(0, 60).trim();
        if (name.isEmpty() || isBuiltinCategory(name)) return;
        String kind = "in".equals(rawKind) ? "in" : "out";
        String key = kind + "|" + name.toLowerCase(Locale.ROOT);
        if (!seen.add(key)) return;
        try {
            out.put(new JSONObject().put("name", name).put("kind", kind));
        } catch (Exception ignored) {}
    }

    /**
     * Kategori kustom whitelist dari data mana pun: daftar eksplisit
     * customCategories/categories lebih dulu, lalu diturunkan dari
     * kategori transaksi yang bukan bawaan. Penurunan dari transaksi
     * membuat payload lama (tanpa field categories) tetap kompatibel:
     * kategori kustom yang sudah pernah dipakai tidak hilang.
     */
    static JSONArray deletedCategories(JSONObject data) {
        JSONArray out = new JSONArray();
        Set<String> seen = new HashSet<>();
        if (data == null) return out;
        JSONArray explicit = data.optJSONArray("deletedCategories");
        if (explicit != null) {
            int limit = Math.min(explicit.length(), 500);
            for (int i = 0; i < limit; i++) {
                JSONObject c = explicit.optJSONObject(i);
                if (c != null)
                    putCategory(out, seen, c.optString("name", ""),
                            c.optString("kind", "out"));
            }
        }
        return out;
    }

    private static boolean isDeleted(JSONArray deleted, String name,
                                     String kind) {
        String k = "in".equals(kind) ? "in" : "out";
        for (int i = 0; i < deleted.length(); i++) {
            JSONObject c = deleted.optJSONObject(i);
            if (c != null && name.equalsIgnoreCase(c.optString("name", ""))
                    && k.equals(c.optString("kind", "out")))
                return true;
        }
        return false;
    }

    static JSONArray customCategories(JSONObject data) {
        JSONArray out = new JSONArray();
        Set<String> seen = new HashSet<>();
        if (data == null) return out;
        JSONArray deleted = deletedCategories(data);
        JSONArray explicit = data.optJSONArray("customCategories");
        if (explicit == null) explicit = data.optJSONArray("categories");
        if (explicit != null) {
            int limit = Math.min(explicit.length(), 500);
            for (int i = 0; i < limit; i++) {
                JSONObject c = explicit.optJSONObject(i);
                if (c != null) {
                    if (!isDeleted(deleted, c.optString("name", "").trim(),
                            c.optString("kind", "out")))
                        putCategory(out, seen, c.optString("name", ""),
                                c.optString("kind", "out"));
                } else {
                    // Bentuk lama yang mungkin berupa daftar string.
                    if (!isDeleted(deleted, explicit.optString(i, "").trim(),
                            "out"))
                        putCategory(out, seen, explicit.optString(i, ""), "out");
                }
            }
        }
        JSONArray tx = data.optJSONArray("tx");
        if (tx != null) {
            for (int i = 0; i < tx.length() && out.length() < 500; i++) {
                JSONObject t = tx.optJSONObject(i);
                if (t != null && !isDeleted(deleted,
                        t.optString("category", "").trim(),
                        t.optString("kind", "out")))
                    putCategory(out, seen, t.optString("category", ""),
                            t.optString("kind", "out"));
            }
        }
        return out;
    }

    /** Payload whitelist dari data lokal lengkap. */
    static JSONObject build(JSONObject data) {
        JSONObject out = new JSONObject();
        try {
            JSONArray accIn = data == null ? null : data.optJSONArray("accounts");
            JSONArray acc = new JSONArray();
            if (accIn != null) {
                for (int i = 0; i < accIn.length(); i++) {
                    JSONObject a = accIn.optJSONObject(i);
                    if (a == null) continue;
                    String name = str(a, "name", 60).trim();
                    if (name.isEmpty()) continue;
                    acc.put(new JSONObject()
                            .put("name", name)
                            .put("opening", a.optLong("opening", 0)));
                }
            }
            JSONArray txIn = data == null ? null : data.optJSONArray("tx");
            JSONArray tx = new JSONArray();
            if (txIn != null) {
                for (int i = 0; i < txIn.length(); i++) {
                    JSONObject t = txIn.optJSONObject(i);
                    if (t == null) continue;
                    JSONObject c = new JSONObject()
                            .put("kind", "in".equals(t.optString("kind")) ? "in" : "out")
                            .put("amount", Math.abs(t.optLong("amount", 0)))
                            .put("note", str(t, "note", 200))
                            .put("category", str(t, "category", 60))
                            .put("account", str(t, "account", 60))
                            .put("date", str(t, "date", 10));
                    String savingId = str(t, "savingId", 80);
                    if (!savingId.isEmpty()) c.put("savingId", savingId);
                    String id = str(t, "id", 80);
                    if (!id.isEmpty()) c.put("id", id);
                    tx.put(c);
                }
            }
            JSONArray savIn = data == null ? null : data.optJSONArray("savings");
            JSONArray sav = new JSONArray();
            if (savIn != null) {
                for (int i = 0; i < savIn.length(); i++) {
                    JSONObject s = savIn.optJSONObject(i);
                    if (s == null) continue;
                    sav.put(new JSONObject()
                            .put("id", str(s, "id", 80))
                            .put("name", str(s, "name", 80))
                            .put("target", s.optLong("target", 0))
                            .put("collected", s.optLong("collected", 0)));
                }
            }
            out.put("accounts", acc);
            out.put("tx", tx);
            out.put("savings", sav);
            out.put("categories", customCategories(data));
            out.put("deletedCategories", deletedCategories(data));
        } catch (Exception ignored) {}
        return out;
    }

    /**
     * Bersihkan payload dari server sebelum diterapkan: hanya array
     * whitelist yang diambil, field di dalam objek pun
     * whitelist, foto dari server dibuang lalu foto lokal (per id
     * tabungan) ditempel lagi. Mengembalikan null bila bentuknya
     * tidak valid supaya data lokal tidak ditimpa data rusak.
     */
    static JSONObject sanitizeDownloaded(JSONObject server,
                                         Map<String, String> localPhotoBySavingId) {
        if (server == null) return null;
        JSONArray accIn = server.optJSONArray("accounts");
        JSONArray txIn = server.optJSONArray("tx");
        JSONArray savIn = server.optJSONArray("savings");
        if (accIn == null || txIn == null || savIn == null) return null;
        // Batas wajar anti payload raksasa/rusak.
        if (accIn.length() > 500 || txIn.length() > 200000 || savIn.length() > 5000)
            return null;
        JSONArray catIn = server.optJSONArray("categories");
        if (catIn != null && catIn.length() > 500) return null;
        JSONArray delCatIn = server.optJSONArray("deletedCategories");
        if (delCatIn != null && delCatIn.length() > 500) return null;
        JSONObject holder = new JSONObject();
        try {
            holder.put("accounts", accIn);
            holder.put("tx", txIn);
            // Payload lama tidak punya categories: build() menurunkannya
            // dari transaksi, jadi kategori kustom lama tetap muncul.
            if (catIn != null) holder.put("categories", catIn);
            if (delCatIn != null) holder.put("deletedCategories", delCatIn);
            // savings: buang foto server lebih dulu sebelum whitelist.
            JSONArray savClean = new JSONArray();
            for (int i = 0; i < savIn.length(); i++) {
                JSONObject s = savIn.optJSONObject(i);
                if (s == null) continue;
                JSONObject c = new JSONObject(s.toString());
                c.remove("photo");
                savClean.put(c);
            }
            holder.put("savings", savClean);
        } catch (Exception e) {
            return null;
        }
        JSONObject clean = build(holder);
        // Tempel lagi foto lokal per id tabungan.
        if (localPhotoBySavingId != null && !localPhotoBySavingId.isEmpty()) {
            JSONArray sav = clean.optJSONArray("savings");
            if (sav != null) {
                for (int i = 0; i < sav.length(); i++) {
                    JSONObject s = sav.optJSONObject(i);
                    if (s == null) continue;
                    String photo = localPhotoBySavingId.get(s.optString("id", ""));
                    if (photo != null && !photo.isEmpty()) {
                        try { s.put("photo", photo); } catch (Exception ignored) {}
                    }
                }
            }
        }
        return clean;
    }

    /** Peta id tabungan -> foto lokal, untuk ditempel setelah download. */
    static Map<String, String> localPhotos(JSONObject data) {
        Map<String, String> map = new HashMap<>();
        JSONArray sav = data == null ? null : data.optJSONArray("savings");
        if (sav != null) {
            for (int i = 0; i < sav.length(); i++) {
                JSONObject s = sav.optJSONObject(i);
                if (s == null) continue;
                String id = s.optString("id", "");
                String photo = s.optString("photo", "");
                if (!id.isEmpty() && !photo.isEmpty()) map.put(id, photo);
            }
        }
        return map;
    }

    /** true bila payload masih kosong bawaan (belum ada uang/catatan). */
    static boolean isDefaultEmpty(JSONObject payload) {
        if (payload == null) return true;
        JSONArray tx = payload.optJSONArray("tx");
        JSONArray sav = payload.optJSONArray("savings");
        JSONArray acc = payload.optJSONArray("accounts");
        JSONArray cat = payload.optJSONArray("categories");
        if (cat != null && cat.length() > 0) return false;
        JSONArray delCat = payload.optJSONArray("deletedCategories");
        if (delCat != null && delCat.length() > 0) return false;
        if (tx != null && tx.length() > 0) return false;
        if (sav != null && sav.length() > 0) return false;
        if (acc != null) {
            // Akun non-bawaan (mis. baru ditambah, saldo 0) adalah isi
            // pengguna, bukan keadaan kosong bawaan.
            String[] defaults = {"Tunai", "BRI", "ShopeePay", "GoPay",
                    "SeaBank", "Bank Jago", "PayPal"};
            if (acc.length() != defaults.length) return false;
            for (int i = 0; i < acc.length(); i++) {
                JSONObject a = acc.optJSONObject(i);
                if (a == null) return false;
                if (a.optLong("opening", 0) != 0) return false;
                boolean known = false;
                for (String d : defaults)
                    if (d.equalsIgnoreCase(a.optString("name", "")))
                        known = true;
                if (!known) return false;
            }
        }
        return true;
    }

    /** Ringkasan jumlah untuk dialog konflik/ganti akun. */
    static String summary(JSONObject payload) {
        if (payload == null) return I18n.t("tidak ada data");
        int acc = len(payload.optJSONArray("accounts"));
        int tx = len(payload.optJSONArray("tx"));
        int sav = len(payload.optJSONArray("savings"));
        int cat = len(payload.optJSONArray("categories"));
        return acc + I18n.t(" akun, ") + tx + I18n.t(" transaksi, ") + sav
                + I18n.t(" target tabungan, ") + cat + I18n.t(" kategori kustom");
    }

    private static int len(JSONArray a) { return a == null ? 0 : a.length(); }

    /** Sidik payload untuk deteksi perubahan (dirty) tanpa menyimpan isi. */
    static String hash(JSONObject payload) {
        return sha256Hex(payload == null ? "" : payload.toString());
    }

    static String sha256Hex(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format("%02x", b & 0xff));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
