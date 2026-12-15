
package classes;

public class Product {

    private String productId;
    private String productName;
    private String category;
    private double price;
    private int stockQuantity;
    private int minimumStockLevel;

    public Product(String productId, String productName,
                   String category, double price,
                   int stockQuantity, int minimumStockLevel) {

        setProductId(productId);
        setProductName(productName);
        setCategory(category);
        setPrice(price);
        setStockQuantity(stockQuantity);
        setMinimumStockLevel(minimumStockLevel);
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID is required.");
        }
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category is required.");
        }
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
    }

    public int getMinimumStockLevel() {
        return minimumStockLevel;
    }

    public void setMinimumStockLevel(int minimumStockLevel) {
        if (minimumStockLevel < 0) {
            throw new IllegalArgumentException("Minimum stock cannot be negative.");
        }
        this.minimumStockLevel = minimumStockLevel;
    }

    public boolean isLowStock() {
        return stockQuantity <= minimumStockLevel;
    }

    @Override
    public String toString() {
        return "Product ID: " + productId
                + "\nProduct Name: " + productName
                + "\nCategory: " + category
                + "\nPrice: " + price
                + "\nStock Quantity: " + stockQuantity
                + "\nMinimum Stock Level: " + minimumStockLevel;
    }
}
