
package data;

import java.util.ArrayList;
import java.util.List;

import models.Product;

public class ProductData {

    private final ArrayList<Product> products;

    public ProductData() {
        products = new ArrayList<>();
    }

    // Add a product if its ID does not already exist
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

    // Search for a product using its ID
    public Product findProductById(int productId) {

        for (Product product : products) {
            if (product.getProductId() == productId) {
                return product;
            }
        }

        return null;
    }

    // Update an existing product
    public boolean updateProduct(int productId, Product updatedProduct) {

        if (updatedProduct == null) {
            return false;
        }

        Product existingProduct = findProductById(productId);

        if (existingProduct == null) {
            return false;
        }

        if (updatedProduct.getProductId() != productId) {
            if (findProductById(updatedProduct.getProductId()) != null) {
                return false;
            }
        }

        int index = products.indexOf(existingProduct);
        products.set(index, updatedProduct);

        return true;
    }

    // Remove a product using its ID
    public boolean removeProduct(int productId) {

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
}
