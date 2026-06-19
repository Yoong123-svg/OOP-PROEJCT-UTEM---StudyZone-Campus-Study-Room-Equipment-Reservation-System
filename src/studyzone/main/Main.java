package studyzone.main;

import com.formdev.flatlaf.FlatDarkLaf;
import studyzone.view.BookingView;
import studyzone.controller.BookingController;

public class Main {
    public static void main(String[] args) {
        try {
            FlatDarkLaf.setup();
        } catch (Exception ex) {
            System.err.println("Theme instantiation failed.");
        }

        javax.swing.SwingUtilities.invokeLater(() -> {
            BookingView systemView = new BookingView();
            new BookingController(systemView);
            systemView.setVisible(true);
        });
    }
}