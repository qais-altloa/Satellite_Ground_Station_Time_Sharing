package devtest;

import view.ConflictWindow;

import javax.swing.SwingUtilities;

public class DemoApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ConflictWindow(TestData.newController()).setVisible(true));
    }
}
