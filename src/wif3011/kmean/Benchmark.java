package wif3011.kmean;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.io.File;
public class Benchmark {
    private static final int[] DATA_SIZES = {10000, 100000, 1000000};
    private static final int[] DIMENSIONS = {2, 10};
    private static final int[] K_VALUES = {3, 5};
    private static final int[] THREADS = {1, 2, 4, 8};

    private static final int MAX_ITERATIONS = 100;
    private static final double EPSILON = 0.0001;
    private static final long SEED = 42;
    private static final int RUNS = 5;
    public static void main(String[] args) throws IOException {
        File resultDir = new File("results");

        if (!resultDir.exists()) {
            boolean created = resultDir.mkdirs();
        }
        System.out.println("Warming up JVM...");

        double[][] warmup =
                KMeansUtils.generateData(
                        1000,
                        2,
                        3,
                        SEED);

        new SequentialKMeans().run(
                warmup,
                3,
                10,
                EPSILON,
                SEED);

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

    private static void runSequential(
            PrintWriter writer,
            double[][] data,
            int size,
            int dimension,
            int k) {

        double totalTime = 0;
        double totalSse = 0;
        int totalIterations = 0;

        for (int i = 0; i < RUNS; i++) {

            KMeansResult result =
                    new SequentialKMeans().run(
                            data,
                            k,
                            MAX_ITERATIONS,
                            EPSILON,
                            SEED);

            totalTime += result.timeMs;
            totalSse += result.sse;
            totalIterations += result.iterations;
        }

        int avgIterations = totalIterations / RUNS;
        double avgTime = totalTime / RUNS;
        double avgSse = totalSse / RUNS;

        printAndSave(
                writer,
                "Sequential",
                size,
                dimension,
                k,
                1,
                avgIterations,
                avgTime,
                avgSse);
    }

    private static void runThread(
            PrintWriter writer,
            double[][] data,
            int size,
            int dimension,
            int k,
            int threads) {

        double totalTime = 0;
        double totalSse = 0;
        int totalIterations = 0;

        for (int i = 0; i < RUNS; i++) {

            KMeansResult result =
                    new ThreadKMeans().run(
                            data,
                            k,
                            MAX_ITERATIONS,
                            EPSILON,
                            threads,
                            SEED);

            totalTime += result.timeMs;
            totalSse += result.sse;
            totalIterations += result.iterations;
        }

        int avgIterations = totalIterations / RUNS;
        double avgTime = totalTime / RUNS;
        double avgSse = totalSse / RUNS;

        printAndSave(
                writer,
                "ManualThread",
                size,
                dimension,
                k,
                threads,
                avgIterations,
                avgTime,
                avgSse);
    }

    private static void runExecutor(
            PrintWriter writer,
            double[][] data,
            int size,
            int dimension,
            int k,
            int threads) {

        double totalTime = 0;
        double totalSse = 0;
        int totalIterations = 0;

        for (int i = 0; i < RUNS; i++) {

            KMeansResult result =
                    new ExecutorKMeans().run(
                            data,
                            k,
                            MAX_ITERATIONS,
                            EPSILON,
                            threads,
                            SEED);

            totalTime += result.timeMs;
            totalSse += result.sse;
            totalIterations += result.iterations;
        }

        int avgIterations = totalIterations / RUNS;
        double avgTime = totalTime / RUNS;
        double avgSse = totalSse / RUNS;

        printAndSave(
                writer,
                "ExecutorService",
                size,
                dimension,
                k,
                threads,
                avgIterations,
                avgTime,
                avgSse);
    }

    private static void printAndSave(
            PrintWriter writer,
            String algorithm,
            int size,
            int dimension,
            int k,
            int threads,
            int iterations,
            double timeMs,
            double sse) {

        String line =
                algorithm + "," +
                        size + "," +
                        dimension + "," +
                        k + "," +
                        threads + "," +
                        iterations + "," +
                        String.format(Locale.US, "%.3f", timeMs) + "," +
                        String.format(Locale.US, "%.2f",
                                KMeansUtils.usedMemoryMB()) + "," +
                        String.format(Locale.US, "%.2f",
                                sse);

        System.out.println(line);
        writer.println(line);
        writer.flush();
    }

}
