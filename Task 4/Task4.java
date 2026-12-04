// Lab 11 - Task 4: Simulation of Bank Transaction System
// A bank account is shared by several client threads performing random
// deposits and withdrawals. The balance is kept in an AtomicInteger so
// every update is atomic and the final balance is always accurate.

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

class BankAccount {
    private final String accountNumber;
    private final AtomicInteger balance;

    BankAccount(String accountNumber, int openingBalance) {
        this.accountNumber = accountNumber;
        this.balance = new AtomicInteger(openingBalance);
    }

    // Atomic compound action: no other thread can interleave between
    // reading the balance and writing it back.
    public void deposit(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Invalid deposit amount");
        balance.addAndGet(amount);
    }

    public boolean withdraw(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Invalid withdrawal amount");
        // compareAndSet loops until the withdrawal succeeds or funds are insufficient
        while (true) {
            int current = balance.get();
            if (current < amount) {
                return false;                     // insufficient funds
            }
            if (balance.compareAndSet(current, current - amount)) {
                return true;
            }
        }
    }

    public int getBalance() {
        return balance.get();
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}

class Client extends Thread {
    private final BankAccount account;
    private final Random random = new Random();
    private final int operations;

    Client(String name, BankAccount account, int operations) {
        super(name);
        this.account = account;
        this.operations = operations;
    }

    @Override
    public void run() {
        for (int i = 0; i < operations; i++) {
            int amount = random.nextInt(500) + 10;   // 10 .. 509
            if (random.nextBoolean()) {
                account.deposit(amount);
                System.out.println(getName() + " deposited " + amount
                        + " -> balance " + account.getBalance());
            } else {
                boolean ok = account.withdraw(amount);
                System.out.println(getName() + " withdrew " + amount
                        + (ok ? " -> balance " + account.getBalance() : " (insufficient funds)"));
            }
        }
    }
}

public class Task4 {
    public static void main(String[] args) throws InterruptedException {
        BankAccount account = new BankAccount("PK00-1234", 10_000);

        Client c1 = new Client("Client-1", account, 50);
        Client c2 = new Client("Client-2", account, 50);
        Client c3 = new Client("Client-3", account, 50);

        c1.start();
        c2.start();
        c3.start();

        c1.join();
        c2.join();
        c3.join();

        System.out.println("Account " + account.getAccountNumber());
        System.out.println("Final balance: " + account.getBalance());
    }
}
