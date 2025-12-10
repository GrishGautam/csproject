package cs3354.note;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class NoteFrame extends JFrame {

    private final JTextArea textArea = new JTextArea();
    private File currentFile = null;

    public NoteFrame() {
        super("CS3354 Note App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open...");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem saveAsItem = new JMenuItem("Save As...");

        newItem.addActionListener(e -> onNew());
        openItem.addActionListener(e -> onOpen());
        saveItem.addActionListener(e -> onSave());
        saveAsItem.addActionListener(e -> onSaveAs());

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(new JScrollPane(textArea), BorderLayout.CENTER);
    }

    private void onNew() {
        currentFile = null;
        textArea.setText("");
        setTitle("CS3354 Note App - New Note");
    }

    private void onOpen() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile();
            loadFromFile(currentFile);
        }
    }

    private void onSave() {
        if (currentFile == null) {
            onSaveAs();
            return;
        }
        saveToFile(currentFile);
    }

    private void onSaveAs() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile();
            saveToFile(currentFile);
        }
    }

    private void loadFromFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            textArea.setText("");
            String line;
            while ((line = reader.readLine()) != null) {
                textArea.append(line);
                textArea.append(System.lineSeparator());
            }
            setTitle("CS3354 Note App - " + file.getName());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not open file: " + e.getMessage());
        }
    }

    private void saveToFile(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(textArea.getText());
            setTitle("CS3354 Note App - " + file.getName());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save file: " + e.getMessage());
        }
    }
}
