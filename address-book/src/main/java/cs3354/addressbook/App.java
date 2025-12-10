package cs3354.addressbook;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AddressBookFrame frame = new AddressBookFrame();
            frame.setVisible(true);
        });
    }
}
