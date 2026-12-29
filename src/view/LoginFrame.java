package view;

import config.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/** Login screen. Only shows things; the logic is in LoginController. */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JButton btnLogin = new JButton("Login");

    public LoginFrame() {
        super("Cafe POS - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppTheme.LIGHT);
        p.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 7, 7, 7);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("CAFE POS", SwingConstants.CENTER);
        title.setFont(AppTheme.TITLE);
        title.setForeground(AppTheme.DARK);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(title, g);

        g.gridwidth = 1; g.gridy = 1;
        p.add(new JLabel("Username"), g);
        g.gridx = 1;
        p.add(txtUsername, g);

        g.gridx = 0; g.gridy = 2;
        p.add(new JLabel("Password"), g);
        g.gridx = 1;
        p.add(txtPassword, g);

        btnLogin.setBackground(AppTheme.ACCENT);
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFocusPainted(false);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        p.add(btnLogin, g);

        setContentPane(p);
        getRootPane().setDefaultButton(btnLogin);   // Enter key = click Login
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    public String getUsername() { return txtUsername.getText(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }

    public void addLoginListener(ActionListener l) { btnLogin.addActionListener(l); }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login failed", JOptionPane.WARNING_MESSAGE);
    }

    public void clearPassword() {
        txtPassword.setText("");
        txtPassword.requestFocus();
    }
}
