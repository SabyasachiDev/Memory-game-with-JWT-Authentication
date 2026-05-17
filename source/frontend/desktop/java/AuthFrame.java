import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

public class AuthFrame extends JFrame {

    private final AuthApiClient authApiClient;
    private final JLabel statusLabel = new JLabel("Connect to your Spring Boot auth service to continue.");

    private final JTextField loginEmailField = new JTextField();
    private final JPasswordField loginPasswordField = new JPasswordField();
    private final JButton loginButton = new JButton("Log in");

    private final JTextField registerNameField = new JTextField();
    private final JTextField registerEmailField = new JTextField();
    private final JPasswordField registerPasswordField = new JPasswordField();
    private final JButton registerButton = new JButton("Register");

    public AuthFrame(AuthApiClient authApiClient) {
        super("Memory Game Login");
        this.authApiClient = authApiClient;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(new Color(241, 244, 250));
        buildUi();
        pack();
        setMinimumSize(new Dimension(480, 500));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildUi() {
        JPanel shell = new JPanel();
        shell.setOpaque(false);
        shell.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        shell.setLayout(new BoxLayout(shell, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Memory Game Authentication", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statusLabel.setForeground(new Color(75, 85, 99));
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);

        shell.add(titleLabel);
        shell.add(Box.createVerticalStrut(10));
        shell.add(statusLabel);
        shell.add(Box.createVerticalStrut(18));
        shell.add(buildFormsPanel());

        add(shell, BorderLayout.CENTER);
    }

    private JPanel buildFormsPanel() {
        JPanel formsPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        formsPanel.setOpaque(false);
        formsPanel.add(buildLoginPanel());
        formsPanel.add(buildRegisterPanel());
        return formsPanel;
    }

    private JPanel buildLoginPanel() {
        JPanel panel = baseFormPanel();
        panel.add(sectionTitle("Log in"));
        panel.add(formField("Email", loginEmailField));
        panel.add(formField("Password", loginPasswordField));
        loginButton.addActionListener(e -> handleLogin());
        panel.add(loginButton);
        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = baseFormPanel();
        panel.add(sectionTitle("Register"));
        panel.add(formField("Name", registerNameField));
        panel.add(formField("Email", registerEmailField));
        panel.add(formField("Password", registerPasswordField));
        registerButton.addActionListener(e -> handleRegister());
        panel.add(registerButton);
        return panel;
    }

    private JPanel baseFormPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 10));
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(213, 220, 229)),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        return label;
    }

    private JPanel formField(String labelText, javax.swing.JComponent input) {
        JPanel fieldPanel = new JPanel(new BorderLayout(0, 6));
        fieldPanel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        fieldPanel.add(label, BorderLayout.NORTH);

        input.setFont(new Font("SansSerif", Font.PLAIN, 14));
        fieldPanel.add(input, BorderLayout.CENTER);
        return fieldPanel;
    }

    private void handleLogin() {
        String email = loginEmailField.getText().trim();
        String password = new String(loginPasswordField.getPassword());

        if (email.isBlank() || password.isBlank()) {
            showError("Enter both email and password.");
            return;
        }

        setBusy(true, "Logging in...");
        new SwingWorker<AuthSession, Void>() {
            @Override
            protected AuthSession doInBackground() throws Exception {
                AuthSession session = authApiClient.login(email, password);
                authApiClient.verifyToken(session.token());
                return session;
            }

            @Override
            protected void done() {
                try {
                    AuthSession session = get();
                    launchGame(session);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Login interrupted.");
                    setBusy(false, "Try logging in again.");
                } catch (ExecutionException ex) {
                    showError(extractMessage(ex));
                    setBusy(false, "Unable to log in.");
                }
            }
        }.execute();
    }

    private void handleRegister() {
        String name = registerNameField.getText().trim();
        String email = registerEmailField.getText().trim();
        String password = new String(registerPasswordField.getPassword());

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            showError("Name, email, and password are all required.");
            return;
        }

        setBusy(true, "Creating account...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                authApiClient.register(name, email, password);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    registerNameField.setText("");
                    registerEmailField.setText("");
                    registerPasswordField.setText("");
                    loginEmailField.setText(email);
                    loginPasswordField.setText("");
                    setBusy(false, "Registration successful. Log in to play.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Registration interrupted.");
                    setBusy(false, "Try creating the account again.");
                } catch (ExecutionException ex) {
                    showError(extractMessage(ex));
                    setBusy(false, "Unable to register.");
                }
            }
        }.execute();
    }

    private void launchGame(AuthSession session) {
        setVisible(false);
        statusLabel.setText("Logged in as " + session.name() + ". Launching game...");
        new MatchCards(session, this::returnToLogin);
    }

    private void returnToLogin() {
        loginPasswordField.setText("");
        setBusy(false, "Logged out. Log in to play again.");
        setVisible(true);
        toFront();
    }

    private void setBusy(boolean busy, String message) {
        loginButton.setEnabled(!busy);
        registerButton.setEnabled(!busy);
        loginEmailField.setEnabled(!busy);
        loginPasswordField.setEnabled(!busy);
        registerNameField.setEnabled(!busy);
        registerEmailField.setEnabled(!busy);
        registerPasswordField.setEnabled(!busy);
        statusLabel.setText(message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Authentication Error", JOptionPane.ERROR_MESSAGE);
    }

    private String extractMessage(ExecutionException ex) {
        Throwable cause = ex.getCause();
        return cause == null || cause.getMessage() == null
            ? "Request failed."
            : cause.getMessage();
    }
}
