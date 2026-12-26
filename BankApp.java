package momo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Random;
import java.util.prefs.Preferences;

public class BankApp {
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private double balance;
    private String username;
    private String password;
    private LocalDate dateOfBirth;

    // Constructor to initialize the account with a balance of GHs 3000
    public BankApp(String username, String password, LocalDate dateOfBirth) {
        this.balance = 3000;
        this.username = username;
        this.password = password;
        this.dateOfBirth = dateOfBirth;
    }

    // Method to handle deposit operation
    public void deposit(double amount) {
        balance += amount;
    }

    // Method to handle withdrawal operation
    public void withdraw(double amount) {
        if (amount <= balance) {
            balance -= amount;
            showInfo("Withdrawal successful!");
        } else {
            showError("Insufficient balance.");
        }
    }

    // Method to check account balance
    public double getBalance() {
        return balance;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String titleIcon = "BankAppTitleIcon.png"; 
            ImageIcon bankAppIcon = new ImageIcon(titleIcon);

            String adminUsernameInput = JOptionPane.showInputDialog(null, "Enter admin username:");
            String adminPasswordInput = JOptionPane.showInputDialog(null, "Enter admin password:");

            if (!adminUsernameInput.equals(ADMIN_USERNAME) || !adminPasswordInput.equals(ADMIN_PASSWORD)) {
                showError("Invalid admin credentials. Exiting...");
                return;
            }

            BankApp bankApp = performRegistration();
            if (bankApp != null) {
                showInfo("Registration successful!\n" +
                        "Your account has been credited with GHs 3000.00.\n" +
                        "You can now log in.");

                showLoginScreen(bankApp, bankAppIcon);
            }
        });
    }

    public static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(String message) {
        JOptionPane.showMessageDialog(null, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    public static BankApp performRegistration() {
        String newUsername = JOptionPane.showInputDialog(null, "Enter a new username:");
        String newPassword = JOptionPane.showInputDialog(null, "Enter a new password:");

        LocalDate newDateOfBirth = askDateOfBirth();
        if (newDateOfBirth == null) {
            return null; // cancelled
        }

        return new BankApp(newUsername, newPassword, newDateOfBirth);
    }

    // Asks until the date is valid. Returns null if the user cancels
    private static LocalDate askDateOfBirth() {
        while (true) {
            String text = JOptionPane.showInputDialog(null, "Enter your date of birth (YYYY-MM-DD):");
            if (text == null) {
                return null;
            }
            LocalDate dateOfBirth = parseDateOfBirth(text, LocalDate.now());
            if (dateOfBirth != null) {
                return dateOfBirth;
            }
            showError("Enter a real date of birth, for example 2001-05-24.");
        }
    }

    // Returns null unless the text is a real past date from 1900 on
    static LocalDate parseDateOfBirth(String text, LocalDate today) {
        try {
            LocalDate date = LocalDate.parse(text.trim());
            return date.getYear() < 1900 || date.isAfter(today) ? null : date;
        } catch (DateTimeException e) {
            return null;
        }
    }

    // 29 February birthdays are celebrated on 28 February in other years:
    // withYear() moves the date there by itself
    static boolean isBirthday(LocalDate dateOfBirth, LocalDate today) {
        return dateOfBirth.withYear(today.getYear()).equals(today);
    }

    // Shows the wish the first time the user opens the app on their birthday
    private static void celebrateBirthday(BankApp bankApp, JFrame owner) {
        LocalDate today = LocalDate.now();
        if (!isBirthday(bankApp.dateOfBirth, today)) {
            return;
        }
        // Accounts live in memory only, so the year shown is remembered on this computer.
        // The name is hashed because preference keys have a length limit
        Preferences prefs = Preferences.userRoot().node("bankapp/birthday");
        String key = Integer.toHexString(bankApp.username.hashCode());
        if (prefs.getInt(key, 0) == today.getYear()) {
            return;
        }
        prefs.putInt(key, today.getYear());
        showBirthdayWish(bankApp.username, owner);
    }

    static void showBirthdayWish(String name, JFrame owner) {
        JDialog dialog = new JDialog(owner, "Happy birthday!", true);
        Confetti confetti = new Confetti();
        confetti.setLayout(new BoxLayout(confetti, BoxLayout.Y_AXIS));
        confetti.setBorder(BorderFactory.createEmptyBorder(80, 40, 80, 40));
        confetti.setBackground(Color.WHITE);

        JLabel title = new JLabel("Happy birthday, " + name + "!");
        title.putClientProperty("html.disable", Boolean.TRUE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        JLabel text = new JLabel("We are so glad you are here. Have a wonderful day.");
        JButton button = new JButton("Thank you");
        button.addActionListener(e -> dialog.dispose());

        for (JComponent part : new JComponent[] { title, text, button }) {
            part.setAlignmentX(Component.CENTER_ALIGNMENT);
            confetti.add(part);
            confetti.add(Box.createVerticalStrut(16));
        }

        dialog.setContentPane(confetti);
        dialog.getRootPane().setDefaultButton(button);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);

        Timer timer = new Timer(30, e -> confetti.fall());
        timer.start();
        dialog.setVisible(true); // waits here until the dialog is closed
        timer.stop();
    }

    // A panel with coloured paper falling behind its contents
    private static class Confetti extends JPanel {
        private static final Color[] COLOURS = {
            new Color(0xFFB703), new Color(0xFB5607), new Color(0xFF006E),
            new Color(0x8338EC), new Color(0x3A86FF), new Color(0x38B000)
        };
        private final double[][] bits = new double[120][]; // x and y from 0 to 1, then speed

        Confetti() {
            Random random = new Random();
            for (int i = 0; i < bits.length; i++) {
                bits[i] = new double[] { random.nextDouble(), random.nextDouble(), 0.004 + random.nextDouble() * 0.01 };
            }
        }

        void fall() {
            for (double[] bit : bits) {
                bit[1] = (bit[1] + bit[2]) % 1;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            for (int i = 0; i < bits.length; i++) {
                g.setColor(COLOURS[i % COLOURS.length]);
                g.fillRect((int) (bits[i][0] * getWidth()), (int) (bits[i][1] * getHeight()), 7, 11);
            }
        }
    }

    public static void showLoginScreen(BankApp bankApp, ImageIcon titleIcon) {
        JFrame loginFrame = new JFrame("Login");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(300, 200);
        loginFrame.setLayout(new GridLayout(4, 2, 10, 10));
        loginFrame.getContentPane().setBackground(new Color(255, 240, 200)); // Light yellow background color

        loginFrame.setIconImage(titleIcon.getImage());

        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField();

        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField();

        JButton loginButton = createStyledButton("LoginButton.png", "Login");
        JButton exitButton = createStyledButton("ExitButton.png", "Exit");

        loginButton.addActionListener(e -> {
            String enteredUsername = usernameField.getText();
            char[] enteredPasswordChars = passwordField.getPassword();
            String enteredPassword = new String(enteredPasswordChars);

            if (enteredUsername.equals(bankApp.username) && enteredPassword.equals(bankApp.password)) {
                showMainTransactionScreen(bankApp, titleIcon);
                loginFrame.dispose(); // Close the login frame
            } else {
                showError("Invalid username or password.");
            }
        });

        exitButton.addActionListener(e -> System.exit(0));

        loginFrame.add(new JLabel()); // Empty cell for layout
        loginFrame.add(new JLabel()); // Empty cell for layout
        loginFrame.add(usernameLabel);
        loginFrame.add(usernameField);
        loginFrame.add(passwordLabel);
        loginFrame.add(passwordField);
        loginFrame.add(loginButton);
        loginFrame.add(exitButton);

        loginFrame.setVisible(true);
    }

    public static void showMainTransactionScreen(BankApp bankApp, ImageIcon titleIcon) {
        JFrame mainFrame = new JFrame("BankApp");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(300, 200);
        mainFrame.setLayout(new GridLayout(2, 2, 10, 10));
        mainFrame.getContentPane().setBackground(new Color(225, 237, 255)); // Light blue background color

        mainFrame.setIconImage(titleIcon.getImage());

        JButton depositButton = createStyledButton("DepositButton.png", "Deposit");
        JButton withdrawButton = createStyledButton("WithdrawButton.png", "Withdraw");
        JButton balanceButton = createStyledButton("BalanceButton.png", "Check Balance");
        JButton exitButton = createStyledButton("ExitButton.png", "Exit");

        depositButton.addActionListener(e -> handleDeposit(bankApp));
        withdrawButton.addActionListener(e -> handleWithdraw(bankApp));
        balanceButton.addActionListener(e -> handleCheckBalance(bankApp));
        exitButton.addActionListener(e -> System.exit(0));

        mainFrame.add(depositButton);
        mainFrame.add(withdrawButton);
        mainFrame.add(balanceButton);
        mainFrame.add(exitButton);

        mainFrame.setVisible(true);
        celebrateBirthday(bankApp, mainFrame);
    }

    private static JButton createStyledButton(String iconPath, String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(120, 60));
        button.setBackground(new Color(85, 160, 255)); // Blue background color
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        // Set button icon
        ImageIcon buttonIcon = new ImageIcon(iconPath);
        Image scaledImage = buttonIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
        button.setIcon(new ImageIcon(scaledImage));

        return button;
    }

    private static void handleDeposit(BankApp bankApp) {
        String amountStr = JOptionPane.showInputDialog(null, "Enter the deposit amount:");
        try {
            double amount = Double.parseDouble(amountStr);
            bankApp.deposit(amount);
            showInfo("Deposit successful!");
        } catch (NumberFormatException e) {
            showError("Invalid amount.");
        }
    }

    private static void handleWithdraw(BankApp bankApp) {
        String amountStr = JOptionPane.showInputDialog(null, "Enter the withdrawal amount:");
        try {
            double amount = Double.parseDouble(amountStr);
            bankApp.withdraw(amount);
            
        } catch (NumberFormatException e) {
            showError("Invalid amount.");
        }
    }

    private static void handleCheckBalance(BankApp bankApp) {
        showInfo("Your current balance: GHs " + bankApp.getBalance());
    }
}
