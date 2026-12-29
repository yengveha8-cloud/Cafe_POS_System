package service;

import dao.ProductDAO;
import model.Product;
import util.MoneyUtil;

import java.sql.SQLException;
import java.util.List;

public class ProductService {

    private final ProductDAO dao = new ProductDAO();

    public List<Product> getAll() throws SQLException { return dao.getAll(); }

    public List<Product> search(String keyword) throws SQLException {
        return dao.search(keyword == null ? "" : keyword.trim());
    }

    /** priceText comes straight from a JTextField, so it is validated here. */
    public void add(String name, String priceText, int categoryId, String imagePath) throws SQLException {
        dao.add(new Product(0, validName(name), parsePrice(priceText), categoryId, null, imagePath));
    }

    public void update(int productId, String name, String priceText, int categoryId, String imagePath) throws SQLException {
        dao.update(new Product(productId, validName(name), parsePrice(priceText), categoryId, null, imagePath));
    }

    public void delete(int productId) throws SQLException { dao.delete(productId); }

    private String validName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        return name.trim();
    }

    private double parsePrice(String text) {
        try {
            double price = Double.parseDouble(text.trim());
            if (price < 0) throw new NumberFormatException();
            return MoneyUtil.round2(price);
        } catch (Exception e) {
            throw new IllegalArgumentException("Price must be a number, 0 or more.");
        }
    }
}