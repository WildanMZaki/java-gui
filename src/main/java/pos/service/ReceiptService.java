package pos.service;

import pos.model.CartItem;
import pos.util.CurrencyUtil;

import java.util.List;

public class ReceiptService {
    private static final String DOUBLE_LINE = "=============================\n";
    private static final String SINGLE_LINE = "-----------------------------\n";

    public String generateReceipt(String storeName, List<CartItem> items, int total, int points) {
        StringBuilder sb = new StringBuilder();
        sb.append(DOUBLE_LINE);
        sb.append("====== POIN OFF-SALES ======\n");
        sb.append("Toko: ").append(storeName).append("\n");
        sb.append(DOUBLE_LINE);
        sb.append(String.format("%-5s%-15s%4s %11s%n", "ID", "Nama", "Qty", "Subtotal"));
        sb.append(SINGLE_LINE);

        for (CartItem item : items) {
            sb.append(String.format(
                    "%-5s%-15s%4d %11s%n",
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    CurrencyUtil.formatRupiah(item.getSubtotal())
            ));
        }

        sb.append(SINGLE_LINE);
        sb.append(String.format("%-14s%22s%n", "TOTAL:", CurrencyUtil.formatRupiah(total)));
        sb.append("POINTS DIDAPAT: ").append(points).append(" (1 point per Rp 1000)\n");
        sb.append(DOUBLE_LINE);
        sb.append("Terima kasih! Silakan kunjungi kembali.");
        return sb.toString();
    }
}
