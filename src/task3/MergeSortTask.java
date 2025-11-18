package task3;

import java.util.concurrent.RecursiveTask;
import java.util.concurrent.ForkJoinPool;
import java.util.Arrays;
import java.util.Random;

/**
 * MergeSortTask - RecursiveTask<int[]> для параллельной сортировки слиянием
 * Порог разделения: 10_000
 */
public class MergeSortTask extends RecursiveTask<int[]> {

    private final int[] array;
    private static final int THRESHOLD = 10_000;

    public MergeSortTask(int[] array) {
        this.array = array;
    }

    @Override
    protected int[] compute() {
        if (array.length <= THRESHOLD) {
            int[] sorted = array.clone();
            Arrays.sort(sorted);
            return sorted;
        } else {
            int mid = array.length / 2;
            int[] leftArr = Arrays.copyOfRange(array, 0, mid);
            int[] rightArr = Arrays.copyOfRange(array, mid, array.length);
            MergeSortTask leftTask = new MergeSortTask(leftArr);
            MergeSortTask rightTask = new MergeSortTask(rightArr);
            leftTask.fork();
            int[] rightResult = rightTask.compute();
            int[] leftResult = leftTask.join();
            return merge(leftResult, rightResult);
        }
    }

    private int[] merge(int[] left, int[] right) {
        int[] res = new int[left.length + right.length];
        int i=0, j=0, k=0;
        while (i < left.length && j < right.length) {
            if (left[i] <= right[j]) res[k++] = left[i++];
            else res[k++] = right[j++];
        }
        while (i < left.length) res[k++] = left[i++];
        while (j < right.length) res[k++] = right[j++];
        return res;
    }

    // main для запуска задания 3
    public static void main(String[] args) {
        System.out.println("=== Параллельная сортировка слиянием ===");
        final int SIZE = 1_000_000;
        System.out.println("Размер массива: " + SIZE + " элементов");
        Random rnd = new Random(12345);
        int[] arr = new int[SIZE];
        for (int i = 0; i < SIZE; i++) arr[i] = rnd.nextInt();

        System.out.println("Первые 10 элементов до сортировки:");
        for (int i = 0; i < 10; i++) System.out.print(arr[i] + (i<9? ", " : "\n"));

        // Arrays.sort()
        int[] copyForStd = arr.clone();
        long stdStart = System.nanoTime();
        Arrays.sort(copyForStd);
        long stdTime = System.nanoTime() - stdStart;
        System.out.printf("Стандартная сортировка (Arrays.sort) время (ms): %.3f%n", stdTime / 1_000_000.0);
        System.out.print("Первые 10 элементов после Arrays.sort: ");
        for (int i = 0; i < 10; i++) System.out.print(copyForStd[i] + (i<9? ", " : "\n"));

        // Параллельная сортировка (Fork/Join)
        ForkJoinPool pool = ForkJoinPool.commonPool();
        long parStart = System.nanoTime();
        MergeSortTask task = new MergeSortTask(arr);
        int[] sorted = pool.invoke(task);
        long parTime = System.nanoTime() - parStart;
        System.out.printf("Параллельная сортировка (Fork/Join) время (ms): %.3f%n", parTime / 1_000_000.0);
        System.out.print("Первые 10 элементов после параллельной сортировки: ");
        for (int i = 0; i < 10; i++) System.out.print(sorted[i] + (i<9? ", " : "\n"));

        // Проверка корректности
        boolean ok = Arrays.equals(copyForStd, sorted);
        System.out.println("Проверка корректности: " + (ok ? "✓ Массив отсортирован правильно" : "✗ Ошибка сортировки"));
        double speedup = (double) stdTime / (double) parTime;
        System.out.printf("Ускорение: %.2fx%n", speedup);
    }
}
