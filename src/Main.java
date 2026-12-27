import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Reads 20 word files in parallel and prints statistics about all words.
 */
public class Main {

    private static final int FILE_COUNT = 20;
    private static final String FILE_PREFIX = "assets/file_";
    private static final String FILE_SUFFIX = ".txt";

    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("1. Analyze files with ExecutorService");
            System.out.println("2. Analyze files with plain threads");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                printStats(analyzeWithExecutor());
            } else if (choice.equals("2")) {
                printStats(analyzeWithThreads());
            } else if (choice.equals("0")) {
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * Runs one reader task per file using a fixed thread pool.
     */
    private static WordStats analyzeWithExecutor() throws InterruptedException {
        WordStats stats = new WordStats();
        ExecutorService executor = Executors.newFixedThreadPool(FILE_COUNT);
        for (int i = 1; i <= FILE_COUNT; i++) {
            executor.execute(new FileWordReader(FILE_PREFIX + i + FILE_SUFFIX, stats));
        }
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
        return stats;
    }

    /**
     * Runs one reader task per file using manually created threads.
     */
    private static WordStats analyzeWithThreads() throws InterruptedException {
        WordStats stats = new WordStats();
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= FILE_COUNT; i++) {
            Thread thread = new Thread(new FileWordReader(FILE_PREFIX + i + FILE_SUFFIX, stats));
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return stats;
    }

    private static void printStats(WordStats stats) {
        System.out.println("Unique words: " + stats.getUniqueCount());
        System.out.println("Longest word: " + stats.getLongestWord()
                + " (" + stats.getLongestWord().length() + ")");
        System.out.println("Shortest word: " + stats.getShortestWord()
                + " (" + stats.getShortestWord().length() + ")");
        System.out.printf("Average length: %.2f%n", stats.getAverageLength());
    }
}