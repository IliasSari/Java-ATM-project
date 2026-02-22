import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// Οι κλάσεις Account και Bank πρέπει να είναι προσβάσιμες (ή να βρίσκονται στο ίδιο αρχείο/πακέτο)

public class atm_gui extends JFrame implements ActionListener {
    
    // Στοιχεία GUI
    private JTextArea screen;
    private JPanel keypadPanel;
    private JPanel sideButtonsPanel;
    private JButton[] numButtons = new JButton[10];
    private JButton enterBtn, clearBtn, cancelBtn; // cancelBtn δεν χρησιμοποιείται στον κώδικα, αλλά υπάρχει σαν placeholder
    private JButton withdrawBtn, depositBtn, balanceBtn, exitBtn;
    
    // Λογική Συστήματος
    private Bank bank;
    private Account currentAccount;
    private String currentInput = "";
    
    // Κατάσταση του ATM (State Machine)
    private enum State { LOGIN, MENU, WITHDRAW, DEPOSIT }
    private State currentState = State.LOGIN;

    public atm_gui() {
        bank = new Bank(); // Αρχικοποίηση Τράπεζας

        // Ρυθμίσεις Παραθύρου
        setTitle("ATM System - Java GUI");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // 1. Οθόνη (Screen)
        screen = new JTextArea(8, 40);
        screen.setEditable(false);
        screen.setFont(new Font("Monospaced", Font.BOLD, 16));
        screen.setBackground(new Color(0, 100, 0)); // Σκούρο πράσινο (στυλ παλιού ATM)
        screen.setForeground(Color.WHITE);
        screen.setText("ΚΑΛΩΣ ΗΡΘΑΤΕ\nΠαρακαλώ εισάγετε το PIN σας:");
        add(new JScrollPane(screen), BorderLayout.NORTH);

        // 2. Κεντρικό Πληκτρολόγιο (Keypad)
        keypadPanel = new JPanel();
        keypadPanel.setLayout(new GridLayout(4, 3, 5, 5));
        for (int i = 1; i <= 9; i++) {
            numButtons[i] = createButton(String.valueOf(i));
            keypadPanel.add(numButtons[i]);
        }
        clearBtn = createButton("Clear");
        clearBtn.setBackground(Color.YELLOW);
        keypadPanel.add(clearBtn);
        
        numButtons[0] = createButton("0");
        keypadPanel.add(numButtons[0]);
        
        enterBtn = createButton("Enter");
        enterBtn.setBackground(Color.GREEN);
        keypadPanel.add(enterBtn);

        add(keypadPanel, BorderLayout.CENTER);

        // 3. Πλαϊνά Κουμπιά Λειτουργιών (Side Buttons)
        sideButtonsPanel = new JPanel();
        sideButtonsPanel.setLayout(new GridLayout(4, 1, 5, 5));
        
        withdrawBtn = createActionButton("Ανάληψη");
        depositBtn = createActionButton("Κατάθεση");
        balanceBtn = createActionButton("Υπόλοιπο");
        exitBtn = createActionButton("Έξοδος");
        
        sideButtonsPanel.add(withdrawBtn);
        sideButtonsPanel.add(depositBtn);
        sideButtonsPanel.add(balanceBtn);
        sideButtonsPanel.add(exitBtn);
        
        add(sideButtonsPanel, BorderLayout.EAST);
    }

    // Βοηθητική μέθοδος για δημιουργία κουμπιών
    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.addActionListener(this);
        return btn;
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setEnabled(false); // Αρχικά ανενεργά μέχρι να γίνει login
        btn.addActionListener(this);
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        // Διαχείριση Αριθμών
        if (command.matches("\\d")) {
            currentInput += command;
            if (currentState == State.LOGIN) {
                // Απόκρυψη PIN με αστερίσκους
                screen.setText("Εισαγωγή PIN: " + "*".repeat(currentInput.length()));
            } else {
                screen.setText("Ποσό: " + currentInput + "€");
            }
        }
        // Διαχείριση Clear
        else if (command.equals("Clear")) {
            currentInput = "";
            updateScreen("Εκκαθάριση...");
        }
        // Διαχείριση Enter
        else if (command.equals("Enter")) {
            handleEnter();
        }
        // Διαχείριση Λειτουργιών
        else if (command.equals("Έξοδος")) {
            logout();
        } else if (currentAccount != null) {
            handleMenuActions(command);
        }
    }

    private void handleEnter() {
        if (currentState == State.LOGIN) {
            login();
        } else if (currentState == State.WITHDRAW) {
            performWithdraw();
        } else if (currentState == State.DEPOSIT) {
            performDeposit();
        }
    }

    private void login() {
        currentAccount = bank.getAccount(currentInput);
        if (currentAccount != null) { // <-- Αυτός ο έλεγχος είναι ΚΡΙΣΙΜΟΣ
            currentState = State.MENU;
            currentInput = "";
            toggleMenuButtons(true);
            // Εδώ καλείται η getHolderName()
            updateScreen("Καλώς ήρθατε, " + currentAccount.getHolderName() + "\nΕπιλέξτε μια συναλλαγή."); 
        } else {
            
        }
    }

    private void logout() {
        currentAccount = null;
        currentState = State.LOGIN;
        currentInput = "";
        toggleMenuButtons(false);
        updateScreen("ΚΑΛΩΣ ΗΡΘΑΤΕ\nΠαρακαλώ εισάγετε το PIN σας:");
    }

    private void handleMenuActions(String command) {
        currentInput = ""; // Reset input for amount
        switch (command) {
            case "Υπόλοιπο":
                updateScreen("Το υπόλοιπό σας είναι:\n" + currentAccount.getBalance() + "€");
                currentState = State.MENU;
                break;
            case "Ανάληψη":
                currentState = State.WITHDRAW;
                updateScreen("Πληκτρολογήστε το ποσό ΑΝΑΛΗΨΗΣ\nκαι πατήστε Enter.");
                break;
            case "Κατάθεση":
                currentState = State.DEPOSIT;
                updateScreen("Πληκτρολογήστε το ποσό ΚΑΤΑΘΕΣΗΣ\nκαι πατήστε Enter.");
                break;
        }
    }

    private void performWithdraw() {
        try {
            double amount = Double.parseDouble(currentInput);
            if (currentAccount.debit(amount)) {
                updateScreen("Επιτυχής Ανάληψη: " + amount + "€\nΝέο Υπόλοιπο: " + currentAccount.getBalance() + "€");
            } else {
                updateScreen("Ανεπαρκές Υπόλοιπο.\nΠροσπαθήστε ξανά.");
            }
        } catch (NumberFormatException e) {
            updateScreen("Μη έγκυρο ποσό.");
        }
        currentState = State.MENU;
        currentInput = "";
    }

    private void performDeposit() {
        try {
            double amount = Double.parseDouble(currentInput);
            currentAccount.credit(amount);
            updateScreen("Επιτυχής Κατάθεση: " + amount + "€\nΝέο Υπόλοιπο: " + currentAccount.getBalance() + "€");
        } catch (NumberFormatException e) {
            updateScreen("Μη έγκυρο ποσό.");
        }
        currentState = State.MENU;
        currentInput = "";
    }

    private void updateScreen(String msg) {
        screen.setText(msg);
    }

    private void toggleMenuButtons(boolean enabled) {
        withdrawBtn.setEnabled(enabled);
        depositBtn.setEnabled(enabled);
        balanceBtn.setEnabled(enabled);
        exitBtn.setEnabled(enabled);
    }

    public static void main(String[] args) {
        // Εκκίνηση του GUI στο Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new atm_gui().setVisible(true);
        });
    }
}