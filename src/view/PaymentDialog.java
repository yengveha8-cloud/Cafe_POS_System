package view;

import util.MoneyUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Locale;

/** Cash payment window. Shows total, takes cash, shows change. Logic is in PaymentController. */
public class PaymentDialog extends JDialog {

    private final JTextField txtCash = new JTextField(10);
    private final JLabel lblChange = new JLabel("-");
    private final JButton btnConfirm = new JButton("Confirm Payment");
    private final JButton btnCancel = new JButton("Cancel");

    public PaymentDialog(Window owner, double total) {
        super(owner, "Cash Payment", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        Font big = new Font("SansSerif", Font.BOLD, 20);
        JLabel lblTotal = new JLabel(MoneyUtil.format(total));
        lblTotal.setFont(big);
        lblChange.setFont(big);
        txtCash.setFont(big);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 8, 20));
        form.add(new JLabel("Total:"));         form.add(lblTotal);
        form.add(new JLabel("Cash received:")); form.add(txtCash);
        form.add(new JLabel("Change:"));        form.add(lblChange);

        // Quick cash buttons (view-only convenience)
        JPanel quick = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        JButton exact = new JButton("Exact");
        exact.addActionListener(e -> txtCash.setText(String.format(Locale.US, "%.2f", total)));
        quick.add(exact);
        for (String amount : new String[]{"5", "10", "20", "50"}) {
            JButton b = new JButton("$" + amount);
            b.addActionListener(e -> txtCash.setText(amount));
            quick.add(b);
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.add(btnConfirm);
        buttons.add(btnCancel);

        JPanel south = new JPanel(new BorderLayout());
        south.add(quick, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnConfirm);   // Enter = Confirm
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public String getCashText() { return txtCash.getText(); }
    public void setChange(String text) { lblChange.setText(text); }
    public void showError(String message) { JOptionPane.showMessageDialog(this, message, "Payment", JOptionPane.ERROR_MESSAGE); }

    public void addCashTypingListener(Runnable r) {
        txtCash.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }
    public void addConfirmListener(ActionListener l) { btnConfirm.addActionListener(l); }
    public void addCancelListener(ActionListener l) { btnCancel.addActionListener(l); }
}
