package view;

import model.Order;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Sales history screen (ADMIN). Only shows things; logic is in HistoryController. */
public class HistoryPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Order #", "Date", "Cashier", "Total", "Cash", "Change"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtSearch = new JTextField(16);
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnToday = new JButton("Today");
    private final JButton btnShowAll = new JButton("Show All");
    private final JButton btnView = new JButton("View Receipt");
    private final JLabel lblSummary = new JLabel("Total sales: $0.00");

    private List<Order> orders = new ArrayList<>();

    public HistoryPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Order #, cashier or date (yyyy-MM-dd):"));
        top.add(txtSearch);
        top.add(btnSearch);
        top.add(btnToday);
        top.add(btnShowAll);
        top.add(btnView);
        add(top, BorderLayout.NORTH);

        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        lblSummary.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(lblSummary, BorderLayout.SOUTH);
    }

    // ----- data from the controller -----
    public void setOrders(List<Order> list) {
        orders = list;
        model.setRowCount(0);
        for (Order o : list) {
            model.addRow(new Object[]{o.getOrderId(), o.getOrderDate().format(DATE_FORMAT), o.getCashierName(),
                    MoneyUtil.format(o.getTotalAmount()), MoneyUtil.format(o.getCashReceived()),
                    MoneyUtil.format(o.getChangeAmount())});
        }
    }

    public void setSummary(int orderCount, double totalSales) {
        lblSummary.setText("Total sales (" + orderCount + " orders): " + MoneyUtil.format(totalSales));
    }

    // ----- values for the controller -----
    public String getSearchText() { return txtSearch.getText().trim(); }
    public void setSearchText(String text) { txtSearch.setText(text); }

    /** Returns -1 when no row is selected. */
    public int getSelectedOrderId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : orders.get(row).getOrderId();
    }

    public Window getWindow() { return SwingUtilities.getWindowAncestor(this); }

    // ----- messages -----
    public void showError(String message) { JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE); }

    // ----- listeners -----
    public void addSearchListener(ActionListener l) { btnSearch.addActionListener(l); txtSearch.addActionListener(l); }
    public void addTodayListener(ActionListener l) { btnToday.addActionListener(l); }
    public void addShowAllListener(ActionListener l) { btnShowAll.addActionListener(l); }
    public void addViewReceiptListener(ActionListener l) { btnView.addActionListener(l); }
    public void addRowDoubleClickListener(Runnable r) {
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) r.run(); }
        });
    }
    /** Called each time this screen becomes visible (so new sales appear). */
    public void addShownListener(Runnable r) {
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { r.run(); }
        });
    }
}
