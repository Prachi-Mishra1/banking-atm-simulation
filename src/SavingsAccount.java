public class SavingsAccount extends Account {

    private static final double MIN_BALANCE = 500.0;

    public SavingsAccount(String accountNumber, String holderName, int pin, double openingBalance) {
        super(accountNumber, holderName, pin, openingBalance);
    }

    @Override
    public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be positive.");
        }
        if (getBalance() - amount < MIN_BALANCE) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Savings accounts must maintain a minimum balance of " + MIN_BALANCE);
        }
        recordWithdrawal(amount);
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}