import java.io.*;
import java.util.*;

/**
 * Utility class providing core tag extraction and stop-word filtering functionality.
 */
public class TagExtractor {

    /**
     * Loads stop words from the specified file into a TreeSet of lowercase words.
     *
     * @param stopWordsFile the text file containing stop words (one or more per line)
     * @return a Set of lowercase stop words
     * @throws IOException if an error occurs reading the file
     */
    public static Set<String> loadStopWords(File stopWordsFile) throws IOException {
        if (stopWordsFile == null || !stopWordsFile.exists()) {
            throw new FileNotFoundException("Stop words file does not exist.");
        }
        Set<String> stopWords = new TreeSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(stopWordsFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Split line by non-letter characters
                String[] tokens = line.split("[^a-zA-Z]+");
                for (String token : tokens) {
                    String cleanWord = token.toLowerCase().trim();
                    if (!cleanWord.isEmpty()) {
                        stopWords.add(cleanWord);
                    }
                }
            }
        }
        return stopWords;
    }

    /**
     * Scans the source text file, filters out stop words and non-letter characters,
     * and counts the frequency of each extracted word tag.
     *
     * @param sourceFile the source text document to scan
     * @param stopWords  set of stop/noise words to exclude (case-insensitive)
     * @return a sorted Map of word tags to their frequency counts
     * @throws IOException if an error occurs reading the file
     */
    public static Map<String, Integer> extractTags(File sourceFile, Set<String> stopWords) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            throw new FileNotFoundException("Source file does not exist.");
        }
        Map<String, Integer> tagMap = new TreeMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(sourceFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                processLine(line, stopWords, tagMap);
            }
        }
        return tagMap;
    }

    /**
     * Scans a string of text, filters out stop words, and counts word frequencies.
     *
     * @param text      the input text to scan
     * @param stopWords set of stop words to filter out
     * @return a sorted Map of word tags to their frequency counts
     */
    public static Map<String, Integer> extractTagsFromText(String text, Set<String> stopWords) {
        Map<String, Integer> tagMap = new TreeMap<>();
        if (text != null && !text.isEmpty()) {
            processLine(text, stopWords, tagMap);
        }
        return tagMap;
    }

    /**
     * Helper method to process a single line/block of text, extracting clean lowercase words
     * and counting them in the map if they are not in the stop words set.
     */
    private static void processLine(String line, Set<String> stopWords, Map<String, Integer> tagMap) {
        String[] tokens = line.split("[^a-zA-Z]+");
        for (String token : tokens) {
            String word = token.toLowerCase().trim();
            if (word.isEmpty()) {
                continue;
            }
            if (stopWords != null && stopWords.contains(word)) {
                continue;
            }
            tagMap.put(word, tagMap.getOrDefault(word, 0) + 1);
        }
    }

    /**
     * Formats the extracted tag map into a structured, readable string report.
     *
     * @param tagMap             the map of extracted tags and frequencies
     * @param sourceFileName     name of the source file
     * @param stopWordsFileName  name of the stop words file
     * @return formatted report string
     */
    public static String formatReport(Map<String, Integer> tagMap, String sourceFileName, String stopWordsFileName) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Extracted Tags Report%n"));
        sb.append(String.format("======================================================================%n"));
        sb.append(String.format("Source File     : %s%n", sourceFileName != null ? sourceFileName : "N/A"));
        sb.append(String.format("Stop Words File : %s%n", stopWordsFileName != null ? stopWordsFileName : "None"));
        sb.append(String.format("======================================================================%n"));
        sb.append(String.format("%-35s %-15s%n", "TAG / WORD", "FREQUENCY"));
        sb.append(String.format("----------------------------------------------------------------------%n"));

        int totalOccurrences = 0;
        if (tagMap != null && !tagMap.isEmpty()) {
            for (Map.Entry<String, Integer> entry : tagMap.entrySet()) {
                sb.append(String.format("%-35s %-15d%n", entry.getKey(), entry.getValue()));
                totalOccurrences += entry.getValue();
            }
        } else {
            sb.append(String.format("%-35s %-15s%n", "(No tags found)", "-"));
        }

        sb.append(String.format("======================================================================%n"));
        int uniqueTags = (tagMap != null) ? tagMap.size() : 0;
        sb.append(String.format("Summary: %d unique tags | %d total tag occurrences%n", uniqueTags, totalOccurrences));
        return sb.toString();
    }

    /**
     * Saves the extracted tags and frequencies to the given output file.
     *
     * @param outputFile         destination file
     * @param tagMap             extracted tags and their frequencies
     * @param sourceFileName     source file name for the header
     * @param stopWordsFileName  stop words file name for the header
     * @throws IOException if saving fails
     */
    public static void saveTagsToFile(File outputFile, Map<String, Integer> tagMap,
                                      String sourceFileName, String stopWordsFileName) throws IOException {
        if (outputFile == null) {
            throw new IllegalArgumentException("Output file cannot be null.");
        }
        String report = formatReport(tagMap, sourceFileName, stopWordsFileName);
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
            writer.print(report);
        }
    }
}
