package controller;

import model.CartItem;
import model.Order;
import service.OrderService;
import util.MoneyUtil;
import view.PaymentDialog;

import java.sql.SQLException;
import java.util.List;

/** Connects PaymentDialog (view) to OrderService. After a successful payment, getSavedOrder() is not null. */
public class PaymentController {

    private final PaymentDialog view;
    private final List<CartItem> cart;
    private final double total;
    private final OrderService orders;
    private Order savedOrder;

    public PaymentController(PaymentDialog view, List<CartItem> cart, double total, OrderService orders) {
        this.view = view;
        this.cart = cart;
        this.total = total;
        this.orders = orders;

        view.addCashTypingListener(this::updateChange);
        view.addConfirmListener(e -> confirm());
        view.addCancelListener(e -> view.dispose());
    }

    /** The saved order, or null if the payment was cancelled. */
    public Order getSavedOrder() { return savedOrder; }

    private void updateChange() {
        try {
            view.setChange(MoneyUtil.format(orders.calculateChange(total, view.getCashText())));
        } catch (IllegalArgumentException ex) {
            view.setChange("-");   // empty, invalid or not enough cash yet
        }
    }

    private void confirm() {
        try {
            savedOrder = orders.checkout(cart, view.getCashText());
            view.dispose();
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        } catch (SQLException ex) {
            view.showError("Database error: " + ex.getMessage());
        }
    }
}
