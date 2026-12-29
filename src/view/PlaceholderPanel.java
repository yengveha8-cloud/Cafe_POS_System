package view;

import javax.swing.*;
import java.awt.*;

/** Temporary screen. Each team member replaces it with the real panel for their part. */
public class PlaceholderPanel extends JPanel {

    public PlaceholderPanel(String title) {
        setLayout(new GridBagLayout());
        JLabel label = new JLabel(title + " (coming soon)");
        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(label);
    }
}
