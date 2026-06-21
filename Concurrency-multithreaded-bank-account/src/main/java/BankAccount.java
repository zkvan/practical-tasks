import java.math.BigDecimal;
import java.util.concurrent.locks.ReentrantLock;

public class BankAccount {
    private final Long id;
    private BigDecimal balance;
    private final ReentrantLock lock = new ReentrantLock();

    public BankAccount(Long id, BigDecimal initialBalance){
        this.balance = initialBalance;
        this.id = id;
    }

    public void deposit(BigDecimal amount){
        lock.lock();
        try {
            balance = balance.add(amount);
        } finally {
            lock.unlock();
        }
    }

    public void withdraw(BigDecimal amount){
        lock.lock();
        try{
            if (balance.compareTo(amount) < 0) {
                throw new InsufficientFundsException("Insufficient funds in account " + id +
                        ". Balance: " + balance + ", Attempted withdrawal: " + amount);
            }
            balance = balance.subtract(amount);
        } finally {
            lock.unlock();
        }
    }

    public BigDecimal getBalance(){
        lock.lock();
        try{
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public ReentrantLock getLock() {
        return lock;
    }


    public class InsufficientFundsException extends RuntimeException {
        public InsufficientFundsException(String message) {
            super(message);
        }
    }
}
