package view;
import devtest.TestData; import javax.swing.SwingUtilities;
public class UC7App {public static void main(String[] args){SwingUtilities.invokeLater(()->new AllocationWindow(TestData.newController()).setVisible(true));}}
