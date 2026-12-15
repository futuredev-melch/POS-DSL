
import data.ProductData;
import utils.SampleData;
import classes.Product;


public class SampleDataTest {

    public static void main(String[] args) {

        ProductData productData = new ProductData();

        // Initialize sample products
        SampleData.initializeProducts(productData);

        System.out.println("===== SAMPLE PRODUCTS =====");

        for (Product product : productData.getAllProducts()) {
            System.out.println(product);
            System.out.println("--------------------------");
        }

        System.out.println("Total Products: "
                + productData.getProductCount());

        // Initialize again to test duplicate prevention
        SampleData.initializeProducts(productData);

        System.out.println("\nAfter second initialization:");
        System.out.println("Total Products: "
                + productData.getProductCount());
    }
}
