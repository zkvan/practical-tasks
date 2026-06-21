import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

public class ConcurrentBank {
    private final List<BankAccount> accounts = new ArrayList<>();
    private final AtomicLong nextAccountNumber = new AtomicLong(1);

    public BankAccount createAccount(BigDecimal initialBalance) {
        Long accountNumber = nextAccountNumber.getAndIncrement();

        BankAccount account = new BankAccount(accountNumber, initialBalance);

        synchronized (accounts) {
            accounts.add(account);
        }
        return account;
    }

    public void transfer(BankAccount fromAccount, BankAccount toAccount, BigDecimal amount) {
        if (fromAccount == null || toAccount == null) {
            throw new IllegalArgumentException("Accounts cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        ReentrantLock fromAccountLock = fromAccount.getLock();;
        ReentrantLock toAccountLock = toAccount.getLock();;

        fromAccountLock.lock();
        try {
            toAccountLock.lock();
            try {
                fromAccount.withdraw(amount);
                toAccount.deposit(amount);
            } finally {
                toAccountLock.unlock();
            }
        } finally {
            fromAccountLock.unlock();
        }
    }

    public BigDecimal getTotalBalance() {
        BigDecimal total = BigDecimal.ZERO;
        synchronized (accounts) {
            for (BankAccount account : accounts) {
                total = total.add(account.getBalance());
            }
        }
        return total;
    }
}
