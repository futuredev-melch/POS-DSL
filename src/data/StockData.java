
package data;

import java.util.ArrayList;
import java.util.List;

import models.StockMovement;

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

    // Search stock movements using product ID
    public List<StockMovement> getMovementsByProductId(int productId) {

        List<StockMovement> result = new ArrayList<>();

        for (StockMovement movement : stockMovements) {
            if (movement.getProductId() == productId) {
                result.add(movement);
            }
        }

        return result;
    }

    // Get total number of stock movements
    public int getStockMovementCount() {
        return stockMovements.size();
    }
}
