
package logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import classes.Product;
import classes.Sale;
import classes.SaleItem;
import data.ProductData;
import data.SalesData;

public class ProductLogic {

    private final ProductData productData;
    private final SalesData salesData;

    public ProductLogic(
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

    // Add a new product.
    public void addProduct(Product product) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null."
            );
        }

        if (productData.productExists(product.getProductId())) {
            throw new IllegalArgumentException(
                    "A product with this ID already exists."
            );
        }

        if (!productData.addProduct(product)) {
            throw new IllegalStateException(
                    "Failed to add product."
            );
        }
    }

    // Update an existing product.
    // Current stock is preserved and must be adjusted through Inventory.
    public void updateProduct(
            String productId,
            Product updatedProduct) {

        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Product ID is required."
            );
        }

        if (updatedProduct == null) {
            throw new IllegalArgumentException(
                    "Updated product cannot be null."
            );
        }

        Product existingProduct =
                productData.findProductById(productId.trim());

        if (existingProduct == null) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }

        if (!existingProduct.getProductId()
                .equalsIgnoreCase(updatedProduct.getProductId())) {

            throw new IllegalArgumentException(
                    "Product ID cannot be changed after registration."
            );
        }

        // Update the existing object instead of replacing it.
        // This preserves references held by the shopping cart.
        existingProduct.setProductName(
                updatedProduct.getProductName()
        );

        existingProduct.setCategory(
                updatedProduct.getCategory()
        );

        existingProduct.setPrice(
                updatedProduct.getPrice()
        );

        existingProduct.setMinimumStockLevel(
                updatedProduct.getMinimumStockLevel()
        );
    }

    // Delete a product if it has not appeared in a completed sale.
    public void deleteProduct(String productId) {

        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Product ID is required."
            );
        }

        Product product =
                productData.findProductById(productId.trim());

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }

        if (isProductUsedInCompletedSale(productId)) {
            throw new IllegalArgumentException(
                    "This product cannot be deleted because it "
                    + "is included in a completed sale."
            );
        }

        if (!productData.removeProduct(productId.trim())) {
            throw new IllegalStateException(
                    "Failed to delete product."
            );
        }
    }

    // Retrieve all products.
    public List<Product> getAllProducts() {
        return productData.getAllProducts();
    }

    // Find a product using its ID.
    public Product findProductById(String productId) {

        if (productId == null || productId.trim().isEmpty()) {
            return null;
        }

        return productData.findProductById(productId.trim());
    }

    // Search products using ID or product name.
    public List<Product> searchProducts(String keyword) {

        List<Product> results = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProducts();
        }

        String searchTerm = keyword.trim()
                .toLowerCase(Locale.ROOT);

        for (Product product : productData.getAllProducts()) {

            boolean matchesId = product.getProductId()
                    .toLowerCase(Locale.ROOT)
                    .contains(searchTerm);

            boolean matchesName = product.getProductName()
                    .toLowerCase(Locale.ROOT)
                    .contains(searchTerm);

            if (matchesId || matchesName) {
                results.add(product);
            }
        }

        return results;
    }

    // Check whether a product appears in a completed sale.
    public boolean isProductUsedInCompletedSale(String productId) {

        if (productId == null || productId.trim().isEmpty()) {
            return false;
        }

        for (Sale sale : salesData.getAllSales()) {

            if (!"COMPLETED".equalsIgnoreCase(
                    sale.getTransactionStatus())) {
                continue;
            }

            for (SaleItem item : sale.getSaleItems()) {

                if (item.getProductId().equalsIgnoreCase(
                        productId.trim())) {
                    return true;
                }
            }
        }

        return false;
    }

    // Get the total number of registered products.
    public int getProductCount() {
        return productData.getProductCount();
    }
}
