# WIF3011 K-Means Project

This is a simple Java 17 project for the WIF3011 group assignment. It implements exactly the three required versions:

- Version 1: Sequential K-Means
- Version 2: Concurrent K-Means using manual `Thread` and `join()`
- Version 3: Parallel K-Means using `ExecutorService`

No Maven or external library is needed.

## Folder Structure

```text
src/wif3011/kmean/
  SequentialKMeans.java      Sequential implementation
  ThreadKMeans.java          Manual thread implementation
  ExecutorKMeans.java        ExecutorService implementation
  KMeansUtils.java           Shared helper methods and random data generation
  KMeansResult.java          Stores clustering result
  Benchmark.java             Runs performance experiments and writes CSV
  CheckCorrectness.java      Checks whether all versions produce similar results
```

## Compile

```powershell
javac -encoding UTF-8 -d out src\wif3011\kmean\*.java
```

## Check Correctness

```powershell
java -cp out wif3011.kmean.CheckCorrectness
```

Expected ending:

```text
Correctness check passed.
```

## Run Benchmark

```powershell
java -Xmx4g -cp out wif3011.kmean.Benchmark
```

The benchmark result will be saved to:

```text
results/benchmark.csv
```

## Change Experiment Settings

Edit the arrays at the top of `src/wif3011/kmean/Benchmark.java`:

```java
private static final int[] DATA_SIZES = {10000, 100000, 1000000};
private static final int[] DIMENSIONS = {2, 10};
private static final int[] K_VALUES = {3, 5};
private static final int[] THREADS = {1, 2, 4, 8};
private static final int RUNS = 5;
```

The current benchmark already includes `1000000` points in `DATA_SIZES`, so it may take a few minutes to finish.

## CSV Output

```csv
algorithm,points,dimensions,k,threads,iterations,timeMs,memoryMB,sse
```

Use the CSV to create graphs such as:

- Dataset size vs execution time
- Number of threads vs execution time
- Sequential vs ManualThread vs ExecutorService
- Speedup = sequential time / parallel time

## Implementation Summary

All versions use the same K-Means steps:

1. Randomly choose initial centroids using a fixed seed.
2. Assign each point to the nearest centroid.
3. Calculate new centroids from cluster sums and counts.
4. Stop when centroids move less than `epsilon` or when `maxIterations` is reached.

The two parallel versions divide the dataset into ranges. Each thread/task stores its own local sums and counts, then the main thread combines the results. This avoids race conditions when updating cluster totals.
