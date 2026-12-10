package Main;

import controller.page;
import javax.swing.SwingUtilities;

public class MenuUtama {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new page();
        });
    }
}
