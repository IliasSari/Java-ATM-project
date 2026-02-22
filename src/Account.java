import java.util.HashMap;
import java.util.Map;

class Account {
    private int accountNumber;
    private String pin;
    private double balance;
    private String holderName;

    public Account(int accountNumber, String holderName, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = balance;
    }

    public boolean validatePin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    public double getBalance() {
        return balance;
    }

    // Κατάθεση (Credit)
    public void credit(double amount) {
        this.balance += amount;
    }

    // Ανάληψη (Debit)
    public boolean debit(double amount) {
        if (amount <= balance) {
            this.balance -= amount;
            return true;
        }
        return false;
    }

    public String getHolderName() {
        return holderName;
    }
}