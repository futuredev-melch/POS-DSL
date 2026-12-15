
package classes;

import java.time.LocalDateTime;

public class StockMovement {

    private String movementId;
    private String productId;
    private String movementType;
    private int quantity;
    private LocalDateTime movementDate;
    private String remarks;

    public StockMovement(String movementId, String productId,
                         String movementType, int quantity,
                         LocalDateTime movementDate, String remarks) {

        setMovementId(movementId);
        setProductId(productId);
        setMovementType(movementType);
        setQuantity(quantity);
        setMovementDate(movementDate);
        setRemarks(remarks);
    }

    public String getMovementId() {
        return movementId;
    }

    public void setMovementId(String movementId) {
        if (movementId == null || movementId.trim().isEmpty()) {
            throw new IllegalArgumentException("Movement ID is required.");
        }
        this.movementId = movementId;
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

    public String getMovementType() {
        return movementType;
    }

    public void setMovementType(String movementType) {
        if (movementType == null ||
            (!movementType.equalsIgnoreCase("IN") &&
             !movementType.equalsIgnoreCase("OUT"))) {

            throw new IllegalArgumentException(
                "Movement type must be IN or OUT."
            );
        }

        this.movementType = movementType.toUpperCase();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    public LocalDateTime getMovementDate() {
        return movementDate;
    }

    public void setMovementDate(LocalDateTime movementDate) {
        if (movementDate == null) {
            throw new IllegalArgumentException("Movement date is required.");
        }
        this.movementDate = movementDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks == null ? "" : remarks;
    }

    @Override
    public String toString() {
        return "Movement ID: " + movementId
                + "\nProduct ID: " + productId
                + "\nMovement Type: " + movementType
                + "\nQuantity: " + quantity
                + "\nMovement Date: " + movementDate
                + "\nRemarks: " + remarks;
    }
}
