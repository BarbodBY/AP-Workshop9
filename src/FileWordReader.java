import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Task that reads one text file line by line and sends every word to the shared statistics.
 */
public class FileWordReader implements Runnable {

    private final String filePath;
    private final WordStats stats;

    /**
     * Creates a reader task for one file.
     *
     * @param filePath path of the file to read
     * @param stats    shared statistics object used by all reader threads
     */
    public FileWordReader(String filePath, WordStats stats) {
        this.filePath = filePath;
        this.stats = stats;
    }

    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim();
                if (!word.isEmpty()) {
                    stats.addWord(word);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + filePath + ": " + e.getMessage());
        }
    }
}