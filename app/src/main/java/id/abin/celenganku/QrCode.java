package id.abin.celenganku;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Encoder QR Code mandiri (tanpa library): byte mode UTF-8, level
 * koreksi kesalahan M, versi 1-10, mask dipilih dengan skor penalti
 * standar. Dipakai untuk QR "Hubungkan ke Muse" berisi token asisten.
 * Logika murni (tanpa Android) supaya bisa diuji di JVM lokal dan
 * hasil decode-nya diverifikasi scanner standar.
 */
final class QrCode {
    private QrCode() {}

    // Tabel versi 1-10, ECC level M.
    private static final int[] TOTAL_CW = {26, 44, 70, 100, 134, 172, 196, 242, 292, 346};
    private static final int[] DATA_CW = {16, 28, 44, 64, 86, 108, 124, 154, 182, 216};
    private static final int[] ECC_PER_BLOCK = {10, 16, 26, 18, 24, 16, 18, 22, 22, 26};
    // {jumlah blok grup1, data cw per blok grup1, jumlah blok grup2, data cw per blok grup2}
    private static final int[][] BLOCKS = {
            {1, 16, 0, 0}, {1, 28, 0, 0}, {1, 44, 0, 0}, {2, 32, 0, 0},
            {2, 43, 0, 0}, {4, 27, 0, 0}, {4, 31, 0, 0}, {2, 38, 2, 39},
            {3, 36, 2, 37}, {4, 43, 1, 44}};
    private static final int[][] ALIGNMENT = {
            {}, {6, 18}, {6, 22}, {6, 26}, {6, 30}, {6, 34},
            {6, 22, 38}, {6, 24, 42}, {6, 26, 46}, {6, 28, 50}};
    private static final int[] REMAINDER_BITS = {0, 7, 7, 7, 7, 7, 0, 0, 0, 0};

    /** Hasil encode: matriks modul (true = hitam), tanpa quiet zone. */
    static final class Result {
        final boolean[][] modules;
        final int version;
        final int mask;
        Result(boolean[][] modules, int version, int mask) {
            this.modules = modules;
            this.version = version;
            this.mask = mask;
        }
        int size() { return modules.length; }
    }

    /** Payload QR penghubung Muse: teks ringkas dan jelas, dua baris.
     *  Ringkas supaya versi QR kecil (modul besar, mudah dipindai):
     *  token 47 karakter menghasilkan payload 74 karakter (versi 5-M). */
    static String claudePayload(String token) {
        return "CELENGANKU_CLAUDE_TOKEN_V1\n" + token;
    }

    static Result encode(String text) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        int version = -1;
        for (int v = 1; v <= 10; v++) {
            int countBits = v <= 9 ? 8 : 16;
            if (4 + countBits + data.length * 8 <= DATA_CW[v - 1] * 8) {
                version = v;
                break;
            }
        }
        if (version < 0)
            throw new IllegalArgumentException("teks terlalu panjang untuk QR versi 10-M");
        byte[] dataCw = buildDataCodewords(data, version);
        byte[] allCw = addEccAndInterleave(dataCw, version);

        boolean[][] best = null;
        int bestMask = 0;
        int bestPenalty = Integer.MAX_VALUE;
        for (int mask = 0; mask < 8; mask++) {
            boolean[][] m = buildMatrix(allCw, version, mask);
            int penalty = penalty(m);
            if (penalty < bestPenalty) {
                bestPenalty = penalty;
                best = m;
                bestMask = mask;
            }
        }
        return new Result(best, version, bestMask);
    }

    // ---------- bitstream & codeword data ----------
    private static final class BitBuffer {
        final List<Boolean> bits = new ArrayList<>();
        void append(int value, int length) {
            for (int i = length - 1; i >= 0; i--)
                bits.add(((value >>> i) & 1) != 0);
        }
    }

    private static byte[] buildDataCodewords(byte[] data, int version) {
        int capacityBits = DATA_CW[version - 1] * 8;
        BitBuffer bb = new BitBuffer();
        bb.append(0x4, 4); // byte mode
        bb.append(data.length, version <= 9 ? 8 : 16);
        for (byte b : data) bb.append(b & 0xff, 8);
        int terminator = Math.min(4, capacityBits - bb.bits.size());
        bb.append(0, terminator);
        while (bb.bits.size() % 8 != 0) bb.append(0, 1);
        int pad = 0xec;
        while (bb.bits.size() < capacityBits) {
            bb.append(pad, 8);
            pad ^= 0xec ^ 0x11;
        }
        byte[] out = new byte[DATA_CW[version - 1]];
        for (int i = 0; i < bb.bits.size(); i++)
            if (bb.bits.get(i)) out[i / 8] |= (byte) (0x80 >>> (i % 8));
        return out;
    }

    // ---------- Reed-Solomon di GF(256), polinom primitif 0x11d ----------
    private static final int[] GF_EXP = new int[512];
    private static final int[] GF_LOG = new int[256];
    static {
        int x = 1;
        for (int i = 0; i < 255; i++) {
            GF_EXP[i] = x;
            GF_LOG[x] = i;
            x <<= 1;
            if ((x & 0x100) != 0) x ^= 0x11d;
        }
        for (int i = 255; i < 512; i++) GF_EXP[i] = GF_EXP[i - 255];
    }

    private static int gfMul(int a, int b) {
        return (a == 0 || b == 0) ? 0 : GF_EXP[GF_LOG[a] + GF_LOG[b]];
    }

    private static byte[] rsGenerator(int degree) {
        byte[] poly = {1};
        for (int i = 0; i < degree; i++) {
            byte[] next = new byte[poly.length + 1];
            for (int j = 0; j < poly.length; j++) {
                next[j] ^= (byte) gfMul(poly[j] & 0xff, GF_EXP[i]);
                next[j + 1] ^= poly[j];
            }
            poly = next;
        }
        return poly;
    }

    private static byte[] rsEcc(byte[] data, int eccLen) {
        byte[] gen = rsGenerator(eccLen);
        byte[] rem = new byte[eccLen];
        for (byte b : data) {
            int factor = (b ^ rem[0]) & 0xff;
            System.arraycopy(rem, 1, rem, 0, eccLen - 1);
            rem[eccLen - 1] = 0;
            for (int i = 0; i < eccLen; i++)
                rem[i] ^= (byte) gfMul(gen[eccLen - 1 - i] & 0xff, factor);
        }
        return rem;
    }

    private static byte[] addEccAndInterleave(byte[] dataCw, int version) {
        int eccLen = ECC_PER_BLOCK[version - 1];
        int[] spec = BLOCKS[version - 1];
        List<byte[]> dataBlocks = new ArrayList<>();
        List<byte[]> eccBlocks = new ArrayList<>();
        int offset = 0;
        for (int g = 0; g < 2; g++) {
            int count = spec[g * 2];
            int len = spec[g * 2 + 1];
            for (int i = 0; i < count; i++) {
                byte[] block = new byte[len];
                System.arraycopy(dataCw, offset, block, 0, len);
                offset += len;
                dataBlocks.add(block);
                eccBlocks.add(rsEcc(block, eccLen));
            }
        }
        byte[] out = new byte[TOTAL_CW[version - 1]];
        int pos = 0;
        int maxData = Math.max(spec[1], spec[3]);
        for (int i = 0; i < maxData; i++)
            for (byte[] block : dataBlocks)
                if (i < block.length) out[pos++] = block[i];
        for (int i = 0; i < eccLen; i++)
            for (byte[] block : eccBlocks) out[pos++] = block[i];
        return out;
    }

    // ---------- matriks modul ----------
    private static boolean[][] buildMatrix(byte[] allCw, int version, int mask) {
        int size = version * 4 + 17;
        boolean[][] m = new boolean[size][size];
        boolean[][] fn = new boolean[size][size];
        drawFunctionPatterns(m, fn, version);
        placeData(m, fn, allCw, version, mask);
        drawFormatBits(m, fn, mask);
        if (version >= 7) drawVersionBits(m, fn, version);
        return m;
    }

    private static void setFn(boolean[][] m, boolean[][] fn, int x, int y,
                              boolean dark) {
        if (x >= 0 && x < m.length && y >= 0 && y < m.length) {
            m[y][x] = dark;
            fn[y][x] = true;
        }
    }

    private static void drawFunctionPatterns(boolean[][] m, boolean[][] fn,
                                             int version) {
        int size = m.length;
        // Timing
        for (int i = 0; i < size; i++) {
            setFn(m, fn, i, 6, i % 2 == 0);
            setFn(m, fn, 6, i, i % 2 == 0);
        }
        // Finder + separator di tiga sudut
        drawFinder(m, fn, 3, 3);
        drawFinder(m, fn, size - 4, 3);
        drawFinder(m, fn, 3, size - 4);
        // Alignment
        int[] centers = ALIGNMENT[version - 1];
        for (int cy : centers)
            for (int cx : centers) {
                boolean corner = (cx == centers[0] && cy == centers[0])
                        || (cx == centers[0] && cy == centers[centers.length - 1])
                        || (cx == centers[centers.length - 1] && cy == centers[0]);
                if (corner && centers.length > 1
                        && (cx <= 8 || cx >= size - 9)
                        && (cy <= 8 || cy >= size - 9))
                    continue;
                for (int dy = -2; dy <= 2; dy++)
                    for (int dx = -2; dx <= 2; dx++)
                        setFn(m, fn, cx + dx, cy + dy,
                                Math.max(Math.abs(dx), Math.abs(dy)) != 1);
            }
        // Cadangan area format (diisi drawFormatBits) + modul gelap
        for (int i = 0; i < 9; i++) {
            if (!fn[8][i]) setFn(m, fn, i, 8, false);
            if (!fn[i][8]) setFn(m, fn, 8, i, false);
        }
        for (int i = 0; i < 8; i++) {
            setFn(m, fn, size - 1 - i, 8, false);
            setFn(m, fn, 8, size - 1 - i, false);
        }
        setFn(m, fn, 8, size - 8, true); // dark module
        // Cadangan area versi
        if (version >= 7) {
            for (int i = 0; i < 6; i++)
                for (int j = 0; j < 3; j++) {
                    setFn(m, fn, size - 11 + j, i, false);
                    setFn(m, fn, i, size - 11 + j, false);
                }
        }
    }

    private static void drawFinder(boolean[][] m, boolean[][] fn, int cx, int cy) {
        for (int dy = -4; dy <= 4; dy++)
            for (int dx = -4; dx <= 4; dx++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dy));
                setFn(m, fn, cx + dx, cy + dy, dist != 2 && dist != 4);
            }
    }

    private static boolean maskBit(int mask, int x, int y) {
        switch (mask) {
            case 0: return (x + y) % 2 == 0;
            case 1: return y % 2 == 0;
            case 2: return x % 3 == 0;
            case 3: return (x + y) % 3 == 0;
            case 4: return (x / 3 + y / 2) % 2 == 0;
            case 5: return (x * y) % 2 + (x * y) % 3 == 0;
            case 6: return ((x * y) % 2 + (x * y) % 3) % 2 == 0;
            case 7: return ((x + y) % 2 + (x * y) % 3) % 2 == 0;
            default: throw new IllegalArgumentException("mask");
        }
    }

    private static void placeData(boolean[][] m, boolean[][] fn, byte[] allCw,
                                  int version, int mask) {
        int size = m.length;
        int totalBits = allCw.length * 8 + REMAINDER_BITS[version - 1];
        int bitIndex = 0;
        boolean upward = true;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int vert = 0; vert < size; vert++) {
                int y = upward ? size - 1 - vert : vert;
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    if (fn[y][x]) continue;
                    boolean bit = false;
                    if (bitIndex < allCw.length * 8)
                        bit = ((allCw[bitIndex / 8] >>> (7 - bitIndex % 8)) & 1) != 0;
                    if (bitIndex < totalBits && maskBit(mask, x, y)) bit = !bit;
                    m[y][x] = bit;
                    bitIndex++;
                }
            }
            upward = !upward;
        }
    }

    private static int formatBits(int mask) {
        int data = (0b00 << 3) | mask; // ECC M = 00
        int rem = data;
        for (int i = 0; i < 10; i++)
            rem = (rem << 1) ^ ((rem >>> 9) * 0x537);
        return ((data << 10) | (rem & 0x3ff)) ^ 0x5412;
    }

    private static void drawFormatBits(boolean[][] m, boolean[][] fn, int mask) {
        int size = m.length;
        int bits = formatBits(mask);
        for (int i = 0; i < 15; i++) {
            boolean bit = ((bits >>> i) & 1) != 0;
            // Salinan pertama mengelilingi finder kiri atas
            if (i < 6) setFn(m, fn, 8, i, bit);
            else if (i == 6) setFn(m, fn, 8, 7, bit);
            else if (i == 7) setFn(m, fn, 8, 8, bit);
            else if (i == 8) setFn(m, fn, 7, 8, bit);
            else setFn(m, fn, 14 - i, 8, bit);
            // Salinan kedua terpisah di kanan atas + kiri bawah
            if (i < 8) setFn(m, fn, size - 1 - i, 8, bit);
            else setFn(m, fn, 8, size - 15 + i, bit);
        }
        setFn(m, fn, 8, size - 8, true); // dark module
    }

    private static void drawVersionBits(boolean[][] m, boolean[][] fn, int version) {
        int size = m.length;
        int rem = version;
        for (int i = 0; i < 12; i++)
            rem = (rem << 1) ^ ((rem >>> 11) * 0x1f25);
        int bits = (version << 12) | (rem & 0xfff);
        for (int i = 0; i < 18; i++) {
            boolean bit = ((bits >>> i) & 1) != 0;
            setFn(m, fn, size - 11 + i % 3, i / 3, bit);
            setFn(m, fn, i / 3, size - 11 + i % 3, bit);
        }
    }

    // ---------- skor penalti pemilihan mask (standar QR) ----------
    private static int penalty(boolean[][] m) {
        int size = m.length;
        int score = 0;
        // Aturan 1: deretan modul sama warna >= 5
        for (int y = 0; y < size; y++) {
            score += runPenalty(m[y]);
            boolean[] col = new boolean[size];
            for (int x = 0; x < size; x++) col[x] = m[x][y];
            score += runPenalty(col);
        }
        // Aturan 2: blok 2x2 sama warna
        for (int y = 0; y < size - 1; y++)
            for (int x = 0; x < size - 1; x++)
                if (m[y][x] == m[y][x + 1] && m[y][x] == m[y + 1][x]
                        && m[y][x] == m[y + 1][x + 1])
                    score += 3;
        // Aturan 3: pola mirip finder 1:1:3:1:1 dengan ruang kosong
        for (int y = 0; y < size; y++)
            for (int x = 0; x < size; x++) {
                if (x + 6 < size && isFinderLike(m, x, y, 1, 0)
                        && (x + 10 < size && allLight(m, x + 7, y, 1, 0, 4)
                            || x - 4 >= 0 && allLight(m, x - 4, y, 1, 0, 4)))
                    score += 40;
                if (y + 6 < size && isFinderLike(m, x, y, 0, 1)
                        && (y + 10 < size && allLight(m, x, y + 7, 0, 1, 4)
                            || y - 4 >= 0 && allLight(m, x, y - 4, 0, 1, 4)))
                    score += 40;
            }
        // Aturan 4: proporsi modul gelap
        int dark = 0;
        for (boolean[] row : m) for (boolean b : row) if (b) dark++;
        double percent = dark * 100.0 / (size * size);
        int lower = (int) (Math.floor(percent / 5) * 5);
        int upper = lower + 5;
        score += Math.min(Math.abs(lower - 50), Math.abs(upper - 50)) / 5 * 10;
        return score;
    }

    private static int runPenalty(boolean[] line) {
        int score = 0;
        int run = 1;
        for (int i = 1; i <= line.length; i++) {
            if (i < line.length && line[i] == line[i - 1]) {
                run++;
            } else {
                if (run >= 5) score += 3 + (run - 5);
                run = 1;
            }
        }
        return score;
    }

    private static boolean isFinderLike(boolean[][] m, int x, int y, int dx, int dy) {
        // Pola gelap-terang-gelap-gelap-gelap-terang-gelap
        boolean[] pat = {true, false, true, true, true, false, true};
        for (int i = 0; i < 7; i++)
            if (m[y + dy * i][x + dx * i] != pat[i]) return false;
        return true;
    }

    private static boolean allLight(boolean[][] m, int x, int y, int dx, int dy,
                                    int count) {
        for (int i = 0; i < count; i++) {
            int px = x + dx * i, py = y + dy * i;
            if (px < 0 || py < 0 || px >= m.length || py >= m.length) return false;
            if (m[py][px]) return false;
        }
        return true;
    }
}
