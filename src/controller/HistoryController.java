package controller;

import model.Order;
import service.OrderService;
import view.HistoryPanel;
import view.ReceiptDialog;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Connects HistoryPanel (view) to OrderService. */
public class HistoryController {

    private final HistoryPanel view;
    private final OrderService orders = new OrderService();

    public HistoryController(HistoryPanel view) {
        this.view = view;

        view.addSearchListener(e -> refresh());
        view.addTodayListener(e -> { view.setSearchText(LocalDate.now().toString()); refresh(); });
        view.addShowAllListener(e -> { view.setSearchText(""); refresh(); });
        view.addViewReceiptListener(e -> showReceipt());
        view.addRowDoubleClickListener(this::showReceipt);
        view.addShownListener(this::refresh);

        refresh();
    }

    private void refresh() {
        try {
            String keyword = view.getSearchText();
            List<Order> list = orders.search(keyword);
            view.setOrders(list);
            view.setSummary(list.size(), orders.getTotalSales(keyword));
        } catch (SQLException ex) {
            view.showError("Database error: " + ex.getMessage());
        }
    }

    private void showReceipt() {
        int id = view.getSelectedOrderId();
        if (id < 0) { view.showError("Select an order first."); return; }
        try {
            Order order = orders.getOrder(id);
            if (order == null) { view.showError("Order not found."); return; }
            ReceiptDialog dialog = new ReceiptDialog(view.getWindow(), orders.buildReceipt(order), id);
            new ReceiptController(dialog);
            dialog.setVisible(true);
        } catch (SQLException ex) {
            view.showError("Database error: " + ex.getMessage());
        }
    }
}