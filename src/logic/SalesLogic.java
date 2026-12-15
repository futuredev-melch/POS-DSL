
package logic;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import classes.Product;
import classes.Sale;
import classes.SaleItem;
import classes.ShoppingCart;
import classes.ShoppingCart.CartItem;
import classes.StockMovement;
import data.ProductData;
import data.SalesData;
import data.StockData;

public class SalesLogic {

    private final ProductData productData;
    private final SalesData salesData;
    private final StockData stockData;
    private final ShoppingCartLogic cartLogic;

    public SalesLogic(
            ProductData productData,
            SalesData salesData,
            StockData stockData,
            ShoppingCartLogic cartLogic) {

        if (productData == null || salesData == null
                || stockData == null || cartLogic == null) {

            throw new IllegalArgumentException(
                    "Sales dependencies cannot be null."
            );
        }

        this.productData = productData;
        this.salesData = salesData;
        this.stockData = stockData;
        this.cartLogic = cartLogic;
    }

    // Process checkout and record a completed sale.
    public Sale completeCheckout(
            ShoppingCart cart,
            double amountPaid) {

        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException(
                    "Shopping cart is empty."
            );
        }

        if (!Double.isFinite(amountPaid) || amountPaid < 0) {
            throw new IllegalArgumentException(
                    "Please enter a valid payment amount."
            );
        }

        String saleId = generateSaleId();

        Sale sale = new Sale(saleId, LocalDateTime.now());

        List<Product> productsToUpdate = new ArrayList<>();
        List<Integer> originalQuantities = new ArrayList<>();
        List<StockMovement> movementsToRecord = new ArrayList<>();
        List<StockMovement> recordedMovements = new ArrayList<>();

        int itemNumber = 1;

        // Build sale items and validate stock.
        for (CartItem cartItem : cart.getItems()) {

            Product cartProduct = cartItem.getProduct();

            Product product = productData.findProductById(
                    cartProduct.getProductId()
            );

            if (product == null) {
                throw new IllegalArgumentException(
                        "Product no longer exists: "
                                + cartProduct.getProductId()
                );
            }

            int quantity = cartItem.getQuantity();

            if (quantity <= 0) {
                throw new IllegalArgumentException(
                        "Invalid quantity for "
                                + product.getProductName()
                );
            }

            if (product.getStockQuantity() < quantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for "
                                + product.getProductName()
                                + ". Available: "
                                + product.getStockQuantity()
                );
            }

            double unitPrice = product.getPrice();

            SaleItem saleItem = new SaleItem(
                    "SI-" + saleId + "-" + itemNumber,
                    product.getProductId(),
                    product.getProductName(),
                    quantity,
                    unitPrice
            );

            sale.addSaleItem(saleItem);

            productsToUpdate.add(product);
            originalQuantities.add(product.getStockQuantity());

            StockMovement movement = new StockMovement(
                    generateMovementId(),
                    product.getProductId(),
                    "OUT",
                    quantity,
                    LocalDateTime.now(),
                    "Sale transaction: " + saleId
            );

            movementsToRecord.add(movement);

            itemNumber++;
        }

        // Validate payment before changing inventory.
        sale.setAmountPaid(amountPaid);

        // Deduct stock and record movements.
        try {

            for (int i = 0; i < productsToUpdate.size(); i++) {

                Product product = productsToUpdate.get(i);

                int newQuantity = originalQuantities.get(i)
                        - movementsToRecord.get(i).getQuantity();

                product.setStockQuantity(newQuantity);
            }

            for (StockMovement movement : movementsToRecord) {

                boolean recorded = stockData.recordStockMovement(
                        movement
                );

                if (!recorded) {
                    throw new IllegalStateException(
                            "Unable to record stock movement."
                    );
                }

                recordedMovements.add(movement);
            }

            // Record the completed sale after inventory updates.
            if (!salesData.recordSale(sale)) {
                throw new IllegalStateException(
                        "Unable to record the sale transaction."
                );
            }

            // Clear cart only after successful transaction.
            cartLogic.clearCart();

            return sale;

        } catch (RuntimeException ex) {

            // Restore original product quantities.
            for (int i = 0; i < productsToUpdate.size(); i++) {

                productsToUpdate.get(i).setStockQuantity(
                        originalQuantities.get(i)
                );
            }

            // Remove any stock movements already recorded.
            for (StockMovement movement : recordedMovements) {

                stockData.removeStockMovement(
                        movement.getMovementId()
                );
            }

            throw new IllegalStateException(
                    "Checkout failed: " + ex.getMessage(),
                    ex
            );
        }
    }

   
private String generateSaleId() {

    int nextNumber = salesData.getSalesCount() + 1;

    return String.format("SALE-%03d", nextNumber);
}

    private String generateMovementId() {

        String movementId;

        do {
            movementId = "MOV-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

        } while (stockData.movementExists(movementId));

        return movementId;
    }

    // Retrieve all completed sales.
    public List<Sale> getCompletedSales() {

        List<Sale> completedSales = new ArrayList<>();

        for (Sale sale : salesData.getAllSales()) {

            if ("COMPLETED".equalsIgnoreCase(
                    sale.getTransactionStatus())) {

                completedSales.add(sale);
            }
        }

        sortByNewest(completedSales);

        return completedSales;
    }

    // Search for a completed sale using its ID.
    public Sale searchSaleById(String saleId) {

        if (saleId == null || saleId.trim().isEmpty()) {
            return null;
        }

        Sale sale = salesData.findSaleById(saleId.trim());

        if (sale == null
                || !"COMPLETED".equalsIgnoreCase(
                        sale.getTransactionStatus())) {

            return null;
        }

        return sale;
    }

    // Retrieve completed sales for a specific date.
    public List<Sale> getSalesByDate(LocalDate date) {

        List<Sale> filteredSales = new ArrayList<>();

        if (date == null) {
            return filteredSales;
        }

        for (Sale sale : salesData.getSalesByDate(date)) {

            if ("COMPLETED".equalsIgnoreCase(
                    sale.getTransactionStatus())) {

                filteredSales.add(sale);
            }
        }

        sortByNewest(filteredSales);

        return filteredSales;
    }

    // Retrieve transaction details.
    public Sale getSaleDetails(String saleId) {
        return searchSaleById(saleId);
    }

    private void sortByNewest(List<Sale> sales) {

        sales.sort(
                Comparator.comparing(
                        Sale::getTransactionDate
                ).reversed()
        );
    }
}
