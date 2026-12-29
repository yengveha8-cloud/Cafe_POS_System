package service;

import model.CartItem;
import model.Product;
import util.MoneyUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** The shopping cart for the current sale (kept in memory only). */
public class CartService {

    private final List<CartItem> items = new ArrayList<>();

    public List<CartItem> getItems() { return items; }
    public boolean isEmpty() { return items.isEmpty(); }

    /** Adds 1 of the product, or increases the quantity if it is already in the cart. */
    public void add(Product product) {
        CartItem existing = find(product.getProductId());
        if (existing != null) existing.setQuantity(existing.getQuantity() + 1);
        else items.add(new CartItem(product, 1));
    }

    /** Changes quantity by +1 / -1. When it reaches 0 the item is removed. */
    public void change(int productId, int delta) {
        CartItem item = find(productId);
        if (item == null) return;
        setQuantity(productId, item.getQuantity() + delta);
    }

    /** Sets an exact quantity. 0 or less removes the item. */
    public void setQuantity(int productId, int quantity) {
        CartItem item = find(productId);
        if (item == null) return;
        if (quantity <= 0) remove(productId);
        else item.setQuantity(quantity);
    }

    public void remove(int productId) {
        for (Iterator<CartItem> it = items.iterator(); it.hasNext(); ) {
            if (it.next().getProduct().getProductId() == productId) it.remove();
        }
    }

    public void clear() { items.clear(); }

    public double getTotal() {
        double total = 0;
        for (CartItem i : items) total += i.getSubtotal();
        return MoneyUtil.round2(total);
    }

    private CartItem find(int productId) {
        for (CartItem i : items) {
            if (i.getProduct().getProductId() == productId) return i;
        }
        return null;
    }
}
