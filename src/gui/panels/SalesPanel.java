
package gui.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import classes.Sale;
import classes.SaleItem;
import data.SalesData;
import logic.SalesManager;

public class SalesPanel extends JPanel {

    private final SalesData salesData;
    private final SalesManager salesManager;

    private JTextField searchField;
    private JSpinner dateSpinner;

    private JTable salesTable;
    private DefaultTableModel tableModel;

    private JLabel totalSalesLabel;
    private JLabel displayedSalesLabel;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss");

    public SalesPanel(SalesData salesData, SalesManager salesManager) {

        if (salesData == null || salesManager == null) {
            throw new IllegalArgumentException(
                    "SalesData and SalesManager cannot be null."
            );
        }

        this.salesData = salesData;
        this.salesManager = salesManager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initializeComponents();
        refreshSalesTable();
    }

    // Initialize the main panel
    private void initializeComponents() {

        add(createHeader(), BorderLayout.NORTH);
        add(createSalesTable(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    // Create heading and search/filter controls
    private JPanel createHeader() {

        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("Sales History");
        titleLabel.setFont(titleLabel.getFont().deriveFont(22f));

        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel controlsPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 5)
        );

        searchField = new JTextField(15);

        JButton searchButton = new JButton("Search");
        JButton filterButton = new JButton("Filter Date");
        JButton clearDateButton = new JButton("Clear Date");
        JButton refreshButton = new JButton("Refresh");
        JButton detailsButton = new JButton("View Details");

        dateSpinner = new JSpinner(
                new SpinnerDateModel(
                        new Date(),
                        null,
                        null,
                        java.util.Calendar.DAY_OF_MONTH
                )
        );

        JSpinner.DateEditor dateEditor =
                new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");

        dateSpinner.setEditor(dateEditor);

        controlsPanel.add(new JLabel("Sale ID:"));
        controlsPanel.add(searchField);
        controlsPanel.add(searchButton);

        controlsPanel.add(new JLabel("Transaction Date:"));
        controlsPanel.add(dateSpinner);
        controlsPanel.add(filterButton);
        controlsPanel.add(clearDateButton);
        controlsPanel.add(refreshButton);
        controlsPanel.add(detailsButton);

        searchButton.addActionListener(e -> searchSale());
        filterButton.addActionListener(e -> filterSalesByDate());
        clearDateButton.addActionListener(e -> clearDateFilter());
        refreshButton.addActionListener(e -> refreshSalesTable());
        detailsButton.addActionListener(e -> viewSelectedSaleDetails());

        searchField.addActionListener(e -> searchSale());

        headerPanel.add(controlsPanel, BorderLayout.CENTER);

        return headerPanel;
    }

    // Create the sales history table
    private JScrollPane createSalesTable() {

        String[] columns = {
                "Sale ID",
                "Transaction Date",
                "Total Amount",
                "Amount Paid",
                "Change",
                "Transaction Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salesTable = new JTable(tableModel);
        salesTable.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );

        salesTable.setRowHeight(25);
        salesTable.getTableHeader().setReorderingAllowed(false);

        return new JScrollPane(salesTable);
    }

    // Create the summary footer
    private JPanel createFooter() {

        JPanel footerPanel = new JPanel(new GridLayout(1, 2, 10, 5));

        totalSalesLabel = new JLabel("Total Completed Sales: 0");
        displayedSalesLabel = new JLabel("Displayed Sales: 0");

        footerPanel.add(totalSalesLabel);
        footerPanel.add(displayedSalesLabel);

        return footerPanel;
    }

    // Display all completed sales
    public void refreshSalesTable() {

        List<Sale> sales = salesManager.getCompletedSales();

        displaySales(sales);

        searchField.setText("");

        updateSummary(sales.size());
    }

    // Search using Sale ID
    private void searchSale() {

        String saleId = searchField.getText().trim();

        if (saleId.isEmpty()) {

            refreshSalesTable();

            return;
        }

        Sale sale = salesManager.searchSaleById(saleId);

        tableModel.setRowCount(0);

        if (sale == null) {

            updateSummary(0);

            JOptionPane.showMessageDialog(
                    this,
                    "No completed transaction found with Sale ID: "
                            + saleId,
                    "Sale Not Found",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        addSaleRow(sale);

        updateSummary(1);
    }

    // Filter transactions by selected date
    private void filterSalesByDate() {

        try {

            Date selectedDate = (Date) dateSpinner.getValue();

            LocalDate date = selectedDate.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            List<Sale> filteredSales =
                    salesManager.getSalesByDate(date);

            displaySales(filteredSales);

            updateSummary(filteredSales.size());

            if (filteredSales.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No completed transactions found for "
                                + date + ".",
                        "No Sales Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date selection.",
                    "Date Filter Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Clear the date filter and show all sales
    private void clearDateFilter() {

        refreshSalesTable();
    }

    // Display a list of sales in the table
    private void displaySales(List<Sale> sales) {

        tableModel.setRowCount(0);

        for (Sale sale : sales) {
            addSaleRow(sale);
        }
    }

    // Add an individual sale to the table
    private void addSaleRow(Sale sale) {

        tableModel.addRow(new Object[] {
                sale.getSaleId(),
                formatDate(sale.getTransactionDate()),
                String.format("%.2f", sale.getTotalAmount()),
                String.format("%.2f", sale.getAmountPaid()),
                String.format("%.2f", sale.getChange()),
                sale.getTransactionStatus()
        });
    }

    // Update sales summary labels
    private void updateSummary(int displayedCount) {

        totalSalesLabel.setText(
                "Total Completed Sales: "
                        + salesManager.getCompletedSales().size()
        );

        displayedSalesLabel.setText(
                "Displayed Sales: " + displayedCount
        );
    }

    // Open details for the selected transaction
    private void viewSelectedSaleDetails() {

        int selectedRow = salesTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a transaction first.",
                    "No Transaction Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String saleId = tableModel.getValueAt(
                selectedRow, 0
        ).toString();

        Sale selectedSale =
                salesManager.getSaleDetails(saleId);

        if (selectedSale == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "The selected transaction could not be found.",
                    "Transaction Not Found",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        showSaleDetails(selectedSale);
    }

    // Display transaction information and purchased products
    private void showSaleDetails(Sale sale) {

        JDialog dialog = new JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Transaction Details - " + sale.getSaleId(),
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setLayout(new BorderLayout(10, 10));

        JPanel informationPanel = new JPanel(
                new GridLayout(0, 2, 10, 8)
        );

        informationPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Transaction Information"
                )
        );

        addInformation(informationPanel, "Sale ID:",
                sale.getSaleId());

        addInformation(informationPanel, "Transaction Date:",
                formatDate(sale.getTransactionDate()));

        addInformation(informationPanel, "Total Amount:",
                String.format("%.2f", sale.getTotalAmount()));

        addInformation(informationPanel, "Amount Paid:",
                String.format("%.2f", sale.getAmountPaid()));

        addInformation(informationPanel, "Change:",
                String.format("%.2f", sale.getChange()));

        addInformation(informationPanel, "Transaction Status:",
                sale.getTransactionStatus());

        dialog.add(informationPanel, BorderLayout.NORTH);

        String[] columns = {
                "Product ID",
                "Product Name",
                "Quantity",
                "Unit Price",
                "Subtotal"
        };

        DefaultTableModel detailsModel =
                new DefaultTableModel(columns, 0) {

                    @Override
                    public boolean isCellEditable(
                            int row, int column) {
                        return false;
                    }
                };

        for (SaleItem item : sale.getSaleItems()) {

            detailsModel.addRow(new Object[] {
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    String.format("%.2f", item.getUnitPrice()),
                    String.format("%.2f", item.getSubtotal())
            });
        }

        JTable itemsTable = new JTable(detailsModel);

        itemsTable.setRowHeight(25);
        itemsTable.getTableHeader().setReorderingAllowed(false);

        JPanel itemsPanel = new JPanel(new BorderLayout());

        itemsPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Purchased Products"
                )
        );

        itemsPanel.add(
                new JScrollPane(itemsTable),
                BorderLayout.CENTER
        );

        dialog.add(itemsPanel, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");

        closeButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(closeButton);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setSize(750, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Add a label and value to the transaction information panel
    private void addInformation(
            JPanel panel, String label, String value) {

        panel.add(new JLabel(label));
        panel.add(new JLabel(value));
    }

    // Format transaction date and time
    private String formatDate(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "N/A";
        }

        return dateTime.format(dateFormatter);
    }
}
