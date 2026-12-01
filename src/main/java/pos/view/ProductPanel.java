package pos.view;

import pos.model.Product;
import pos.util.CurrencyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;

public class ProductPanel extends JPanel {
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JLabel selectedLabel;
    private final JTextField qtyField;
    private final JButton addButton;
    private final List<Product> products;
    private Product selectedProduct;
    private BiConsumer<Product, Integer> onAddToCartListener;

    public ProductPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Produk",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));

        products = Arrays.asList(
                new Product("P001", "Air Mineral 600ml", 3000),
                new Product("P002", "Kopi Sachet", 5000),
                new Product("P003", "Roti isi", 8000),
                new Product("P004", "Snack Keripik", 6000),
                new Product("P005", "Minuman Botol", 12000)
        );

        String[] columns = {"ID", "Nama Produk", "Harga (Rp)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Product product : products) {
            tableModel.addRow(new Object[]{
                    product.getId(),
                    product.getName(),
                    product.getPrice()
            });
        }

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(new EmptyBorder(8, 5, 8, 5));

        selectedLabel = new JLabel("Pilih produk dari tabel di kiri");
        selectedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel qtyLabel = new JLabel("Qty:");
        qtyField = new JTextField("1", 4);
        addButton = new JButton("Add to Cart");

        actionPanel.add(qtyLabel);
        actionPanel.add(qtyField);
        actionPanel.add(addButton);

        bottomPanel.add(selectedLabel);
        bottomPanel.add(Box.createVerticalStrut(6));
        bottomPanel.add(actionPanel);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0 && selectedRow < products.size()) {
                    Product selected = products.get(selectedRow);
                    selectedLabel.setText("Dipilih: " + selected.getId() + " - " + selected.getName()
                            + " (" + CurrencyUtil.formatRupiah(selected.getPrice()) + ")");
                } else {
                    selectedLabel.setText("Pilih produk dari tabel di kiri");
                }
            }
        });

        addButton.addActionListener(e -> handleAddToCart());
    }

    public void setOnAddToCartListener(BiConsumer<Product, Integer> listener) {
        this.onAddToCartListener = listener;
    }

    private void handleAddToCart() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= products.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Silakan pilih produk dari tabel terlebih dahulu!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String qtyText = qtyField.getText();
        qtyText.trim();
        if (qtyText == "" || qtyText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah (Qty) harus berupa bilangan bulat positif!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            qtyField.requestFocus();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyText.trim());
            if (quantity <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah (Qty) harus berupa bilangan bulat positif!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            qtyField.requestFocus();
            return;
        }

        Product chosenProduct = products.get(selectedRow);
        System.out.println("Item added: " + chosenProduct.getName() + " x" + quantity);
        if (onAddToCartListener != null) {
            onAddToCartListener.accept(chosenProduct, quantity);
        }

        qtyField.setText("1");
    }
}
