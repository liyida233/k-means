package wif3011.kmean;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ExecutorKMeans {
    public KMeansResult run(double[][] data, int k, int maxIterations, double epsilon, int threadCount, long seed) {
        long startTime = System.currentTimeMillis();
        int points = data.length;
        int[] labels = new int[points];
        double[][] centroids = KMeansUtils.initialCentroids(data, k, seed);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        int iteration;
        try {
            for (iteration = 0; iteration < maxIterations; iteration++) {
                List<Future<WorkerResult>> futures = new ArrayList<>();

                for (int t = 0; t < threadCount; t++) {
                    final int start = t * points / threadCount;
                    final int end = (t + 1) * points / threadCount;
                    final double[][] currentCentroids = centroids;

                    Callable<WorkerResult> task = () -> assignPoints(data, labels, currentCentroids, k, start, end);
                    futures.add(executor.submit(task));
                }

                WorkerResult[] results = getResults(futures);
                double[][] newCentroids = combineResults(centroids, results);

                if (KMeansUtils.centroidShift(centroids, newCentroids) <= epsilon) {
                    centroids = newCentroids;
                    iteration++;
                    break;
                }
                centroids = newCentroids;
            }
        } finally {
            executor.shutdown();
        }

        long timeMs = System.currentTimeMillis() - startTime;
        double sse = KMeansUtils.calculateSSE(data, labels, centroids);
        return new KMeansResult(centroids, labels, iteration, sse, timeMs);
    }

    private WorkerResult assignPoints(double[][] data, int[] labels, double[][] centroids, int k, int start, int end) {
        int dimensions = data[0].length;
        WorkerResult result = new WorkerResult(k, dimensions);

        for (int i = start; i < end; i++) {
            int cluster = KMeansUtils.nearestCentroid(data[i], centroids);
            labels[i] = cluster;
            result.counts[cluster]++;

            for (int d = 0; d < dimensions; d++) {
                result.sums[cluster][d] += data[i][d];
            }
        }

        return result;
    }

    private WorkerResult[] getResults(List<Future<WorkerResult>> futures) {
        WorkerResult[] results = new WorkerResult[futures.size()];
        try {
            for (int i = 0; i < futures.size(); i++) {
                results[i] = futures.get(i).get();
            }
            return results;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private double[][] combineResults(double[][] oldCentroids, WorkerResult[] results) {
        int k = oldCentroids.length;
        int dimensions = oldCentroids[0].length;
        double[][] newCentroids = new double[k][dimensions];

        for (int c = 0; c < k; c++) {
            int totalCount = 0;
            double[] totalSum = new double[dimensions];

            for (WorkerResult result : results) {
                totalCount += result.counts[c];
                for (int d = 0; d < dimensions; d++) {
                    totalSum[d] += result.sums[c][d];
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

    private static class WorkerResult {
        double[][] sums;
        int[] counts;

        WorkerResult(int k, int dimensions) {
            sums = new double[k][dimensions];
            counts = new int[k];
        }
    }
}
