import java.io.*;
import java.util.*;


public class TagExtractor {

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

    public static Map<String, Integer> extractTagsFromText(String text, Set<String> stopWords) {
        Map<String, Integer> tagMap = new TreeMap<>();
        if (text != null && !text.isEmpty()) {
            processLine(text, stopWords, tagMap);
        }
        return tagMap;
    }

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
