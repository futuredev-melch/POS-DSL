
package gui;

import javax.swing.*;
import java.awt.*;

import classes.ShoppingCart;
import data.ProductData;
import gui.panels.POSPanel;
import logic.ShoppingCartLogic;

public class MainFrame extends JFrame {

        private JTabbedPane tabbedPane;

        private final ProductData productData;
        private final ShoppingCart shoppingCart;

        public MainFrame(
                        ProductData productData,
                        ShoppingCart shoppingCart) {

                ShoppingCartLogic cartLogic = new ShoppingCartLogic(
                                productData,
                                shoppingCart);

                this.productData = productData;
                this.shoppingCart = shoppingCart;

                setTitle("DSL-POS | Retail Management System");
                setSize(1200, 750);
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                setLocationRelativeTo(null);
                setLayout(new BorderLayout());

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

                tabbedPane.addTab(
                                "Dashboard",
                                createPlaceholder("Dashboard"));

                tabbedPane.addTab(
                                "Products",
                                createPlaceholder("Product Management"));

                tabbedPane.addTab(
                                "Inventory",
                                createPlaceholder("Inventory Management"));

                ShoppingCartLogic cartLogic = new ShoppingCartLogic(
                                productData,
                                shoppingCart);

                tabbedPane.addTab(
                                "Point of Sale",
                                new POSPanel(productData, cartLogic));

                tabbedPane.addTab(
                                "Sales History",
                                createPlaceholder("Sales History"));

                tabbedPane.addTab(
                                "Reports",
                                createPlaceholder("Reports"));

                add(header, BorderLayout.NORTH);
                add(tabbedPane, BorderLayout.CENTER);
        }

        private JPanel createPlaceholder(String moduleName) {

                JPanel panel = new JPanel(new GridBagLayout());

                JLabel label = new JLabel(moduleName + " Module");
                label.setFont(new Font("Arial", Font.BOLD, 24));

                panel.add(label);

                return panel;
        }
}
