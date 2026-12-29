package view;

import model.CartItem;
import model.Product;
import util.ImageUtil;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** POS screen: product cards (picture + name + price) on the left, shopping cart on the right. */
public class PosPanel extends JPanel {

    private static final int PICTURE = 88;      // picture size on a card
    private static final int CARD_W = 130;      // card size
    private static final int CARD_H = 150;
    private static final int GAP = 10;

    private final JPanel grid = new JPanel(new GridLayout(0, 3, GAP, GAP));
    private final JScrollPane gridScroll;
    private final JTextField txtSearch = new JTextField(16);

    private final DefaultTableModel cartModel = new DefaultTableModel(new String[]{"Item", "Price", "Qty", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel lblTotal = new JLabel("Total: $0.00");

    private final JButton btnPlus = new JButton("+");
    private final JButton btnMinus = new JButton("-");
    private final JButton btnSetQty = new JButton("Set Qty");
    private final JButton btnRemove = new JButton("Remove");
    private final JButton btnClear = new JButton("Clear Cart");
    private final JButton btnPay = new JButton("PAY");

    private List<CartItem> cartItems = new ArrayList<>();
    private Consumer<Product> productClickListener;

    public PosPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ----- left: search + product cards -----
        JPanel left = new JPanel(new BorderLayout(6, 6));
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search:"));
        search.add(txtSearch);
        search.add(new JLabel("(click a product to add it to the cart)"));
        left.add(search, BorderLayout.NORTH);

        JPanel holder = new JPanel(new BorderLayout());   // keeps cards at the top, not stretched
        holder.add(grid, BorderLayout.NORTH);
        gridScroll = new JScrollPane(holder);
        gridScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gridScroll.getVerticalScrollBar().setUnitIncrement(16);
        gridScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { updateColumns(); }
        });
        left.add(gridScroll, BorderLayout.CENTER);

        // ----- right: cart -----
        JPanel right = new JPanel(new BorderLayout(6, 6));
        right.setPreferredSize(new Dimension(400, 0));
        cartTable.setRowHeight(28);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : new JButton[]{btnPlus, btnMinus, btnSetQty, btnRemove, btnClear}) buttons.add(b);

        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 22));
        btnPay.setFont(new Font("SansSerif", Font.BOLD, 18));
        JPanel payRow = new JPanel(new BorderLayout(10, 0));
        payRow.add(lblTotal, BorderLayout.CENTER);
        payRow.add(btnPay, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(payRow, BorderLayout.SOUTH);
        right.add(bottom, BorderLayout.SOUTH);

        add(left, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }

    /** As many cards per row as fit in the available width. */
    private void updateColumns() {
        int columns = Math.max(1, gridScroll.getViewport().getWidth() / (CARD_W + GAP));
        GridLayout layout = (GridLayout) grid.getLayout();
        if (layout.getColumns() != columns) {
            layout.setColumns(columns);
            grid.revalidate();
        }
    }

    // ----- data from the controller -----
    /** Builds one clickable card per product. */
    public void setProducts(List<Product> list) {
        grid.removeAll();
        for (Product p : list) grid.add(createCard(p));
        updateColumns();
        grid.revalidate();
        grid.repaint();
    }

    private JButton createCard(Product p) {
        JButton card = new JButton();
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        card.setFocusPainted(false);
        card.setPreferredSize(new Dimension(CARD_W, CARD_H));
        card.setToolTipText(p.getProductName());

        JLabel picture = new JLabel(ImageUtil.loadIcon(p.getImagePath(), PICTURE), SwingConstants.CENTER);
        JLabel name = new JLabel(p.getProductName(), SwingConstants.CENTER);   // long names end with "..."
        JLabel price = new JLabel(MoneyUtil.format(p.getPrice()), SwingConstants.CENTER);
        price.setFont(price.getFont().deriveFont(Font.BOLD, 14f));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(name);
        text.add(price);

        card.add(picture, BorderLayout.CENTER);
        card.add(text, BorderLayout.SOUTH);
        card.addActionListener(e -> {
            if (productClickListener != null) productClickListener.accept(p);
        });
        return card;
    }

    /** Shows the cart and keeps the same row selected (so +/- can be clicked repeatedly). */
    public void setCart(List<CartItem> items, double total) {
        int selectedId = getSelectedCartProductId();
        cartItems = new ArrayList<>(items);
        cartModel.setRowCount(0);
        for (CartItem i : cartItems) {
            cartModel.addRow(new Object[]{i.getProduct().getProductName(), MoneyUtil.format(i.getProduct().getPrice()),
                    i.getQuantity(), MoneyUtil.format(i.getSubtotal())});
        }
        for (int r = 0; r < cartItems.size(); r++) {
            if (cartItems.get(r).getProduct().getProductId() == selectedId) cartTable.setRowSelectionInterval(r, r);
        }
        lblTotal.setText("Total: " + MoneyUtil.format(total));
    }

    // ----- values for the controller -----
    public String getSearchText() { return txtSearch.getText().trim(); }

    /** Returns -1 when no cart row is selected. */
    public int getSelectedCartProductId() {
        int row = cartTable.getSelectedRow();
        return (row < 0 || row >= cartItems.size()) ? -1 : cartItems.get(row).getProduct().getProductId();
    }

    /** The window that contains this panel (used as the owner of dialogs). */
    public Window getWindow() { return SwingUtilities.getWindowAncestor(this); }

    // ----- messages -----
    public void showError(String message) { JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE); }
    public void showInfo(String message) { JOptionPane.showMessageDialog(this, message); }
    public String promptQuantity() { return JOptionPane.showInputDialog(this, "Quantity:"); }

    // ----- listeners -----
    public void addSearchListener(Runnable r) {
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }
    /** Called each time this screen becomes visible (so the product list is fresh). */
    public void addShownListener(Runnable r) {
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { r.run(); }
        });
    }
    /** Called with the product when a card is clicked. */
    public void addProductClickListener(Consumer<Product> l) { productClickListener = l; }
    public void addPlusListener(ActionListener l) { btnPlus.addActionListener(l); }
    public void addMinusListener(ActionListener l) { btnMinus.addActionListener(l); }
    public void addSetQtyListener(ActionListener l) { btnSetQty.addActionListener(l); }
    public void addRemoveListener(ActionListener l) { btnRemove.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }
    public void addPayListener(ActionListener l) { btnPay.addActionListener(l); }
}