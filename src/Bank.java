import java.util.HashMap;
import java.util.Map;

public class Bank {

    private final Map<String, Account> accounts = new HashMap<>();
    private int nextAccountNumber = 1001;

    public Account createSavingsAccount(String holderName, int pin, double openingBalance) {
        String accNo = "SAV" + (nextAccountNumber++);
        Account acc = new SavingsAccount(accNo, holderName, pin, openingBalance);
        accounts.put(accNo, acc);
        return acc;
    }

    public Account createCurrentAccount(String holderName, int pin, double openingBalance) {
        String accNo = "CUR" + (nextAccountNumber++);
        Account acc = new CurrentAccount(accNo, holderName, pin, openingBalance);
        accounts.put(accNo, acc);
        return acc;
    }

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        Account acc = accounts.get(accountNumber);
        if (acc == null) {
            throw new AccountNotFoundException("No account found with number: " + accountNumber);
        }
        return acc;
    }

    public boolean hasAccounts() {
        return !accounts.isEmpty();
    }
}