
package classes;

public class SaleItem {

    private String saleItemId;
    private String productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double subtotal;

    public SaleItem(String saleItemId, String productId,
                    String productName, int quantity,
                    double unitPrice) {

        setSaleItemId(saleItemId);
        setProductId(productId);
        setProductName(productName);
        setQuantity(quantity);
        setUnitPrice(unitPrice);
        calculateSubtotal();
    }

    public String getSaleItemId() {
        return saleItemId;
    }

    public void setSaleItemId(String saleItemId) {
        if (saleItemId == null || saleItemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Sale item ID is required.");
        }
        this.saleItemId = saleItemId;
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
        calculateSubtotal();
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.unitPrice = unitPrice;
        calculateSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    private void calculateSubtotal() {
        subtotal = quantity * unitPrice;
    }

    @Override
    public String toString() {
        return productName
                + " | Quantity: " + quantity
                + " | Unit Price: " + unitPrice
                + " | Subtotal: " + subtotal;
    }
}
