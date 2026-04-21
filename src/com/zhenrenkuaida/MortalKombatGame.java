package com.zhenrenkuaida;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;

public class MortalKombatGame extends JFrame {
    private GamePanel gamePanel;
    private boolean isFullScreen = false;
    private Dimension originalSize;
    private Point originalLocation;
    private KeyInputManager keyInputManager;
    
    private Map<Integer, String> player1KeyMap;
    private Map<Integer, String> player2KeyMap;
    
    public MortalKombatGame() {
        setTitle("真人快打 - Mortal Kombat");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        initKeyMappings();
        keyInputManager = new KeyInputManager();
        
        gamePanel = new GamePanel(this);
        add(gamePanel, BorderLayout.CENTER);
        
        originalSize = new Dimension(1000, 600);
        setSize(originalSize);
        setLocationRelativeTo(null);
        
        keyInputManager.setGame(this);
        keyInputManager.setGamePanel(gamePanel);
        
        addKeyListener(keyInputManager);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
    }
    
    private void initKeyMappings() {
        player1KeyMap = new HashMap<>();
        player1KeyMap.put(KeyEvent.VK_W, "up");
        player1KeyMap.put(KeyEvent.VK_S, "down");
        player1KeyMap.put(KeyEvent.VK_A, "left");
        player1KeyMap.put(KeyEvent.VK_D, "right");
        player1KeyMap.put(KeyEvent.VK_J, "punch");
        player1KeyMap.put(KeyEvent.VK_K, "kick");
        player1KeyMap.put(KeyEvent.VK_L, "block");
        player1KeyMap.put(KeyEvent.VK_U, "special");
        
        player2KeyMap = new HashMap<>();
        player2KeyMap.put(KeyEvent.VK_UP, "up");
        player2KeyMap.put(KeyEvent.VK_DOWN, "down");
        player2KeyMap.put(KeyEvent.VK_LEFT, "left");
        player2KeyMap.put(KeyEvent.VK_RIGHT, "right");
        player2KeyMap.put(KeyEvent.VK_NUMPAD1, "punch");
        player2KeyMap.put(KeyEvent.VK_NUMPAD2, "kick");
        player2KeyMap.put(KeyEvent.VK_NUMPAD3, "block");
        player2KeyMap.put(KeyEvent.VK_NUMPAD0, "special");
    }
    
    public void toggleFullScreen() {
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        
        if (!gd.isFullScreenSupported()) {
            return;
        }
        
        originalSize = getSize();
        originalLocation = getLocation();
        
        dispose();
        
        if (isFullScreen) {
            setUndecorated(false);
            isFullScreen = false;
        } else {
            setUndecorated(true);
            isFullScreen = true;
        }
        
        setVisible(true);
        
        if (isFullScreen) {
            gd.setFullScreenWindow(this);
        } else {
            gd.setFullScreenWindow(null);
            setSize(originalSize);
            setLocation(originalLocation);
        }
        
        requestFocus();
        revalidate();
        repaint();
    }
    
    public boolean isKeyPressed(String player, String action) {
        Map<Integer, String> keyMap = "player1".equals(player) ? player1KeyMap : player2KeyMap;
        
        for (Map.Entry<Integer, String> entry : keyMap.entrySet()) {
            if (entry.getValue().equals(action)) {
                return keyInputManager.isKeyPressed(entry.getKey());
            }
        }
        return false;
    }
    
    public void remapKey(String player, String action, int newKeyCode) {
        Map<Integer, String> keyMap = "player1".equals(player) ? player1KeyMap : player2KeyMap;
        
        keyMap.entrySet().removeIf(entry -> entry.getValue().equals(action));
        keyMap.put(newKeyCode, action);
    }
    
    public Map<String, Integer> getPlayerKeyMapping(String player) {
        Map<Integer, String> keyMap = "player1".equals(player) ? player1KeyMap : player2KeyMap;
        Map<String, Integer> mapping = new HashMap<>();
        
        for (Map.Entry<Integer, String> entry : keyMap.entrySet()) {
            mapping.put(entry.getValue(), entry.getKey());
        }
        return mapping;
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            MortalKombatGame game = new MortalKombatGame();
            game.setVisible(true);
            game.gamePanel.startGame();
        });
    }
}