package endfinder;

import java.util.*;

/** Predicts end city positions from the world seed (vanilla placement + End island noise). */
public class Finder {
    public record City(int x, int z) {
        public int distance(double px, double pz) { return (int) Math.hypot(x - px, z - pz); }
    }
    private final int[] p = new int[256];
    private static final int[][] G = {{1,1},{-1,1},{1,-1},{-1,-1},{1,0},{-1,0},{1,0},{-1,0},{0,1},{0,-1},{0,1},{0,-1}};

    private Finder(long seed) {
        Random r = new Random(seed);
        for (int i = 0; i < 17292; i++) r.nextInt();
        r.nextDouble(); r.nextDouble(); r.nextDouble();
        for (int i = 0; i < 256; i++) p[i] = i;
        for (int i = 0; i < 256; i++) {
            int j = r.nextInt(256 - i) + i, t = p[i]; p[i] = p[j]; p[j] = t;
        }
    }
    private int perm(int i) { return p[i & 255]; }
    private double corner(int g, double x, double y) {
        double t = 0.5 - x * x - y * y;
        return t < 0 ? 0 : t * t * t * t * (G[g][0] * x + G[g][1] * y);
    }
    private double noise(double x, double y) {
        double f = 0.5 * (Math.sqrt(3) - 1), g = (3 - Math.sqrt(3)) / 6;
        double s = (x + y) * f;
        int i = (int) Math.floor(x + s), j = (int) Math.floor(y + s);
        double t = (i + j) * g, a = x - (i - t), b = y - (j - t);
        int i1 = a > b ? 1 : 0, j1 = 1 - i1, ii = i & 255, jj = j & 255;
        return 70 * (corner(perm(ii + perm(jj)) % 12, a, b)
                + corner(perm(ii + i1 + perm(jj + j1)) % 12, a - i1 + g, b - j1 + g)
                + corner(perm(ii + 1 + perm(jj + 1)) % 12, a - 1 + 2 * g, b - 1 + 2 * g));
    }
    private float height(int x, int z) {
        int k = x / 2, l = z / 2, m = x % 2, n = z % 2;
        float f = Math.max(-100, Math.min(80, 100 - (float) Math.sqrt(x * x + z * z) * 8));
        for (int o = -12; o <= 12; o++) for (int q = -12; q <= 12; q++) {
            long a = k + o, b = l + q;
            if (a * a + b * b > 4096 && noise(a, b) < -0.9f) {
                float size = (Math.abs((float) a) * 3439 + Math.abs((float) b) * 147) % 13 + 9;
                float h = m - o * 2, s = n - q * 2;
                f = Math.max(f, Math.max(-100, Math.min(80, 100 - (float) Math.sqrt(h * h + s * s) * size)));
            }
        }
        return (f - 8) / 128;
    }
    public static List<City> find(long seed) {
        Finder finder = new Finder(seed);
        List<City> out = new ArrayList<>();
        for (int rx = -32; rx <= 31; rx++) for (int rz = -32; rz <= 31; rz++) {
            Random r = new Random(rx * 341873128712L + rz * 132897987541L + seed + 10387313);
            int cx = rx * 20 + (r.nextInt(9) + r.nextInt(9)) / 2;
            int cz = rz * 20 + (r.nextInt(9) + r.nextInt(9)) / 2;
            int x = cx * 16 + 8, z = cz * 16 + 8;
            if (Math.abs(x) > 10000 || Math.abs(z) > 10000) continue;
            if ((long) cx * cx + (long) cz * cz <= 4096) continue;
            if (finder.height(cx * 2 + 1, cz * 2 + 1) >= -0.0625f) out.add(new City(x, z));
        }
        return out;
    }
}
