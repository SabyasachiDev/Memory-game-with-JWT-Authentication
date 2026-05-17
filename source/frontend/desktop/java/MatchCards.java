import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.WindowConstants;

public class MatchCards extends JFrame {

    private static final String IMAGE_DIR = "source/frontend/desktop/resources/images";
    private static final String BACK_IMAGE = "back.jpg";
    private static final int ROWS = 4;
    private static final int COLS = 5;
    private static final int CARD_WIDTH = 120;
    private static final int CARD_HEIGHT = 120;

    private final List<CardButton> cards = new ArrayList<>();
    private final Map<String, ImageIcon> iconCache = new HashMap<>();
    private final JLabel statusLabel = new JLabel("Find all matching pairs.", SwingConstants.CENTER);
    private final JLabel movesLabel = new JLabel("Moves: 0");
    private final JLabel userLabel;
    private final JButton restartButton = new JButton("Restart");
    private final JButton logoutButton = new JButton("Log out");
    private final Runnable onLogout;

    private ImageIcon backIcon;
    private CardButton firstSelection;
    private CardButton secondSelection;
    private boolean resolvingTurn;
    private int moves;
    private int matches;

    public MatchCards(AuthSession session, Runnable onLogout) {
        super("Memory Match Game");
        this.onLogout = onLogout;
        this.userLabel = new JLabel("Signed in as " + session.name() + " (" + session.email() + ")");

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(new Color(246, 243, 235));

        loadIcons();
        buildUi();
        resetGame();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (MatchCards.this.onLogout != null) {
                    MatchCards.this.onLogout.run();
                }
            }
        });

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void buildUi() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        statusLabel.setForeground(new Color(52, 54, 66));
        topPanel.add(statusLabel, BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(12, 0));
        controls.setOpaque(false);

        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        userLabel.setForeground(new Color(90, 94, 107));
        controls.add(userLabel, BorderLayout.WEST);

        movesLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        movesLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        restartButton.addActionListener(e -> resetGame());
        logoutButton.addActionListener(e -> dispose());

        JPanel rightControls = new JPanel(new BorderLayout(8, 0));
        rightControls.setOpaque(false);
        rightControls.add(logoutButton, BorderLayout.WEST);
        rightControls.add(movesLabel, BorderLayout.CENTER);
        rightControls.add(restartButton, BorderLayout.EAST);
        controls.add(rightControls, BorderLayout.EAST);
        topPanel.add(controls, BorderLayout.SOUTH);

        JPanel boardPanel = new JPanel(new GridLayout(ROWS, COLS, 10, 10));
        boardPanel.setOpaque(false);
        boardPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        for (int i = 0; i < ROWS * COLS; i++) {
            CardButton card = new CardButton();
            card.setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
            card.setFocusPainted(false);
            card.setBorder(BorderFactory.createLineBorder(new Color(210, 205, 190), 2));
            card.addActionListener(e -> revealCard(card));
            cards.add(card);
            boardPanel.add(card);
        }

        add(topPanel, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
    }

    private void loadIcons() {
        Path imageDir = Paths.get(IMAGE_DIR);
        if (!Files.isDirectory(imageDir)) {
            throw new IllegalStateException("Missing image directory: " + imageDir.toAbsolutePath());
        }

        backIcon = loadScaledIcon(imageDir.resolve(BACK_IMAGE));

        String[] fronts = {
            "water.jpg",
            "psychic.jpg",
            "metal.jpg",
            "lightning.jpg",
            "grass.jpg",
            "fire.jpg",
            "fighting.jpg",
            "fairy.jpg",
            "double.jpg",
            "darkness.jpg"
        };

        for (String front : fronts) {
            iconCache.put(front, loadScaledIcon(imageDir.resolve(front)));
        }
    }

    private ImageIcon loadScaledIcon(Path path) {
        ImageIcon original = new ImageIcon(path.toString());
        Image scaled = original.getImage().getScaledInstance(CARD_WIDTH, CARD_HEIGHT, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private void resetGame() {
        List<String> cardFaces = new ArrayList<>(iconCache.keySet());
        cardFaces.addAll(new ArrayList<>(iconCache.keySet()));
        Collections.shuffle(cardFaces);

        for (int i = 0; i < cards.size(); i++) {
            CardButton card = cards.get(i);
            card.faceKey = cardFaces.get(i);
            card.matched = false;
            card.revealed = false;
            card.setEnabled(true);
            card.setIcon(backIcon);
            card.setText("");
            card.setBackground(Color.WHITE);
        }

        firstSelection = null;
        secondSelection = null;
        resolvingTurn = false;
        moves = 0;
        matches = 0;
        movesLabel.setText("Moves: 0");
        statusLabel.setText("Find all matching pairs.");
    }

    private void revealCard(CardButton card) {
        if (resolvingTurn || card.matched || card.revealed) {
            return;
        }

        showFront(card);

        if (firstSelection == null) {
            firstSelection = card;
            statusLabel.setText("Pick one more card.");
            return;
        }

        secondSelection = card;
        moves++;
        movesLabel.setText("Moves: " + moves);
        resolvingTurn = true;

        if (firstSelection.faceKey.equals(secondSelection.faceKey)) {
            firstSelection.matched = true;
            secondSelection.matched = true;
            firstSelection.setEnabled(false);
            secondSelection.setEnabled(false);
            matches++;
            statusLabel.setText("Match found!");
            clearTurn();

            if (matches == iconCache.size()) {
                statusLabel.setText("You matched every pair!");
                JOptionPane.showMessageDialog(
                    this,
                    "You won in " + moves + " moves.",
                    "Memory Match",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                resolvingTurn = false;
            }
            return;
        }

        statusLabel.setText("Not a match. Cards will flip back.");
        Timer timer = new Timer(900, e -> {
            hideCard(firstSelection);
            hideCard(secondSelection);
            clearTurn();
            resolvingTurn = false;
            statusLabel.setText("Try again.");
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void showFront(CardButton card) {
        card.revealed = true;
        card.setIcon(iconCache.get(card.faceKey));
    }

    private void hideCard(CardButton card) {
        card.revealed = false;
        card.setIcon(backIcon);
    }

    private void clearTurn() {
        firstSelection = null;
        secondSelection = null;
    }

    private static final class CardButton extends JButton {
        private String faceKey;
        private boolean matched;
        private boolean revealed;
    }
}
