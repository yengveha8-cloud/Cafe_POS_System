package service;

import dao.OrderDAO;
import model.CartItem;
import model.Order;
import model.OrderDetail;
import model.User;
import util.MoneyUtil;
import util.Session;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OrderService {

    private final OrderDAO dao = new OrderDAO();

    /** Change = cash - total. Throws if cash is invalid or too small. */
    public double calculateChange(double total, String cashText) {
        double cash;
        try {
            cash = Double.parseDouble(cashText.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Enter a valid cash amount.");
        }
        if (cash < total) throw new IllegalArgumentException("Cash is less than the total.");
        return MoneyUtil.round2(cash - total);
    }

    /** Validates, saves the order (transaction) and returns the saved order with its lines. */
    public Order checkout(List<CartItem> cart, String cashText) throws SQLException {
        if (cart.isEmpty()) throw new IllegalArgumentException("The cart is empty.");
        User user = Session.getCurrentUser();
        if (user == null) throw new IllegalStateException("No user is logged in.");

        double total = 0;
        Order order = new Order();
        for (CartItem c : cart) {
            order.getDetails().add(new OrderDetail(c.getProduct().getProductId(),
                    c.getProduct().getProductName(), c.getProduct().getPrice(), c.getQuantity()));
            total += c.getSubtotal();
        }
        total = MoneyUtil.round2(total);
        double change = calculateChange(total, cashText);

        order.setUserId(user.getUserId());
        order.setTotalAmount(total);
        order.setCashReceived(MoneyUtil.round2(Double.parseDouble(cashText.trim())));
        order.setChangeAmount(change);

        int id = dao.save(order);
        return dao.findById(id);
    }

    public Order getOrder(int orderId) throws SQLException { return dao.findById(orderId); }
    public List<Order> search(String keyword) throws SQLException { return dao.search(keyword == null ? "" : keyword.trim()); }
    public double getTotalSales(String keyword) throws SQLException { return dao.getTotalSales(keyword == null ? "" : keyword.trim()); }

    /** Plain-text receipt, ready for a JTextArea or printing. */
    public String buildReceipt(Order o) {
        String line = "--------------------------------\n";
        StringBuilder sb = new StringBuilder();
        sb.append("          CAFE POS\n");
        sb.append("      Thank you for visiting!\n").append(line);
        sb.append(String.format("Order #: %d%n", o.getOrderId()));
        sb.append(String.format("Date   : %s%n", o.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
        sb.append(String.format("Cashier: %s%n", o.getCashierName())).append(line);
        for (OrderDetail d : o.getDetails()) {
            sb.append(d.getProductName()).append("\n");
            sb.append(String.format("  %d x %-8s %13s%n", d.getQuantity(),
                    MoneyUtil.format(d.getUnitPrice()), MoneyUtil.format(d.getSubtotal())));
        }
        sb.append(line);
        sb.append(String.format("%-16s %15s%n", "TOTAL", MoneyUtil.format(o.getTotalAmount())));
        sb.append(String.format("%-16s %15s%n", "CASH", MoneyUtil.format(o.getCashReceived())));
        sb.append(String.format("%-16s %15s%n", "CHANGE", MoneyUtil.format(o.getChangeAmount())));
        sb.append(line).append("        See you again!\n");
        return sb.toString();
    }
}
