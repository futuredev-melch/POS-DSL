
package gui;

import javax.swing.*;
import java.awt.*;

import classes.Sale;
import classes.ShoppingCart;
import data.ProductData;
import data.SalesData;
import data.StockData;
import gui.panels.InventoryPanel;
import gui.panels.POSPanel;
import gui.panels.ProductPanel;
import gui.panels.SalesPanel;
import logic.InventoryLogic;
import logic.ProductLogic;
import logic.SalesLogic;
import logic.ShoppingCartLogic;
import java.time.format.DateTimeFormatter;
import gui.panels.ReportsPanel;
import logic.ReportsLogic;

public class MainFrame extends JFrame {

        private JTabbedPane tabbedPane;

        private final ProductData productData;
        private final SalesData salesData;
        private final StockData stockData;
        private final ShoppingCart shoppingCart;

        private final ProductPanel productPanel;
        private final InventoryPanel inventoryPanel;
        private final POSPanel posPanel;
        private final SalesPanel salesPanel;
        private final ReportsPanel reportsPanel;

        private final SalesLogic salesLogic;

        public MainFrame(
                        ProductData productData,
                        SalesData salesData,
                        StockData stockData,
                        ShoppingCart shoppingCart) {

                if (productData == null || salesData == null
                                || stockData == null || shoppingCart == null) {

                        throw new IllegalArgumentException(
                                        "Application data cannot be null.");
                }

                this.productData = productData;
                this.salesData = salesData;
                this.stockData = stockData;
                this.shoppingCart = shoppingCart;

                setTitle("DSL-POS | Retail Management System");
                setSize(1200, 750);
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                setLocationRelativeTo(null);
                setLayout(new BorderLayout());

                // Initialize shared business logic.
                ShoppingCartLogic cartLogic = new ShoppingCartLogic(
                                this.productData,
                                this.shoppingCart);

                InventoryLogic inventoryLogic = new InventoryLogic(
                                this.productData,
                                this.stockData);

                ProductLogic productManager = new ProductLogic(
                                this.productData,
                                this.salesData);

                this.salesLogic = new SalesLogic(
                                this.productData,
                                this.salesData,
                                this.stockData,
                                cartLogic);

                // Initialize application panels.
                this.posPanel = new POSPanel(
                                this.productData,
                                cartLogic,
                                this::processCheckout);

                this.inventoryPanel = new InventoryPanel(
                                this.productData,
                                this.stockData,
                                inventoryLogic);

                this.productPanel = new ProductPanel(productManager);

                this.salesPanel = new SalesPanel(
                                this.salesData,
                                this.salesLogic);

                ReportsLogic reportsLogic = new ReportsLogic(
                                this.productData,
                                this.salesData);

                this.reportsPanel = new ReportsPanel(reportsLogic);
                initializeComponents();
        }

        private void initializeComponents() {

                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(new Color(34, 87, 64));
                header.setPreferredSize(new Dimension(1200, 65));

                JLabel title = new JLabel(
                                "  DSL-POS | Retail Management System");

                title.setForeground(Color.WHITE);
                title.setFont(new Font("Arial", Font.BOLD, 20));

                header.add(title, BorderLayout.WEST);

                tabbedPane = new JTabbedPane();

                tabbedPane.addTab("Point of Sale", posPanel);
                tabbedPane.addTab("Products", productPanel);
                tabbedPane.addTab("Inventory", inventoryPanel);
                tabbedPane.addTab("Sales History", salesPanel);
                tabbedPane.addTab("Reports", reportsPanel);

                // Refresh module tables when their tabs are selected.
                tabbedPane.addChangeListener(e -> {

                        if (tabbedPane.getSelectedComponent() == productPanel) {
                                productPanel.refreshProductTable();
                        }

                        if (tabbedPane.getSelectedComponent() == inventoryPanel) {
                                inventoryPanel.refreshTables();
                        }

                        if (tabbedPane.getSelectedComponent() == posPanel) {
                                posPanel.refreshData();
                        }

                        if (tabbedPane.getSelectedComponent() == salesPanel) {
                                salesPanel.refreshSalesTable();
                        }

                        if (tabbedPane.getSelectedComponent() == reportsPanel) {
                                reportsPanel.refreshReports();
                        }
                });

                add(header, BorderLayout.NORTH);
                add(tabbedPane, BorderLayout.CENTER);
        }

        // Handle checkout from the POS panel.
        private void processCheckout(ShoppingCart cart) {

                String paymentInput = JOptionPane.showInputDialog(
                                this,
                                "Enter customer payment amount:",
                                "Checkout Payment",
                                JOptionPane.QUESTION_MESSAGE);

                // Stop if the cashier cancels.
                if (paymentInput == null) {
                        return;
                }

                try {

                        double amountPaid = Double.parseDouble(
                                        paymentInput.trim());

                        // Process transaction.
                        Sale completedSale = salesLogic.completeCheckout(
                                        cart,
                                        amountPaid);

                        // Refresh all affected modules.
                        refreshAllPanels();

                        // Display successful transaction details.
                        showCheckoutReceipt(completedSale);

                } catch (NumberFormatException ex) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Please enter a valid payment amount.",
                                        "Invalid Payment",
                                        JOptionPane.WARNING_MESSAGE);

                } catch (IllegalArgumentException | IllegalStateException ex) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        ex.getMessage(),
                                        "Checkout Failed",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        // Refresh data after a successful transaction.
        private void refreshAllPanels() {

                posPanel.refreshData();
                productPanel.refreshProductTable();
                inventoryPanel.refreshTables();
                salesPanel.refreshSalesTable();
                reportsPanel.refreshReports();
        }

        // Display completed transaction details.
        private void showCheckoutReceipt(Sale sale) {

                String receipt = String.format(
                                "TRANSACTION COMPLETED\n\n"
                                                + "Sale ID: %s\n"
                                                + "Date: %s\n"
                                                + "Total Amount: ₱%,.2f\n"
                                                + "Amount Paid: ₱%,.2f\n"
                                                + "Change: ₱%,.2f\n"
                                                + "Status: %s",
                                sale.getSaleId(),
                                sale.getTransactionDate().format(
                                                DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a")),
                                sale.getTotalAmount(),
                                sale.getAmountPaid(),
                                sale.getChange(),
                                sale.getTransactionStatus());

                JOptionPane.showMessageDialog(
                                this,
                                receipt,
                                "Checkout Successful",
                                JOptionPane.INFORMATION_MESSAGE);
        }
}
