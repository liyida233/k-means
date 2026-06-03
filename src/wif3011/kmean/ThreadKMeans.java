package wif3011.kmean;

public class ThreadKMeans {
    public KMeansResult run(double[][] data, int k, int maxIterations, double epsilon, int threadCount, long seed) {
        long startTime = System.nanoTime();
        int points = data.length;
        int dimensions = data[0].length;
        int[] labels = new int[points];
        double[][] centroids = KMeansUtils.initialCentroids(data, k, seed);

        int iteration;
        for (iteration = 0; iteration < maxIterations; iteration++) {
            double[][][] localSums = new double[threadCount][k][dimensions];
            int[][] localCounts = new int[threadCount][k];
            Thread[] threads = new Thread[threadCount];

            for (int t = 0; t < threadCount; t++) {
                final int threadId = t;
                final int start = t * points / threadCount;
                final int end = (t + 1) * points / threadCount;
                final double[][] currentCentroids = centroids;

                threads[t] = new Thread(() -> {
                    for (int i = start; i < end; i++) {
                        int cluster = KMeansUtils.nearestCentroid(data[i], currentCentroids);
                        labels[i] = cluster;
                        localCounts[threadId][cluster]++;

                        for (int d = 0; d < dimensions; d++) {
                            localSums[threadId][cluster][d] += data[i][d];
                        }
                    }
                });
                threads[t].start();
            }

            waitForThreads(threads);

            double[][] newCentroids = combineResults(centroids, localSums, localCounts);
            if (KMeansUtils.centroidShift(centroids, newCentroids) <= epsilon) {
                centroids = newCentroids;
                iteration++;
                break;
            }
            centroids = newCentroids;
        }

        double timeMs = (System.nanoTime() - startTime) / 1_000_000.0;
        double sse = KMeansUtils.calculateSSE(data, labels, centroids);
        return new KMeansResult(centroids, labels, iteration, sse, timeMs);
    }

    private void waitForThreads(Thread[] threads) {
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }
    }

    private double[][] combineResults(double[][] oldCentroids, double[][][] localSums, int[][] localCounts) {
        int threadCount = localSums.length;
        int k = oldCentroids.length;
        int dimensions = oldCentroids[0].length;
        double[][] newCentroids = new double[k][dimensions];

        for (int c = 0; c < k; c++) {
            int totalCount = 0;
            double[] totalSum = new double[dimensions];

            for (int t = 0; t < threadCount; t++) {
                totalCount += localCounts[t][c];
                for (int d = 0; d < dimensions; d++) {
                    totalSum[d] += localSums[t][c][d];
                }
            }

            for (int d = 0; d < dimensions; d++) {
                if (totalCount == 0) {
                    newCentroids[c][d] = oldCentroids[c][d];
                } else {
                    newCentroids[c][d] = totalSum[d] / totalCount;
                }
            }
        }

        return newCentroids;
    }
}
