package io.twoyi.location.lspatch;

import java.util.Random;

/** Punto fijo y su variación natural. Para cambiar de lugar, edita LAT y LON y vuelve a compilar. */
final class FixedPoint {

    static final double LAT = -12.004673;
    static final double LON = -77.071536;

    private static final double MIN_M = 1.0;
    private static final double MAX_M = 2.0;
    private static final long SLOT_MS = 10_000;
    private static final double METERS_PER_DEG = 111320.0;

    private FixedPoint() {
    }

    /**
     * Posición {lat, lon} para un instante. Cada 10 s hay un destino aleatorio a 1–2 m del punto y se
     * avanza suavemente entre destinos. Depende solo de la hora: todos los proveedores y procesos coinciden.
     */
    static double[] at(long timeMs) {
        long slot = Math.floorDiv(timeMs, SLOT_MS);
        double f = Math.floorMod(timeMs, SLOT_MS) / (double) SLOT_MS;
        f = f * f * (3 - 2 * f);
        double[] a = target(slot);
        double[] b = target(slot + 1);
        double northM = a[0] + (b[0] - a[0]) * f;
        double eastM = a[1] + (b[1] - a[1]) * f;
        return new double[]{
                LAT + northM / METERS_PER_DEG,
                LON + eastM / (METERS_PER_DEG * Math.cos(Math.toRadians(LAT)))};
    }

    private static double[] target(long slot) {
        Random r = new Random(slot * 0x9E3779B97F4A7C15L);
        double angle = r.nextDouble() * 2 * Math.PI;
        double dist = MIN_M + r.nextDouble() * (MAX_M - MIN_M);
        return new double[]{dist * Math.cos(angle), dist * Math.sin(angle)};
    }
}
