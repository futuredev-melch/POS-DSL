
package data;

import java.util.ArrayList;
import java.util.List;

import classes.Product;

public class ProductData {

    private final ArrayList<Product> products;

    public ProductData() {
        products = new ArrayList<>();
    }

    // Add a product while preventing duplicate IDs
    public boolean addProduct(Product product) {

        if (product == null) {
            return false;
        }

        if (findProductById(product.getProductId()) != null) {
            return false;
        }

        products.add(product);
        return true;
    }

    // Retrieve all products
    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    // Search product using its ID
    public Product findProductById(String productId) {

        if (productId == null || productId.trim().isEmpty()) {
            return null;
        }

        for (Product product : products) {
            if (product.getProductId().equalsIgnoreCase(productId.trim())) {
                return product;
            }
        }

        return null;
    }

    // Update an existing product
    public boolean updateProduct(String productId, Product updatedProduct) {

        if (updatedProduct == null) {
            return false;
        }

        Product existingProduct = findProductById(productId);

        if (existingProduct == null) {
            return false;
        }

        String newId = updatedProduct.getProductId();

        // Prevent duplicate IDs when changing the product ID
        Product duplicate = findProductById(newId);

        if (duplicate != null && duplicate != existingProduct) {
            return false;
        }

        int index = products.indexOf(existingProduct);
        products.set(index, updatedProduct);

        return true;
    }

    // Remove product using its ID
    public boolean removeProduct(String productId) {

        Product product = findProductById(productId);

        if (product == null) {
            return false;
        }

        products.remove(product);
        return true;
    }

    // Get total number of products
    public int getProductCount() {
        return products.size();
    }

    // Check if a product exists
    public boolean productExists(String productId) {
        return findProductById(productId) != null;
    }
}
