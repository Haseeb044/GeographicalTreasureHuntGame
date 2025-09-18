/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dsa_game_project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

public class GeographicalTreasureHuntGame {
    private JFrame mainFrame;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // Data structures
    private LocationGraph mapGraph;
    private PriorityQueue<PathNode> pathQueue;
    private ClueTrie clueTrie;
    private Stack<Location> movementHistory;
    private HashSet<String> discoveredClues;
    private HashSet<String> discoveredTreasures;
    
    // Game state
    private Location currentLocation;
    private int playerRow, playerCol;
    private Location[][] gameMap;
    private final int MAP_SIZE = 8;
    private int treasuresFound;
    private final int totalTreasures = 5;
    private int stepsRemaining;
    private final int maxSteps = 15;
    private int undoLives; // New: Track undo lives
    private final int maxUndoLives = 3; // New: Maximum undo uses
    
    // GUI components
    private JButton[][] mapButtons;
    private JTextArea clueArea;
    private JLabel statusLabel;
    private JLabel treasureCountLabel;
    private JLabel stepsLabel;
    private JLabel undoLivesLabel; // New: Display undo lives
    
    public GeographicalTreasureHuntGame() {
        initializeDataStructures();
        initializeGameMap();
        initializeGUI();
    }
    
    private void initializeDataStructures() {
        mapGraph = new LocationGraph();
        pathQueue = new PriorityQueue<>(Comparator.comparingInt(PathNode::getDistance));
        clueTrie = new ClueTrie();
        movementHistory = new Stack<>();
        discoveredClues = new HashSet<>();
        discoveredTreasures = new HashSet<>();
        
        treasuresFound = 0;
        stepsRemaining = maxSteps;
        undoLives = maxUndoLives; // Initialize undo lives
        
        setupClues();
    }
    
    private void setupClues() {
        // Add clues to the Trie
        clueTrie.insert("mountain", "High peaks hide ancient gold");
        clueTrie.insert("forest", "Deep woods conceal silver coins");
        clueTrie.insert("river", "Flowing waters guard precious gems");
        clueTrie.insert("town", "Old settlements hold historical artifacts");
        clueTrie.insert("desert", "Sandy dunes bury lost treasures");
        clueTrie.insert("cave", "Dark caverns echo with riches");
        clueTrie.insert("castle", "Royal fortress protects crown jewels");
        clueTrie.insert("bridge", "Ancient crossing hides merchant gold");
    }
    
    private void initializeGameMap() {
        gameMap = new Location[MAP_SIZE][MAP_SIZE];
        String[] terrainTypes = {"Mountain", "Forest", "River", "Town", "Desert", "Cave", "Castle", "Bridge"};
        String[] terrainSymbols = {"▲", "🌲", "~", "🏠", "🏜", "⚫", "🏰", "="};
        Color[] terrainColors = {
            new Color(139, 69, 19),    // Mountain - Brown
            new Color(34, 139, 34),    // Forest - Green
            new Color(30, 144, 255),   // River - Blue
            new Color(255, 215, 0),    // Town - Gold
            new Color(238, 203, 173),  // Desert - Beige
            new Color(64, 64, 64),     // Cave - Dark Gray
            new Color(128, 0, 128),    // Castle - Purple
            new Color(165, 42, 42)     // Bridge - Brown
        };
        
        Random random = new Random();
        int treasuresPlaced = 0;
        
        // Initialize map with random terrain
        for (int i = 0; i < MAP_SIZE; i++) {
            for (int j = 0; j < MAP_SIZE; j++) {
                int terrainIndex = random.nextInt(terrainTypes.length);
                boolean hasTreasure = false;
                
                // Ensure exactly 5 treasures are placed
                if (treasuresPlaced < totalTreasures && random.nextInt(10) < 3) {
                    hasTreasure = true;
                    treasuresPlaced++;
                }
                
                gameMap[i][j] = new Location(i, j, terrainTypes[terrainIndex], 
                                           terrainSymbols[terrainIndex], terrainColors[terrainIndex], hasTreasure);
                
                // Add location to graph
                mapGraph.addLocation(gameMap[i][j]);
            }
        }
        
        // If we haven't placed enough treasures, place remaining ones randomly
        while (treasuresPlaced < totalTreasures) {
            int randomRow = random.nextInt(MAP_SIZE);
            int randomCol = random.nextInt(MAP_SIZE);
            if (!gameMap[randomRow][randomCol].hasTreasure()) {
                gameMap[randomRow][randomCol] = new Location(
                    randomRow, randomCol,
                    gameMap[randomRow][randomCol].getType(),
                    gameMap[randomRow][randomCol].getSymbol(),
                    gameMap[randomRow][randomCol].getColor(),
                    true
                );
                treasuresPlaced++;
            }
        }
        
        // Connect adjacent locations in the graph
        for (int i = 0; i < MAP_SIZE; i++) {
            for (int j = 0; j < MAP_SIZE; j++) {
                // Connect to adjacent cells (up, down, left, right)
                if (i > 0) mapGraph.addConnection(gameMap[i][j], gameMap[i-1][j]);
                if (i < MAP_SIZE-1) mapGraph.addConnection(gameMap[i][j], gameMap[i+1][j]);
                if (j > 0) mapGraph.addConnection(gameMap[i][j], gameMap[i][j-1]);
                if (j < MAP_SIZE-1) mapGraph.addConnection(gameMap[i][j], gameMap[i][j+1]);
            }
        }
        
        // Set starting position
        playerRow = 0;
        playerCol = 0;
        currentLocation = gameMap[playerRow][playerCol];
        movementHistory.push(currentLocation);
    }
    
    private void initializeGUI() {
        mainFrame = new JFrame("Geographical Treasure Hunt Game");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1200, 800);
        mainFrame.setLocationRelativeTo(null);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        createMainMenuScreen();
        createGameScreen();
        createClueBookScreen();
        createTreasureLogScreen();
        
        mainFrame.add(mainPanel);
        mainFrame.setVisible(true);
    }
    
    private void createMainMenuScreen() {
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BorderLayout());
        menuPanel.setBackground(new Color(25, 25, 40));
        
        // Title
        JLabel titleLabel = new JLabel("GEOGRAPHICAL TREASURE HUNT", JLabel.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 42));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 0, 30, 0));
        
        JLabel subtitleLabel = new JLabel("Explore • Discover • Conquer", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Serif", Font.ITALIC, 18));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(25, 25, 40));
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        
        // Menu buttons
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridBagLayout());
        buttonsPanel.setBackground(new Color(25, 25, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 0, 12, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JButton startButton = createStyledButton("🗺️ START NEW HUNT", new Color(34, 139, 34));
        JButton resumeButton = createStyledButton("⚡ RESUME JOURNEY", new Color(30, 144, 255));
        JButton clueButton = createStyledButton("📖 CLUE BOOK", new Color(255, 140, 0));
        JButton treasureButton = createStyledButton("💎 VIEW TREASURES", new Color(148, 0, 211));
        JButton exitButton = createStyledButton("🚪 EXIT GAME", new Color(220, 20, 60));
        
        // Add action listeners
        startButton.addActionListener(e -> {
            initializeDataStructures();
            initializeGameMap();
            updateGameScreen();
            cardLayout.show(mainPanel, "Game");
        });
        resumeButton.addActionListener(e -> {
            updateGameScreen();
            cardLayout.show(mainPanel, "Game");
        });
        clueButton.addActionListener(e -> {
            updateClueBookScreen();
            cardLayout.show(mainPanel, "ClueBook");
        });
        treasureButton.addActionListener(e -> {
            updateTreasureLogScreen();
            cardLayout.show(mainPanel, "TreasureLog");
        });
        exitButton.addActionListener(e -> System.exit(0));
        
        gbc.gridy = 0; buttonsPanel.add(startButton, gbc);
        gbc.gridy = 1; buttonsPanel.add(resumeButton, gbc);
        gbc.gridy = 2; buttonsPanel.add(clueButton, gbc);
        gbc.gridy = 3; buttonsPanel.add(treasureButton, gbc);
        gbc.gridy = 4; buttonsPanel.add(exitButton, gbc);
        
        menuPanel.add(titlePanel, BorderLayout.NORTH);
        menuPanel.add(buttonsPanel, BorderLayout.CENTER);
        
        mainPanel.add(menuPanel, "Menu");
    }
    
    private void createGameScreen() {
        JPanel gamePanel = new JPanel(new BorderLayout());
        gamePanel.setBackground(new Color(40, 40, 55));
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 30, 45));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        statusLabel = new JLabel("Current Location: " + currentLocation.getType());
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        statusLabel.setForeground(new Color(255, 215, 0));
        
        JPanel centerPanel = new JPanel(new FlowLayout());
        centerPanel.setBackground(new Color(30, 30, 45));
        
        treasureCountLabel = new JLabel("Treasures Found: " + treasuresFound + "/" + totalTreasures);
        treasureCountLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        treasureCountLabel.setForeground(new Color(0, 255, 127));
        
        stepsLabel = new JLabel("Steps Remaining: " + stepsRemaining);
        stepsLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        stepsLabel.setForeground(new Color(255, 69, 0));
        
        // New: Undo lives label
        undoLivesLabel = new JLabel("Undo Lives: " + undoLives + "/" + maxUndoLives);
        undoLivesLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        undoLivesLabel.setForeground(new Color(255, 20, 147));
        
        centerPanel.add(treasureCountLabel);
        centerPanel.add(Box.createHorizontalStrut(20));
        centerPanel.add(stepsLabel);
        centerPanel.add(Box.createHorizontalStrut(20));
        centerPanel.add(undoLivesLabel);
        
        JButton backButton = createSmallButton("🏠 MAIN MENU");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));
        
        headerPanel.add(statusLabel, BorderLayout.WEST);
        headerPanel.add(centerPanel, BorderLayout.CENTER);
        headerPanel.add(backButton, BorderLayout.EAST);
        
        // Main game area
        JPanel gameArea = new JPanel(new BorderLayout());
        gameArea.setBackground(new Color(40, 40, 55));
        
        // Map panel
        JPanel mapPanel = new JPanel(new GridLayout(MAP_SIZE, MAP_SIZE, 2, 2));
        mapPanel.setBackground(new Color(20, 20, 30));
        mapPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0), 2),
            "TREASURE MAP",
            0, 0,
            new Font("Serif", Font.BOLD, 16),
            new Color(255, 215, 0)
        ));
        
        mapButtons = new JButton[MAP_SIZE][MAP_SIZE];
        for (int i = 0; i < MAP_SIZE; i++) {
            for (int j = 0; j < MAP_SIZE; j++) {
                final int row = i, col = j;
                mapButtons[i][j] = new JButton();
                mapButtons[i][j].setPreferredSize(new Dimension(70, 70));
                mapButtons[i][j].setFont(new Font("Monospaced", Font.BOLD, 20));
                mapButtons[i][j].addActionListener(e -> moveToLocation(row, col));
                mapPanel.add(mapButtons[i][j]);
            }
        }
        
        // Control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBackground(new Color(35, 35, 50));
        controlPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(30, 144, 255), 2),
            "GAME CONTROLS",
            0, 0,
            new Font("Serif", Font.BOLD, 14),
            new Color(30, 144, 255)
        ));
        controlPanel.setPreferredSize(new Dimension(300, 0));
        
        // Movement buttons
        JPanel movementPanel = new JPanel(new GridLayout(3, 3, 5, 5));
        movementPanel.setBackground(new Color(35, 35, 50));
        
        JButton[] moveButtons = new JButton[9];
        String[] directions = {"↖", "↑", "↗", "←", "🎯", "→", "↙", "↓", "↘"};
        
        for (int i = 0; i < 9; i++) {
            final int index = i;
            moveButtons[i] = new JButton(directions[i]);
            moveButtons[i].setFont(new Font("Monospaced", Font.BOLD, 16));
            moveButtons[i].setBackground(new Color(60, 60, 80));
            moveButtons[i].setForeground(Color.WHITE);
            moveButtons[i].setFocusPainted(false);
            
            if (i != 4) { // Skip center button
                moveButtons[i].addActionListener(e -> handleDirectionalMove(index));
            } else {
                moveButtons[i].setEnabled(false);
                moveButtons[i].setBackground(new Color(100, 100, 120));
            }
            
            movementPanel.add(moveButtons[i]);
        }
        
        // Action buttons
        JPanel actionPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        actionPanel.setBackground(new Color(35, 35, 50));
        
        JButton searchButton = createActionButton("🔍 SEARCH AREA");
        JButton undoButton = createActionButton("↶ UNDO MOVE");
        JButton hintButton = createActionButton("💡 GET HINT");
        JButton pathButton = createActionButton("🧭 FIND PATH");
        
        searchButton.addActionListener(e -> searchCurrentLocation());
        undoButton.addActionListener(e -> undoLastMove());
        hintButton.addActionListener(e -> showHint());
        pathButton.addActionListener(e -> findPathToTreasure());
        
        actionPanel.add(searchButton);
        actionPanel.add(undoButton);
        actionPanel.add(hintButton);
        actionPanel.add(pathButton);
        
        // Clue area
        clueArea = new JTextArea();
        clueArea.setBackground(new Color(25, 25, 35));
        clueArea.setForeground(new Color(255, 255, 255));
        clueArea.setFont(new Font("Serif", Font.PLAIN, 14));
        clueArea.setEditable(false);
        clueArea.setLineWrap(true);
        clueArea.setWrapStyleWord(true);
        clueArea.setText("Welcome, brave explorer! Your quest begins here. You have 15 steps to find 5 treasures and 3 undo lives to recover your steps. Search the land for hidden treasures using the clues you discover.");
        
        JScrollPane clueScroll = new JScrollPane(clueArea);
        clueScroll.setPreferredSize(new Dimension(280, 150));
        clueScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(255, 140, 0), 2),
            "CURRENT CLUES",
            0, 0,
            new Font("Serif", Font.BOLD, 12),
            new Color(255, 140, 0)
        ));
        
        controlPanel.add(Box.createVerticalStrut(10));
        controlPanel.add(movementPanel);
        controlPanel.add(Box.createVerticalStrut(15));
        controlPanel.add(actionPanel);
        controlPanel.add(Box.createVerticalStrut(15));
        controlPanel.add(clueScroll);
        controlPanel.add(Box.createVerticalStrut(10));
        
        gameArea.add(mapPanel, BorderLayout.CENTER);
        gameArea.add(controlPanel, BorderLayout.EAST);
        
        gamePanel.add(headerPanel, BorderLayout.NORTH);
        gamePanel.add(gameArea, BorderLayout.CENTER);
        
        mainPanel.add(gamePanel, "Game");
    }
    
    private void createClueBookScreen() {
        JPanel clueBookPanel = new JPanel(new BorderLayout());
        clueBookPanel.setBackground(new Color(40, 30, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(60, 45, 30));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("📖 EXPLORER'S CLUE BOOK");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        
        JButton backButton = createSmallButton("🏠 BACK TO MENU");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(backButton, BorderLayout.EAST);
        
        // Clue content
        JTextArea clueBookArea = new JTextArea();
        clueBookArea.setBackground(new Color(50, 40, 30));
        clueBookArea.setForeground(new Color(255, 248, 220));
        clueBookArea.setFont(new Font("Serif", Font.PLAIN, 16));
        clueBookArea.setEditable(false);
        clueBookArea.setMargin(new Insets(20, 20, 20, 20));
        
        JScrollPane clueBookScroll = new JScrollPane(clueBookArea);
        clueBookScroll.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(139, 69, 19), 3),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        clueBookPanel.add(headerPanel, BorderLayout.NORTH);
        clueBookPanel.add(clueBookScroll, BorderLayout.CENTER);
        
        mainPanel.add(clueBookPanel, "ClueBook");
    }
    
    private void createTreasureLogScreen() {
        JPanel treasurePanel = new JPanel(new BorderLayout());
        treasurePanel.setBackground(new Color(25, 25, 40));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(40, 40, 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("💎 TREASURE COLLECTION");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        
        JButton backButton = createSmallButton("🏠 BACK TO MENU");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(backButton, BorderLayout.EAST);
        
        // Treasure content
        JTextArea treasureArea = new JTextArea();
        treasureArea.setBackground(new Color(30, 30, 45));
        treasureArea.setForeground(new Color(255, 215, 0));
        treasureArea.setFont(new Font("Serif", Font.PLAIN, 16));
        treasureArea.setEditable(false);
        treasureArea.setMargin(new Insets(20, 20, 20, 20));
        
        JScrollPane treasureScroll = new JScrollPane(treasureArea);
        treasureScroll.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0), 3),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        treasurePanel.add(headerPanel, BorderLayout.NORTH);
        treasurePanel.add(treasureScroll, BorderLayout.CENTER);
        
        mainPanel.add(treasurePanel, "TreasureLog");
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(350, 55));
        button.setFont(new Font("Serif", Font.BOLD, 18));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private JButton createSmallButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Serif", Font.BOLD, 12));
        button.setBackground(new Color(70, 70, 90));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);
        return button;
    }
    
    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Monospaced", Font.BOLD, 12));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);
        return button;
    }
    
    private void updateGameScreen() {
        // Update map display
        for (int i = 0; i < MAP_SIZE; i++) {
            for (int j = 0; j < MAP_SIZE; j++) {
                Location loc = gameMap[i][j];
                mapButtons[i][j].setText(loc.getSymbol());
                mapButtons[i][j].setBackground(loc.getColor());
                
                // Highlight player position
                if (i == playerRow && j == playerCol) {
                    mapButtons[i][j].setBorder(BorderFactory.createLineBorder(Color.RED, 3));
                    mapButtons[i][j].setText("👤");
                } else {
                    mapButtons[i][j].setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                }
                
                // Show discovered treasures
                if (loc.hasTreasure() && discoveredTreasures.contains(loc.getLocationKey())) {
                    mapButtons[i][j].setText("💎");
                }
            }
        }
        
        // Update status labels
        statusLabel.setText("Current Location: " + currentLocation.getType() + " (" + playerRow + "," + playerCol + ")");
        treasureCountLabel.setText("Treasures Found: " + treasuresFound + "/" + totalTreasures);
        stepsLabel.setText("Steps Remaining: " + stepsRemaining);
        undoLivesLabel.setText("Undo Lives: " + undoLives + "/" + maxUndoLives);
        
        // Update steps label color based on remaining steps
        if (stepsRemaining <= 5) {
            stepsLabel.setForeground(Color.RED);
        } else if (stepsRemaining <= 8) {
            stepsLabel.setForeground(Color.ORANGE);
        } else {
            stepsLabel.setForeground(new Color(255, 69, 0));
        }
        
        // Update undo lives label color based on remaining lives
        if (undoLives <= 0) {
            undoLivesLabel.setForeground(Color.RED);
        } else if (undoLives <= 1) {
            undoLivesLabel.setForeground(Color.ORANGE);
        } else {
            undoLivesLabel.setForeground(new Color(255, 20, 147));
        }
    }
    
    private void moveToLocation(int row, int col) {
        // Check if move is valid (adjacent or same location)
        if (Math.abs(row - playerRow) <= 1 && Math.abs(col - playerCol) <= 1) {
            // Don't consume step if staying in same location
            if (row != playerRow || col != playerCol) {
                stepsRemaining--;
                movementHistory.push(currentLocation);
                playerRow = row;
                playerCol = col;
                currentLocation = gameMap[row][col];
                
                clueArea.append("\n\nMoved to " + currentLocation.getType() + " at (" + row + "," + col + ")");
                clueArea.append("\nSteps remaining: " + stepsRemaining);
                
                // Check game end conditions after move
                checkGameEndConditions();
            }
            
            updateGameScreen();
            clueArea.setCaretPosition(clueArea.getDocument().getLength());
        } else {
            JOptionPane.showMessageDialog(mainFrame, "You can only move to adjacent locations!", 
                                        "Invalid Move", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void handleDirectionalMove(int direction) {
        int newRow = playerRow;
        int newCol = playerCol;
        
        switch (direction) {
            case 0: newRow--; newCol--; break; // ↖
            case 1: newRow--; break;           // ↑
            case 2: newRow--; newCol++; break; // ↗
            case 3: newCol--; break;           // ←
            case 5: newCol++; break;           // →
            case 6: newRow++; newCol--; break; // ↙
            case 7: newRow++; break;           // ↓
            case 8: newRow++; newCol++; break; // ↘
        }
        
        if (newRow >= 0 && newRow < MAP_SIZE && newCol >= 0 && newCol < MAP_SIZE) {
            moveToLocation(newRow, newCol);
        } else {
            JOptionPane.showMessageDialog(mainFrame, "Cannot move outside the map boundaries!", 
                                        "Invalid Move", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void searchCurrentLocation() {
        String locationKey = currentLocation.getLocationKey();
        
        if (currentLocation.hasTreasure() && !discoveredTreasures.contains(locationKey)) {
            discoveredTreasures.add(locationKey);
            treasuresFound++;
            clueArea.append("\n\n🎉 TREASURE FOUND! You discovered a treasure at " + currentLocation.getType() + "!");
            clueArea.append("\nTreasures found: " + treasuresFound + "/" + totalTreasures);
            
            // Check if all treasures found
            if (treasuresFound >= totalTreasures) {
                showVictoryDialog();
                return;
            }
        } else {
            // Search for clues
            String clue = clueTrie.search(currentLocation.getType().toLowerCase());
            if (clue != null && !discoveredClues.contains(clue)) {
                discoveredClues.add(clue);
                clueArea.append("\n\n🔍 CLUE DISCOVERED: " + clue);
            } else {
                clueArea.append("\n\nYou search the area but find nothing new here.");
            }
        }
        
        updateGameScreen();
        clueArea.setCaretPosition(clueArea.getDocument().getLength());
    }
    
    private void undoLastMove() {
        // Check if undo lives are available
        if (undoLives <= 0) {
            // Show message dialog that stays on the game screen
            String message = "⚠️ NO MORE UNDO LIVES! ⚠️\n\n" +
                           "You have used all your undo lives.\n" +
                           "You must continue with your current position.\n\n" +
                           "Plan your next moves carefully!\n\n" +
                           "💀 Lives Used: " + maxUndoLives + "/" + maxUndoLives;
            
            JOptionPane.showOptionDialog(
                mainFrame,
                message,
                "🚫 Undo Lives Exhausted",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                new String[]{"📍 Continue Game"},
                "📍 Continue Game"
            );
            return;
        }
        
        // Check if there are moves to undo
        if (movementHistory.size() > 1 && stepsRemaining < maxSteps) {
            movementHistory.pop(); // Remove current location
            Location previousLocation = movementHistory.peek();
            
            // Find the coordinates of the previous location
            for (int i = 0; i < MAP_SIZE; i++) {
                for (int j = 0; j < MAP_SIZE; j++) {
                    if (gameMap[i][j] == previousLocation) {
                        playerRow = i;
                        playerCol = j;
                        currentLocation = previousLocation;
                        stepsRemaining++; // Restore 1 step
                        undoLives--; // Consume 1 undo life
                        updateGameScreen();
                        clueArea.append("\n\n↶ UNDO USED! Returned to " + currentLocation.getType());
                        clueArea.append("\nSteps remaining: " + stepsRemaining);
                        clueArea.append("\nUndo lives remaining: " + undoLives + "/" + maxUndoLives);
                        clueArea.setCaretPosition(clueArea.getDocument().getLength());
                        return;
                    }
                }
            }
        } else {
            JOptionPane.showMessageDialog(mainFrame, "No moves to undo!", 
                                        "Cannot Undo", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void showHint() {
        StringBuilder hint = new StringBuilder();
        hint.append("💡 EXPLORER'S HINT:\n\n");
        
        // Count nearby treasures
        int nearbyTreasures = 0;
        for (int i = Math.max(0, playerRow-2); i <= Math.min(MAP_SIZE-1, playerRow+2); i++) {
            for (int j = Math.max(0, playerCol-2); j <= Math.min(MAP_SIZE-1, playerCol+2); j++) {
                if (gameMap[i][j].hasTreasure() && !discoveredTreasures.contains(gameMap[i][j].getLocationKey())) {
                    nearbyTreasures++;
                }
            }
        }
        
        if (nearbyTreasures > 0) {
            hint.append("🎯 There are ").append(nearbyTreasures).append(" treasure(s) within 2 steps of your location!\n\n");
        } else {
            hint.append("🚶 No treasures detected nearby. Try exploring different areas.\n\n");
        }
        
        hint.append("⏰ Steps remaining: ").append(stepsRemaining).append("\n");
        hint.append("💎 Treasures needed: ").append(totalTreasures - treasuresFound).append("\n");
        hint.append("💀 Undo lives left: ").append(undoLives).append("/").append(maxUndoLives).append("\n\n");
        hint.append("🗺️ Remember to search each location thoroughly!\n");
        hint.append("📖 Use clues to guide your exploration strategy.");
        
        JOptionPane.showMessageDialog(mainFrame, hint.toString(), "Explorer's Hint", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void findPathToTreasure() {
        // Find nearest treasure using Dijkstra's algorithm
        Location nearestTreasure = null;
        int shortestDistance = Integer.MAX_VALUE;
        
        for (int i = 0; i < MAP_SIZE; i++) {
            for (int j = 0; j < MAP_SIZE; j++) {
                if (gameMap[i][j].hasTreasure() && !discoveredTreasures.contains(gameMap[i][j].getLocationKey())) {
                    int distance = Math.abs(i - playerRow) + Math.abs(j - playerCol);
                    if (distance < shortestDistance) {
                        shortestDistance = distance;
                        nearestTreasure = gameMap[i][j];
                    }
                }
            }
        }
        
        if (nearestTreasure != null) {
            String direction = "";
            if (nearestTreasure.getRow() < playerRow) direction += "North ";
            else if (nearestTreasure.getRow() > playerRow) direction += "South ";
            
            if (nearestTreasure.getCol() < playerCol) direction += "West";
            else if (nearestTreasure.getCol() > playerCol) direction += "East";
            
            clueArea.append("\n\n🧭 PATHFINDER: The nearest treasure is " + shortestDistance + 
                          " steps away to the " + direction + "!");
            clueArea.append("\n⚠️ Warning: You have " + stepsRemaining + " steps remaining!");
            clueArea.append("\n💀 Undo lives left: " + undoLives + "/" + maxUndoLives);
        } else {
            clueArea.append("\n\n🧭 PATHFINDER: All treasures have been discovered!");
        }
        
        clueArea.setCaretPosition(clueArea.getDocument().getLength());
    }
    
    private void checkGameEndConditions() {
        if (treasuresFound >= totalTreasures) {
            showVictoryDialog();
        } else if (stepsRemaining <= 0) {
            showGameOverDialog();
        }
    }
    
    private void showVictoryDialog() {
        // Create a simple message dialog with custom button
        String message = "🎉 CONGRATULATIONS! 🎉\n\n" +
                        "You are a LEGENDARY TREASURE HUNTER!\n\n" +
                        "You found all " + totalTreasures + " treasures\n" +
                        "in just " + (maxSteps - stepsRemaining) + " steps!\n" +
                        "Undo lives used: " + (maxUndoLives - undoLives) + "/" + maxUndoLives + "\n\n" +
                        "Your adventure ends in TRIUMPH!\n\n" +
                        "💎 💰 👑 🏆 ⭐";
        
        int result = JOptionPane.showOptionDialog(
            mainFrame,
            message,
            "🏆 VICTORY! 🏆",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            new String[]{"🏠 Return to Main Menu"},
            "🏠 Return to Main Menu"
        );
        
        // Return to main menu regardless of what button is clicked
        cardLayout.show(mainPanel, "Menu");
    }
    
    private void showGameOverDialog() {
        // Create a simple message dialog with custom button
        String message = "⏰ TIME'S UP! ⏰\n\n" +
                        "Your quest has ended...\n\n" +
                        "You found " + treasuresFound + " out of " + totalTreasures + " treasures\n" +
                        "in " + maxSteps + " steps.\n" +
                        "Undo lives used: " + (maxUndoLives - undoLives) + "/" + maxUndoLives + "\n\n" +
                        "Better luck next time, explorer!\n\n" +
                        "😞 💔 ⚰️ 🌧️ 😢";
        
        int result = JOptionPane.showOptionDialog(
            mainFrame,
            message,
            "💀 GAME OVER 💀",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.ERROR_MESSAGE,
            null,
            new String[]{"🏠 Return to Main Menu"},
            "🏠 Return to Main Menu"
        );
        
        // Return to main menu regardless of what button is clicked
        cardLayout.show(mainPanel, "Menu");
    }
    
    private void updateClueBookScreen() {
        // Find the clue book text area and update it
        for (Component comp : mainPanel.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                for (Component subComp : panel.getComponents()) {
                    if (subComp instanceof JScrollPane) {
                        JScrollPane scroll = (JScrollPane) subComp;
                        if (scroll.getViewport().getView() instanceof JTextArea) {
                            JTextArea area = (JTextArea) scroll.getViewport().getView();
                            if (area.getBackground().equals(new Color(50, 40, 30))) {
                                updateClueBookContent(area);
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void updateClueBookContent(JTextArea clueBookArea) {
        StringBuilder content = new StringBuilder();
        content.append("═══════════════════════════════════════════════════════════\n");
        content.append("                    EXPLORER'S CLUE BOOK\n");
        content.append("═══════════════════════════════════════════════════════════\n\n");
        
        content.append("⏰ QUEST RULES:\n");
        content.append("─────────────────────────────────────────────────────────\n");
        content.append("• Find 5 treasures in exactly 15 steps\n");
        content.append("• Each movement consumes one step\n");
        content.append("• You have 3 undo lives to recover steps\n");
        content.append("• Searching and using hints don't consume steps\n");
        content.append("• Use undo wisely - only 3 chances!\n\n");
        
        content.append("💀 UNDO LIVES SYSTEM:\n");
        content.append("─────────────────────────────────────────────────────────\n");
        content.append("• You start with 3 undo lives\n");
        content.append("• Each undo consumes 1 life and restores 1 step\n");
        content.append("• When lives are exhausted, no more undos allowed\n");
        content.append("• Plan your moves carefully!\n\n");
        
        content.append("📍 DISCOVERED CLUES:\n");
        content.append("─────────────────────────────────────────────────────────\n\n");
        
        if (discoveredClues.isEmpty()) {
            content.append("No clues discovered yet. Explore different terrain types\n");
            content.append("and search each location to uncover valuable hints!\n\n");
        } else {
            for (String clue : discoveredClues) {
                content.append("• ").append(clue).append("\n\n");
            }
        }
        
        content.append("🗺️ TERRAIN GUIDE:\n");
        content.append("─────────────────────────────────────────────────────────\n\n");
        content.append("▲ Mountain - High peaks and rocky terrain\n");
        content.append("🌲 Forest - Dense woodlands and wildlife\n");
        content.append("~ River - Flowing water and fertile banks\n");
        content.append("🏠 Town - Settlements and civilization\n");
        content.append("🏜 Desert - Sandy dunes and arid landscape\n");
        content.append("⚫ Cave - Dark caverns and underground passages\n");
        content.append("🏰 Castle - Ancient fortresses and ruins\n");
        content.append("= Bridge - Crossings over water and valleys\n\n");
        
        content.append("💡 EXPLORATION TIPS:\n");
        content.append("─────────────────────────────────────────────────────────\n\n");
        content.append("• Plan your route carefully - you only have 15 steps!\n");
        content.append("• Use hints to locate nearby treasures\n");
        content.append("• Search every location you visit\n");
        content.append("• Use the pathfinder to find the nearest treasure\n");
        content.append("• Save undo lives for critical mistakes\n");
        content.append("• Different terrains may hide different treasures\n");
        
        clueBookArea.setText(content.toString());
    }
    
    private void updateTreasureLogScreen() {
        // Find the treasure log text area and update it
        for (Component comp : mainPanel.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                for (Component subComp : panel.getComponents()) {
                    if (subComp instanceof JScrollPane) {
                        JScrollPane scroll = (JScrollPane) subComp;
                        if (scroll.getViewport().getView() instanceof JTextArea) {
                            JTextArea area = (JTextArea) scroll.getViewport().getView();
                            if (area.getBackground().equals(new Color(30, 30, 45))) {
                                updateTreasureLogContent(area);
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void updateTreasureLogContent(JTextArea treasureArea) {
        StringBuilder content = new StringBuilder();
        content.append("═══════════════════════════════════════════════════════════\n");
        content.append("                   TREASURE COLLECTION\n");
        content.append("═══════════════════════════════════════════════════════════\n\n");
        
        content.append("💎 DISCOVERED TREASURES: ").append(treasuresFound).append("/").append(totalTreasures).append("\n");
        content.append("⏰ STEPS USED: ").append(maxSteps - stepsRemaining).append("/").append(maxSteps).append("\n");
        content.append("💀 UNDO LIVES USED: ").append(maxUndoLives - undoLives).append("/").append(maxUndoLives).append("\n");
        content.append("─────────────────────────────────────────────────────────\n\n");
        
        if (discoveredTreasures.isEmpty()) {
            content.append("Your treasure collection is empty.\n");
            content.append("Begin your adventure to discover hidden riches!\n\n");
            content.append("🗺️ Explore different terrains\n");
            content.append("🔍 Search each location carefully\n");
            content.append("📖 Use clues to guide your quest\n");
            content.append("⏰ Remember: You only have 15 steps!\n");
            content.append("💀 And only 3 undo lives to recover mistakes!\n\n");
        } else {
            int treasureNum = 1;
            for (String treasureKey : discoveredTreasures) {
                // Parse location from key (format: "row,col")
                String[] coords = treasureKey.split(",");
                int row = Integer.parseInt(coords[0]);
                int col = Integer.parseInt(coords[1]);
                Location treasureLoc = gameMap[row][col];
                
                content.append("💎 TREASURE #").append(treasureNum++).append("\n");
                content.append("   Location: ").append(treasureLoc.getType()).append(" (").append(row).append(",").append(col).append(")\n");
                content.append("   Description: ").append(getTreasureDescription(treasureLoc.getType())).append("\n\n");
            }
        }
        
        if (treasuresFound >= totalTreasures) {
            content.append("🏆 QUEST COMPLETED! 🏆\n");
            content.append("─────────────────────────────────────────────────────────\n");
            content.append("You have found all the treasures and completed your quest!\n");
            content.append("You are now a legendary treasure hunter!\n");
        } else if (stepsRemaining <= 0) {
            content.append("💀 QUEST FAILED 💀\n");
            content.append("─────────────────────────────────────────────────────────\n");
            content.append("You ran out of steps before finding all treasures.\n");
            content.append("Try again with a better strategy!\n");
        } else {
            content.append("🎯 QUEST IN PROGRESS:\n");
            content.append("─────────────────────────────────────────────────────────\n");
            content.append("Continue exploring to find the remaining treasures.\n");
            content.append("Steps remaining: ").append(stepsRemaining).append("\n");
            content.append("Treasures needed: ").append(totalTreasures - treasuresFound).append("\n");
            content.append("Undo lives left: ").append(undoLives).append("/").append(maxUndoLives).append("\n");
            content.append("Use hints and clues to guide your search!\n");
        }
        
        treasureArea.setText(content.toString());
    }
    
    private String getTreasureDescription(String terrainType) {
        switch (terrainType.toLowerCase()) {
            case "mountain": return "Ancient gold coins from a lost civilization";
            case "forest": return "Silver jewelry hidden by forest dwellers";
            case "river": return "Precious gems washed down from the mountains";
            case "town": return "Historical artifacts from the old settlement";
            case "desert": return "Buried treasure chest from desert nomads";
            case "cave": return "Crystal formations and rare minerals";
            case "castle": return "Royal crown jewels from the ancient kingdom";
            case "bridge": return "Merchant's gold from ancient trade routes";
            default: return "Mysterious treasure of unknown origin";
        }
    }
    
}
