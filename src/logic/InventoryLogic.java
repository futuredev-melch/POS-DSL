
package logic;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import classes.Product;
import classes.StockMovement;
import data.ProductData;
import data.StockData;

public class InventoryLogic {

    private final ProductData productData;
    private final StockData stockData;

    public InventoryLogic(
            ProductData productData,
            StockData stockData) {

        if (productData == null || stockData == null) {
            throw new IllegalArgumentException(
                    "ProductData and StockData cannot be null."
            );
        }

        this.productData = productData;
        this.stockData = stockData;
    }


    public void addStock(String productId, int quantity) {
        addStock(productId, quantity, "Stock added");
    }

    public void addStock(
            String productId, int quantity, String remarks) {

        adjustStock(productId, quantity, "IN", remarks);
    }


    public void deductStock(String productId, int quantity) {
        deductStock(productId, quantity, "Stock deducted");
    }

    public void deductStock(
            String productId, int quantity, String remarks) {

        adjustStock(productId, quantity, "OUT", remarks);
    }


    private void adjustStock(
            String productId,
            int quantity,
            String movementType,
            String remarks) {


                if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Product ID is required."
            );
        }


        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Adjustment quantity must be greater than zero."
            );
        }


        Product product = productData.findProductById(
                productId.trim()
        );

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }

        int currentStock = product.getStockQuantity();
        long newStock;


        if (movementType.equals("IN")) {

            newStock = (long) currentStock + quantity;

        } else {

            if (quantity > currentStock) {
                throw new IllegalArgumentException(
                        "Insufficient stock available."
                );
            }

            newStock = (long) currentStock - quantity;
        }


        if (newStock > Integer.MAX_VALUE || newStock < 0) {
            throw new IllegalArgumentException(
                    "Invalid stock adjustment."
            );
        }


        product.setStockQuantity((int) newStock);


        StockMovement movement = new StockMovement(
                "MOV-" + String.format("%03d",
        stockData.getStockMovementCount() + 1),
                product.getProductId(),
                movementType,
                quantity,
                LocalDateTime.now(),
                remarks
        );


        if (!stockData.recordStockMovement(movement)) {


            product.setStockQuantity(currentStock);

            throw new IllegalStateException(
                    "Failed to record stock movement."
            );
        }
    }


    public List<Product> getInventoryRecords() {
        return productData.getAllProducts();
    }


public List<Product> getLowStockProducts() {

    List<Product> lowStockProducts = new ArrayList<>();

    for (Product product : productData.getAllProducts()) {

        if (product.getStockQuantity() > 0
                && product.isLowStock()) {

            lowStockProducts.add(product);
        }
    }

    return lowStockProducts;
}


    public List<Product> getOutOfStockProducts() {

        List<Product> outOfStockProducts = new ArrayList<>();

        for (Product product : productData.getAllProducts()) {

            if (product.getStockQuantity() == 0) {
                outOfStockProducts.add(product);
            }
        }

        return outOfStockProducts;
    }


    public List<StockMovement> getStockMovementHistory() {
        return stockData.getAllStockMovements();
    }


    public List<StockMovement> getStockMovementsByProductId(
            String productId) {

        if (productId == null || productId.trim().isEmpty()) {
            return new ArrayList<>();
        }

        return stockData.getMovementsByProductId(
                productId.trim()
        );
    }
}
