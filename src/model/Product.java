package model;

public class Product {
    private int productId;
    private String productName;
    private double price;
    private int categoryId;
    private String categoryName;
    private String imagePath;   // file name inside the "images" folder, or null

    public Product(int productId, String productName, double price, int categoryId, String categoryName) {
        this(productId, productName, price, categoryId, categoryName, null);
    }

    public Product(int productId, String productName, double price, int categoryId, String categoryName, String imagePath) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.categoryId = categoryId;
        this.categoryName = (categoryName == null) ? "" : categoryName;
        this.imagePath = imagePath;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getPrice() { return price; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getImagePath() { return imagePath; }

    public void setProductName(String productName) { this.productName = productName; }
    public void setPrice(double price) { this.price = price; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}