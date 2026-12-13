import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import java.util.Set;

public class TagExtractorTest {

    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        System.out.println("Running TagExtractor Tests...");

        // Test 1: Load stop words
        try {
            File stopWordsFile = new File("stopwords.txt");
            Set<String> stopWords = TagExtractor.loadStopWords(stopWordsFile);
            assertCondition(stopWords != null && !stopWords.isEmpty(), "Stop words set should not be empty");
            assertCondition(stopWords.contains("the"), "Stop words should contain 'the'");
            assertCondition(stopWords.contains("and"), "Stop words should contain 'and'");
            assertCondition(!stopWords.contains("java"), "Stop words should not contain 'java'");
            System.out.println("  [PASS] Test 1: Load stop words from file (" + stopWords.size() + " words)");
            passed++;
        } catch (Throwable t) {
            System.err.println("  [FAIL] Test 1: Load stop words - " + t.getMessage());
            failed++;
        }

        // Test 2: Tag extraction with stop words filtering and case insensitivity
        try {
            Set<String> stopWords = TagExtractor.loadStopWords(new File("stopwords.txt"));
            String sampleText = "Java, java, JAVA! Programming in Java... 123 high-level language?";
            Map<String, Integer> tags = TagExtractor.extractTagsFromText(sampleText, stopWords);

            assertCondition(tags.get("java") == 4, "Expected 'java' frequency to be 4, got: " + tags.get("java"));
            assertCondition(tags.get("programming") == 1, "Expected 'programming' frequency to be 1, got: " + tags.get("programming"));
            assertCondition(tags.get("high") == 1, "Expected 'high' frequency to be 1, got: " + tags.get("high"));
            assertCondition(tags.get("level") == 1, "Expected 'level' frequency to be 1, got: " + tags.get("level"));
            assertCondition(tags.get("language") == 1, "Expected 'language' frequency to be 1, got: " + tags.get("language"));
            assertCondition(!tags.containsKey("in"), "Stop word 'in' should be filtered out");
            System.out.println("  [PASS] Test 2: Tag extraction and frequency counting from text");
            passed++;
        } catch (Throwable t) {
            System.err.println("  [FAIL] Test 2: Tag extraction - " + t.getMessage());
            failed++;
        }

        // Test 3: Tag extraction from sample.txt file
        try {
            Set<String> stopWords = TagExtractor.loadStopWords(new File("stopwords.txt"));
            File sampleFile = new File("sample.txt");
            Map<String, Integer> tags = TagExtractor.extractTags(sampleFile, stopWords);

            assertCondition(tags != null && !tags.isEmpty(), "Extracted tags from sample.txt should not be empty");
            assertCondition(tags.containsKey("java"), "Extracted tags should contain 'java'");
            assertCondition(tags.get("java") >= 7, "Expected 'java' frequency >= 7, got: " + tags.get("java"));
            assertCondition(!tags.containsKey("is"), "'is' should be filtered out as stop word");
            assertCondition(!tags.containsKey("the"), "'the' should be filtered out as stop word");
            System.out.println("  [PASS] Test 3: Tag extraction from sample.txt (" + tags.size() + " unique tags)");
            passed++;
        } catch (Throwable t) {
            System.err.println("  [FAIL] Test 3: Tag extraction from sample.txt - " + t.getMessage());
            failed++;
        }

        // Test 4: Format report and save to file
        try {
            Set<String> stopWords = TagExtractor.loadStopWords(new File("stopwords.txt"));
            File sampleFile = new File("sample.txt");
            Map<String, Integer> tags = TagExtractor.extractTags(sampleFile, stopWords);

            File tempOutputFile = File.createTempFile("tags_output_", ".txt");
            tempOutputFile.deleteOnExit();

            TagExtractor.saveTagsToFile(tempOutputFile, tags, sampleFile.getName(), "stopwords.txt");
            String content = Files.readString(tempOutputFile.toPath());

            assertCondition(content.contains("Extracted Tags Report"), "Output file should contain header");
            assertCondition(content.contains("java"), "Output file should contain tag 'java'");
            assertCondition(content.contains("Source File     : sample.txt"), "Output file should mention source file");
            System.out.println("  [PASS] Test 4: Format report and save to file");
            passed++;
        } catch (Throwable t) {
            System.err.println("  [FAIL] Test 4: Save tags to file - " + t.getMessage());
            failed++;
        }

        // Test 5: GUI initialization and programmatic execution
        try {
            TagExtractorFrame frame = new TagExtractorFrame();
            assertCondition(frame.getTitle().equals("Tag Extractor"), "Frame title should be 'Tag Extractor'");
            assertCondition(frame.getTagDisplayArea() != null, "Tag display area should be initialized");
            assertCondition(!frame.getSaveTagsButton().isEnabled(), "Save button should be disabled initially");

            frame.setSelectedSourceFile(new File("sample.txt"));
            frame.setSelectedStopWordsFile(new File("stopwords.txt"));
            frame.handleExtractTags();

            assertCondition(frame.getExtractedTags() != null, "Extracted tags in frame should not be null");
            assertCondition(frame.getSaveTagsButton().isEnabled(), "Save button should be enabled after extraction");
            assertCondition(frame.getTagDisplayArea().getText().contains("java"), "Display area should show extracted tags");

            frame.handleClear();
            assertCondition(frame.getSelectedSourceFile() == null, "Source file should be null after clear");
            assertCondition(!frame.getSaveTagsButton().isEnabled(), "Save button should be disabled after clear");

            frame.dispose();
            System.out.println("  [PASS] Test 5: GUI initialization and actions");
            passed++;
        } catch (Throwable t) {
            System.err.println("  [FAIL] Test 5: GUI initialization - " + t.getMessage());
            failed++;
        }

        System.out.println("\nTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
