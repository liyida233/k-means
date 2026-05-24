package wif3011.kmean;

import java.util.Random;

public class KMeansUtils {
    public static double[][] generateData(int points, int dimensions, int k, long seed) {
        Random random = new Random(seed);
        double[][] centers = new double[k][dimensions];
        double[][] data = new double[points][dimensions];

        for (int c = 0; c < k; c++) {
            for (int d = 0; d < dimensions; d++) {
                centers[c][d] = random.nextDouble() * 200 - 100;
            }
        }

        for (int i = 0; i < points; i++) {
            int cluster = i % k;
            for (int d = 0; d < dimensions; d++) {
                data[i][d] = centers[cluster][d] + random.nextGaussian() * 8;
            }
        }

        return data;
    }

    public static double[][] initialCentroids(double[][] data, int k, long seed) {
        Random random = new Random(seed);
        double[][] centroids = new double[k][data[0].length];
        boolean[] used = new boolean[data.length];

        for (int c = 0; c < k; c++) {
            int index;
            do {
                index = random.nextInt(data.length);
            } while (used[index]);

            used[index] = true;
            for (int d = 0; d < data[0].length; d++) {
                centroids[c][d] = data[index][d];
            }
        }

        return centroids;
    }

    public static int nearestCentroid(double[] point, double[][] centroids) {
        int nearest = 0;
        double bestDistance = distanceSquared(point, centroids[0]);

        for (int c = 1; c < centroids.length; c++) {
            double distance = distanceSquared(point, centroids[c]);
            if (distance < bestDistance) {
                bestDistance = distance;
                nearest = c;
            }
        }

        return nearest;
    }

    public static double distanceSquared(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return sum;
    }

    public static double calculateSSE(double[][] data, int[] labels, double[][] centroids) {
        double sse = 0;
        for (int i = 0; i < data.length; i++) {
            sse += distanceSquared(data[i], centroids[labels[i]]);
        }
        return sse;
    }

    public static double centroidShift(double[][] oldCentroids, double[][] newCentroids) {
        double maxShift = 0;
        for (int c = 0; c < oldCentroids.length; c++) {
            maxShift = Math.max(maxShift, distanceSquared(oldCentroids[c], newCentroids[c]));
        }
        return Math.sqrt(maxShift);
    }

    public static double usedMemoryMB() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / 1024.0 / 1024.0;
    }
}
