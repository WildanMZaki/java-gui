package pos.view;

import pos.model.Cart;
import pos.model.CartItem;
import pos.util.CurrencyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;

public class CartPanel extends JPanel {
    private static final String FONT_FAMILY = "SansSerif";

    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JLabel totalLabel;
    private final JLabel pointsLabel;
    private final JButton checkoutButton;
    private final JButton printButton;
    private final JTextArea receiptArea;
    private transient Runnable onCheckoutListener;

    public CartPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Keranjang",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));

        String[] columns = {"ID", "Nama Produk", "Qty", "Harga", "Subtotal"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(40);
        table.getColumnModel().getColumn(3).setPreferredWidth(65);
        table.getColumnModel().getColumn(4).setPreferredWidth(75);

        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setPreferredSize(new Dimension(380, 150));

        JPanel bottomContainer = new JPanel();
        bottomContainer.setLayout(new BoxLayout(bottomContainer, BoxLayout.Y_AXIS));
        bottomContainer.setBorder(new EmptyBorder(8, 10, 8, 10));

        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        totalLabel = new JLabel("Total: Rp0,00");
        totalLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        pointsLabel = new JLabel("Points: 0");
        pointsLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        pointsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        checkoutButton = new JButton("Checkout");
        checkoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkoutButton.setPreferredSize(new Dimension(100, 26));
        checkoutButton.setMaximumSize(new Dimension(100, 26));

        printButton = new JButton("Cetak");
        printButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        printButton.setPreferredSize(new Dimension(100, 26));
        printButton.setMaximumSize(new Dimension(100, 26));

        summaryPanel.add(totalLabel);
        summaryPanel.add(Box.createVerticalStrut(4));
        summaryPanel.add(pointsLabel);
        summaryPanel.add(Box.createVerticalStrut(10));
        summaryPanel.add(checkoutButton);
        summaryPanel.add(Box.createVerticalStrut(5));
        summaryPanel.add(printButton);

        JPanel receiptPanel = new JPanel(new BorderLayout(3, 3));
        receiptPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel strukLabel = new JLabel("Struk:");
        strukLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        receiptArea = new JTextArea(8, 30);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));

        JScrollPane receiptScrollPane = new JScrollPane(receiptArea);

        receiptPanel.add(strukLabel, BorderLayout.NORTH);
        receiptPanel.add(receiptScrollPane, BorderLayout.CENTER);

        bottomContainer.add(summaryPanel);
        bottomContainer.add(Box.createVerticalStrut(10));
        bottomContainer.add(receiptPanel);

        add(tableScrollPane, BorderLayout.CENTER);
        add(bottomContainer, BorderLayout.SOUTH);

        checkoutButton.addActionListener(e -> {
            if (onCheckoutListener != null) {
                onCheckoutListener.run();
            }
        });

        printButton.addActionListener(e -> handlePrint());
    }

    public void setOnCheckoutListener(Runnable listener) {
        this.onCheckoutListener = listener;
    }

    public void updateCart(Cart cart) {
        tableModel.setRowCount(0);
        for (CartItem item : cart.getItems()) {
            tableModel.addRow(new Object[]{
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getProduct().getPrice(),
                    item.getSubtotal()
            });
        }
        totalLabel.setText("Total: " + CurrencyUtil.formatRupiah(cart.getTotal()));
        pointsLabel.setText("Points: " + cart.getPoints());
    }

    public void setReceiptText(String text) {
        receiptArea.setText(text);
        receiptArea.setCaretPosition(0);
    }

    private void handlePrint() {
        String content = receiptArea.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Belum ada struk untuk dicetak! Silakan lakukan checkout terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            boolean complete = receiptArea.print();
            if (complete) {
                JOptionPane.showMessageDialog(
                        this,
                        "Pencetakan berhasil dikirim ke printer.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mencetak struk: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
