public class CurrentAccount extends Account {

    private static final double OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(String accountNumber, String holderName, int pin, double openingBalance) {
        super(accountNumber, holderName, pin, openingBalance);
    }

    @Override
    public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be positive.");
        }
        if (getBalance() - amount < -OVERDRAFT_LIMIT) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Overdraft limit of " + OVERDRAFT_LIMIT + " exceeded.");
        }
        recordWithdrawal(amount);
    }

    @Override
    public String getAccountType() {
        return "Current";
    }
}