package view;

import model.Category;
import model.Product;
import util.ImageUtil;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Product management screen (ADMIN). Only shows things; logic is in ProductController. */
public class ProductPanel extends JPanel {

    private static final int THUMB = 56;     // picture size inside the table
    private static final int PREVIEW = 100;  // picture size in the form

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Image", "ID", "Name", "Category", "Price"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
        @Override public Class<?> getColumnClass(int col) { return col == 0 ? Icon.class : Object.class; }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtSearch = new JTextField(15);
    private final JTextField txtName = new JTextField(14);
    private final JTextField txtPrice = new JTextField(7);
    private final JComboBox<Category> cmbCategory = new JComboBox<>();
    private final JLabel lblPreview = new JLabel();

    private final JButton btnSearch = new JButton("Search");
    private final JButton btnShowAll = new JButton("Show All");
    private final JButton btnAdd = new JButton("Add");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnChooseImage = new JButton("Choose Image");
    private final JButton btnRemoveImage = new JButton("Remove Image");
    private final JButton btnAddCat = new JButton("+ Category");
    private final JButton btnRenameCat = new JButton("Rename Category");
    private final JButton btnDeleteCat = new JButton("Delete Category");

    private List<Product> products = new ArrayList<>();
    private String imageName;   // picture of the product being edited (null = none)

    public ProductPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search product or category:"));
        top.add(txtSearch);
        top.add(btnSearch);
        top.add(btnShowAll);
        add(top, BorderLayout.NORTH);

        table.setRowHeight(THUMB + 8);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(1).setMaxWidth(60);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- bottom: picture preview + form rows -----
        lblPreview.setPreferredSize(new Dimension(PREVIEW + 6, PREVIEW + 6));
        lblPreview.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel rows = new JPanel(new GridLayout(3, 1));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Name")); row1.add(txtName);
        row1.add(new JLabel("Price")); row1.add(txtPrice);
        row1.add(new JLabel("Category")); row1.add(cmbCategory);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : new JButton[]{btnAdd, btnUpdate, btnDelete, btnClear, btnChooseImage, btnRemoveImage}) row2.add(b);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : new JButton[]{btnAddCat, btnRenameCat, btnDeleteCat}) row3.add(b);
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        JPanel form = new JPanel(new BorderLayout(10, 0));
        form.add(lblPreview, BorderLayout.WEST);
        form.add(rows, BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);

        // Clicking a row copies it into the form (pure view behaviour)
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelection();
        });
        btnRemoveImage.addActionListener(e -> setImageName(null));   // form-only action
        setImageName(null);
    }

    // ----- data from the controller -----
    public void setProducts(List<Product> list) {
        products = list;
        model.setRowCount(0);
        for (Product p : list) {
            model.addRow(new Object[]{ImageUtil.loadIcon(p.getImagePath(), THUMB), p.getProductId(), p.getProductName(),
                    p.getCategoryName(), MoneyUtil.format(p.getPrice())});
        }
    }

    public void setCategories(List<Category> list) {
        cmbCategory.removeAllItems();
        cmbCategory.addItem(new Category(0, "(none)"));
        for (Category c : list) cmbCategory.addItem(c);
    }

    // ----- values for the controller -----
    public String getSearchText() { return txtSearch.getText().trim(); }
    public String getProductName() { return txtName.getText(); }
    public String getPriceText() { return txtPrice.getText(); }
    public Category getSelectedCategory() { return (Category) cmbCategory.getSelectedItem(); }
    public int getSelectedCategoryId() { return getSelectedCategory().getCategoryId(); }

    /** Picture file name of the product being edited, or null. */
    public String getImageName() { return imageName; }

    public void setImageName(String name) {
        imageName = name;
        lblPreview.setIcon(ImageUtil.loadIcon(name, PREVIEW));
    }

    /** Opens a file dialog. Returns the chosen picture, or null if cancelled. */
    public File chooseImageFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images (png, jpg, gif)", "png", "jpg", "jpeg", "gif"));
        return chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    /** Returns -1 when no row is selected. */
    public int getSelectedProductId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : products.get(row).getProductId();
    }

    public void clearSearch() { txtSearch.setText(""); }

    public void clearForm() {
        table.clearSelection();
        txtName.setText("");
        txtPrice.setText("");
        cmbCategory.setSelectedIndex(0);
        setImageName(null);
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Product p = products.get(row);
        txtName.setText(p.getProductName());
        txtPrice.setText(String.valueOf(p.getPrice()));
        cmbCategory.setSelectedIndex(0);
        for (int i = 0; i < cmbCategory.getItemCount(); i++) {
            if (cmbCategory.getItemAt(i).getCategoryId() == p.getCategoryId()) cmbCategory.setSelectedIndex(i);
        }
        setImageName(p.getImagePath());
    }

    // ----- messages -----
    public void showError(String message) { JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE); }
    public void showInfo(String message) { JOptionPane.showMessageDialog(this, message); }
    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    /** Returns the typed text, or null if cancelled. */
    public String prompt(String message, String initial) {
        return (String) JOptionPane.showInputDialog(this, message, "Category", JOptionPane.PLAIN_MESSAGE, null, null, initial);
    }

    // ----- listeners -----
    public void addSearchListener(ActionListener l) { btnSearch.addActionListener(l); txtSearch.addActionListener(l); }
    public void addShowAllListener(ActionListener l) { btnShowAll.addActionListener(l); }
    public void addAddListener(ActionListener l) { btnAdd.addActionListener(l); }
    public void addUpdateListener(ActionListener l) { btnUpdate.addActionListener(l); }
    public void addDeleteListener(ActionListener l) { btnDelete.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }
    public void addChooseImageListener(ActionListener l) { btnChooseImage.addActionListener(l); }
    public void addAddCategoryListener(ActionListener l) { btnAddCat.addActionListener(l); }
    public void addRenameCategoryListener(ActionListener l) { btnRenameCat.addActionListener(l); }
    public void addDeleteCategoryListener(ActionListener l) { btnDeleteCat.addActionListener(l); }
}