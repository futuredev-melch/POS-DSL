
package gui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

import classes.Product;
import logic.ReportsLogic;

public class ReportsPanel extends JPanel {

    private final ReportsLogic reportsLogic;

    private JLabel revenueLabel;
    private JLabel transactionsLabel;
    private JLabel itemsSoldLabel;
    private JLabel productsLabel;

    private JLabel filteredRevenueLabel;
    private JLabel filteredTransactionsLabel;

    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;

    private JTable topProductsTable;
    private JTable inventoryTable;

    private DefaultTableModel topProductsModel;
    private DefaultTableModel inventoryModel;

    public ReportsPanel(ReportsLogic reportsLogic) {

        if (reportsLogic == null) {
            throw new IllegalArgumentException(
                    "ReportsLogic cannot be null."
            );
        }

        this.reportsLogic = reportsLogic;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initializeComponents();
        refreshReports();
    }

    private void initializeComponents() {

        add(createHeader(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(
                createSummaryPanel(),
                BorderLayout.NORTH
        );

        centerPanel.add(
                createTablesPanel(),
                BorderLayout.CENTER
        );

        add(centerPanel, BorderLayout.CENTER);

        add(createFooter(), BorderLayout.SOUTH);
    }

    // Header
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("REPORTS DASHBOARD");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JButton refreshButton = new JButton("Refresh Reports");

        refreshButton.addActionListener(e -> refreshReports());

        panel.add(title, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    // Summary cards
    private JPanel createSummaryPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));

        revenueLabel = new JLabel("₱0.00");
        transactionsLabel = new JLabel("0");
        itemsSoldLabel = new JLabel("0");
        productsLabel = new JLabel("0");

        panel.add(createSummaryCard(
                "TOTAL REVENUE",
                revenueLabel
        ));

        panel.add(createSummaryCard(
                "COMPLETED SALES",
                transactionsLabel
        ));

        panel.add(createSummaryCard(
                "ITEMS SOLD",
                itemsSoldLabel
        ));

        panel.add(createSummaryCard(
                "TOTAL PRODUCTS",
                productsLabel
        ));

        return panel;
    }

    private JPanel createSummaryCard(
            String title,
            JLabel valueLabel) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(200, 200, 200)
                ),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));

        valueLabel.setFont(new Font("Arial", Font.BOLD, 21));
        valueLabel.setForeground(new Color(34, 87, 64));

        card.add(titleLabel);
        card.add(valueLabel);

        card.setPreferredSize(new Dimension(200, 85));

        return card;
    }

    // Top-selling products and inventory tables
    private JPanel createTablesPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));

        panel.add(createTopProductsPanel());
        panel.add(createInventoryPanel());

        return panel;
    }

    private JPanel createTopProductsPanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(BorderFactory.createTitledBorder(
                "Top-Selling Products"
        ));

        String[] columns = {
                "Product ID",
                "Product Name",
                "Qty Sold",
                "Revenue"
        };

        topProductsModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        topProductsTable = new JTable(topProductsModel);
        topProductsTable.setRowHeight(25);

        panel.add(
                new JScrollPane(topProductsTable),
                BorderLayout.CENTER
        );

        return panel;
    }

    private JPanel createInventoryPanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(BorderFactory.createTitledBorder(
                "Inventory Status"
        ));

        String[] columns = {
                "Product ID",
                "Product Name",
                "Stock",
                "Status"
        };

        inventoryModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        inventoryTable = new JTable(inventoryModel);
        inventoryTable.setRowHeight(25);

        panel.add(
                new JScrollPane(inventoryTable),
                BorderLayout.CENTER
        );

        return panel;
    }

    // Date filter and inventory value
    private JPanel createFooter() {

        JPanel footer = new JPanel(new BorderLayout(10, 5));

        JPanel filterPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        startDateSpinner = createDateSpinner();
        endDateSpinner = createDateSpinner();

        JButton filterButton = new JButton("Apply Date Filter");
        JButton clearButton = new JButton("Clear Filter");

        filterButton.addActionListener(e -> applyDateFilter());
        clearButton.addActionListener(e -> clearDateFilter());

        filterPanel.add(new JLabel("From:"));
        filterPanel.add(startDateSpinner);

        filterPanel.add(new JLabel("To:"));
        filterPanel.add(endDateSpinner);

        filterPanel.add(filterButton);
        filterPanel.add(clearButton);

        JPanel resultPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        filteredRevenueLabel = new JLabel("Filtered Revenue: ₱0.00");
        filteredTransactionsLabel = new JLabel(
                "Filtered Transactions: 0"
        );

        resultPanel.add(filteredRevenueLabel);
        resultPanel.add(filteredTransactionsLabel);

        footer.add(filterPanel, BorderLayout.NORTH);
        footer.add(resultPanel, BorderLayout.SOUTH);

        return footer;
    }

    private JSpinner createDateSpinner() {

        JSpinner spinner = new JSpinner(
                new SpinnerDateModel(
                        new Date(),
                        null,
                        null,
                        java.util.Calendar.DAY_OF_MONTH
                )
        );

        JSpinner.DateEditor editor =
                new JSpinner.DateEditor(spinner, "yyyy-MM-dd");

        spinner.setEditor(editor);

        return spinner;
    }

    // Refresh dashboard
    public void refreshReports() {

        revenueLabel.setText(String.format(
                "₱%,.2f",
                reportsLogic.getTotalRevenue()
        ));

        transactionsLabel.setText(String.valueOf(
                reportsLogic.getTotalTransactions()
        ));

        itemsSoldLabel.setText(String.valueOf(
                reportsLogic.getTotalItemsSold()
        ));

        productsLabel.setText(String.valueOf(
                reportsLogic.getTotalProducts()
        ));

        refreshTopProductsTable();
        refreshInventoryTable();

        applyDateFilter();
    }

    // Refresh top-selling products
    private void refreshTopProductsTable() {

        topProductsModel.setRowCount(0);

        List<Object[]> products =
                reportsLogic.getTopSellingProducts();

        int rank = 0;

        for (Object[] product : products) {

            if (rank >= 10) {
                break;
            }

            topProductsModel.addRow(new Object[] {
                    product[0],
                    product[1],
                    product[2],
                    String.format("₱%,.2f", (double) product[3])
            });

            rank++;
        }
    }

    // Refresh inventory status
    private void refreshInventoryTable() {

        inventoryModel.setRowCount(0);

        List<Product> products =
                reportsLogic.getLowStockProducts();

        for (Product product : products) {

            inventoryModel.addRow(new Object[] {
                    product.getProductId(),
                    product.getProductName(),
                    product.getStockQuantity(),
                    "LOW STOCK"
            });
        }

        List<Product> outOfStockProducts =
                reportsLogic.getOutOfStockProducts();

        for (Product product : outOfStockProducts) {

            inventoryModel.addRow(new Object[] {
                    product.getProductId(),
                    product.getProductName(),
                    product.getStockQuantity(),
                    "OUT OF STOCK"
            });
        }
    }

    // Apply date range filter
    private void applyDateFilter() {

        try {

            LocalDate startDate = convertToLocalDate(
                    (Date) startDateSpinner.getValue()
            );

            LocalDate endDate = convertToLocalDate(
                    (Date) endDateSpinner.getValue()
            );

            if (startDate.isAfter(endDate)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Start date cannot be later than end date.",
                        "Invalid Date Range",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            double revenue = reportsLogic.getRevenueByDateRange(
                    startDate,
                    endDate
            );

            int transactions =
                    reportsLogic.getTransactionsByDateRange(
                            startDate,
                            endDate
                    );

            filteredRevenueLabel.setText(String.format(
                    "Filtered Revenue: ₱%,.2f",
                    revenue
            ));

            filteredTransactionsLabel.setText(
                    "Filtered Transactions: " + transactions
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to apply date filter.",
                    "Report Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Clear date filter
    private void clearDateFilter() {

        Date today = new Date();

        startDateSpinner.setValue(today);
        endDateSpinner.setValue(today);

        applyDateFilter();
    }

    private LocalDate convertToLocalDate(Date date) {

        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }
}
