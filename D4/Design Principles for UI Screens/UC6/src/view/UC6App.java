package view;

import controller.ConflictResolutionController;

import javax.swing.SwingUtilities;

public class UC6App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new ConflictWindow(new ConflictResolutionController()).setVisible(true));
    }
}
