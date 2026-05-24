package wif3011.kmean;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

public class Benchmark {
    private static final int[] DATA_SIZES = {10000, 100000};
    private static final int[] DIMENSIONS = {2, 10};
    private static final int[] K_VALUES = {3, 5};
    private static final int[] THREADS = {2, 4};

    private static final int MAX_ITERATIONS = 100;
    private static final double EPSILON = 0.0001;
    private static final long SEED = 42;

    public static void main(String[] args) throws IOException {
        new java.io.File("results").mkdirs();

        try (PrintWriter writer = new PrintWriter(new FileWriter("results/benchmark.csv"))) {
            writer.println("algorithm,points,dimensions,k,threads,iterations,timeMs,memoryMB,sse");

            for (int size : DATA_SIZES) {
                for (int dimension : DIMENSIONS) {
                    for (int k : K_VALUES) {
                        System.out.println("Dataset: points=" + size + ", dimensions=" + dimension + ", k=" + k);
                        double[][] data = KMeansUtils.generateData(size, dimension, k, SEED);

                        runSequential(writer, data, size, dimension, k);

                        for (int threadCount : THREADS) {
                            runThread(writer, data, size, dimension, k, threadCount);
                            runExecutor(writer, data, size, dimension, k, threadCount);
                        }
                    }
                }
            }
        }

        System.out.println("Benchmark finished. Results saved to results/benchmark.csv");
    }

    private static void runSequential(PrintWriter writer, double[][] data, int size, int dimension, int k) {
        KMeansResult result = new SequentialKMeans().run(data, k, MAX_ITERATIONS, EPSILON, SEED);
        printAndSave(writer, "Sequential", size, dimension, k, 1, result);
    }

    private static void runThread(PrintWriter writer, double[][] data, int size, int dimension, int k, int threads) {
        KMeansResult result = new ThreadKMeans().run(data, k, MAX_ITERATIONS, EPSILON, threads, SEED);
        printAndSave(writer, "ManualThread", size, dimension, k, threads, result);
    }

    private static void runExecutor(PrintWriter writer, double[][] data, int size, int dimension, int k, int threads) {
        KMeansResult result = new ExecutorKMeans().run(data, k, MAX_ITERATIONS, EPSILON, threads, SEED);
        printAndSave(writer, "ExecutorService", size, dimension, k, threads, result);
    }

    private static void printAndSave(PrintWriter writer, String algorithm, int size, int dimension, int k, int threads, KMeansResult result) {
        String line = algorithm + "," + size + "," + dimension + "," + k + "," + threads + ","
                + result.iterations + "," + result.timeMs + ","
                + String.format(Locale.US, "%.2f", KMeansUtils.usedMemoryMB()) + ","
                + String.format(Locale.US, "%.2f", result.sse);

        System.out.println(line);
        writer.println(line);
        writer.flush();
    }
}
