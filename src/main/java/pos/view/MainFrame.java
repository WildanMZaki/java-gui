package pos.view;

import pos.model.Cart;
import pos.service.ReceiptService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final Cart cart;
    private final ReceiptService receiptService;
    private final ProductPanel productPanel;
    private final CartPanel cartPanel;

    public MainFrame() {
        super("POIN Off-Sales - Java Swing");

        this.cart = new Cart();
        this.receiptService = new ReceiptService();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 580);
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);

        initMenuBar("POIN Off-Sales");

        productPanel = new ProductPanel();
        cartPanel = new CartPanel();

        productPanel.setOnAddToCartListener((product, quantity) -> {
            cart.addItem(product, quantity);
            cartPanel.updateCart(cart);
        });

        cartPanel.setOnCheckoutListener(() -> {
            if (cart.isEmpty() == true) {
                JOptionPane.showMessageDialog(
                        this,
                        "Keranjang masih kosong! Silakan tambahkan produk terlebih dahulu.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            System.out.println("Checkout completed, total: " + cart.getTotal());
            String receipt = receiptService.generateReceipt(
                    "Demo Toko",
                    cart.getItems(),
                    cart.getTotal(),
                    cart.getPoints()
            );

            cartPanel.setReceiptText(receipt);
            cart.clear();
            cartPanel.updateCart(cart);
        });

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, productPanel, cartPanel);
        splitPane.setResizeWeight(0.5);
        splitPane.setDividerSize(4);
        splitPane.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(splitPane, BorderLayout.CENTER);
    }

    private void initMenuBar(String appTitle) {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Aplikasi POIN Off-Sales\nJava Swing GUI",
                "About",
                JOptionPane.INFORMATION_MESSAGE
        ));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }
}
