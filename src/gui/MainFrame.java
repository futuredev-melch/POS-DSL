
package gui.panels;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;

    public MainFrame() {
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

        JLabel title = new JLabel("  DSL-POS | Retail Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        header.add(title, BorderLayout.WEST);

        tabbedPane = new JTabbedPane();

<<<<<<< HEAD
        tabbedPane.addTab("Dashboard", createPlaceholder("Dashboard"));
        tabbedPane.addTab("Products", createPlaceholder("Product Management"));
        tabbedPane.addTab("Inventory", createPlaceholder("Inventory Management"));
        tabbedPane.addTab("Point of Sale", createPlaceholder("Point of Sale"));
        tabbedPane.addTab("Sales History", createPlaceholder("Sales History"));
        tabbedPane.addTab("Reports", createPlaceholder("Reports"));
=======
                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(new Color(34, 87, 64));
                header.setPreferredSize(new Dimension(1200, 65));
>>>>>>> 010690132acef4960c5eb135f7e067720ccb7757

        add(header, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createPlaceholder(String moduleName) {

        JPanel panel = new JPanel(new GridBagLayout());

<<<<<<< HEAD
        JLabel label = new JLabel(moduleName + " Module");
        label.setFont(new Font("Arial", Font.BOLD, 24));
=======
                tabbedPane = new JTabbedPane();
>>>>>>> 010690132acef4960c5eb135f7e067720ccb7757

        panel.add(label);

<<<<<<< HEAD
        return panel;
    }
=======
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
>>>>>>> 010690132acef4960c5eb135f7e067720ccb7757
}
