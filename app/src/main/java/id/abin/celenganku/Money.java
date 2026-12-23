package id.abin.celenganku;

/**
 * Mata uang tampilan: HANYA simbol dan format pemisah ribuan yang
 * berubah. Nominal tersimpan selalu bilangan bulat satuan utuh
 * (long, 0 desimal) dan TIDAK pernah dikonversi kurs saat mata uang
 * diganti: Rp 12.000 menjadi $12,000, bukan hasil tukar.
 *
 * Parser ketat mengikuti format mata uang terpilih: pemisah ribuan
 * harus berkelompok benar (mis. 12.000 untuk IDR, 12,000 untuk USD),
 * dan bagian desimal ditolak jelas (bukan dibuang diam-diam) karena
 * nominal aplikasi ini satuan utuh. Logika murni tanpa Android.
 */
final class Money {
    private Money() {}

    static final long MAX_AMOUNT = 999999999999L;
    /** Sentinel masukan tidak valid (termasuk desimal). */
    static final long INVALID = MAX_AMOUNT + 1;

    // kode, simbol, pemisah ribuan, pemisah desimal, simbol di belakang
    private static final String[][] CURRENCIES = {
            {"IDR", "Rp", ".", ",", ""},
            {"USD", "$", ",", ".", ""},
            {"SGD", "S$", ",", ".", ""},
            {"MYR", "RM", ",", ".", ""},
            {"EUR", "€", ".", ",", ""},
            {"JPY", "¥", ",", ".", ""},
            {"GBP", "£", ",", ".", ""},
            {"AUD", "A$", ",", ".", ""},
            {"CNY", "CN¥", ",", ".", ""},
            {"THB", "฿", ",", ".", ""},
            {"PHP", "₱", ",", ".", ""},
            {"VND", "₫", ".", ",", "suffix"},
            {"KRW", "₩", ",", ".", ""},
            {"SAR", "ر.س", ",", ".", ""},
    };

    static String[] codes() {
        String[] out = new String[CURRENCIES.length];
        for (int i = 0; i < CURRENCIES.length; i++) out[i] = CURRENCIES[i][0];
        return out;
    }

    static boolean isSupported(String code) {
        return row(code) != null;
    }

    private static String[] row(String code) {
        if (code != null)
            for (String[] r : CURRENCIES)
                if (r[0].equals(code)) return r;
        return null;
    }

    private static String[] rowOrDefault(String code) {
        String[] r = row(code);
        return r == null ? CURRENCIES[0] : r;
    }

    static String symbol(String code) {
        return rowOrDefault(code)[1];
    }

    static char groupingSep(String code) {
        return rowOrDefault(code)[2].charAt(0);
    }

    static char decimalSep(String code) {
        return rowOrDefault(code)[3].charAt(0);
    }

    /** Mata uang saran mengikuti bahasa antarmuka. */
    static String suggestedForLanguage(String language) {
        if (language == null) return "IDR";
        switch (language) {
            case "ms": return "MYR";
            case "en": return "USD";
            case "es": return "EUR";
            case "id":
            default: return "IDR";
        }
    }

    /** Kelompokkan digit dengan pemisah ribuan mata uang. */
    static String group(String code, long absValue) {
        String digits = Long.toString(absValue);
        char sep = groupingSep(code);
        StringBuilder sb = new StringBuilder();
        int first = digits.length() % 3;
        if (first > 0) sb.append(digits, 0, first);
        for (int i = first; i < digits.length(); i += 3) {
            if (sb.length() > 0) sb.append(sep);
            sb.append(digits, i, i + 3);
        }
        return sb.toString();
    }

    /** Tampilan nominal: simbol + angka berkelompok, 0 desimal. */
    static String format(String code, long value, boolean hidden) {
        String[] r = rowOrDefault(code);
        boolean suffix = "suffix".equals(r[4]);
        String symbol = r[1];
        if (hidden)
            return suffix ? "••••••" + symbol : symbol + " ••••••";
        String number = group(code, Math.abs(value));
        String body = suffix ? number + symbol
                : symbol + (needsSpace(symbol) ? " " : "") + number;
        return value < 0 ? "-" + body : body;
    }

    private static boolean needsSpace(String symbol) {
        // Rp/RM/SAR dibaca lebih enak dengan spasi; $/€/¥ menempel.
        return symbol.length() > 1
                && Character.isLetter(symbol.charAt(0));
    }

    /**
     * Parse masukan nominal satuan utuh secara ketat.
     * Mengembalikan 0 untuk kosong, INVALID (atau -INVALID) untuk
     * masukan tidak valid/terlalu besar/desimal, selain itu nilainya.
     * Simbol/kode mata uang di depan (atau ₫ di belakang) boleh ikut
     * tertempel dari salinan teks.
     */
    static long parse(String code, String rawInput) {
        if (rawInput == null) return 0;
        String raw = rawInput.trim();
        if (raw.isEmpty()) return 0;
        boolean negative = false;
        if (raw.startsWith("-") || raw.startsWith("−")) {
            negative = true;
            raw = raw.substring(1).trim();
        } else if (raw.startsWith("+")) {
            raw = raw.substring(1).trim();
        }
        String[] r = rowOrDefault(code);
        // Buang simbol/kode mata uang yang ikut tertempel.
        if (raw.startsWith(r[1])) raw = raw.substring(r[1].length()).trim();
        else if (raw.length() > 3
                && raw.substring(0, 3).equalsIgnoreCase(r[0]))
            raw = raw.substring(3).trim();
        if (raw.endsWith(r[1]))
            raw = raw.substring(0, raw.length() - r[1].length()).trim();
        if (raw.startsWith("-") || raw.startsWith("−")) {
            negative = true;
            raw = raw.substring(1).trim();
        }
        if (raw.isEmpty()) return invalid(negative);

        char groupSep = groupingSep(code);
        char decSep = decimalSep(code);
        // Desimal ditolak jelas: nominal aplikasi ini satuan utuh.
        if (raw.indexOf(decSep) >= 0) return invalid(negative);
        // Hanya digit dan pemisah ribuan yang sah.
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (!Character.isDigit(c) && c != groupSep)
                return invalid(negative);
        }
        String digits;
        if (raw.indexOf(groupSep) >= 0) {
            // Pengelompokan harus benar: grup pertama 1-3 digit,
            // grup berikutnya tepat 3 digit.
            String[] parts = raw.split(
                    java.util.regex.Pattern.quote(String.valueOf(groupSep)), -1);
            if (parts[0].length() < 1 || parts[0].length() > 3)
                return invalid(negative);
            StringBuilder sb = new StringBuilder(parts[0]);
            for (int i = 1; i < parts.length; i++) {
                if (parts[i].length() != 3) return invalid(negative);
                sb.append(parts[i]);
            }
            digits = sb.toString();
        } else {
            digits = raw;
        }
        digits = digits.replaceFirst("^0+(?!$)", "");
        if (digits.length() > 12) return invalid(negative);
        long value = Long.parseLong(digits);
        if (value > MAX_AMOUNT) return invalid(negative);
        return negative ? -value : value;
    }

    private static long invalid(boolean negative) {
        return negative ? -INVALID : INVALID;
    }

    /** true bila masukan mengandung pemisah desimal mata uang ini. */
    static boolean hasDecimal(String code, String rawInput) {
        if (rawInput == null) return false;
        return rawInput.indexOf(decimalSep(code)) >= 0;
    }

    /** Contoh format benar untuk pesan bantuan, mis. 12.000 / 12,000. */
    static String example(String code) {
        return group(code, 12000);
    }
}
