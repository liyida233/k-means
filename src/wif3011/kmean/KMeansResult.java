package wif3011.kmean;

public class KMeansResult {
    public final double[][] centroids;
    public final int[] labels;
    public final int iterations;
    public final double sse;
    public final double timeMs;

    public KMeansResult(double[][] centroids, int[] labels, int iterations, double sse, double timeMs) {
        this.centroids = centroids;
        this.labels = labels;
        this.iterations = iterations;
        this.sse = sse;
        this.timeMs = timeMs;
    }
}
