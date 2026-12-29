package controller;

import model.Order;
import model.Product;
import service.CartService;
import service.OrderService;
import service.ProductService;
import view.PaymentDialog;
import view.PosPanel;
import view.ReceiptDialog;

import java.sql.SQLException;

/** Connects PosPanel (view) to ProductService, CartService and the payment flow. */
public class PosController {

    private final PosPanel view;
    private final ProductService products = new ProductService();
    private final CartService cart = new CartService();
    private final OrderService orders = new OrderService();

    public PosController(PosPanel view) {
        this.view = view;

        view.addSearchListener(this::loadProducts);
        view.addShownListener(this::loadProducts);
        view.addProductClickListener(this::addToCart);
        view.addPlusListener(e -> changeQuantity(1));
        view.addMinusListener(e -> changeQuantity(-1));
        view.addSetQtyListener(e -> setQuantity());
        view.addRemoveListener(e -> removeSelected());
        view.addClearListener(e -> { cart.clear(); refreshCart(); });
        view.addPayListener(e -> pay());

        loadProducts();
        refreshCart();
    }

    public CartService getCart() { return cart; }

    private void loadProducts() {
        try {
            view.setProducts(products.search(view.getSearchText()));
        } catch (SQLException ex) {
            view.showError("Database error: " + ex.getMessage());
        }
    }

    private void refreshCart() {
        view.setCart(cart.getItems(), cart.getTotal());
    }

    /** Called when a product card is clicked: adds 1 to the cart. */
    private void addToCart(Product p) {
        cart.add(p);
        refreshCart();
    }

    private void changeQuantity(int delta) {
        int id = view.getSelectedCartProductId();
        if (id < 0) { view.showError("Select an item in the cart first."); return; }
        cart.change(id, delta);
        refreshCart();
    }

    private void setQuantity() {
        int id = view.getSelectedCartProductId();
        if (id < 0) { view.showError("Select an item in the cart first."); return; }
        String text = view.promptQuantity();
        if (text == null) return;
        try {
            cart.setQuantity(id, Integer.parseInt(text.trim()));
            refreshCart();
        } catch (NumberFormatException ex) {
            view.showError("Enter a whole number.");
        }
    }

    private void removeSelected() {
        int id = view.getSelectedCartProductId();
        if (id < 0) { view.showError("Select an item in the cart first."); return; }
        cart.remove(id);
        refreshCart();
    }

    /** Payment flow: open cash dialog -> save order -> clear cart -> show receipt. */
    private void pay() {
        if (cart.isEmpty()) { view.showError("The cart is empty."); return; }

        PaymentDialog dialog = new PaymentDialog(view.getWindow(), cart.getTotal());
        PaymentController payment = new PaymentController(dialog, cart.getItems(), cart.getTotal(), orders);
        dialog.setVisible(true);                       // waits here until the dialog closes

        Order saved = payment.getSavedOrder();
        if (saved == null) return;                     // cancelled

        cart.clear();
        refreshCart();

        ReceiptDialog receipt = new ReceiptDialog(view.getWindow(), orders.buildReceipt(saved), saved.getOrderId());
        new ReceiptController(receipt);
        receipt.setVisible(true);
    }
}