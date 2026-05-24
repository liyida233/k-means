package wif3011.kmean;

public class SequentialKMeans {
    public KMeansResult run(double[][] data, int k, int maxIterations, double epsilon, long seed) {
        long startTime = System.currentTimeMillis();
        int points = data.length;
        int dimensions = data[0].length;
        int[] labels = new int[points];
        double[][] centroids = KMeansUtils.initialCentroids(data, k, seed);

        int iteration;
        for (iteration = 0; iteration < maxIterations; iteration++) {
            double[][] sums = new double[k][dimensions];
            int[] counts = new int[k];

            for (int i = 0; i < points; i++) {
                int cluster = KMeansUtils.nearestCentroid(data[i], centroids);
                labels[i] = cluster;
                counts[cluster]++;

                for (int d = 0; d < dimensions; d++) {
                    sums[cluster][d] += data[i][d];
                }
            }

            double[][] newCentroids = updateCentroids(centroids, sums, counts);
            if (KMeansUtils.centroidShift(centroids, newCentroids) <= epsilon) {
                centroids = newCentroids;
                iteration++;
                break;
            }
            centroids = newCentroids;
        }

        long timeMs = System.currentTimeMillis() - startTime;
        double sse = KMeansUtils.calculateSSE(data, labels, centroids);
        return new KMeansResult(centroids, labels, iteration, sse, timeMs);
    }

    private double[][] updateCentroids(double[][] oldCentroids, double[][] sums, int[] counts) {
        int k = oldCentroids.length;
        int dimensions = oldCentroids[0].length;
        double[][] newCentroids = new double[k][dimensions];

        for (int c = 0; c < k; c++) {
            for (int d = 0; d < dimensions; d++) {
                if (counts[c] == 0) {
                    newCentroids[c][d] = oldCentroids[c][d];
                } else {
                    newCentroids[c][d] = sums[c][d] / counts[c];
                }
            }
        }

        return newCentroids;
    }
}
