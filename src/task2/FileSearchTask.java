package task2;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ForkJoinPool;

/**
 * FileSearchTask - RecursiveAction для параллельного поиска файлов по расширению
 */
public class FileSearchTask extends RecursiveAction {

    private final File directory;
    private final String extension;
    private final ConcurrentLinkedQueue<String> results;

    public FileSearchTask(File directory, String extension, ConcurrentLinkedQueue<String> results) {
        this.directory = directory;
        this.extension = extension;
        this.results = results;
    }

    @Override
    protected void compute() {
        File[] files = directory.listFiles();
        if (files == null) return;
        List<FileSearchTask> subTasks = new ArrayList<>();
        for (File f : files) {
            if (f.isDirectory()) {
                FileSearchTask t = new FileSearchTask(f, extension, results);
                subTasks.add(t);
                t.fork();
            } else if (f.getName().endsWith(extension)) {
                results.add(f.getAbsolutePath());
            }
        }
        for (FileSearchTask t : subTasks) t.join();
    }

    // Вспомогательный метод для создания тестовой структуры
    private static void createTestDirectory(File root) throws IOException {
        if (!root.exists()) root.mkdirs();
        new File(root, "file1.txt").createNewFile();
        new File(root, "file2.java").createNewFile();
        File sub1 = new File(root, "subdir1");
        sub1.mkdir();
        new File(sub1, "file3.txt").createNewFile();
        File sub2 = new File(sub1, "subdir2");
        sub2.mkdir();
        new File(sub2, "file4.txt").createNewFile();
        File sub3 = new File(root, "subdir3");
        sub3.mkdir();
        new File(sub3, "file5.txt").createNewFile();
    }

    // main для запуска задания 2
    public static void main(String[] args) throws IOException {
        System.out.println("=== Параллельный поиск файлов ===");
        File testRoot = new File("test_directory");
        createTestDirectory(testRoot);
        String extension = ".txt";
        System.out.println("Корневая директория: " + testRoot.getAbsolutePath());
        System.out.println("Искомое расширение: " + extension);
        ConcurrentLinkedQueue<String> results = new ConcurrentLinkedQueue<>();
        ForkJoinPool pool = ForkJoinPool.commonPool();
        long start = System.nanoTime();
        pool.invoke(new FileSearchTask(testRoot, extension, results));
        long time = System.nanoTime() - start;
        System.out.println("Поиск файлов завершён. Найденные файлы:");
        int i = 1;
        for (String path : results) {
            System.out.printf("%d. %s%n", i++, path);
        }
        System.out.println("Всего найдено: " + results.size());
        System.out.printf("Время выполнения (ms): %.3f%n", time / 1_000_000.0);
    }
}
