import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final Bank bank = new Bank();

    public static void main(String[] args) {
        System.out.println("=== Welcome to the Console Banking / ATM Simulation ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> createAccount();
                case 2 -> atmSession();
                case 0 -> running = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
        System.out.println("Thank you for using the ATM. Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n1. Create Account");
        System.out.println("2. Login to Account (ATM Session)");
        System.out.println("0. Exit");
    }

    private static void createAccount() {
        System.out.print("Enter holder name: ");
        String name = sc.nextLine().trim();
        int pin = readInt("Set a 4-digit PIN: ");
        double opening = readDouble("Enter opening balance: ");
        System.out.println("1. Savings  2. Current");
        int type = readInt("Choose account type: ");

        if (pin < 1000 || pin > 9999) {
            System.out.println("PIN must be 4 digits and cannot start with 0.");
            return;
        }
        double minimum = (type == 2) ? 0 : 500;
        if (opening < minimum) {
            System.out.println("Opening balance must be at least " + minimum);
            return;
        }

        try {
            var acc = (type == 2)
                    ? bank.createCurrentAccount(name, pin, opening)
                    : bank.createSavingsAccount(name, pin, opening);
            System.out.println("Account created successfully! Your account number is: " + acc.getAccountNumber());
        } catch (Exception e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
    }

    private static void atmSession() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine().trim();

        try {
            Account acc = bank.getAccount(accNo);
            int pin = readInt("Enter PIN: ");
            acc.verifyPin(pin);

            boolean loggedIn = true;
            while (loggedIn) {
                System.out.println("\n-- Account Menu (" + acc.getAccountNumber() + ") --");
                System.out.println("1. Balance Inquiry");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Transaction History");
                System.out.println("5. Change PIN");
                System.out.println("0. Logout");
                int choice = readInt("Choose an option: ");

                switch (choice) {
                    case 1 -> System.out.printf("Current Balance: %.2f%n", acc.getBalance());
                    case 2 -> {
                        double amt = readDouble("Enter deposit amount: ");
                        try {
                            acc.deposit(amt);
                            System.out.println("Deposit successful. New balance: " + acc.getBalance());
                        } catch (InvalidAmountException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                    case 3 -> {
                        double amt = readDouble("Enter withdrawal amount: ");
                        try {
                            acc.withdraw(amt);
                            System.out.println("Withdrawal successful. New balance: " + acc.getBalance());
                        } catch (InvalidAmountException | InsufficientBalanceException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                    case 4 -> acc.printStatement();
                    case 5 -> {
                        int oldPin = readInt("Enter current PIN: ");
                        int newPin = readInt("Enter new PIN: ");
                        if (newPin < 1000 || newPin > 9999) {
                            System.out.println("PIN must be 4 digits and cannot start with 0.");
                            break;
                        }
                        try {
                            acc.changePin(oldPin, newPin);
                            System.out.println("PIN changed successfully.");
                        } catch (InvalidPinException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                    case 0 -> loggedIn = false;
                    default -> System.out.println("Invalid option.");
                }
            }
        } catch (AccountNotFoundException | InvalidPinException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = sc.nextInt();
                sc.nextLine();
                return val;
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = sc.nextDouble();
                sc.nextLine();
                return val;
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
            }
        }
    }
}