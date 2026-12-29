package view;

import config.AppTheme;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

/** Main window: sidebar navigation + content area. Admin sees more menus than Cashier. */
public class DashboardFrame extends JFrame {

    public static final String POS = "POS";
    public static final String PRODUCTS = "PRODUCTS";
    public static final String HISTORY = "HISTORY";

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JPanel> panels = new HashMap<>();
    private final JButton btnLogout = new JButton("Logout");

    public DashboardFrame(User user) {
        super("Cafe POS - " + user.getFullName() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(AppTheme.DARK);
        side.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        JLabel hello = new JLabel("<html><div style='color:white'>Hello,<br><b>"
                + user.getFullName() + "</b><br>" + user.getRole() + "</div></html>");
        hello.setAlignmentX(0f);
        side.add(hello);
        side.add(Box.createVerticalStrut(25));

        // Everyone gets the POS screen
        setPanel(POS, new PlaceholderPanel("POS & Shopping Cart"));
        side.add(navButton("POS / Sales", POS));

        // Only ADMIN gets product management and sales history
        if (user.isAdmin()) {
            setPanel(PRODUCTS, new PlaceholderPanel("Product Management"));
            setPanel(HISTORY, new PlaceholderPanel("Sales History"));
            side.add(Box.createVerticalStrut(8));
            side.add(navButton("Products", PRODUCTS));
            side.add(Box.createVerticalStrut(8));
            side.add(navButton("Sales History", HISTORY));
        }

        side.add(Box.createVerticalGlue());
        AppTheme.styleNavButton(btnLogout);
        side.add(btnLogout);

        setLayout(new BorderLayout());
        add(side, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        setSize(1100, 650);
        setLocationRelativeTo(null);
    }

    private JButton navButton(String text, String cardName) {
        JButton b = new JButton(text);
        AppTheme.styleNavButton(b);
        b.addActionListener(e -> cards.show(content, cardName));
        return b;
    }

    /** Puts a panel in a menu slot. Replaces whatever was there (e.g. the placeholder). */
    public void setPanel(String cardName, JPanel panel) {
        JPanel old = panels.put(cardName, panel);
        if (old != null) content.remove(old);
        content.add(panel, cardName);
        content.revalidate();
        content.repaint();
    }
    
    /** Shows one of the menu screens (POS, PRODUCTS, HISTORY). */
    public void showPanel(String cardName) { cards.show(content, cardName); }

    public void addLogoutListener(ActionListener l) { btnLogout.addActionListener(l); }

    public boolean confirmLogout() {
        return JOptionPane.showConfirmDialog(this, "Log out?", "Logout",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}