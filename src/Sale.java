
package classes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Sale {

    private String saleId;
    private LocalDateTime transactionDate;
    private double totalAmount;
    private double amountPaid;
    private double change;
    private String transactionStatus;
    private List<SaleItem> saleItems;

    public Sale(String saleId, LocalDateTime transactionDate) {

        setSaleId(saleId);
        setTransactionDate(transactionDate);

        this.totalAmount = 0;
        this.amountPaid = 0;
        this.change = 0;
        this.transactionStatus = "PENDING";
        this.saleItems = new ArrayList<>();
    }

    public String getSaleId() {
        return saleId;
    }

    public void setSaleId(String saleId) {
        if (saleId == null || saleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Sale ID is required.");
        }
        this.saleId = saleId;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        if (transactionDate == null) {
            throw new IllegalArgumentException("Transaction date is required.");
        }
        this.transactionDate = transactionDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getChange() {
        return change;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        if (transactionStatus == null || transactionStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction status is required.");
        }
        this.transactionStatus = transactionStatus;
    }

    public List<SaleItem> getSaleItems() {
        return Collections.unmodifiableList(saleItems);
    }

    public void addSaleItem(SaleItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Sale item cannot be null.");
        }

        saleItems.add(item);
        calculateTotalAmount();
    }

    public void calculateTotalAmount() {
        totalAmount = 0;

        for (SaleItem item : saleItems) {
            totalAmount += item.getSubtotal();
        }

        calculateChange();
    }

    public void setAmountPaid(double amountPaid) {
        if (!Double.isFinite(amountPaid) || amountPaid < 0) {
            throw new IllegalArgumentException("Amount paid cannot be negative.");
        }

        if (amountPaid < totalAmount) {
            throw new IllegalArgumentException("Payment is not enough.");
        }

        this.amountPaid = amountPaid;
        calculateChange();
        transactionStatus = "COMPLETED";
    }

    private void calculateChange() {
        change = Math.max(0, amountPaid - totalAmount);
    }

    @Override
    public String toString() {
        return "Sale ID: " + saleId
                + "\nTransaction Date: " + transactionDate
                + "\nTotal Amount: " + totalAmount
                + "\nAmount Paid: " + amountPaid
                + "\nChange: " + change
                + "\nStatus: " + transactionStatus
                + "\nNumber of Items: " + saleItems.size();
    }
}
