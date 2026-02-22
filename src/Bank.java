import java.util.HashMap;
import java.util.Map;

class Bank {
    // Χρησιμοποιεί το PIN ως κλειδί για την εύρεση λογαριασμού
    private Map<String, Account> accounts = new HashMap<>();

    public Bank() {
        // Προσθήκη δοκιμαστικών δεδομένων (Mock Data)
        accounts.put("1234", new Account(101, "Γιάννης Παπαδόπουλος", "1234", 1000.0));
        accounts.put("0000", new Account(102, "Μαρία Δημητρίου", "0000", 500.0));
    }

    // Επιστρέφει τον λογαριασμό με βάση το PIN
    public Account getAccount(String pin) {
        return accounts.get(pin);
    }
}