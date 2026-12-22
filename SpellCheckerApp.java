import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.text.BadLocationException;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class SpellCheckerApp extends JFrame {

    private CustomHashTable hashTable;
    private SpellCorrector corrector;

    private JTextArea textArea;
    private JLabel statusLabel;
    private JLabel mistakeSummaryLabel;
    private DefaultListModel<String> suggestionModel;
    private JList<String> suggestionList;
    private javax.swing.Timer typingTimer;

    // Track the start and end index of the currently selected/clicked word
    private int selectedWordStart = -1;
    private int selectedWordEnd = -1;

    public SpellCheckerApp() {

        setTitle("Spell Checker & Auto-Suggest Engine");
        setSize(650, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Load dictionary
        hashTable = new CustomHashTable();
        String[] words = DictionaryLoader.load("words_alpha.txt", hashTable);
        corrector = new SpellCorrector(words);

        // Status label
        statusLabel = new JLabel("Start typing below...");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(statusLabel, BorderLayout.NORTH);

        // Text area
        textArea = new JTextArea();
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane textScroll = new JScrollPane(textArea);
        textScroll.setBorder(BorderFactory.createTitledBorder("Type your text"));
        add(textScroll, BorderLayout.CENTER);

        // Suggestions panel
        suggestionModel = new DefaultListModel<>();
        suggestionList = new JList<>(suggestionModel);
        suggestionList.setFont(new Font("SansSerif", Font.PLAIN, 14));
        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane listScroll = new JScrollPane(suggestionList);
        listScroll.setPreferredSize(new Dimension(180, 0));
        listScroll.setBorder(BorderFactory.createTitledBorder("Suggestions (Click)"));
        add(listScroll, BorderLayout.EAST);

        // Mistake summary
        mistakeSummaryLabel = new JLabel(" ");
        mistakeSummaryLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        mistakeSummaryLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));
        add(mistakeSummaryLabel, BorderLayout.SOUTH);

        // Detect clicks on any word in the text area
        textArea.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int pos = textArea.viewToModel2D(e.getPoint());
                checkWordAtPosition(pos);
            }
        });

        // Replace the clicked/selected word when a suggestion is clicked
        suggestionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = suggestionList.getSelectedValue();
                if (selected != null) {
                    replaceSelectedWord(selected);
                    suggestionList.clearSelection();
                }
            }
        });

        // Automatic spelling check after typing
        typingTimer = new javax.swing.Timer(300, e -> checkAllWords());
        typingTimer.setRepeats(false);

        // Detect text changes
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onTyping();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onTyping();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onTyping();
            }
        });
    }

    // Called whenever the user types
    private void onTyping() {
        typingTimer.restart();
        // Check the word right at the typing cursor
        SwingUtilities.invokeLater(() -> checkWordAtPosition(textArea.getCaretPosition()));
    }

    // Find and check the word at a specific character index (from clicking or typing)
    private void checkWordAtPosition(int pos) {
        String text = textArea.getText();
        suggestionModel.clear();
        selectedWordStart = -1;
        selectedWordEnd = -1;

        if (text.isBlank()) {
            statusLabel.setForeground(Color.DARK_GRAY);
            statusLabel.setText("Start typing below...");
            return;
        }

        if (pos < 0 || pos > text.length()) {
            return;
        }

        // If clicked just after a letter (e.g., end of word), shift left by 1
        if (pos == text.length() || (pos > 0 && !Character.isLetter(text.charAt(pos)) && Character.isLetter(text.charAt(pos - 1)))) {
            pos--;
        }

        if (pos < 0 || !Character.isLetter(text.charAt(pos))) {
            return;
        }

        // Expand left and right to find the full word boundaries
        int start = pos;
        while (start > 0 && Character.isLetter(text.charAt(start - 1))) {
            start--;
        }

        int end = pos;
        while (end < text.length() && Character.isLetter(text.charAt(end))) {
            end++;
        }

        String word = text.substring(start, end).toLowerCase();
        if (word.isEmpty()) {
            return;
        }

        selectedWordStart = start;
        selectedWordEnd = end;

        if (hashTable.contains(word)) {
            statusLabel.setForeground(new Color(0, 128, 0));
            statusLabel.setText("✓ '" + word + "' is valid");
        } else {
            statusLabel.setForeground(new Color(180, 0, 0));
            statusLabel.setText("✗ '" + word + "' not in dictionary");

            ArrayList<String> suggestions = corrector.getSuggestions(word, 8);
            for (String s : suggestions) {
                suggestionModel.addElement(s);
            }
        }
    }

    // Check and highlight all misspelled words
    private void checkAllWords() {
        String text = textArea.getText();
        Highlighter highlighter = textArea.getHighlighter();
        highlighter.removeAllHighlights();

        if (text.isBlank()) {
            mistakeSummaryLabel.setText(" ");
            return;
        }

        ArrayList<String> mistakes = new ArrayList<>();
        Pattern pattern = Pattern.compile("[a-zA-Z]+");
        Matcher matcher = pattern.matcher(text);

        Highlighter.HighlightPainter redPainter =
                new DefaultHighlighter.DefaultHighlightPainter(new Color(255, 180, 180));

        while (matcher.find()) {
            String word = matcher.group().toLowerCase();
            if (!hashTable.contains(word)) {
                try {
                    highlighter.addHighlight(matcher.start(), matcher.end(), redPainter);
                } catch (BadLocationException e) {
                    e.printStackTrace();
                }

                if (!mistakes.contains(word)) {
                    mistakes.add(word);
                }
            }
        }

        if (mistakes.isEmpty()) {
            mistakeSummaryLabel.setForeground(new Color(0, 128, 0));
            mistakeSummaryLabel.setText("✓ No spelling mistakes found in your text.");
        } else {
            mistakeSummaryLabel.setForeground(new Color(180, 0, 0));
            mistakeSummaryLabel.setText(
                    "⚠ " + mistakes.size() + " mistake(s) found: " + String.join(", ", mistakes));
        }
    }

    // Replace the clicked/selected word with the chosen suggestion
    private void replaceSelectedWord(String replacement) {
        if (selectedWordStart >= 0 && selectedWordEnd <= textArea.getText().length()) {
            int newCaretPos = selectedWordStart + replacement.length();
            textArea.replaceRange(replacement, selectedWordStart, selectedWordEnd);
            textArea.setCaretPosition(newCaretPos);
            textArea.requestFocus();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SpellCheckerApp().setVisible(true));
    }
}