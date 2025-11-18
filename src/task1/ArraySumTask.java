package task1;

import java.util.concurrent.RecursiveTask;
import java.util.concurrent.ForkJoinPool;
import java.util.Random;

/**
 * ArraySumTask - RecursiveTask<Long> для параллельного суммирования массива
 * Порог разделения: 100_000
 */
public class ArraySumTask extends RecursiveTask<Long> {

    private final long[] array;
    private final int start;
    private final int end;
    private static final int THRESHOLD = 100_000;

    public ArraySumTask(long[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Long compute() {
        int length = end - start;
        if (length <= THRESHOLD) {
            long sum = 0L;
            for (int i = start; i < end; i++) sum += array[i];
            return sum;
        } else {
            int mid = start + length / 2;
            ArraySumTask left = new ArraySumTask(array, start, mid);
            ArraySumTask right = new ArraySumTask(array, mid, end);
            left.fork();
            long rightResult = right.compute();
            long leftResult = left.join();
            return leftResult + rightResult;
        }
    }

    // Метод main для запуска задания 1
    public static void main(String[] args) {
        System.out.println("=== Параллельное суммирование массива ===");
        final int SIZE = 10_000_000;
        System.out.println("Размер массива: " + SIZE + " элементов");
        long[] arr = new long[SIZE];
        for (int i = 0; i < SIZE; i++) arr[i] = i + 1L; // 1..SIZE

        // Последовательное суммирование
        long seqStart = System.nanoTime();
        long seqSum = 0L;
        for (long v : arr) seqSum += v;
        long seqTime = System.nanoTime() - seqStart;
        System.out.printf("Последовательное суммирование:%nРезультат: %d%nВремя (ms): %.3f%n",
                seqSum, seqTime / 1_000_000.0);

        // Параллельное суммирование (Fork/Join)
        ForkJoinPool pool = ForkJoinPool.commonPool();
        long parStart = System.nanoTime();
        ArraySumTask task = new ArraySumTask(arr, 0, arr.length);
        long parSum = pool.invoke(task);
        long parTime = System.nanoTime() - parStart;
        System.out.printf("Параллельное суммирование (Fork/Join):%nРезультат: %d%nВремя (ms): %.3f%n",
                parSum, parTime / 1_000_000.0);

        double speedup = (double) seqTime / (double) parTime;
        System.out.printf("Ускорение: %.2fx%n", speedup);
    }
}
