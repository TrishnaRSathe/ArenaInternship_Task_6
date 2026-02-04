package LibraryManagementSystem.management;





import java.util.*;

class Product implements Comparable<Product> {
    String sku, name, category;
    double price;
    int quantity;

    Product(String sku, String name, String category, double price, int quantity) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    double getValue() {
        return price * quantity;
    }

    @Override
    public int compareTo(Product p) {
        return this.sku.compareTo(p.sku);
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof Product) && sku.equals(((Product) o).sku);
    }

    @Override
    public int hashCode() {
        return sku.hashCode();
    }
}

// Comparators
class PriceComparator implements Comparator<Product> {
    public int compare(Product a, Product b) {
        return Double.compare(a.price, b.price);
    }
}

class ValueComparator implements Comparator<Product> {
    public int compare(Product a, Product b) {
        return Double.compare(b.getValue(), a.getValue());
    }
}

public class InventoryManagementSystem {

    static HashSet<Product> products = new HashSet<>();
    static LinkedList<String> transactions = new LinkedList<>();
    static Queue<Product> lowStockQueue = new LinkedList<>();
    static Stack<Product> undoStack = new Stack<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;

        do {
            System.out.println("\n=== INVENTORY MANAGEMENT SYSTEM ===");
            System.out.println("1. Add Product");
            System.out.println("2. Update Quantity");
            System.out.println("3. View Products (Sorted)");
            System.out.println("4. Search Products");
            System.out.println("5. Low Stock Alerts");
            System.out.println("6. Transaction History");
            System.out.println("7. Inventory Statistics");
            System.out.println("8. Undo Last Update");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1 -> addProduct();
                case 2 -> updateQuantity();
                case 3 -> viewSorted();
                case 4 -> searchProduct();
                case 5 -> showLowStock();
                case 6 -> showTransactions();
                case 7 -> showStatistics();
                case 8 -> undoLast();
                case 9 -> System.out.println("Exiting system...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 9);
    }

    static void addProduct() {
        System.out.println("\n=== ADD NEW PRODUCT ===");
        System.out.print("Enter SKU: ");
        String sku = sc.next();
        System.out.print("Enter Name: ");
        sc.nextLine();
        String name = sc.nextLine();
        System.out.print("Enter Category: ");
        String category = sc.nextLine();
        System.out.print("Enter Price: ");
        double price = sc.nextDouble();
        System.out.print("Enter Quantity: ");
        int qty = sc.nextInt();

        Product p = new Product(sku, name, category, price, qty);

        if (products.add(p)) {
            transactions.addFirst("ADD: " + sku + " (Qty: " + qty + ") at " + new Date());
            if (qty < 10) {
                lowStockQueue.add(p);
                System.out.println(" Low stock alert for " + sku + "!");
            }
            System.out.println(" Product added successfully!");
        } else {
            System.out.println(" Product already exists!");
        }
    }

    static void updateQuantity() {
        System.out.print("Enter SKU to update: ");
        String sku = sc.next();
        System.out.print("Enter new quantity: ");
        int newQty = sc.nextInt();

        for (Product p : products) {
            if (p.sku.equals(sku)) {
                undoStack.push(new Product(p.sku, p.name, p.category, p.price, p.quantity));
                transactions.addFirst("UPDATE: " + sku + " - Quantity changed from " +
                        p.quantity + " to " + newQty + " at " + new Date());
                p.quantity = newQty;
                System.out.println("Quantity updated successfully!");
                return;
            }
        }
        System.out.println("Product not found!");
    }

    static void undoLast() {
        if (undoStack.isEmpty()) {
            System.out.println("No update to undo!");
            return;
        }
        Product prev = undoStack.pop();
        for (Product p : products) {
            if (p.sku.equals(prev.sku)) {
                p.quantity = prev.quantity;
                System.out.println(" Last update undone!");
                System.out.println("Quantity for " + p.sku + " reverted to " + p.quantity);
                return;
            }
        }
    }

    static void viewSorted() {
        System.out.print("Sort by (sku/price/value/name): ");
        String type = sc.next();

        List<Product> list = new ArrayList<>(products);

        switch (type) {
            case "sku" -> Collections.sort(list);
            case "price" -> Collections.sort(list, new PriceComparator());
            case "value" -> Collections.sort(list, new ValueComparator());
            case "name" -> list.sort(Comparator.comparing(p -> p.name));
            default -> {
                System.out.println("Invalid sort!");
                return;
            }
        }

        System.out.println("\n PRODUCTS SORTED BY " + type.toUpperCase() + "  ");
        System.out.printf("%-10s %-20s %-15s %-10s %-8s %-12s\n",
                "SKU", "Name", "Category", "Price", "Qty", "Value");
        System.out.println("-".repeat(85));

        for (Product p : list) {
            System.out.printf("%-10s %-20s %-15s ₹%-9.2f %-8d ₹%-11.2f\n",
                    p.sku, p.name, p.category, p.price, p.quantity, p.getValue());
        }
    }

    static void searchProduct() {
        System.out.print("Enter SKU to search: ");
        String sku = sc.next();
        for (Product p : products) {
            if (p.sku.equals(sku)) {
                System.out.println(p.sku + " " + p.name + " " + p.category +
                        " ₹" + p.price + " Qty:" + p.quantity);
                return;
            }
        }
        System.out.println("Product not found!");
    }

    static void showLowStock() {
        System.out.println("\nLOW STOCK ALERTS ");
        if (lowStockQueue.isEmpty()) {
            System.out.println("No low stock items!");
            return;
        }
        int i = 1;
        for (Product p : lowStockQueue) {
            System.out.println(i++ + ". " + p.sku + " - " + p.name +
                    " (Current Stock: " + p.quantity + ")");
        }
    }

    static void showTransactions() {
        System.out.print("Enter number of transactions to view: ");
        int n = sc.nextInt();
        System.out.println("\n LAST " + n + " TRANSACTIONS ");
        int count = 0;
        for (String t : transactions) {
            if (count++ == n) break;
            System.out.println(t);
        }
    }

    static void showStatistics() {
        double totalValue = 0;
        Map<String, Double> categoryValue = new HashMap<>();

        for (Product p : products) {
            totalValue += p.getValue();
            categoryValue.put(p.category,
                    categoryValue.getOrDefault(p.category, 0.0) + p.getValue());
        }

        System.out.println("\nINVENTORY STATISTICS ");
        System.out.println("Total Products: " + products.size());
        System.out.println("Total Inventory Value: ₹" + totalValue);

        System.out.println("\nCategory-wise Breakdown:");
        for (String c : categoryValue.keySet()) {
            double val = categoryValue.get(c);
            System.out.printf("• %s: Value ₹%.2f (%.1f%%)\n",
                    c, val, (val / totalValue) * 100);
        }
    }
}

