import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class PharmacyManagementSystem {

    private List<Medicine> medicines = new ArrayList<>();
    private List<Bill> bills = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();

    private static final String MEDICINES_FILE = "medicines_inventory.txt";
    private static final String BILLS_FILE = "sales_bills.txt";
    private static final String TRANSACTIONS_FILE = "transactions_log.txt";

    public static void main(String[] args) {
        PharmacyManagementSystem system = new PharmacyManagementSystem();
        system.run();
    }

    private void run() {
        Scanner scanner = new Scanner(System.in);
        loadData();

        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║  PHARMACY MANAGEMENT SYSTEM           ║");
        System.out.println("║  Automated Inventory & Billing        ║");
        System.out.println("╚═══════════════════════════════════════╝\n");

        boolean running = true;
        while (running) {
            displayMenu();
            System.out.print("Enter choice (1-8): ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addMedicine(scanner);
                    break;
                case 2:
                    sellMedicine(scanner);
                    break;
                case 3:
                    viewInventory();
                    break;
                case 4:
                    searchMedicine(scanner);
                    break;
                case 5:
                    checkLowStock();
                    break;
                case 6:
                    generateBill(scanner);
                    break;
                case 7:
                    generateReport();
                    break;
                case 8:
                    running = false;
                    saveData();
                    System.out.println("\n✓ System shutdown. Data saved!");
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
            }
        }
        scanner.close();
    }

    private void displayMenu() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("MAIN MENU");
        System.out.println("═".repeat(50));
        System.out.println("1. Add New Medicine");
        System.out.println("2. Sell Medicine");
        System.out.println("3. View Inventory");
        System.out.println("4. Search Medicine");
        System.out.println("5. Check Low Stock Items");
        System.out.println("6. Generate Bill");
        System.out.println("7. Generate Report");
        System.out.println("8. Exit");
        System.out.println("═".repeat(50));
    }

    private void addMedicine(Scanner scanner) {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("ADD NEW MEDICINE");
        System.out.println("═".repeat(50));

        System.out.print("Enter Medicine ID: ");
        String medicineID = scanner.nextLine();

        if (findMedicineByID(medicineID) != null) {
            System.out.println("❌ Medicine ID already exists!");
            return;
        }

        System.out.print("Enter Medicine Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Manufacturer: ");
        String manufacturer = scanner.nextLine();

        System.out.print("Enter Dosage (e.g., 500mg, 10ml): ");
        String dosage = scanner.nextLine();

        System.out.print("Enter Quantity in Stock: ");
        int quantity = scanner.nextInt();

        System.out.print("Enter Price per unit: ");
        double price = scanner.nextDouble();
        scanner.nextLine();

        System.out.print("Enter Expiry Date (yyyy-MM-dd): ");
        String expiryDateStr = scanner.nextLine();

        System.out.print("Enter Batch Number: ");
        String batchNumber = scanner.nextLine();

        // Validation
        if (quantity < 0 || price < 0) {
            System.out.println("❌ Quantity and price must be positive!");
            return;
        }

        Medicine medicine = new Medicine(medicineID, name, manufacturer, dosage, quantity, price, expiryDateStr, batchNumber);
        medicines.add(medicine);

        logTransaction("ADD_MEDICINE", medicineID + " - " + name + " (" + quantity + " units)");

        System.out.println("\n✓ Medicine added successfully!");
        System.out.println("├─ ID: " + medicineID);
        System.out.println("├─ Name: " + name);
        System.out.println("├─ Price: PKR " + price);
        System.out.println("├─ Quantity: " + quantity);
        System.out.println("└─ Expiry: " + expiryDateStr);
    }

    private void sellMedicine(Scanner scanner) {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("SELL MEDICINE");
        System.out.println("═".repeat(50));

        System.out.print("Enter Medicine ID: ");
        String medicineID = scanner.nextLine();

        Medicine medicine = findMedicineByID(medicineID);
        if (medicine == null) {
            System.out.println("❌ Medicine not found!");
            return;
        }

        System.out.print("Enter quantity to sell: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();

        // Validation
        if (quantity <= 0) {
            System.out.println("❌ Quantity must be positive!");
            return;
        }

        if (medicine.quantity < quantity) {
            System.out.println("❌ Insufficient stock!");
            System.out.println("Available: " + medicine.quantity + " units");
            return;
        }

        // Check expiry
        if (LocalDate.now().isAfter(medicine.expiryDate)) {
            System.out.println("❌ Medicine has expired!");
            return;
        }

        // Update inventory
        medicine.quantity -= quantity;
        double totalAmount = quantity * medicine.price;

        Bill bill = new Bill(
            "BILL_" + System.currentTimeMillis(),
            medicineID,
            medicine.name,
            quantity,
            medicine.price,
            totalAmount
        );
        bills.add(bill);

        logTransaction("SELL_MEDICINE", medicineID + " - " + medicine.name + " (" + quantity + " units, PKR " + totalAmount + ")");

        System.out.println("\n✓ Sale recorded successfully!");
        System.out.println("├─ Medicine: " + medicine.name);
        System.out.println("├─ Quantity: " + quantity);
        System.out.println("├─ Unit Price: PKR " + medicine.price);
        System.out.println("├─ Total Amount: PKR " + totalAmount);
        System.out.println("└─ Bill ID: " + bill.billID);
    }

    private void viewInventory() {
        System.out.println("\n" + "═".repeat(100));
        System.out.println("MEDICINE INVENTORY");
        System.out.println("═".repeat(100));

        if (medicines.isEmpty()) {
            System.out.println("📊 Inventory is empty!");
            return;
        }

        System.out.printf("%-10s | %-20s | %-15s | %-12s | %-10s | %-12s | %-15s\n", 
                "ID", "Name", "Manufacturer", "Dosage", "Qty", "Price", "Expiry Date");
        System.out.println("─".repeat(100));

        for (Medicine med : medicines) {
            System.out.printf("%-10s | %-20s | %-15s | %-12s | %-10d | %-12.2f | %-15s\n",
                    med.medicineID, med.name, med.manufacturer, med.dosage, med.quantity, med.price, med.expiryDate);
        }
        System.out.println("═".repeat(100));
    }

    private void searchMedicine(Scanner scanner) {
        System.out.print("\nEnter Medicine ID or Name to search: ");
        String searchTerm = scanner.nextLine().toLowerCase();

        List<Medicine> results = new ArrayList<>();
        for (Medicine med : medicines) {
            if (med.medicineID.toLowerCase().contains(searchTerm) || 
                med.name.toLowerCase().contains(searchTerm)) {
                results.add(med);
            }
        }

        if (results.isEmpty()) {
            System.out.println("❌ No medicines found!");
            return;
        }

        System.out.println("\n" + "═".repeat(80));
        System.out.println("SEARCH RESULTS (" + results.size() + " found)");
        System.out.println("═".repeat(80));

        for (Medicine med : results) {
            System.out.println("\n💊 " + med.name);
            System.out.println("├─ ID: " + med.medicineID);
            System.out.println("├─ Manufacturer: " + med.manufacturer);
            System.out.println("├─ Dosage: " + med.dosage);
            System.out.println("├─ In Stock: " + med.quantity + " units");
            System.out.println("├─ Price: PKR " + med.price);
            System.out.println("├─ Batch: " + med.batchNumber);
            System.out.println("└─ Expiry: " + med.expiryDate);
        }
        System.out.println("\n" + "═".repeat(80));
    }

    private void checkLowStock() {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("LOW STOCK ALERT");
        System.out.println("═".repeat(70));

        List<Medicine> lowStock = new ArrayList<>();
        for (Medicine med : medicines) {
            if (med.quantity < 10) {
                lowStock.add(med);
            }
        }

        if (lowStock.isEmpty()) {
            System.out.println("✓ All medicines have adequate stock!");
            return;
        }

        System.out.printf("%-10s | %-20s | %-10s | %-15s\n", "ID", "Name", "Stock", "Recommendation");
        System.out.println("─".repeat(70));

        for (Medicine med : lowStock) {
            String recommendation = med.quantity == 0 ? "⚠️ OUT OF STOCK" : "⚠️ REORDER SOON";
            System.out.printf("%-10s | %-20s | %-10d | %-15s\n", 
                    med.medicineID, med.name, med.quantity, recommendation);
        }
        System.out.println("═".repeat(70));
    }

    private void generateBill(Scanner scanner) {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("SALES BILLS");
        System.out.println("═".repeat(60));

        if (bills.isEmpty()) {
            System.out.println("📄 No bills generated yet!");
            return;
        }

        for (Bill bill : bills) {
            System.out.println("\n" + "─".repeat(60));
            System.out.println("Bill ID: " + bill.billID);
            System.out.println("Date: " + bill.saleDate);
            System.out.println("Medicine: " + bill.medicineName);
            System.out.println("Quantity: " + bill.quantity + " units");
            System.out.println("Unit Price: PKR " + bill.unitPrice);
            System.out.println("─".repeat(60));
            System.out.println("TOTAL: PKR " + bill.totalAmount);
        }
        System.out.println("═".repeat(60));
    }

    private void generateReport() {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("PHARMACY MANAGEMENT REPORT");
        System.out.println("═".repeat(70));
        System.out.println("Generated: " + LocalDateTime.now());

        System.out.println("\n📊 STATISTICS:");
        System.out.println("├─ Total Medicines in Stock: " + medicines.size());
        System.out.println("├─ Total Sales Transactions: " + bills.size());
        System.out.println("├─ Total System Transactions: " + transactions.size());

        // Revenue calculation
        double totalRevenue = bills.stream().mapToDouble(b -> b.totalAmount).sum();
        System.out.println("├─ Total Revenue: PKR " + String.format("%.2f", totalRevenue));

        // Inventory value
        double inventoryValue = medicines.stream().mapToDouble(m -> m.quantity * m.price).sum();
        System.out.println("└─ Total Inventory Value: PKR " + String.format("%.2f", inventoryValue));

        System.out.println("\n🏥 INVENTORY STATUS:");
        int outOfStock = (int) medicines.stream().filter(m -> m.quantity == 0).count();
        int lowStock = (int) medicines.stream().filter(m -> m.quantity > 0 && m.quantity < 10).count();
        int goodStock = (int) medicines.stream().filter(m -> m.quantity >= 10).count();

        System.out.println("├─ Out of Stock: " + outOfStock);
        System.out.println("├─ Low Stock: " + lowStock);
        System.out.println("└─ Good Stock: " + goodStock);

        System.out.println("\n" + "═".repeat(70));
    }

    private Medicine findMedicineByID(String medicineID) {
        for (Medicine med : medicines) {
            if (med.medicineID.equals(medicineID)) {
                return med;
            }
        }
        return null;
    }

    private void logTransaction(String type, String details) {
        Transaction transaction = new Transaction(type, details);
        transactions.add(transaction);
    }

    private void saveData() {
        saveMedicines();
        saveBills();
        saveTransactions();
    }

    private void loadData() {
        loadMedicines();
        loadBills();
        loadTransactions();
    }

    private void saveMedicines() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MEDICINES_FILE))) {
            for (Medicine m : medicines) {
                writer.println(m.medicineID + "|" + m.name + "|" + m.manufacturer + "|" + 
                        m.dosage + "|" + m.quantity + "|" + m.price + "|" + m.expiryDate + "|" + m.batchNumber);
            }
        } catch (IOException e) {
            System.out.println("Error saving medicines: " + e.getMessage());
        }
    }

    private void loadMedicines() {
        try (BufferedReader reader = new BufferedReader(new FileReader(MEDICINES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 8) {
                    Medicine m = new Medicine(parts[0], parts[1], parts[2], parts[3], 
                            Integer.parseInt(parts[4]), Double.parseDouble(parts[5]), parts[6], parts[7]);
                    medicines.add(m);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet
        } catch (IOException e) {
            System.out.println("Error loading medicines: " + e.getMessage());
        }
    }

    private void saveBills() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BILLS_FILE))) {
            for (Bill b : bills) {
                writer.println(b.billID + "|" + b.medicineID + "|" + b.medicineName + "|" + 
                        b.quantity + "|" + b.unitPrice + "|" + b.totalAmount + "|" + b.saleDate);
            }
        } catch (IOException e) {
            System.out.println("Error saving bills: " + e.getMessage());
        }
    }

    private void loadBills() {
        try (BufferedReader reader = new BufferedReader(new FileReader(BILLS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    Bill b = new Bill(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]), 
                            Double.parseDouble(parts[4]), Double.parseDouble(parts[5]));
                    bills.add(b);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet
        } catch (IOException e) {
            System.out.println("Error loading bills: " + e.getMessage());
        }
    }

    private void saveTransactions() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTIONS_FILE))) {
            for (Transaction t : transactions) {
                writer.println(t.timestamp + "|" + t.type + "|" + t.details);
            }
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    private void loadTransactions() {
        try (BufferedReader reader = new BufferedReader(new FileReader(TRANSACTIONS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    Transaction t = new Transaction(parts[1], parts[2]);
                    transactions.add(t);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet
        } catch (IOException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }

    // Inner Classes
    static class Medicine {
        String medicineID, name, manufacturer, dosage, batchNumber;
        int quantity;
        double price;
        LocalDate expiryDate;

        Medicine(String medicineID, String name, String manufacturer, String dosage, int quantity, 
                double price, String expiryDateStr, String batchNumber) {
            this.medicineID = medicineID;
            this.name = name;
            this.manufacturer = manufacturer;
            this.dosage = dosage;
            this.quantity = quantity;
            this.price = price;
            this.expiryDate = LocalDate.parse(expiryDateStr);
            this.batchNumber = batchNumber;
        }
    }

    static class Bill {
        String billID, medicineID, medicineName;
        int quantity;
        double unitPrice, totalAmount;
        LocalDate saleDate;

        Bill(String billID, String medicineID, String medicineName, int quantity, double unitPrice, double totalAmount) {
            this.billID = billID;
            this.medicineID = medicineID;
            this.medicineName = medicineName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.totalAmount = totalAmount;
            this.saleDate = LocalDate.now();
        }
    }

    static class Transaction {
        String type, details, timestamp;

        Transaction(String type, String details) {
            this.type = type;
            this.details = details;
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }
}
