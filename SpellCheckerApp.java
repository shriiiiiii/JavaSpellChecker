import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;

public class SpellCheckerApp extends JFrame {
    private CustomHashTable hashTable;
    private SpellCorrector corrector;

    private JTextArea textArea;
    private JLabel statusLabel;
    private JLabel mistakeSummaryLabel;
    private DefaultListModel<String> suggestionModel;
    private JList<String> suggestionList;
    private javax.swing.Timer typingTimer;

    public SpellCheckerApp() {
        setTitle("Spell Checker & Auto-Suggest Engine");
        setSize(650, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        hashTable = new CustomHashTable();
        String[] words = DictionaryLoader.load("words_alpha.txt", hashTable);
        corrector = new SpellCorrector(words);

        statusLabel = new JLabel("Start typing below...");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(statusLabel, BorderLayout.NORTH);

        textArea = new JTextArea();
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane textScroll = new JScrollPane(textArea);
        textScroll.setBorder(BorderFactory.createTitledBorder("Type your text"));
        add(textScroll, BorderLayout.CENTER);

        suggestionModel = new DefaultListModel<>();
        suggestionList = new JList<>(suggestionModel);
        suggestionList.setFont(new Font("SansSerif", Font.PLAIN, 14));
        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(suggestionList);
        listScroll.setPreferredSize(new Dimension(180, 0));
        listScroll.setBorder(BorderFactory.createTitledBorder("Suggestions (Click)"));
        add(listScroll, BorderLayout.EAST);
        
        mistakeSummaryLabel = new JLabel(" ");
        mistakeSummaryLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        mistakeSummaryLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));
        add(mistakeSummaryLabel, BorderLayout.SOUTH);

        suggestionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = suggestionList.getSelectedValue();
                if (selected != null) {
                    replaceLastWord(selected);
                    suggestionList.clearSelection();
                }
            }
        });

        typingTimer = new javax.swing.Timer(600, e -> checkAllWords());
        typingTimer.setRepeats(false);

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

    private void onTyping() {
        typingTimer.restart();
        checkCurrentWord();
    }

    private void checkCurrentWord() {
        String text = textArea.getText();
        suggestionModel.clear();

        if (text.isBlank()) {
            statusLabel.setForeground(Color.DARK_GRAY);
            statusLabel.setText("Start typing below...");
            return;
        }

        String[] tokens = text.split("\\s+");
        String lastRaw = tokens[tokens.length - 1];
        String word = lastRaw.replaceAll("[^a-zA-Z]", "").toLowerCase();

        if (word.isEmpty()) {
            return;
        }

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

    private void checkAllWords() {
        String text = textArea.getText().trim();
        if (text.isEmpty()) {
            mistakeSummaryLabel.setText(" ");
            return;
        }

        String[] tokens = text.split("\\s+");
        ArrayList<String> mistakes = new ArrayList<>();

        for (String token : tokens) {
            String cleanWord = token.replaceAll("[^a-zA-Z]", "").toLowerCase();
            if (cleanWord.isEmpty()) {
                continue;
            }
            if (!hashTable.contains(cleanWord) && !mistakes.contains(cleanWord)) {
                mistakes.add(cleanWord);
            }
        }

        if (mistakes.isEmpty()) {
            mistakeSummaryLabel.setForeground(new Color(0, 128, 0));
            mistakeSummaryLabel.setText("✓ No spelling mistakes found in your text.");
        } else {
            mistakeSummaryLabel.setForeground(new Color(180, 0, 0));
            mistakeSummaryLabel.setText(
                "⚠ " + mistakes.size() + " mistake(s) found: " + String.join(", ", mistakes)
            );
        }
    }

    private void replaceLastWord(String replacement) {
        String text = textArea.getText();
        int end = text.length();
        int i = end - 1;

        while (i >= 0 && !Character.isWhitespace(text.charAt(i))) {
            i--;
        }
        String newText = text.substring(0, i + 1) + replacement + " ";
        textArea.setText(newText);
        textArea.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SpellCheckerApp().setVisible(true);
        });
    }
}