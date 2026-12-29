package model;

/** One saved line of an order. Name and price are copied from the product at sale time. */
public class OrderDetail {
    private int productId;
    private String productName;
    private double unitPrice;
    private int quantity;

    public OrderDetail(int productId, String productName, double unitPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return unitPrice * quantity; }
}