package com.zhenrenkuaida;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class KeyInputManager implements KeyListener {
    private Set<Integer> pressedKeys;
    private GamePanel gamePanel;
    private MortalKombatGame game;
    
    public KeyInputManager() {
        pressedKeys = new HashSet<>();
    }
    
    public void setGamePanel(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }
    
    public void setGame(MortalKombatGame game) {
        this.game = game;
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        pressedKeys.add(keyCode);
        
        if (keyCode == KeyEvent.VK_F11) {
            if (game != null) {
                game.toggleFullScreen();
            }
        }
        
        if (keyCode == KeyEvent.VK_P) {
            if (gamePanel != null) {
                gamePanel.setGamePaused(!isGamePaused());
            }
        }
        
        if (keyCode == KeyEvent.VK_R) {
            if (gamePanel != null) {
                gamePanel.resetGameAction();
            }
        }
        
        if (keyCode == KeyEvent.VK_F1) {
            showKeyMappingDialog();
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        pressedKeys.remove(keyCode);
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
    }
    
    public boolean isKeyPressed(int keyCode) {
        return pressedKeys.contains(keyCode);
    }
    
    public boolean isGamePaused() {
        return pressedKeys.contains(KeyEvent.VK_P);
    }
    
    private void showKeyMappingDialog() {
        if (game == null) return;
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== 当前键位映射 ===\n\n");
        
        sb.append("玩家1键位:\n");
        Map<String, Integer> p1Mapping = game.getPlayerKeyMapping("player1");
        for (Map.Entry<String, Integer> entry : p1Mapping.entrySet()) {
            String keyName = KeyEvent.getKeyText(entry.getValue());
            sb.append("  ").append(entry.getKey()).append(": ").append(keyName).append("\n");
        }
        
        sb.append("\n玩家2键位:\n");
        Map<String, Integer> p2Mapping = game.getPlayerKeyMapping("player2");
        for (Map.Entry<String, Integer> entry : p2Mapping.entrySet()) {
            String keyName = KeyEvent.getKeyText(entry.getValue());
            sb.append("  ").append(entry.getKey()).append(": ").append(keyName).append("\n");
        }
        
        sb.append("\n\n=== 功能键 ===\n");
        sb.append("F11: 切换全屏\n");
        sb.append("R: 重置游戏\n");
        sb.append("F1: 显示键位帮助\n");
        
        javax.swing.JOptionPane.showMessageDialog(
            null,
            sb.toString(),
            "键位设置",
            javax.swing.JOptionPane.INFORMATION_MESSAGE
        );
    }
}