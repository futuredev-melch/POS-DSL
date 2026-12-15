
package logic;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import classes.Product;
import classes.Sale;
import classes.SaleItem;
import data.ProductData;
import data.SalesData;

public class ReportsLogic {

    private final ProductData productData;
    private final SalesData salesData;

    public ReportsLogic(
            ProductData productData,
            SalesData salesData) {

        if (productData == null || salesData == null) {
            throw new IllegalArgumentException(
                    "ProductData and SalesData cannot be null."
            );
        }

        this.productData = productData;
        this.salesData = salesData;
    }

    // Get completed sales only.
    private List<Sale> getCompletedSales() {

        List<Sale> completedSales = new ArrayList<>();

        for (Sale sale : salesData.getAllSales()) {

            if ("COMPLETED".equalsIgnoreCase(
                    sale.getTransactionStatus())) {

                completedSales.add(sale);
            }
        }

        return completedSales;
    }

    // Calculate total revenue.
    public double getTotalRevenue() {

        double totalRevenue = 0;

        for (Sale sale : getCompletedSales()) {
            totalRevenue += sale.getTotalAmount();
        }

        return totalRevenue;
    }

    // Get total completed transactions.
    public int getTotalTransactions() {
        return getCompletedSales().size();
    }

    // Calculate total quantity of products sold.
    public int getTotalItemsSold() {

        int totalItems = 0;

        for (Sale sale : getCompletedSales()) {

            for (SaleItem item : sale.getSaleItems()) {
                totalItems += item.getQuantity();
            }
        }

        return totalItems;
    }

    // Get revenue for a specific date.
    public double getRevenueByDate(LocalDate date) {

        if (date == null) {
            return 0;
        }

        double revenue = 0;

        for (Sale sale : getCompletedSales()) {

            if (sale.getTransactionDate()
                    .toLocalDate().equals(date)) {

                revenue += sale.getTotalAmount();
            }
        }

        return revenue;
    }

    // Get revenue within a date range.
    public double getRevenueByDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {
            return 0;
        }

        double revenue = 0;

        for (Sale sale : getCompletedSales()) {

            LocalDate saleDate = sale.getTransactionDate()
                    .toLocalDate();

            if (!saleDate.isBefore(startDate)
                    && !saleDate.isAfter(endDate)) {

                revenue += sale.getTotalAmount();
            }
        }

        return revenue;
    }

    // Get transaction count within a date range.
    public int getTransactionsByDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {
            return 0;
        }

        int count = 0;

        for (Sale sale : getCompletedSales()) {

            LocalDate saleDate = sale.getTransactionDate()
                    .toLocalDate();

            if (!saleDate.isBefore(startDate)
                    && !saleDate.isAfter(endDate)) {

                count++;
            }
        }

        return count;
    }

    // Get top-selling products.
    public List<Object[]> getTopSellingProducts() {

        Map<String, Object[]> productSummary = new HashMap<>();

        for (Sale sale : getCompletedSales()) {

            for (SaleItem item : sale.getSaleItems()) {

                String productId = item.getProductId();

                Object[] summary = productSummary.get(productId);

                if (summary == null) {

                    summary = new Object[] {
                            item.getProductId(),
                            item.getProductName(),
                            0,
                            0.0
                    };

                    productSummary.put(productId, summary);
                }

                int quantity = (int) summary[2] + item.getQuantity();

                double revenue = (double) summary[3]
                        + item.getSubtotal();

                summary[2] = quantity;
                summary[3] = revenue;
            }
        }

        List<Object[]> result = new ArrayList<>(
                productSummary.values()
        );

        result.sort(
                (a, b) -> Integer.compare(
                        (int) b[2],
                        (int) a[2]
                )
        );

        return result;
    }

    // Get total number of products.
    public int getTotalProducts() {
        return productData.getProductCount();
    }

    // Get low-stock product count.
    public int getLowStockCount() {

        int count = 0;

        for (Product product : productData.getAllProducts()) {

            if (product.getStockQuantity() > 0
                    && product.isLowStock()) {

                count++;
            }
        }

        return count;
    }

    // Get out-of-stock product count.
    public int getOutOfStockCount() {

        int count = 0;

        for (Product product : productData.getAllProducts()) {

            if (product.getStockQuantity() == 0) {
                count++;
            }
        }

        return count;
    }

    // Calculate current inventory value.
    public double getInventoryValue() {

        double value = 0;

        for (Product product : productData.getAllProducts()) {

            value += product.getPrice()
                    * product.getStockQuantity();
        }

        return value;
    }

    // Get all low-stock products.
    public List<Product> getLowStockProducts() {

        List<Product> result = new ArrayList<>();

        for (Product product : productData.getAllProducts()) {

            if (product.getStockQuantity() > 0
                    && product.isLowStock()) {

                result.add(product);
            }
        }

        return result;
    }

    // Get all out-of-stock products.
    public List<Product> getOutOfStockProducts() {

        List<Product> result = new ArrayList<>();

        for (Product product : productData.getAllProducts()) {

            if (product.getStockQuantity() == 0) {
                result.add(product);
            }
        }

        return result;
    }
}
