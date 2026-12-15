
package data;

import java.util.ArrayList;
import java.util.List;

import classes.StockMovement;

public class StockData {

    private final ArrayList<StockMovement> stockMovements;

    public StockData() {
        stockMovements = new ArrayList<>();
    }

    // Record a stock movement
    public boolean recordStockMovement(StockMovement movement) {

        if (movement == null) {
            return false;
        }

        // Prevent duplicate movement IDs
        if (findMovementById(movement.getMovementId()) != null) {
            return false;
        }

        // Prevent invalid quantities
        if (movement.getQuantity() <= 0) {
            return false;
        }

        stockMovements.add(movement);
        return true;
    }

    // Retrieve all stock movements
    public List<StockMovement> getAllStockMovements() {
        return new ArrayList<>(stockMovements);
    }

    // Search movement using movement ID
    public StockMovement findMovementById(String movementId) {

        if (movementId == null || movementId.trim().isEmpty()) {
            return null;
        }

        for (StockMovement movement : stockMovements) {

            if (movement.getMovementId()
                    .equalsIgnoreCase(movementId.trim())) {
                return movement;
            }
        }

        return null;
    }

    public boolean removeStockMovement(String movementId) {

        if (movementId == null || movementId.trim().isEmpty()) {
            return false;
        }

        StockMovement movement = findMovementById(movementId);

        if (movement == null) {
            return false;
        }

        return stockMovements.remove(movement);
    }

    // Retrieve movements using product ID
    public List<StockMovement> getMovementsByProductId(String productId) {

        List<StockMovement> result = new ArrayList<>();

        if (productId == null || productId.trim().isEmpty()) {
            return result;
        }

        for (StockMovement movement : stockMovements) {

            if (movement.getProductId()
                    .equalsIgnoreCase(productId.trim())) {
                result.add(movement);
            }
        }

        return result;
    }

    // Retrieve movements by type (IN or OUT)
    public List<StockMovement> getMovementsByType(String movementType) {

        List<StockMovement> result = new ArrayList<>();

        if (movementType == null) {
            return result;
        }

        for (StockMovement movement : stockMovements) {

            if (movement.getMovementType()
                    .equalsIgnoreCase(movementType.trim())) {
                result.add(movement);
            }
        }

        return result;
    }

    // Get total number of stock movements
    public int getStockMovementCount() {
        return stockMovements.size();
    }

    // Check if a movement exists
    public boolean movementExists(String movementId) {
        return findMovementById(movementId) != null;
    }
}
