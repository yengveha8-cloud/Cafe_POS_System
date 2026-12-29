package dao;

import config.DBConnection;
import model.Order;
import model.OrderDetail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    private static final String SELECT_ORDER =
        "SELECT o.order_id, o.user_id, u.full_name, o.order_date, o.total_amount, o.cash_received, o.change_amount "
      + "FROM orders o JOIN users u ON o.user_id = u.user_id ";

    /** Saves the order and all its lines in ONE transaction. Returns the new order_id. */
    public int save(Order order) throws SQLException {
        String sqlOrder = "INSERT INTO orders(user_id, total_amount, cash_received, change_amount) VALUES (?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO order_details(order_id, product_id, product_name, unit_price, quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = con.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, order.getUserId());
                    ps.setDouble(2, order.getTotalAmount());
                    ps.setDouble(3, order.getCashReceived());
                    ps.setDouble(4, order.getChangeAmount());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sqlDetail)) {
                    for (OrderDetail d : order.getDetails()) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, d.getProductId());
                        ps.setString(3, d.getProductName());
                        ps.setDouble(4, d.getUnitPrice());
                        ps.setInt(5, d.getQuantity());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
                return orderId;
            } catch (SQLException e) {
                con.rollback();   // undo everything if any step fails
                throw e;
            }
        }
    }

    /** Loads one order with its lines, or null if not found. */
    public Order findById(int orderId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ORDER + "WHERE o.order_id = ?")) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Order o = map(rs);
                o.setDetails(findDetails(con, orderId));
                return o;
            }
        }
    }

    /**
     * Search rules (keyword is typed by the user):
     *  - empty                      -> all orders
     *  - digits only, e.g. 6        -> the order with that exact number
     *  - digits and '-', e.g. 2026-11-14 or 2026-11 -> orders whose date starts with it
     *  - anything else              -> cashier name contains the text
     */
    public List<Order> search(String keyword) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = SELECT_ORDER + whereClause(keyword) + " ORDER BY o.order_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Total sales of the orders matching the same keyword as search(). */
    public double getTotalSales(String keyword) throws SQLException {
        String sql = "SELECT COALESCE(SUM(o.total_amount), 0) FROM orders o "
                   + "JOIN users u ON o.user_id = u.user_id " + whereClause(keyword);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble(1);
            }
        }
    }

    private static boolean isOrderNumber(String keyword) { return keyword.matches("\\d{1,9}"); }
    private static boolean isDate(String keyword) { return keyword.contains("-") && keyword.matches("[0-9-]+"); }

    private String whereClause(String keyword) {
        if (keyword.isEmpty()) return "WHERE 1 = 1";
        if (isOrderNumber(keyword)) return "WHERE o.order_id = ?";
        if (isDate(keyword)) return "WHERE DATE_FORMAT(o.order_date, '%Y-%m-%d') LIKE ?";
        return "WHERE u.full_name LIKE ?";
    }

    private void bind(PreparedStatement ps, String keyword) throws SQLException {
        if (keyword.isEmpty()) return;
        if (isOrderNumber(keyword)) ps.setInt(1, Integer.parseInt(keyword));
        else if (isDate(keyword)) ps.setString(1, keyword + "%");
        else ps.setString(1, "%" + keyword + "%");
    }

    private List<OrderDetail> findDetails(Connection con, int orderId) throws SQLException {
        List<OrderDetail> list = new ArrayList<>();
        String sql = "SELECT product_id, product_name, unit_price, quantity FROM order_details WHERE order_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderDetail(rs.getInt("product_id"), rs.getString("product_name"),
                                             rs.getDouble("unit_price"), rs.getInt("quantity")));
                }
            }
        }
        return list;
    }

    private Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setUserId(rs.getInt("user_id"));
        o.setCashierName(rs.getString("full_name"));
        o.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setCashReceived(rs.getDouble("cash_received"));
        o.setChangeAmount(rs.getDouble("change_amount"));
        return o;
    }
}