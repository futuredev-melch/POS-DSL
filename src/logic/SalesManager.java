
package logic;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import classes.Sale;
import data.SalesData;

public class SalesManager {

    private final SalesData salesData;

    public SalesManager(SalesData salesData) {

        if (salesData == null) {
            throw new IllegalArgumentException(
                    "SalesData cannot be null."
            );
        }

        this.salesData = salesData;
    }

    // Retrieve all completed sales, newest first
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

    // Search for a completed sale by Sale ID
    public Sale searchSaleById(String saleId) {

        if (saleId == null || saleId.trim().isEmpty()) {
            return null;
        }

        Sale sale = salesData.findSaleById(saleId);

        if (sale == null ||
                !"COMPLETED".equalsIgnoreCase(
                        sale.getTransactionStatus())) {
            return null;
        }

        return sale;
    }

    // Filter completed sales by date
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

    // Retrieve individual sale details
    public Sale getSaleDetails(String saleId) {

        return searchSaleById(saleId);
    }

    // Sort transactions from newest to oldest
    private void sortByNewest(List<Sale> sales) {

        sales.sort(
                Comparator.comparing(
                        Sale::getTransactionDate
                ).reversed()
        );
    }
}
