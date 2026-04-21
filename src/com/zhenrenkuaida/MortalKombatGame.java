package com.zhenrenkuaida;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MortalKombatGame extends JFrame {
    private GamePanel gamePanel;
    private boolean isFullScreen = false;
    private Dimension originalSize;
    private Point originalLocation;
    
    private Map<Integer, String> player1KeyMap;
    private Map<Integer, String> player2KeyMap;
    private Set<Integer> pressedKeys;
    
    private GraphicsDevice graphicsDevice;
    private boolean showStartScreen = true;
    
    public MortalKombatGame() {
        setTitle("真人快打 - Mortal Kombat");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        graphicsDevice = ge.getDefaultScreenDevice();
        
        pressedKeys = new HashSet<>();
        initKeyMappings();
        
        gamePanel = new GamePanel(this);
        add(gamePanel, BorderLayout.CENTER);
        
        originalSize = new Dimension(1000, 600);
        setSize(originalSize);
        setLocationRelativeTo(null);
        
        setupKeyBindings();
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
    
    private void setupKeyBindings() {
        InputMap inputMap = gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = gamePanel.getActionMap();
        
        Set<Integer> allKeys = new HashSet<>();
        allKeys.addAll(player1KeyMap.keySet());
        allKeys.addAll(player2KeyMap.keySet());
        allKeys.add(KeyEvent.VK_F11);
        allKeys.add(KeyEvent.VK_F1);
        allKeys.add(KeyEvent.VK_R);
        allKeys.add(KeyEvent.VK_SPACE);
        allKeys.add(KeyEvent.VK_ENTER);
        
        for (Integer keyCode : allKeys) {
            String keyName = "pressed_" + keyCode;
            String keyNameRelease = "released_" + keyCode;
            
            inputMap.put(KeyStroke.getKeyStroke(keyCode, 0, false), keyName);
            inputMap.put(KeyStroke.getKeyStroke(keyCode, 0, true), keyNameRelease);
            
            actionMap.put(keyName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleKeyPress(keyCode);
                }
            });
            
            actionMap.put(keyNameRelease, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleKeyRelease(keyCode);
                }
            });
        }
    }
    
    private void handleKeyPress(int keyCode) {
        pressedKeys.add(keyCode);
        
        if (showStartScreen) {
            if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_ENTER) {
                startGameFromStartScreen();
                return;
            }
        }
        
        if (keyCode == KeyEvent.VK_F11) {
            toggleFullScreen();
        }
        
        if (keyCode == KeyEvent.VK_F1) {
            showKeyMappingDialog();
        }
        
        if (keyCode == KeyEvent.VK_R) {
            if (gamePanel != null) {
                gamePanel.resetGameAction();
            }
        }
    }
    
    private void handleKeyRelease(int keyCode) {
        pressedKeys.remove(keyCode);
    }
    
    private void startGameFromStartScreen() {
        showStartScreen = false;
        gamePanel.setShowStartScreen(false);
        gamePanel.startGame();
    }
    
    public void toggleFullScreen() {
        if (!graphicsDevice.isFullScreenSupported()) {
            return;
        }
        
        if (isFullScreen) {
            graphicsDevice.setFullScreenWindow(null);
            dispose();
            setUndecorated(false);
            setSize(originalSize);
            setLocation(originalLocation);
            setVisible(true);
            isFullScreen = false;
        } else {
            originalSize = getSize();
            originalLocation = getLocation();
            dispose();
            setUndecorated(true);
            setVisible(true);
            graphicsDevice.setFullScreenWindow(this);
            isFullScreen = true;
        }
        
        gamePanel.requestFocusInWindow();
        revalidate();
        repaint();
    }
    
    public boolean isKeyPressed(String player, String action) {
        Map<Integer, String> keyMap = "player1".equals(player) ? player1KeyMap : player2KeyMap;
        
        for (Map.Entry<Integer, String> entry : keyMap.entrySet()) {
            if (entry.getValue().equals(action)) {
                return pressedKeys.contains(entry.getKey());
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
    
    private void showKeyMappingDialog() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 当前键位映射 ===\n\n");
        
        sb.append("玩家1键位:\n");
        Map<String, Integer> p1Mapping = getPlayerKeyMapping("player1");
        for (Map.Entry<String, Integer> entry : p1Mapping.entrySet()) {
            String keyName = KeyEvent.getKeyText(entry.getValue());
            sb.append("  ").append(entry.getKey()).append(": ").append(keyName).append("\n");
        }
        
        sb.append("\n玩家2键位:\n");
        Map<String, Integer> p2Mapping = getPlayerKeyMapping("player2");
        for (Map.Entry<String, Integer> entry : p2Mapping.entrySet()) {
            String keyName = KeyEvent.getKeyText(entry.getValue());
            sb.append("  ").append(entry.getKey()).append(": ").append(keyName).append("\n");
        }
        
        sb.append("\n=== 功能键 ===\n");
        sb.append("F11: 切换全屏\n");
        sb.append("R: 重置游戏\n");
        sb.append("F1: 显示键位帮助\n");
        sb.append("空格/回车: 开始游戏\n");
        
        UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 12));
        UIManager.put("OptionPane.buttonFont", new Font("微软雅黑", Font.PLAIN, 12));
        
        JOptionPane.showMessageDialog(
            this,
            sb.toString(),
            "键位设置",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    public boolean isShowStartScreen() {
        return showStartScreen;
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            Font chineseFont = new Font("微软雅黑", Font.PLAIN, 12);
            UIManager.put("Label.font", chineseFont);
            UIManager.put("Button.font", chineseFont);
            UIManager.put("TextField.font", chineseFont);
            UIManager.put("TextArea.font", chineseFont);
            UIManager.put("OptionPane.messageFont", chineseFont);
            UIManager.put("OptionPane.buttonFont", chineseFont);
            UIManager.put("Panel.font", chineseFont);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            MortalKombatGame game = new MortalKombatGame();
            game.setVisible(true);
            game.gamePanel.setShowStartScreen(true);
        });
    }
}