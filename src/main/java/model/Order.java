package model;

import util.OrderItem;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private List<OrderItem> items;
    private LocalDateTime orderTime;
    private double cashPaid;
    private double totalAmount;

    public Order() {
        this.items = new ArrayList<>();
        this.orderTime = LocalDateTime.now();
    }

    public void addItem(OrderItem item) {
        items.add(item);
        calculateTotal();
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        calculateTotal();
    }

    private void calculateTotal() {
        totalAmount = items.stream()
                .mapToDouble(OrderItem::getPrice)
                .sum();
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getChange() {
        if (cashPaid >= totalAmount) {
            return cashPaid - totalAmount;
        }
        return cashPaid - totalAmount; // negative if insufficient payment
    }

    public void setCashPaid(double cashPaid) {
        this.cashPaid = cashPaid;
    }

    public String getFormattedOrderTime() {
        return orderTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════\n");
        sb.append("           GOURMET RESTAURANT\n");
        sb.append("═══════════════════════════════════════════\n");
        sb.append("Time: ").append(getFormattedOrderTime()).append("\n");
        sb.append("───────────────────────────────────────────\n");
        items.forEach(item -> sb.append(String.format("%-25s $%7.2f\n",
                item.getName(), item.getPrice())));
        sb.append("───────────────────────────────────────────\n");
        sb.append(String.format("%-25s R%7.2f\n", "SUBTOTAL:", totalAmount));
        sb.append(String.format("%-25s R%7.2f\n", "CASH PAID:", cashPaid));
        sb.append(String.format("%-25s R%7.2f\n", "CHANGE:", getChange()));
        sb.append("═══════════════════════════════════════════\n");
        sb.append("         THANK YOU FOR DINING WITH US" +
                "  ENJOY YOUR MEAL❤️😁                                     !\n");
        sb.append("═══════════════════════════════════════════\n\n");
        return sb.toString();
    }
}