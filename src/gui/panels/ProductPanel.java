
package gui.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import classes.Product;
import logic.ProductManager;

public class ProductPanel extends JPanel {

    private final ProductManager productManager;

    private JTable productTable;
    private DefaultTableModel productTableModel;

    private JTextField productIdField;
    private JTextField productNameField;
    private JTextField categoryField;
    private JTextField priceField;
    private JTextField stockField;
    private JTextField minimumStockField;
    private JTextField searchField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    private boolean loadingProduct = false;

    public ProductPanel(ProductManager productManager) {

        if (productManager == null) {
            throw new IllegalArgumentException(
                    "ProductManager cannot be null."
            );
        }

        this.productManager = productManager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initializeComponents();
        refreshProductTable();
        setAddMode();
    }

    private void initializeComponents() {

        JLabel titleLabel = new JLabel("Product Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(createFormPanel(), BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
    }

    // Product information form.
    private JPanel createFormPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Product Information"
        ));

        JPanel fieldsPanel = new JPanel(new GridLayout(3, 4, 8, 8));

        productIdField = new JTextField();
        productNameField = new JTextField();
        categoryField = new JTextField();
        priceField = new JTextField();
        stockField = new JTextField();
        minimumStockField = new JTextField();

        fieldsPanel.add(new JLabel("Product ID:"));
        fieldsPanel.add(productIdField);

        fieldsPanel.add(new JLabel("Product Name:"));
        fieldsPanel.add(productNameField);

        fieldsPanel.add(new JLabel("Category:"));
        fieldsPanel.add(categoryField);

        fieldsPanel.add(new JLabel("Price:"));
        fieldsPanel.add(priceField);

        fieldsPanel.add(new JLabel("Initial / Current Stock:"));
        fieldsPanel.add(stockField);

        fieldsPanel.add(new JLabel("Minimum Stock Level:"));
        fieldsPanel.add(minimumStockField);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        addButton = new JButton("Add Product");
        updateButton = new JButton("Update Product");
        deleteButton = new JButton("Delete Product");
        JButton clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearForm());

        panel.add(fieldsPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Registered products table and search.
    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Registered Products"
        ));

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        searchField = new JTextField(22);

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchPanel.add(new JLabel("Search by ID or Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        searchButton.addActionListener(e -> searchProducts());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            refreshProductTable();
        });

        String[] columns = {
                "Product ID",
                "Product Name",
                "Category",
                "Price",
                "Stock",
                "Minimum Stock"
        };

        productTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(productTableModel);
        productTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        productTable.setRowHeight(25);

        productTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && productTable.getSelectedRow() != -1
                    && !loadingProduct) {

                loadSelectedProduct();
            }
        });

        // Search automatically as the user types.
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                searchProducts();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchProducts();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchProducts();
            }
        });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(
                new JScrollPane(productTable),
                BorderLayout.CENTER
        );

        return panel;
    }

    // Add a new product.
    private void addProduct() {

        try {
            Product product = createProductFromFields();

            productManager.addProduct(product);

            showMessage(
                    "Product successfully added.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            refreshProductTable();

        } catch (NumberFormatException e) {

            showMessage(
                    "Price, stock, and minimum stock must be valid numbers.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            showMessage(
                    e.getMessage(),
                    "Product Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception e) {

            showMessage(
                    "Unable to add product: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Update selected product information.
    private void updateProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage(
                    "Please select a product to update.",
                    "No Product Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            String productId = productIdField.getText().trim();

            Product updatedProduct = createProductFromFields();

            productManager.updateProduct(
                    productId,
                    updatedProduct
            );

            showMessage(
                    "Product information successfully updated.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            refreshProductTable();

        } catch (NumberFormatException e) {

            showMessage(
                    "Price, stock, and minimum stock must be valid numbers.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            showMessage(
                    e.getMessage(),
                    "Product Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Delete selected product.
    private void deleteProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage(
                    "Please select a product to delete.",
                    "No Product Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String productId = productIdField.getText().trim();
        String productName = productNameField.getText().trim();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + productName + " (" + productId + ")?",
                "Confirm Product Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            productManager.deleteProduct(productId);

            showMessage(
                    "Product successfully deleted.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            refreshProductTable();

        } catch (IllegalArgumentException e) {

            showMessage(
                    e.getMessage(),
                    "Cannot Delete Product",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Create a Product object using the form values.
    private Product createProductFromFields() {

        String productId = productIdField.getText().trim();
        String productName = productNameField.getText().trim();
        String category = categoryField.getText().trim();

        if (productId.isEmpty()
                || productName.isEmpty()
                || category.isEmpty()
                || priceField.getText().trim().isEmpty()
                || stockField.getText().trim().isEmpty()
                || minimumStockField.getText().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please complete all product fields."
            );
        }

        double price = Double.parseDouble(
                priceField.getText().trim()
        );

        int stock = Integer.parseInt(
                stockField.getText().trim()
        );

        int minimumStock = Integer.parseInt(
                minimumStockField.getText().trim()
        );

        return new Product(
                productId,
                productName,
                category,
                price,
                stock,
                minimumStock
        );
    }

    // Load selected table row into the form.
    private void loadSelectedProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        loadingProduct = true;

        try {
            productIdField.setText(
                    productTableModel.getValueAt(selectedRow, 0).toString()
            );

            productNameField.setText(
                    productTableModel.getValueAt(selectedRow, 1).toString()
            );

            categoryField.setText(
                    productTableModel.getValueAt(selectedRow, 2).toString()
            );

            priceField.setText(
                    productTableModel.getValueAt(selectedRow, 3).toString()
            );

            stockField.setText(
                    productTableModel.getValueAt(selectedRow, 4).toString()
            );

            minimumStockField.setText(
                    productTableModel.getValueAt(selectedRow, 5).toString()
            );

            // Product ID and current stock are managed separately.
            productIdField.setEditable(false);
            stockField.setEditable(false);

        } finally {
            loadingProduct = false;
        }
    }

    // Search products by ID or name.
    private void searchProducts() {

        if (productTableModel == null) {
            return;
        }

        List<Product> products = productManager.searchProducts(
                searchField.getText()
        );

        displayProducts(products);
    }

    // Refresh the complete product table.
    public void refreshProductTable() {

        if (productTableModel == null) {
            return;
        }

        displayProducts(productManager.getAllProducts());
    }

    private void displayProducts(List<Product> products) {

        productTableModel.setRowCount(0);

        for (Product product : products) {

            productTableModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getPrice(),
                    product.getStockQuantity(),
                    product.getMinimumStockLevel()
            });
        }
    }

    // Clear the form and return to add mode.
    private void clearForm() {

        productTable.clearSelection();

        productIdField.setText("");
        productNameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        stockField.setText("");
        minimumStockField.setText("");

        setAddMode();
    }

    private void setAddMode() {

        productIdField.setEditable(true);
        stockField.setEditable(true);

        addButton.setEnabled(true);
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    private void showMessage(
            String message,
            String title,
            int messageType) {

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                messageType
        );
    }
}
