package cs3354.tictactoe;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class TicTacToeFrame extends JFrame {

    private final JButton[][] buttons = new JButton[3][3];
    private String playerX;
    private String playerO;
    private boolean xTurn = true;
    private final Map<String, int[]> stats = new HashMap<>();
    private final File statsFile = new File("tictactoe_stats.txt");
    private final JLabel statusLabel = new JLabel();

    public TicTacToeFrame() {
        super("CS3354 Tic-Tac-Toe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 450);
        setLocationRelativeTo(null);
        loadStats();
        askForPlayers();
        initComponents();
    }

    private void askForPlayers() {
        playerX = JOptionPane.showInputDialog(this, "Player X nickname:");
        if (playerX == null || playerX.isBlank()) playerX = "PlayerX";
        playerO = JOptionPane.showInputDialog(this, "Player O nickname:");
        if (playerO == null || playerO.isBlank()) playerO = "PlayerO";
        statusLabel.setText("Turn: " + playerX + " (X)");
    }

    private void initComponents() {
        JPanel boardPanel = new JPanel(new GridLayout(3, 3));
        Font font = new Font(Font.SANS_SERIF, Font.BOLD, 48);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                JButton b = new JButton("");
                b.setFont(font);
                int rr = r, cc = c;
                b.addActionListener(e -> onMove(rr, cc));
                buttons[r][c] = b;
                boardPanel.add(b);
            }
        }

        JButton newGameButton = new JButton("New Match");
        newGameButton.addActionListener(e -> resetBoard());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(newGameButton, BorderLayout.EAST);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(boardPanel, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);
    }

    private void onMove(int r, int c) {
        JButton b = buttons[r][c];
        if (!b.getText().isEmpty()) return;

        String symbol = xTurn ? "X" : "O";
        b.setText(symbol);

        String winner = checkWinner();
        if (winner != null) {
            String winnerName = winner.equals("X") ? playerX : playerO;
            JOptionPane.showMessageDialog(this, "Winner: " + winnerName + " (" + winner + ")");
            updateStats(winnerName, true);
            updateStats(winner.equals("X") ? playerO : playerX, false);
            saveStats();
            resetBoard();
            return;
        }

        if (isBoardFull()) {
            JOptionPane.showMessageDialog(this, "Draw!");
            saveStats();
            resetBoard();
            return;
        }

        xTurn = !xTurn;
        statusLabel.setText("Turn: " + (xTurn ? playerX + " (X)" : playerO + " (O)"));
    }

    private void resetBoard() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                buttons[r][c].setText("");
            }
        }
        xTurn = true;
        statusLabel.setText("Turn: " + playerX + " (X)");
    }

    private String checkWinner() {
        String[][] board = new String[3][3];
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                board[r][c] = buttons[r][c].getText();

        for (int i = 0; i < 3; i++) {
            if (!board[i][0].isEmpty() && board[i][0].equals(board[i][1]) && board[i][1].equals(board[i][2]))
                return board[i][0];
            if (!board[0][i].isEmpty() && board[0][i].equals(board[1][i]) && board[1][i].equals(board[2][i]))
                return board[0][i];
        }
        if (!board[0][0].isEmpty() && board[0][0].equals(board[1][1]) && board[1][1].equals(board[2][2]))
            return board[0][0];
        if (!board[0][2].isEmpty() && board[0][2].equals(board[1][1]) && board[1][1].equals(board[2][0]))
            return board[0][2];
        return null;
    }

    private boolean isBoardFull() {
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (buttons[r][c].getText().isEmpty())
                    return false;
        return true;
    }

    private void loadStats() {
        if (!statsFile.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(statsFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length < 3) continue;
                String name = parts[0];
                int wins = Integer.parseInt(parts[1]);
                int losses = Integer.parseInt(parts[2]);
                stats.put(name, new int[]{wins, losses});
            }
        } catch (IOException | NumberFormatException ignored) {
        }
    }

    private void saveStats() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(statsFile))) {
            for (Map.Entry<String, int[]> e : stats.entrySet()) {
                String name = e.getKey();
                int[] wl = e.getValue();
                writer.write(name + "," + wl[0] + "," + wl[1]);
                writer.newLine();
            }
        } catch (IOException ignored) {
        }
    }

    private void updateStats(String name, boolean win) {
        int[] wl = stats.getOrDefault(name, new int[]{0, 0});
        if (win) wl[0]++; else wl[1]++;
        stats.put(name, wl);
    }
}
