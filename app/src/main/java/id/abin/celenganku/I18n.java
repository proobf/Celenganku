package id.abin.celenganku;

import java.util.Locale;

/** Celenganku khusus Bahasa Indonesia. */
final class I18n {
    private I18n() {}

    static boolean isSupported(String code) { return "id".equals(code); }
    static void setLanguage(String code) { }
    static String language() { return "id"; }
    static String deviceLanguage() { return "id"; }
    static Locale locale() { return new Locale("id", "ID"); }
    static String t(String indonesian) { return indonesian; }
    static String labelCategory(String stored) { return stored == null ? "" : stored; }
    static String labelAccount(String stored) { return stored == null ? "" : stored; }
}
