package cs3354.addressbook;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileContactRepository implements ContactRepository {

    private final Path filePath;
    private static final String DELIMITER = "\\|";
    private static final String JOIN_DELIMITER = "|";

    public FileContactRepository(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    @Override
    public List<Contact> loadAll() throws IOException {
        List<Contact> contacts = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return contacts;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(DELIMITER, -1);
                if (parts.length < 4) continue;
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                String phone = parts[2];
                String email = parts[3];
                contacts.add(new Contact(id, name, phone, email));
            }
        }
        return contacts;
    }

    @Override
    public void saveAll(List<Contact> contacts) throws IOException {
        if (!Files.exists(filePath)) {
            Files.createFile(filePath);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            for (Contact c : contacts) {
                String line = c.getId() + JOIN_DELIMITER +
                        escape(c.getName()) + JOIN_DELIMITER +
                        escape(c.getPhone()) + JOIN_DELIMITER +
                        escape(c.getEmail());
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace(JOIN_DELIMITER, " ");
    }
}
