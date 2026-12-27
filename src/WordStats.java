import java.util.HashSet;
import java.util.Set;

/**
 * Thread-safe container that collects statistics about all words read by the reader threads.
 */
public class WordStats {

    private final Set<String> uniqueWords = new HashSet<>();
    private String longestWord = "";
    private String shortestWord = null;
    private long totalLength = 0;
    private long totalCount = 0;

    /**
     * Adds one word to the statistics. Only one thread at a time can run this method.
     *
     * @param word the word that was read from a file
     */
    public synchronized void addWord(String word) {
        uniqueWords.add(word);
        totalLength += word.length();
        totalCount++;
        if (word.length() > longestWord.length()) {
            longestWord = word;
        }
        if (shortestWord == null || word.length() < shortestWord.length()) {
            shortestWord = word;
        }
    }

    public synchronized int getUniqueCount() {
        return uniqueWords.size();
    }

    public synchronized String getLongestWord() {
        return longestWord;
    }

    public synchronized String getShortestWord() {
        return shortestWord == null ? "" : shortestWord;
    }

    public synchronized double getAverageLength() {
        return totalCount == 0 ? 0 : (double) totalLength / totalCount;
    }
}