package cs3354.wordle;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Simple Wordle-like game: 5-letter words, 6 attempts.
 */
public class WordleFrame extends JFrame {

    private static final int WORD_LENGTH = 5;
    private static final int MAX_ATTEMPTS = 6;

    private final JTextField guessField = new JTextField(10);
    private final JTextArea feedbackArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Enter a 5-letter word.");
    private String secretWord;
    private int attemptsLeft = MAX_ATTEMPTS;
    private final List<String> dictionary = new ArrayList<>();

    public WordleFrame() {
        super("CS3354 Wordle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        loadWords();
        startNewGame();
        initComponents();
    }

    private void initComponents() {
        feedbackArea.setEditable(false);
        feedbackArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JButton guessButton = new JButton("Guess");
        JButton newGameButton = new JButton("New Game");

        guessButton.addActionListener(e -> onGuess());
        newGameButton.addActionListener(e -> startNewGame());

        JPanel top = new JPanel();
        top.add(new JLabel("Guess:"));
        top.add(guessField);
        top.add(guessButton);
        top.add(newGameButton);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(feedbackArea), BorderLayout.CENTER);
        getContentPane().add(statusLabel, BorderLayout.SOUTH);
    }

    private void loadWords() {
        Path path = Path.of("wordlist.txt");
        if (!Files.exists(path)) {
            dictionary.add("APPLE");
            dictionary.add("BOARD");
            dictionary.add("CHAIR");
            dictionary.add("DRIVE");
            dictionary.add("WATER");
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String w = line.trim().toUpperCase();
                if (w.length() == WORD_LENGTH) {
                    dictionary.add(w);
                }
            }
        } catch (IOException e) {
            dictionary.clear();
            dictionary.add("APPLE");
            dictionary.add("BOARD");
        }
    }

    private void startNewGame() {
        if (dictionary.isEmpty()) {
            loadWords();
        }
        Random rnd = new Random();
        secretWord = dictionary.get(rnd.nextInt(dictionary.size()));
        attemptsLeft = MAX_ATTEMPTS;
        feedbackArea.setText("");
        statusLabel.setText("New game started. Attempts left: " + attemptsLeft);
        guessField.setText("");
    }

    private void onGuess() {
        String guess = guessField.getText().trim().toUpperCase();
        if (guess.length() != WORD_LENGTH) {
            JOptionPane.showMessageDialog(this, "Guess must be " + WORD_LENGTH + " letters.");
            return;
        }
        if (attemptsLeft <= 0) {
            JOptionPane.showMessageDialog(this, "No attempts left. Start a new game.");
            return;
        }

        attemptsLeft--;
        String feedback = buildFeedback(guess);
        feedbackArea.append(guess + " -> " + feedback + "\n");

        if (guess.equals(secretWord)) {
            statusLabel.setText("You win! The word was " + secretWord + ". Click New Game.");
            attemptsLeft = 0;
        } else if (attemptsLeft == 0) {
            statusLabel.setText("You lose! The word was " + secretWord + ". Click New Game.");
        } else {
            statusLabel.setText("Attempts left: " + attemptsLeft);
        }
    }

    private String buildFeedback(String guess) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < WORD_LENGTH; i++) {
            char c = guess.charAt(i);
            if (c == secretWord.charAt(i)) {
                result.append("[G]");
            } else if (secretWord.indexOf(c) >= 0) {
                result.append("[Y]");
            } else {
                result.append("[.]");
            }
        }
        return result.toString();
    }
}
