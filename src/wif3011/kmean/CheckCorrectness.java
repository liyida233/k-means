package wif3011.kmean;

public class CheckCorrectness {
    public static void main(String[] args) {
        double[][] data = KMeansUtils.generateData(2000, 4, 3, 42);

        KMeansResult sequential = new SequentialKMeans().run(data, 3, 100, 0.0001, 42);
        KMeansResult thread = new ThreadKMeans().run(data, 3, 100, 0.0001, 4, 42);
        KMeansResult executor = new ExecutorKMeans().run(data, 3, 100, 0.0001, 4, 42);

        System.out.println("Sequential SSE: " + sequential.sse);
        System.out.println("Manual Thread SSE: " + thread.sse);
        System.out.println("ExecutorService SSE: " + executor.sse);

        if (Math.abs(sequential.sse - thread.sse) > 0.001 || Math.abs(sequential.sse - executor.sse) > 0.001) {
            throw new RuntimeException("Different implementations produced different results.");
        }

        System.out.println("Correctness check passed.");
    }
}
