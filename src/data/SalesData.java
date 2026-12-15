
package data;

import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;

import models.Sale;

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

        if (findSaleById(sale.getSaleId()) != null) {
            return false;
        }

        sales.add(sale);
        return true;
    }

    // Retrieve all sales
    public List<Sale> getAllSales() {
        return new ArrayList<>(sales);
    }

    // Search sale using its ID
    public Sale findSaleById(int saleId) {

        for (Sale sale : sales) {
            if (sale.getSaleId() == saleId) {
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
            if (date.equals(sale.getSaleDate())) {
                result.add(sale);
            }
        }

        return result;
    }

    // Get total number of recorded sales
    public int getSalesCount() {
        return sales.size();
    }
}
