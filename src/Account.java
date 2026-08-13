import java.util.ArrayList;
import java.util.List;

public abstract class Account {

    private final String accountNumber;
    private final String holderName;
    private int pin;
    private double balance;
    private final List<Transaction> history = new ArrayList<>();

    public Account(String accountNumber, String holderName, int pin, double openingBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = openingBalance;
        history.add(new Transaction(Transaction.Type.ACCOUNT_CREATED, openingBalance, balance, "Account opened"));
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }
    public List<Transaction> getHistory() { return history; }

    public void verifyPin(int enteredPin) throws InvalidPinException {
        if (enteredPin != this.pin) {
            throw new InvalidPinException("Incorrect PIN for account " + accountNumber);
        }
    }

    public void changePin(int oldPin, int newPin) throws InvalidPinException {
        verifyPin(oldPin);
        this.pin = newPin;
    }

    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be positive.");
        }
        balance += amount;
        history.add(new Transaction(Transaction.Type.DEPOSIT, amount, balance, null));
    }

    // Subclasses define their own withdrawal rules (min balance, overdraft, etc.)
    public abstract void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException;

    protected void recordWithdrawal(double amount) {
        balance -= amount;
        history.add(new Transaction(Transaction.Type.WITHDRAWAL, amount, balance, null));
    }

    protected double getBalanceField() { return balance; }

    public abstract String getAccountType();

    public void printStatement() {
        System.out.println("\n----- Account Statement: " + accountNumber + " (" + getAccountType() + ") -----");
        System.out.println("Holder: " + holderName);
        System.out.printf("Current Balance: %.2f%n", balance);
        System.out.println("Transaction History:");
        for (Transaction t : history) {
            System.out.println("  " + t);
        }
        System.out.println("-------------------------------------------------\n");
    }
}