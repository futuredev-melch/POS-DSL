
package data;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

import classes.Sale;

public class SalesData {

    private final ArrayList<Sale> sales;

    public SalesData() {
        sales = new ArrayList<>();
    }

    // Record a completed sale
    public boolean recordSale(Sale sale) {

        if (sale == null) {
            return false;
        }

        if (!"COMPLETED".equalsIgnoreCase(sale.getTransactionStatus())) {
            return false;
        }

        if (findSaleById(sale.getSaleId()) != null) {
            return false;
        }

        sales.add(sale);
        return true;
    }

    // Retrieve all recorded sales
    public List<Sale> getAllSales() {
        return new ArrayList<>(sales);
    }

    // Search sale using its ID
    public Sale findSaleById(String saleId) {

        if (saleId == null || saleId.trim().isEmpty()) {
            return null;
        }

        for (Sale sale : sales) {
            if (sale.getSaleId().equalsIgnoreCase(saleId.trim())) {
                return sale;
            }
        }

        return null;
    }

    // Retrieve sales by date
    public List<Sale> getSalesByDate(LocalDate date) {

        List<Sale> result = new ArrayList<>();

        if (date == null) {
            return result;
        }

        for (Sale sale : sales) {

            LocalDateTime transactionDate = sale.getTransactionDate();

            if (transactionDate.toLocalDate().equals(date)) {
                result.add(sale);
            }
        }

        return result;
    }

    // Get sales within a date range
    public List<Sale> getSalesByDateRange(
            LocalDate startDate, LocalDate endDate) {

        List<Sale> result = new ArrayList<>();

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {
            return result;
        }

        for (Sale sale : sales) {

            LocalDate saleDate = sale.getTransactionDate().toLocalDate();

            if (!saleDate.isBefore(startDate)
                    && !saleDate.isAfter(endDate)) {
                result.add(sale);
            }
        }

        return result;
    }

    // Get total number of recorded sales
    public int getSalesCount() {
        return sales.size();
    }

    // Check if a sale exists
    public boolean saleExists(String saleId) {
        return findSaleById(saleId) != null;
    }
}
