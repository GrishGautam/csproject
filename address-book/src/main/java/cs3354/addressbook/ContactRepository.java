package cs3354.addressbook;

import java.io.IOException;
import java.util.List;

public interface ContactRepository {
    java.util.List<Contact> loadAll() throws IOException;
    void saveAll(List<Contact> contacts) throws IOException;
}
