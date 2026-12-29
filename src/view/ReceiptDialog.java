package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException;

/** Shows a receipt as text with Print and Close buttons. Logic is in ReceiptController. */
public class ReceiptDialog extends JDialog {

    private final JTextArea area = new JTextArea();
    private final JButton btnPrint = new JButton("Print");
    private final JButton btnClose = new JButton("Close");

    public ReceiptDialog(Window owner, String receiptText, int orderId) {
        super(owner, "Receipt #" + orderId, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        area.setText(receiptText);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        area.setCaretPosition(0);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.add(btnPrint);
        buttons.add(btnClose);

        setLayout(new BorderLayout());
        add(new JScrollPane(area), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        btnClose.addActionListener(e -> dispose());   // view-only action
        setSize(380, 560);
        setLocationRelativeTo(owner);
    }

    /** Opens the system print dialog. */
    public void print() throws PrinterException {
        area.print(null, null, true, null, null, true);
    }

    public void showError(String message) { JOptionPane.showMessageDialog(this, message, "Print", JOptionPane.ERROR_MESSAGE); }
    public void addPrintListener(ActionListener l) { btnPrint.addActionListener(l); }
}
