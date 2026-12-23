package mms;

import java.io.IOException;
import java.nio.file.Path;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new MainFrame(new MenteeStore(Path.of("data", "mentees.txt"))).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not load data: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
