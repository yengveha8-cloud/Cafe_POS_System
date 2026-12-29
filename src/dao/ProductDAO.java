package dao;

import config.DBConnection;
import model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    /** keyword matches product name or category name; use "" to get all. */
    public List<Product> search(String keyword) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, p.price, p.category_id, c.category_name, p.image_path "
                   + "FROM products p LEFT JOIN categories c ON p.category_id = c.category_id "
                   + "WHERE p.product_name LIKE ? OR c.category_name LIKE ? "
                   + "ORDER BY p.product_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Product(rs.getInt("product_id"), rs.getString("product_name"),
                            rs.getDouble("price"), rs.getInt("category_id"), rs.getString("category_name"),
                            rs.getString("image_path")));
                }
            }
        }
        return list;
    }

    public List<Product> getAll() throws SQLException {
        return search("");
    }

    public void add(Product p) throws SQLException {
        String sql = "INSERT INTO products(product_name, price, category_id, image_path) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getProductName());
            ps.setDouble(2, p.getPrice());
            setCategory(ps, 3, p.getCategoryId());
            ps.setString(4, p.getImagePath());
            ps.executeUpdate();
        }
    }

    public void update(Product p) throws SQLException {
        String sql = "UPDATE products SET product_name = ?, price = ?, category_id = ?, image_path = ? WHERE product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getProductName());
            ps.setDouble(2, p.getPrice());
            setCategory(ps, 3, p.getCategoryId());
            ps.setString(4, p.getImagePath());
            ps.setInt(5, p.getProductId());
            ps.executeUpdate();
        }
    }

    public void delete(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        }
    }

    /** categoryId 0 means "no category" and is stored as NULL. */
    private void setCategory(PreparedStatement ps, int index, int categoryId) throws SQLException {
        if (categoryId > 0) ps.setInt(index, categoryId);
        else ps.setNull(index, Types.INTEGER);
    }
}