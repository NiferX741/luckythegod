package fr.niferx.lucky.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Giant wool spitz. Coordinates are relative to the ground block under the pedestal.
 * +Z is the face. Chests face that way. Spawners sit on the four corners.
 */
public final class LuckyStatuePlan {
    public enum Kind {
        WHITE, PINK, BLACK, RED, YELLOW, STONE, CHEST, SPAWNER
    }

    public static final class Voxel {
        public final int x;
        public final int y;
        public final int z;
        public final Kind kind;

        public Voxel(int x, int y, int z, Kind kind) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.kind = kind;
        }
    }

    private static final int PACK = (1 << 21) - 1;
    private static List<Voxel> voxels;

    private LuckyStatuePlan() {
    }

    public static List<Voxel> voxels() {
        if (voxels == null) {
            voxels = build();
        }
        return voxels;
    }

    private static List<Voxel> build() {
        Map<Long, Kind> cells = new HashMap<Long, Kind>();
        for (int x = -12; x <= 12; x++) {
            for (int z = -13; z <= 13; z++) {
                put(cells, x, 0, z, Kind.STONE);
                put(cells, x, 1, z, Kind.STONE);
            }
        }
        cylinder(cells, -4.2, 4.2, 2, 6, 1.7, Kind.WHITE);
        cylinder(cells, 4.2, 4.2, 2, 6, 1.7, Kind.WHITE);
        cylinder(cells, -4.2, -4.6, 2, 6, 1.7, Kind.WHITE);
        cylinder(cells, 4.2, -4.6, 2, 6, 1.7, Kind.WHITE);
        ellipsoid(cells, 0, 11, 0, 8.2, 5.6, 7.2, Kind.WHITE);
        ellipsoid(cells, 0, 12.2, 6.2, 6.6, 3.4, 3.4, Kind.WHITE);
        ellipsoid(cells, 0, 17.2, 6.4, 4.5, 4.2, 4.3, Kind.WHITE);
        ellipsoid(cells, 0, 15.6, 10.2, 1.9, 1.35, 2.2, Kind.WHITE);
        ellipsoid(cells, 0, 13.2, -7.2, 1.9, 1.9, 1.9, Kind.WHITE);
        ellipsoid(cells, 0, 16.2, -6.4, 2.2, 2.2, 2.2, Kind.WHITE);
        ellipsoid(cells, 0, 18.6, -4.2, 2.4, 2.3, 2.3, Kind.WHITE);
        ellipsoid(cells, 0, 19.2, -1.6, 2.0, 1.9, 1.9, Kind.WHITE);
        cone(cells, 3.2, 20.2, 5.6, 4.4, 27.0, 5.0, 1.5, 0.45, Kind.WHITE);
        cone(cells, -3.2, 20.2, 5.6, -4.4, 27.0, 5.0, 1.5, 0.45, Kind.WHITE);
        cone(cells, 3.0, 20.4, 6.3, 4.0, 26.0, 5.8, 0.8, 0.3, Kind.PINK);
        cone(cells, -3.0, 20.4, 6.3, -4.0, 26.0, 5.8, 0.8, 0.3, Kind.PINK);
        ellipsoid(cells, 0, 14.5, 11.4, 0.8, 0.4, 0.9, Kind.PINK);
        for (int x = -8; x <= 8; x++) {
            for (int y = 13; y <= 15; y++) {
                for (int z = 2; z <= 10; z++) {
                    long packed = key(x, y, z);
                    if (!cells.containsKey(packed)) {
                        continue;
                    }
                    double dx = x;
                    double dy = y - 14.2;
                    double dz = z - 5.0;
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    if (dist >= 2.6 && dist <= 4.4 && Math.abs(dy) <= 1.2 && z >= 4) {
                        cells.put(packed, Kind.RED);
                    }
                }
            }
        }
        ellipsoid(cells, 0, 12.2, 9.2, 0.7, 1.15, 0.4, Kind.YELLOW);
        ellipsoid(cells, -1.6, 17.8, 10.2, 0.7, 0.75, 0.55, Kind.BLACK);
        ellipsoid(cells, 1.6, 17.8, 10.2, 0.7, 0.75, 0.55, Kind.BLACK);
        ellipsoid(cells, 0, 15.9, 12.15, 0.7, 0.55, 0.55, Kind.BLACK);
        put(cells, -6, 1, 13, Kind.CHEST);
        put(cells, 0, 1, 13, Kind.CHEST);
        put(cells, 6, 1, 13, Kind.CHEST);
        put(cells, -10, 2, 10, Kind.SPAWNER);
        put(cells, 10, 2, 10, Kind.SPAWNER);
        put(cells, -10, 2, -11, Kind.SPAWNER);
        put(cells, 10, 2, -11, Kind.SPAWNER);

        List<Voxel> list = new ArrayList<Voxel>();
        Kind[] order = Kind.values();
        for (int pass = 0; pass < order.length; pass++) {
            Kind kind = order[pass];
            for (Map.Entry<Long, Kind> entry : cells.entrySet()) {
                if (entry.getValue() != kind) {
                    continue;
                }
                long packed = entry.getKey().longValue();
                int x = (int) ((packed >> 42) & PACK) - 64;
                int y = (int) ((packed >> 21) & PACK) - 64;
                int z = (int) (packed & PACK) - 64;
                list.add(new Voxel(x, y, z, kind));
            }
        }
        return list;
    }

    private static long key(int x, int y, int z) {
        return ((long) (x + 64) << 42) | ((long) (y + 64) << 21) | (z + 64L);
    }

    private static void put(Map<Long, Kind> cells, int x, int y, int z, Kind kind) {
        cells.put(Long.valueOf(key(x, y, z)), kind);
    }

    private static void ellipsoid(Map<Long, Kind> cells, double cx, double cy, double cz, double rx, double ry, double rz, Kind kind) {
        int x0 = (int) Math.floor(cx - rx - 1);
        int x1 = (int) Math.ceil(cx + rx + 1);
        int y0 = (int) Math.floor(cy - ry - 1);
        int y1 = (int) Math.ceil(cy + ry + 1);
        int z0 = (int) Math.floor(cz - rz - 1);
        int z1 = (int) Math.ceil(cz + rz + 1);
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    double dx = (x + 0.5 - cx) / rx;
                    double dy = (y + 0.5 - cy) / ry;
                    double dz = (z + 0.5 - cz) / rz;
                    if (dx * dx + dy * dy + dz * dz <= 1.0) {
                        put(cells, x, y, z, kind);
                    }
                }
            }
        }
    }

    private static void cylinder(Map<Long, Kind> cells, double cx, double cz, int y0, int y1, double r, Kind kind) {
        int x0 = (int) Math.floor(cx - r - 1);
        int x1 = (int) Math.ceil(cx + r + 1);
        int z0 = (int) Math.floor(cz - r - 1);
        int z1 = (int) Math.ceil(cz + r + 1);
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    double dx = x + 0.5 - cx;
                    double dz = z + 0.5 - cz;
                    if (dx * dx + dz * dz <= r * r) {
                        put(cells, x, y, z, kind);
                    }
                }
            }
        }
    }

    private static void cone(Map<Long, Kind> cells, double bx, double by, double bz, double tx, double ty, double tz, double br, double tr, Kind kind) {
        int steps = (int) (Math.abs(ty - by) + Math.abs(tx - bx) + Math.abs(tz - bz)) + 2;
        int n = steps * 3;
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            double cx = bx + (tx - bx) * t;
            double cy = by + (ty - by) * t;
            double cz = bz + (tz - bz) * t;
            double r = br + (tr - br) * t;
            double rx = Math.max(r, 0.55);
            double rz = Math.max(r * 0.75, 0.45);
            ellipsoid(cells, cx, cy, cz, rx, rx, rz, kind);
        }
    }
}
