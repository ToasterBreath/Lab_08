import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Main GUI Frame for the Tag Extractor application.
 */
public class TagExtractorFrame extends JFrame {

    private JLabel sourceFileNameLabel;
    private JLabel stopWordsFileNameLabel;
    private JTextArea tagDisplayArea;
    private JLabel statusLabel;

    private JButton chooseSourceButton;
    private JButton chooseStopWordsButton;
    private JButton extractTagsButton;
    private JButton saveTagsButton;
    private JButton clearButton;
    private JButton quitButton;

    private File selectedSourceFile;
    private File selectedStopWordsFile;
    private Set<String> stopWords;
    private Map<String, Integer> extractedTags;

    public TagExtractorFrame() {
        super("Tag Extractor");
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 650);
        setMinimumSize(new Dimension(650, 500));
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top Control Panel (Title, File Selectors, Action Buttons)
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        // Header Title
        JLabel titleLabel = new JLabel("Tag Extractor & Frequency Counter");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(titleLabel);
        topPanel.add(Box.createVerticalStrut(8));

        // File Selection Section Panel
        JPanel fileSelectionPanel = new JPanel(new GridBagLayout());
        fileSelectionPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "File Selection",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)
        ));
        fileSelectionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Source file selection
        chooseSourceButton = new JButton("Choose Text File...");
        chooseSourceButton.setToolTipText("Select the text document to scan for tags");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        fileSelectionPanel.add(chooseSourceButton, gbc);

        sourceFileNameLabel = new JLabel("No file selected");
        sourceFileNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sourceFileNameLabel.setForeground(Color.DARK_GRAY);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        fileSelectionPanel.add(sourceFileNameLabel, gbc);

        // Row 1: Stop words file selection
        chooseStopWordsButton = new JButton("Choose Stop Words...");
        chooseStopWordsButton.setToolTipText("Select the stop words filter file");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        fileSelectionPanel.add(chooseStopWordsButton, gbc);

        stopWordsFileNameLabel = new JLabel("No file selected");
        stopWordsFileNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        stopWordsFileNameLabel.setForeground(Color.DARK_GRAY);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        fileSelectionPanel.add(stopWordsFileNameLabel, gbc);

        topPanel.add(fileSelectionPanel);
        topPanel.add(Box.createVerticalStrut(8));

        // Action Buttons Toolbar Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        extractTagsButton = new JButton("Extract Tags");
        extractTagsButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        extractTagsButton.setToolTipText("Scan the source text file and extract tags with frequencies");

        saveTagsButton = new JButton("Save Tags to File...");
        saveTagsButton.setToolTipText("Save the extracted tags and frequencies to a text file");
        saveTagsButton.setEnabled(false);

        clearButton = new JButton("Clear");
        clearButton.setToolTipText("Clear all selections and output display");

        quitButton = new JButton("Quit");
        quitButton.setToolTipText("Close the application");

        buttonPanel.add(extractTagsButton);
        buttonPanel.add(saveTagsButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(quitButton);

        topPanel.add(buttonPanel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center Panel: JTextArea in JScrollPane
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Extracted Tags & Frequencies",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12)
        ));

        tagDisplayArea = new JTextArea();
        tagDisplayArea.setEditable(false);
        tagDisplayArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        tagDisplayArea.setMargin(new Insets(8, 8, 8, 8));
        tagDisplayArea.setText("Please select a text file and a stop words file, then click 'Extract Tags'.\n");

        JScrollPane scrollPane = new JScrollPane(tagDisplayArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom Status Bar
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                new EmptyBorder(4, 6, 4, 6)
        ));
        statusLabel = new JLabel("Ready. Please select source and stop words files.");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusPanel.add(statusLabel, BorderLayout.WEST);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Attach Event Listeners
        setupEventHandlers();
    }

    private void setupEventHandlers() {
        chooseSourceButton.addActionListener(e -> handleChooseSourceFile());
        chooseStopWordsButton.addActionListener(e -> handleChooseStopWordsFile());
        extractTagsButton.addActionListener(e -> handleExtractTags());
        saveTagsButton.addActionListener(e -> handleSaveTags());
        clearButton.addActionListener(e -> handleClear());
        quitButton.addActionListener(e -> System.exit(0));
    }

    /**
     * Opens a JFileChooser dialog to select the source text file.
     */
    public void handleChooseSourceFile() {
        JFileChooser chooser = new JFileChooser(selectedSourceFile != null ? selectedSourceFile.getParentFile() : new File("."));
        chooser.setDialogTitle("Select Source Text File");
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedSourceFile = chooser.getSelectedFile();
            sourceFileNameLabel.setText(selectedSourceFile.getName());
            sourceFileNameLabel.setToolTipText(selectedSourceFile.getAbsolutePath());
            statusLabel.setText("Selected source file: " + selectedSourceFile.getName());
        }
    }

    /**
     * Opens a JFileChooser dialog to select the stop words file and loads it.
     */
    public void handleChooseStopWordsFile() {
        JFileChooser chooser = new JFileChooser(selectedStopWordsFile != null ? selectedStopWordsFile.getParentFile() : new File("."));
        chooser.setDialogTitle("Select Stop Words File");
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedStopWordsFile = chooser.getSelectedFile();
            try {
                stopWords = TagExtractor.loadStopWords(selectedStopWordsFile);
                stopWordsFileNameLabel.setText(selectedStopWordsFile.getName() + " (" + stopWords.size() + " words loaded)");
                stopWordsFileNameLabel.setToolTipText(selectedStopWordsFile.getAbsolutePath());
                statusLabel.setText(String.format("Loaded %d stop words from %s", stopWords.size(), selectedStopWordsFile.getName()));
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error reading stop words file:\n" + ex.getMessage(),
                        "File Read Error",
                        JOptionPane.ERROR_MESSAGE);
                selectedStopWordsFile = null;
                stopWords = null;
                stopWordsFileNameLabel.setText("Error loading file");
                statusLabel.setText("Failed to load stop words file.");
            }
        }
    }

    /**
     * Performs tag extraction from the chosen source text file using the loaded stop words.
     */
    public void handleExtractTags() {
        if (selectedSourceFile == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a source text file to scan before extracting tags.",
                    "No Source File Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedStopWordsFile == null || stopWords == null) {
            int option = JOptionPane.showConfirmDialog(this,
                    "No stop words file has been selected. Do you want to proceed without stop-word filtering?",
                    "No Stop Words File",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (option != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            statusLabel.setText("Extracting tags from " + selectedSourceFile.getName() + "...");
            extractedTags = TagExtractor.extractTags(selectedSourceFile, stopWords);

            String report = TagExtractor.formatReport(
                    extractedTags,
                    selectedSourceFile.getName(),
                    selectedStopWordsFile != null ? selectedStopWordsFile.getName() : "None"
            );

            tagDisplayArea.setText(report);
            tagDisplayArea.setCaretPosition(0);
            saveTagsButton.setEnabled(!extractedTags.isEmpty());

            statusLabel.setText(String.format("Extracted %d unique tags from %s.",
                    extractedTags.size(), selectedSourceFile.getName()));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error extracting tags from source file:\n" + ex.getMessage(),
                    "Extraction Error",
                    JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Extraction failed due to an I/O error.");
        }
    }

    /**
     * Prompts the user with a JFileChooser save dialog to save extracted tags to a file.
     */
    public void handleSaveTags() {
        if (extractedTags == null || extractedTags.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "There are no extracted tags to save. Please extract tags first.",
                    "No Tags Available",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser(selectedSourceFile != null ? selectedSourceFile.getParentFile() : new File("."));
        chooser.setDialogTitle("Save Extracted Tags to File");
        chooser.setSelectedFile(new File("extracted_tags.txt"));

        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File destinationFile = chooser.getSelectedFile();
            if (destinationFile.exists()) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "The file '" + destinationFile.getName() + "' already exists.\nDo you want to overwrite it?",
                        "Confirm Overwrite",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                TagExtractor.saveTagsToFile(
                        destinationFile,
                        extractedTags,
                        selectedSourceFile != null ? selectedSourceFile.getName() : "N/A",
                        selectedStopWordsFile != null ? selectedStopWordsFile.getName() : "None"
                );
                statusLabel.setText("Successfully saved tags to: " + destinationFile.getName());
                JOptionPane.showMessageDialog(this,
                        "Tags and frequencies saved successfully to:\n" + destinationFile.getAbsolutePath(),
                        "Tags Saved",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error saving tags to file:\n" + ex.getMessage(),
                        "Save Error",
                        JOptionPane.ERROR_MESSAGE);
                statusLabel.setText("Failed to save tags to file.");
            }
        }
    }

    /**
     * Clears all file selections and output display.
     */
    public void handleClear() {
        selectedSourceFile = null;
        selectedStopWordsFile = null;
        stopWords = null;
        extractedTags = null;

        sourceFileNameLabel.setText("No file selected");
        sourceFileNameLabel.setToolTipText(null);
        stopWordsFileNameLabel.setText("No file selected");
        stopWordsFileNameLabel.setToolTipText(null);

        tagDisplayArea.setText("Please select a text file and a stop words file, then click 'Extract Tags'.\n");
        saveTagsButton.setEnabled(false);
        statusLabel.setText("Ready. Cleared all selections.");
    }

    // Getters for programmatic inspection and testing
    public JLabel getSourceFileNameLabel() {
        return sourceFileNameLabel;
    }

    public JLabel getStopWordsFileNameLabel() {
        return stopWordsFileNameLabel;
    }

    public JTextArea getTagDisplayArea() {
        return tagDisplayArea;
    }

    public JLabel getStatusLabel() {
        return statusLabel;
    }

    public JButton getSaveTagsButton() {
        return saveTagsButton;
    }

    public File getSelectedSourceFile() {
        return selectedSourceFile;
    }

    public void setSelectedSourceFile(File file) {
        this.selectedSourceFile = file;
        if (file != null) {
            sourceFileNameLabel.setText(file.getName());
        }
    }

    public File getSelectedStopWordsFile() {
        return selectedStopWordsFile;
    }

    public void setSelectedStopWordsFile(File file) {
        this.selectedStopWordsFile = file;
        if (file != null) {
            try {
                this.stopWords = TagExtractor.loadStopWords(file);
                stopWordsFileNameLabel.setText(file.getName() + " (" + stopWords.size() + " words loaded)");
            } catch (IOException ignored) {
            }
        }
    }

    public Set<String> getStopWords() {
        return stopWords;
    }

    public Map<String, Integer> getExtractedTags() {
        return extractedTags;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            TagExtractorFrame frame = new TagExtractorFrame();
            frame.setVisible(true);
        });
    }
}
