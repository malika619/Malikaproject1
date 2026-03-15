package controller;

import model.Order;
import util.OrderItem;
import model.User;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.Scene;
import javafx.util.Duration;

import java.io.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Optional;

public class RestaurantController implements Initializable {

    @FXML
    private VBox mainContainer;

    @FXML
    private Label timeLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label totalLabel;

    @FXML
    private Label subtotalLabel;

    @FXML
    private Label discountLabel;

    @FXML
    private Label savingsLabel;

    @FXML
    private TextField cashField;

    @FXML
    private Label changeLabel;

    @FXML
    private TextArea orderSummary;

    @FXML
    private HBox specialsBanner;

    @FXML
    private Label specialsLabel;

    @FXML
    private HBox savingsBox;

    @FXML
    private CheckBox specialDish;

    @FXML
    private CheckBox grilledSalmon;
    @FXML
    private CheckBox steakDinner;
    @FXML
    private CheckBox pastaPrimavera;
    @FXML
    private CheckBox chickenParmesan;

    @FXML
    private ToggleGroup dessertGroup;
    @FXML
    private RadioButton cheesecake;
    @FXML
    private RadioButton tiramisu;
    @FXML
    private RadioButton chocolateLava;
    @FXML
    private RadioButton iceCream;

    @FXML
    private MenuButton drinksMenu;
    @FXML
    private CheckMenuItem coffee;
    @FXML
    private CheckMenuItem tea;
    @FXML
    private CheckMenuItem soda;
    @FXML
    private CheckMenuItem wine;

    @FXML
    private StackPane rootPane;

    private Order currentOrder;
    private Timeline clock;
    private List<OrderItem> selectedItems;
    private double discountAmount = 0;
    private List<Transaction> transactionHistory = new ArrayList<>();
    private static final String TRANSACTIONS_FILE = "transactions.txt";
    private static final String RECEIPTS_FILE = "receipts.txt";

    private static class Transaction {
        private final LocalDateTime timestamp;
        private final List<OrderItem> items;
        private final double subtotal;
        private final double discount;
        private final double total;
        private final double cashPaid;
        private final double change;
        private final String paymentStatus;
        private final String transactionId;
        private final String cashierName;

        public Transaction(List<OrderItem> items, double subtotal, double discount,
                           double total, double cashPaid, double change) {
            this.timestamp = LocalDateTime.now();
            this.items = new ArrayList<>(items);
            this.subtotal = subtotal;
            this.discount = discount;
            this.total = total;
            this.cashPaid = cashPaid;
            this.change = change;
            this.paymentStatus = (cashPaid >= total) ? "PAID" : "INCOMPLETE";
            this.transactionId = generateTransactionId();
            this.cashierName = "Admin";
        }

        public Transaction(String transactionId, LocalDateTime timestamp, List<OrderItem> items,
                           double subtotal, double discount, double total,
                           double cashPaid, double change, String paymentStatus, String cashierName) {
            this.transactionId = transactionId;
            this.timestamp = timestamp;
            this.items = new ArrayList<>(items);
            this.subtotal = subtotal;
            this.discount = discount;
            this.total = total;
            this.cashPaid = cashPaid;
            this.change = change;
            this.paymentStatus = paymentStatus;
            this.cashierName = cashierName;
        }

        private String generateTransactionId() {
            return "TXN" + timestamp.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        }

        public String getTransactionId() { return transactionId; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public double getTotal() { return total; }
        public String getPaymentStatus() { return paymentStatus; }

        public String toFileString() {
            StringBuilder sb = new StringBuilder();
            sb.append(transactionId).append("|");
            sb.append(timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("|");
            sb.append(String.format("%.2f", subtotal)).append("|");
            sb.append(String.format("%.2f", discount)).append("|");
            sb.append(String.format("%.2f", total)).append("|");
            sb.append(String.format("%.2f", cashPaid)).append("|");
            sb.append(String.format("%.2f", change)).append("|");
            sb.append(paymentStatus).append("|");
            sb.append(cashierName).append("|");

            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                sb.append(item.getName()).append(",");
                sb.append(String.format("%.2f", item.getPrice())).append(",");
                sb.append(item.getCategory());
                if (i < items.size() - 1) {
                    sb.append(";");
                }
            }
            return sb.toString();
        }

        public String toReceiptString() {
            StringBuilder sb = new StringBuilder();
            sb.append("  ╔═══════════════════════════════════════════╗\n");
            sb.append("  ║        NROU'S FLAVORS RESTAURANT          ║\n");
            sb.append("  ║            OFFICIAL RECEIPT               ║\n");
            sb.append("  ╠═══════════════════════════════════════════╣\n");
            sb.append(String.format("  ║ TXN ID: %-36s║\n", transactionId));
            sb.append(String.format("  ║ Date:   %-36s║\n",
                    timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
            sb.append(String.format("  ║ Time:   %-36s║\n",
                    timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"))));
            sb.append(String.format("  ║ Cashier: %-35s║\n", cashierName));
            sb.append("  ╠═══════════════════════════════════════════╣\n");
            sb.append("  ║ ITEMS:                                    ║\n");

            for (OrderItem item : items) {
                String name = item.getName();
                if (name.length() > 24) {
                    name = name.substring(0, 22) + "..";
                }
                sb.append(String.format("  ║ %-24s R%7.2f        ║\n", name, item.getPrice()));
            }

            sb.append("  ╠═══════════════════════════════════════════╣\n");
            sb.append(String.format("  ║ SUBTOTAL:           R%7.2f        ║\n", subtotal));
            if (discount > 0) {
                sb.append(String.format("  ║ DISCOUNT:           R%7.2f        ║\n", discount));
            }
            sb.append(String.format("  ║ TOTAL:              R%7.2f        ║\n", total));
            sb.append("  ╠═══════════════════════════════════════════╣\n");
            sb.append(String.format("  ║ CASH PAID:          R%7.2f        ║\n", cashPaid));
            sb.append(String.format("  ║ CHANGE:             R%7.2f        ║\n", change));
            sb.append(String.format("  ║ STATUS:             %-12s        ║\n", paymentStatus));
            sb.append("  ╠═══════════════════════════════════════════╣\n");
            sb.append("  ║         THANK YOU! COME AGAIN!            ║\n");
            sb.append("  ╚═══════════════════════════════════════════╝\n");
            return sb.toString();
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadBackgroundImage();
        loadFoodIconsFromUrls();
        currentOrder = new Order();
        selectedItems = new ArrayList<>();
        loadTransactionHistory();
        setupClock();
        setupListeners();
        setupSpecials();
        updateOrderSummary();
    }

    private void loadBackgroundImage() {
        try {
            // Use the Chateau de Beaunastel image
            String imageUrl = "https://chalet-adrien.com/wp-content/uploads/2021/01/dejeunerTerrasse1920_1093-1.jpg";

            Image backgroundImage = new Image(imageUrl, true);
            ImageView backgroundView = new ImageView(backgroundImage);

            // Get scene size or set default
            double width = 1400;
            double height = 900;
            if (rootPane.getScene() != null) {
                width = rootPane.getScene().getWidth();
                height = rootPane.getScene().getHeight();
            }

            backgroundView.setFitWidth(width);
            backgroundView.setFitHeight(height);
            backgroundView.setPreserveRatio(false);
            backgroundView.setOpacity(0.15);
            backgroundView.setMouseTransparent(true);

            if (rootPane != null) {
                rootPane.getChildren().add(0, backgroundView);
                backgroundView.toBack();
                System.out.println("✅ Restaurant background loaded successfully from: " + imageUrl);
            }
        } catch (Exception e) {
            System.out.println("❌ Failed to load restaurant background: " + e.getMessage());
        }
    }

    private void loadFoodIconsFromUrls() {
        try {
            System.out.println("🖼️ Loading food icons...");

            specialDish.setGraphic(new ImageView(new Image("https://cdn-icons-png.flaticon.com/128/3075/3075977.png", 60, 60, true, true)));
            specialDish.setContentDisplay(ContentDisplay.LEFT);

            grilledSalmon.setGraphic(new ImageView(new Image("https://images.ctfassets.net/qgle5cjr6c9i/31ahjLkp1t1OUFALudwGFm/9412b0753d051c04745098aab637dfef/Garlic_Parmesan_Chicken_Pasta_Primavera.png", 60, 60, true, true)));
            grilledSalmon.setContentDisplay(ContentDisplay.LEFT);

            steakDinner.setGraphic(new ImageView(new Image("https://therecipecritic.com/wp-content/uploads/2021/07/ribeyesteak.jpg", 60, 60, true, true)));
            steakDinner.setContentDisplay(ContentDisplay.LEFT);

            pastaPrimavera.setGraphic(new ImageView(new Image("https://familystylefood.com/wp-content/uploads/2023/05/Pasta-Primavera-bowl.jpg", 60, 60, true, true)));
            pastaPrimavera.setContentDisplay(ContentDisplay.LEFT);

            chickenParmesan.setGraphic(new ImageView(new Image("https://www.allrecipes.com/thmb/NbuT36eBkH59GJ_siediyVM1U0c=/1500x0/filters:no_upscale():max_bytes(150000):strip_icc()/4560465-3642dd421df5431d97b43668a54d79aa.jpg", 60, 60, true, true)));
            chickenParmesan.setContentDisplay(ContentDisplay.LEFT);

            cheesecake.setGraphic(new ImageView(new Image("https://recipesblob.oetker.co.uk/assets/8d7b9780a8ed4bc4b3958e8436685122/1272x764/new-york-cheesecake.jpg", 60, 60, true, true)));
            cheesecake.setContentDisplay(ContentDisplay.LEFT);

            tiramisu.setGraphic(new ImageView(new Image("https://www.foodandwine.com/thmb/mNNOSmMHoVAU_NSMHB4hurvOeyg=/1500x0/filters:no_upscale():max_bytes(150000):strip_icc()/201411-xl-pumpkin-tiramisu-7909d161d5024dc5885571790257afee.jpg", 60, 60, true, true)));
            tiramisu.setContentDisplay(ContentDisplay.LEFT);

            chocolateLava.setGraphic(new ImageView(new Image("https://www.hersheyland.com/content/dam/hersheyland/en-us/recipes/recipe-images/40-hersheys-deep-dark-chocolate-cake.jpg", 60, 60, true, true)));
            chocolateLava.setContentDisplay(ContentDisplay.LEFT);

            iceCream.setGraphic(new ImageView(new Image("https://www.scotchandscones.com/wp-content/uploads/2022/06/caramel-swirl-almond-gelato-two-scoops-square.jpg", 60, 60, true, true)));
            iceCream.setContentDisplay(ContentDisplay.LEFT);

            drinksMenu.setGraphic(new ImageView(new Image("https://cdn-icons-png.flaticon.com/128/3095/3095207.png", 40, 40, true, true)));

            coffee.setGraphic(new ImageView(new Image("https://cdn-icons-png.flaticon.com/128/924/924514.png", 40, 40, true, true)));
            tea.setGraphic(new ImageView(new Image("https://cdn-icons-png.flaticon.com/128/2617/2617161.png", 40, 40, true, true)));
            soda.setGraphic(new ImageView(new Image("https://cdn-icons-png.flaticon.com/128/1046/1046821.png", 40, 40, true, true)));
            wine.setGraphic(new ImageView(new Image("https://cdn-icons-png.flaticon.com/128/2695/2695493.png", 40, 40, true, true)));

            System.out.println("✅ All food icons loaded successfully!");
        } catch (Exception e) {
            System.out.println("❌ Failed to load some icons: " + e.getMessage());
        }
    }

    private void loadTransactionHistory() {
        transactionHistory.clear();
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || !line.contains("|")) continue;

                String[] parts = line.split("\\|");
                if (parts.length >= 10) {
                    String txnId = parts[0];
                    LocalDateTime timestamp = LocalDateTime.parse(parts[1],
                            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    double subtotal = Double.parseDouble(parts[2]);
                    double discount = Double.parseDouble(parts[3]);
                    double total = Double.parseDouble(parts[4]);
                    double cashPaid = Double.parseDouble(parts[5]);
                    double change = Double.parseDouble(parts[6]);
                    String status = parts[7];
                    String cashier = parts[8];

                    List<OrderItem> items = new ArrayList<>();
                    if (parts.length > 9 && !parts[9].isEmpty()) {
                        String[] itemParts = parts[9].split(";");
                        for (String itemStr : itemParts) {
                            if (!itemStr.isEmpty()) {
                                String[] itemDetails = itemStr.split(",");
                                if (itemDetails.length >= 3) {
                                    items.add(new OrderItem(
                                            itemDetails[0],
                                            Double.parseDouble(itemDetails[1]),
                                            itemDetails[2]
                                    ));
                                }
                            }
                        }
                    }

                    Transaction t = new Transaction(
                            txnId, timestamp, items, subtotal, discount,
                            total, cashPaid, change, status, cashier
                    );
                    transactionHistory.add(t);
                }
            }
            System.out.println("📊 Loaded " + transactionHistory.size() + " transactions");
        } catch (Exception e) {
            System.err.println("Error loading transactions: " + e.getMessage());
        }
    }

    private void setupClock() {
        clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            LocalDateTime now = LocalDateTime.now();
            timeLabel.setText(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            dateLabel.setText(now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
            updateTimeBasedSpecials(now);
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    private void updateTimeBasedSpecials(LocalDateTime now) {
        int hour = now.getHour();
        if (hour >= 17 && hour < 19) {
            specialsBanner.setVisible(true);
            specialsBanner.setManaged(true);
            specialsLabel.setText("Happy Hour! 15% off all beverages (5PM - 7PM)");
        } else if (hour >= 12 && hour < 14) {
            specialsBanner.setVisible(true);
            specialsBanner.setManaged(true);
            specialsLabel.setText("Lunch Special! 10% off all dinner items (12PM - 2PM)");
        } else if (hour >= 20 && hour < 22) {
            specialsBanner.setVisible(true);
            specialsBanner.setManaged(true);
            specialsLabel.setText("Late Night Special! 20% off desserts (8PM - 10PM)");
        } else if (now.getDayOfWeek().getValue() >= 6) {
            specialsBanner.setVisible(true);
            specialsBanner.setManaged(true);
            specialsLabel.setText("Weekend Special! Buy 1 Get 1 Free on select items");
        } else {
            specialsBanner.setVisible(false);
            specialsBanner.setManaged(false);
        }
    }

    private void setupSpecials() {
        specialDish.setOnAction(e -> {
            if (specialDish.isSelected()) {
                handleItemSelection("Chef's Special Platter", 45.99, "Special", true);
            } else {
                handleItemSelection("Chef's Special Platter", 45.99, "Special", false);
            }
        });
    }

    private void setupListeners() {
        grilledSalmon.setOnAction(e -> handleItemSelection("Grilled Salmon", 24.99, "Dinner", grilledSalmon.isSelected()));
        steakDinner.setOnAction(e -> handleItemSelection("Ribeye Steak", 32.99, "Dinner", steakDinner.isSelected()));
        pastaPrimavera.setOnAction(e -> handleItemSelection("Pasta Primavera", 18.99, "Dinner", pastaPrimavera.isSelected()));
        chickenParmesan.setOnAction(e -> handleItemSelection("Chicken Parmesan", 22.99, "Dinner", chickenParmesan.isSelected()));

        cheesecake.setOnAction(e -> handleDessertSelection(cheesecake));
        tiramisu.setOnAction(e -> handleDessertSelection(tiramisu));
        chocolateLava.setOnAction(e -> handleDessertSelection(chocolateLava));
        iceCream.setOnAction(e -> handleDessertSelection(iceCream));

        coffee.setOnAction(e -> handleMenuItemSelection("Premium Coffee", 4.99, "Drinks", coffee.isSelected()));
        tea.setOnAction(e -> handleMenuItemSelection("Specialty Tea", 3.99, "Drinks", tea.isSelected()));
        soda.setOnAction(e -> handleMenuItemSelection("Gourmet Soda", 2.99, "Drinks", soda.isSelected()));
        wine.setOnAction(e -> handleMenuItemSelection("House Wine", 12.99, "Drinks", wine.isSelected()));

        cashField.textProperty().addListener((obs, oldVal, newVal) -> calculateChange());
    }

    private void handleDessertSelection(RadioButton selectedDessert) {
        selectedItems.removeIf(item -> item.getCategory().equals("Dessert"));
        if (selectedDessert.isSelected()) {
            if (selectedDessert == cheesecake) {
                selectedItems.add(new OrderItem("New York Cheesecake", 8.99, "Dessert"));
            } else if (selectedDessert == tiramisu) {
                selectedItems.add(new OrderItem("Tiramisu", 9.99, "Dessert"));
            } else if (selectedDessert == chocolateLava) {
                selectedItems.add(new OrderItem("Chocolate Lava Cake", 7.99, "Dessert"));
            } else if (selectedDessert == iceCream) {
                selectedItems.add(new OrderItem("Gelato Ice Cream", 6.99, "Dessert"));
            }
        }
        updateTotal();
        updateOrderSummary();
    }

    private void handleItemSelection(String name, double price, String category, boolean isSelected) {
        OrderItem item = new OrderItem(name, price, category);
        if (isSelected) {
            if (!selectedItems.contains(item)) {
                selectedItems.add(item);
            }
        } else {
            selectedItems.remove(item);
        }
        updateTotal();
        updateOrderSummary();
    }

    private void handleMenuItemSelection(String name, double price, String category, boolean isSelected) {
        OrderItem item = new OrderItem(name, price, category);
        if (isSelected) {
            if (!selectedItems.contains(item)) {
                selectedItems.add(item);
            }
        } else {
            selectedItems.remove(item);
        }
        updateTotal();
        updateOrderSummary();
    }

    private void updateTotal() {
        double subtotal = selectedItems.stream()
                .mapToDouble(OrderItem::getPrice)
                .sum();
        discountAmount = calculateDiscounts(subtotal);
        double total = subtotal - discountAmount;

        subtotalLabel.setText(String.format("R %.2f", subtotal));
        discountLabel.setText(String.format("- R %.2f", discountAmount));
        totalLabel.setText(String.format("R %.2f", total));

        if (discountAmount > 0) {
            savingsBox.setVisible(true);
            savingsBox.setManaged(true);
            savingsLabel.setText(String.format("You save: R %.2f", discountAmount));
        } else {
            savingsBox.setVisible(false);
            savingsBox.setManaged(false);
        }

        currentOrder = new Order();
        selectedItems.forEach(currentOrder::addItem);
    }

    private double calculateDiscounts(double subtotal) {
        double discount = 0;
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();

        if (hour >= 17 && hour < 19) {
            double beverageTotal = selectedItems.stream()
                    .filter(item -> item.getCategory().equals("Drinks"))
                    .mapToDouble(OrderItem::getPrice)
                    .sum();
            discount += beverageTotal * 0.15;
        }
        if (hour >= 12 && hour < 14) {
            double dinnerTotal = selectedItems.stream()
                    .filter(item -> item.getCategory().equals("Dinner"))
                    .mapToDouble(OrderItem::getPrice)
                    .sum();
            discount += dinnerTotal * 0.10;
        }
        if (hour >= 20 && hour < 22) {
            double dessertTotal = selectedItems.stream()
                    .filter(item -> item.getCategory().equals("Dessert"))
                    .mapToDouble(OrderItem::getPrice)
                    .sum();
            discount += dessertTotal * 0.20;
        }
        return discount;
    }

    private void calculateChange() {
        try {
            if (!cashField.getText().isEmpty()) {
                double cash = Double.parseDouble(cashField.getText());

                double total = selectedItems.stream()
                        .mapToDouble(OrderItem::getPrice)
                        .sum() - discountAmount;
                double change = cash - total;

                if (change >= 0) {
                    changeLabel.setText(String.format("R %.2f", change));
                    changeLabel.setStyle("-fx-text-fill: #27AE60; -fx-font-weight: bold; -fx-font-size: 22px;");
                } else {
                    changeLabel.setText(String.format("-R %.2f", Math.abs(change)));
                    changeLabel.setStyle("-fx-text-fill: #E74C3C; -fx-font-weight: bold; -fx-font-size: 22px;");
                }
            } else {
                changeLabel.setText("R 0.00");
                changeLabel.setStyle("-fx-text-fill: #7F8C8D; -fx-font-size: 22px;");
            }
        } catch (NumberFormatException e) {
            changeLabel.setText("Invalid amount");
            changeLabel.setStyle("-fx-text-fill: #E74C3C; -fx-font-weight: bold; -fx-font-size: 14px;");
        }
    }

    private void updateOrderSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("┌────────────────────────────────────┐\n");
        summary.append("│          CURRENT ORDER             │\n");
        summary.append("├────────────────────────────────────┤\n");

        if (selectedItems.isEmpty()) {
            summary.append("│    No items selected yet          │\n");
            summary.append("│  Please select items from menu    │\n");
        } else {
            for (OrderItem item : selectedItems) {
                String name = item.getName();
                if (name.length() > 18) {
                    name = name.substring(0, 16) + "..";
                }
                summary.append(String.format("│ %-18s R%7.2f    │\n",
                        name, item.getPrice()));
            }
        }

        double subtotal = selectedItems.stream()
                .mapToDouble(OrderItem::getPrice)
                .sum();
        double total = subtotal - discountAmount;

        summary.append("├────────────────────────────────────┤\n");
        if (discountAmount > 0) {
            summary.append(String.format("│ Subtotal: R%19.2f    │\n", subtotal));
            summary.append(String.format("│ Discount: R%19.2f    │\n", discountAmount));
        }
        summary.append(String.format("│ TOTAL:    R%19.2f    │\n", total));
        summary.append("└────────────────────────────────────┘\n");

        orderSummary.setText(summary.toString());
    }

    @FXML
    private void handleReset() {
        specialDish.setSelected(false);
        grilledSalmon.setSelected(false);
        steakDinner.setSelected(false);
        pastaPrimavera.setSelected(false);
        chickenParmesan.setSelected(false);
        dessertGroup.selectToggle(null);
        coffee.setSelected(false);
        tea.setSelected(false);
        soda.setSelected(false);
        wine.setSelected(false);

        selectedItems.clear();
        cashField.clear();
        discountAmount = 0;

        changeLabel.setText("R 0.00");
        changeLabel.setStyle("-fx-text-fill: #7F8C8D; -fx-font-size: 22px;");
        subtotalLabel.setText("R 0.00");
        discountLabel.setText("- R 0.00");
        totalLabel.setText("R 0.00");

        savingsBox.setVisible(false);
        savingsBox.setManaged(false);

        currentOrder = new Order();
        updateOrderSummary();
    }

    @FXML
    private void handleSave() {
        if (selectedItems.isEmpty()) {
            showAlert("No Items", "Please select at least one item to order.", Alert.AlertType.WARNING);
            return;
        }
        if (cashField.getText().isEmpty()) {
            showAlert("Cash Amount Required", "Please enter the cash paid amount.", Alert.AlertType.WARNING);
            return;
        }

        try {
            double cash = Double.parseDouble(cashField.getText());
            double subtotal = selectedItems.stream()
                    .mapToDouble(OrderItem::getPrice)
                    .sum();
            double total = subtotal - discountAmount;

            Transaction transaction = new Transaction(selectedItems, subtotal, discountAmount, total, cash, (cash - total));
            saveTransaction(transaction);
            transactionHistory.add(transaction);
            showBeautifulReceipt(transaction);
            handleReset();

        } catch (NumberFormatException e) {
            showAlert("Invalid Amount", "Please enter a valid cash amount.", Alert.AlertType.ERROR);
        }
    }

    private void saveTransaction(Transaction transaction) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTIONS_FILE, true))) {
            writer.println(transaction.toFileString());
            System.out.println("✅ Transaction saved: " + transaction.getTransactionId());
        } catch (IOException e) {
            showAlert("Error", "Failed to save transaction: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(RECEIPTS_FILE, true))) {
            writer.println(transaction.toReceiptString());
            writer.println();
        } catch (IOException e) {
            showAlert("Error", "Failed to save receipt: " + e.getMessage(), Alert.AlertType.ERROR);
        }

        updateDailySummary(transaction);
    }

    private void showBeautifulReceipt(Transaction transaction) {
        Stage receiptStage = new Stage();
        receiptStage.initModality(Modality.APPLICATION_MODAL);
        receiptStage.setTitle("🧾 OFFICIAL RECEIPT 🧾");
        receiptStage.setResizable(false);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #2C3A47, #1a2634);");
        root.setPadding(new Insets(20));

        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(10, 0, 20, 0));

        Label restaurantName = new Label("🍽️ NROU'S FLAVORS 🍽️");
        restaurantName.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-font-family: 'Georgia'; -fx-text-fill: #ECB44C;");

        Label receiptTitle = new Label("OFFICIAL RECEIPT");
        receiptTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: 600; -fx-font-family: 'Segoe UI'; -fx-text-fill: white;");

        headerBox.getChildren().addAll(restaurantName, receiptTitle);
        root.setTop(headerBox);

        TextArea receiptArea = new TextArea(transaction.toReceiptString());
        receiptArea.setEditable(false);
        receiptArea.setPrefRowCount(20);
        receiptArea.setPrefColumnCount(50);
        receiptArea.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 14px; " +
                "-fx-text-fill: #2C3A47; -fx-control-inner-background: #FDF5E6; " +
                "-fx-border-color: #ECB44C; -fx-border-width: 2; -fx-border-radius: 10; " +
                "-fx-background-radius: 10; -fx-padding: 15;");
        receiptArea.setWrapText(false);

        StackPane receiptContainer = new StackPane(receiptArea);
        receiptContainer.setPadding(new Insets(10));
        receiptContainer.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 15;");
        root.setCenter(receiptContainer);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 20, 0));

        Button okButton = new Button("✓ OK");
        okButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-size: 18px; " +
                "-fx-font-weight: bold; -fx-padding: 12 40; -fx-background-radius: 30; -fx-cursor: hand;");
        okButton.setPrefWidth(120);
        okButton.setPrefHeight(45);
        okButton.setOnAction(e -> receiptStage.close());

        Button printButton = new Button("🖨️ PRINT");
        printButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-size: 18px; " +
                "-fx-font-weight: bold; -fx-padding: 12 40; -fx-background-radius: 30; -fx-cursor: hand;");
        printButton.setPrefWidth(140);
        printButton.setPrefHeight(45);
        printButton.setOnAction(e -> {
            printReceipt(transaction);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Print");
            alert.setHeaderText(null);
            alert.setContentText("✅ Receipt saved to " + RECEIPTS_FILE);
            alert.showAndWait();
        });

        buttonBox.getChildren().addAll(okButton, printButton);
        root.setBottom(buttonBox);

        Scene scene = new Scene(root, 800, 750);
        receiptStage.setScene(scene);
        receiptStage.showAndWait();
    }

    private void printReceipt(Transaction transaction) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RECEIPTS_FILE, true))) {
            writer.println(transaction.toReceiptString());
            writer.println();
        } catch (IOException e) {
            showAlert("Print Error", "Could not print receipt: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void updateDailySummary(Transaction transaction) {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String summaryFile = "daily_summary.txt";

        try {
            List<String> lines = new ArrayList<>();
            boolean found = false;

            File file = new File(summaryFile);
            if (file.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.startsWith(today)) {
                            String[] parts = line.split("\\|");
                            int count = Integer.parseInt(parts[1]) + 1;
                            double total = Double.parseDouble(parts[2]) + transaction.total;
                            double cash = Double.parseDouble(parts[3]) + transaction.cashPaid;
                            lines.add(today + "|" + count + "|" + String.format("%.2f", total) + "|" + String.format("%.2f", cash));
                            found = true;
                        } else {
                            lines.add(line);
                        }
                    }
                }
            }

            if (!found) {
                lines.add(today + "|1|" + String.format("%.2f", transaction.total) + "|" + String.format("%.2f", transaction.cashPaid));
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter(summaryFile))) {
                for (String line : lines) {
                    writer.println(line);
                }
            }
            System.out.println("✅ Daily summary updated");
        } catch (IOException e) {
            System.err.println("Could not update daily summary: " + e.getMessage());
        }
    }

    @FXML
    private void handlePrintReceipt() {
        if (selectedItems.isEmpty()) {
            showAlert("No Order", "There is no order to print.", Alert.AlertType.WARNING);
            return;
        }

        double cash = 0;
        try {
            cash = Double.parseDouble(cashField.getText());
        } catch (NumberFormatException e) {
            showAlert("Invalid Cash", "Please enter a valid cash amount.", Alert.AlertType.ERROR);
            return;
        }

        double subtotal = selectedItems.stream()
                .mapToDouble(OrderItem::getPrice)
                .sum();
        double total = subtotal - discountAmount;
        double change = cash - total;

        Transaction tempTransaction = new Transaction(selectedItems, subtotal, discountAmount, total, cash, change);
        showBeautifulReceipt(tempTransaction);
    }

    @FXML
    private void handleViewTransactions() {
        loadTransactionHistory();

        if (transactionHistory.isEmpty()) {
            showAlert("No Transactions", "No transactions have been saved yet.", Alert.AlertType.INFORMATION);
            return;
        }

        ChoiceDialog<String> choiceDialog = new ChoiceDialog<>();
        choiceDialog.setTitle("Transaction History");
        choiceDialog.setHeaderText("Select a Transaction to View Receipt");
        choiceDialog.setContentText("Choose a transaction:");

        List<String> choices = new ArrayList<>();
        for (Transaction t : transactionHistory) {
            choices.add(String.format("%s - R%.2f (%s) - %s",
                    t.getTransactionId(),
                    t.getTotal(),
                    t.getPaymentStatus(),
                    t.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
        }

        java.util.Collections.reverse(choices);
        choiceDialog.getItems().addAll(choices);

        if (!choices.isEmpty()) {
            choiceDialog.setSelectedItem(choices.get(0));
        }

        Optional<String> result = choiceDialog.showAndWait();
        if (result.isPresent()) {
            String selected = result.get();
            String txnId = selected.substring(0, selected.indexOf(" -"));

            for (Transaction t : transactionHistory) {
                if (t.getTransactionId().equals(txnId)) {
                    showBeautifulReceipt(t);
                    break;
                }
            }
        }
    }

    @FXML
    private void handleViewDailySummary() {
        String summaryFile = "daily_summary.txt";

        try (BufferedReader reader = new BufferedReader(new FileReader(summaryFile))) {
            StringBuilder summary = new StringBuilder();
            summary.append("\n");
            summary.append("┌────────────────────────────────────────────┐\n");
            summary.append("│         DAILY SALES SUMMARY                 │\n");
            summary.append("├────────────────────────────────────────────┤\n");

            String line;
            boolean hasData = false;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    summary.append(String.format("│ Date: %-38s │\n", parts[0]));
                    summary.append(String.format("│ Transactions: %-32s │\n", parts[1]));
                    summary.append(String.format("│ Total Sales: R%-34s │\n", parts[2]));
                    summary.append(String.format("│ Total Cash: R%-35s │\n", parts[3]));
                    summary.append("├────────────────────────────────────────────┤\n");
                    hasData = true;
                }
            }

            if (!hasData) {
                summary.append("│         No sales data available              │\n");
            }
            summary.append("└────────────────────────────────────────────┘\n");

            Stage summaryStage = new Stage();
            summaryStage.initModality(Modality.APPLICATION_MODAL);
            summaryStage.setTitle("📊 DAILY SALES SUMMARY 📊");

            BorderPane root = new BorderPane();
            root.setStyle("-fx-background-color: linear-gradient(to bottom, #2C3A47, #1a2634);");
            root.setPadding(new Insets(20));

            VBox headerBox = new VBox(10);
            headerBox.setAlignment(Pos.CENTER);
            Label titleLabel = new Label("📊 DAILY SALES REPORT 📊");
            titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-font-family: 'Georgia'; -fx-text-fill: #ECB44C;");
            Label dateHeaderLabel = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
            dateHeaderLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #BDC3C7; -fx-font-family: 'Segoe UI';");
            headerBox.getChildren().addAll(titleLabel, dateHeaderLabel);
            root.setTop(headerBox);

            TextArea summaryArea = new TextArea(summary.toString());
            summaryArea.setEditable(false);
            summaryArea.setPrefRowCount(12);
            summaryArea.setPrefColumnCount(48);
            summaryArea.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 14px; " +
                    "-fx-text-fill: #2C3A47; -fx-control-inner-background: #FDF5E6; " +
                    "-fx-border-color: #ECB44C; -fx-border-width: 2; -fx-border-radius: 10; " +
                    "-fx-background-radius: 10; -fx-padding: 10;");
            summaryArea.setWrapText(false);

            StackPane centerPane = new StackPane(summaryArea);
            centerPane.setPadding(new Insets(20));
            centerPane.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 15;");
            root.setCenter(centerPane);

            Button closeButton = new Button("✓ CLOSE");
            closeButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-size: 16px; " +
                    "-fx-font-weight: bold; -fx-padding: 12 50; -fx-background-radius: 25; -fx-cursor: hand;");
            closeButton.setOnAction(e -> summaryStage.close());

            HBox buttonBox = new HBox(closeButton);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.setPadding(new Insets(10, 0, 20, 0));
            root.setBottom(buttonBox);

            Scene scene = new Scene(root, 700, 550);
            summaryStage.setScene(scene);
            summaryStage.showAndWait();

        } catch (FileNotFoundException e) {
            showNoDataDialog();
        } catch (IOException e) {
            showAlert("Error", "Could not read daily summary.", Alert.AlertType.ERROR);
        }
    }

    private void showNoDataDialog() {
        Stage noDataStage = new Stage();
        noDataStage.initModality(Modality.APPLICATION_MODAL);
        noDataStage.setTitle("📊 NO DATA 📊");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #2C3A47, #1a2634);");
        root.setPadding(new Insets(20));

        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);

        Label iconLabel = new Label("📭");
        iconLabel.setStyle("-fx-font-size: 80px;");
        Label messageLabel = new Label("No Transactions Yet");
        messageLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-font-family: 'Georgia'; -fx-text-fill: #ECB44C;");
        Label subMessageLabel = new Label("Sales data will appear here once you start processing orders");
        subMessageLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #BDC3C7; -fx-font-family: 'Segoe UI';");

        centerBox.getChildren().addAll(iconLabel, messageLabel, subMessageLabel);
        root.setCenter(centerBox);

        Button closeButton = new Button("✓ OK");
        closeButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-size: 16px; " +
                "-fx-font-weight: bold; -fx-padding: 12 50; -fx-background-radius: 25; -fx-cursor: hand;");
        closeButton.setOnAction(e -> noDataStage.close());

        HBox buttonBox = new HBox(closeButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20));
        root.setBottom(buttonBox);

        Scene scene = new Scene(root, 500, 400);
        noDataStage.setScene(scene);
        noDataStage.showAndWait();
    }

    @FXML
    private void handleExit() {
        boolean confirm = showConfirmation("Exit", "Are you sure you want to exit the application?");
        if (confirm) {
            handleViewDailySummary();
            System.exit(0);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public void setCurrentUser(User user) {
        if (mainContainer != null && mainContainer.getScene() != null && mainContainer.getScene().getWindow() != null) {
            Stage stage = (Stage) mainContainer.getScene().getWindow();
            stage.setTitle("NROU'S FLAVORS RESTAURANT - Welcome " + user.getUsername() + " (" + user.getRole() + ")");
        }
    }
}