package com.zhenrenkuaida;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements ActionListener {
    private MortalKombatGame game;
    private Timer gameTimer;
    private int FPS = 60;
    
    private Character player1;
    private Character player2;
    
    private HealthBar player1HealthBar;
    private HealthBar player2HealthBar;
    private EnergyBar player1EnergyBar;
    private EnergyBar player2EnergyBar;
    
    private BufferedImage background;
    private BufferedImage startScreenBackground;
    private boolean gameRunning = false;
    private boolean gamePaused = false;
    private boolean showStartScreen = true;
    
    private String winner = null;
    private int roundTimer = 99;
    private Timer roundTimerTimer;
    
    private float startScreenPulse = 0;
    
    private Font chineseFont;
    private Font chineseFontLarge;
    private Font chineseFontSmall;
    
    public GamePanel(MortalKombatGame game) {
        this.game = game;
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        
        initFonts();
        initGame();
        initUI();
        createStartScreenBackground();
        
        gameTimer = new Timer(1000 / FPS, this);
    }
    
    private void initFonts() {
        try {
            chineseFont = new Font("微软雅黑", Font.PLAIN, 12);
            chineseFontLarge = new Font("微软雅黑", Font.BOLD, 24);
            chineseFontSmall = new Font("微软雅黑", Font.PLAIN, 10);
        } catch (Exception e) {
            chineseFont = new Font("Dialog", Font.PLAIN, 12);
            chineseFontLarge = new Font("Dialog", Font.BOLD, 24);
            chineseFontSmall = new Font("Dialog", Font.PLAIN, 10);
        }
    }
    
    private void initGame() {
        player1 = new Character("player1", 150, 300, true);
        player2 = new Character("player2", 750, 300, false);
        
        player1.setOpponent(player2);
        player2.setOpponent(player1);
        
        background = createBackground();
    }
    
    private void initUI() {
        player1HealthBar = new HealthBar("玩家1", 50, 30, 300, 25, true);
        player2HealthBar = new HealthBar("玩家2", 650, 30, 300, 25, false);
        
        player1EnergyBar = new EnergyBar(50, 65, 300, 15, true);
        player2EnergyBar = new EnergyBar(650, 65, 300, 15, false);
    }
    
    private BufferedImage createBackground() {
        BufferedImage bg = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = bg.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        GradientPaint skyGradient = new GradientPaint(0, 0, new Color(20, 20, 60), 0, 400, new Color(60, 20, 40));
        g.setPaint(skyGradient);
        g.fillRect(0, 0, 1000, 400);
        
        g.setColor(new Color(40, 40, 40));
        g.fillRect(0, 400, 1000, 200);
        
        g.setColor(new Color(60, 60, 60));
        for (int i = 0; i < 1000; i += 50) {
            g.drawLine(i, 400, i, 600);
        }
        for (int i = 400; i < 600; i += 40) {
            g.drawLine(0, i, 1000, i);
        }
        
        g.setColor(Color.YELLOW);
        for (int i = 0; i < 50; i++) {
            int x = (int) (Math.random() * 1000);
            int y = (int) (Math.random() * 350);
            g.fillOval(x, y, 2, 2);
        }
        
        g.dispose();
        return bg;
    }
    
    private void createStartScreenBackground() {
        startScreenBackground = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = startScreenBackground.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        GradientPaint bgGradient = new GradientPaint(0, 0, new Color(10, 10, 30), 500, 300, new Color(40, 10, 20), true);
        g.setPaint(bgGradient);
        g.fillRect(0, 0, 1000, 600);
        
        for (int i = 0; i < 100; i++) {
            float alpha = (float) Math.random() * 0.8f;
            g.setColor(new Color(255, 200, 0, (int) (alpha * 255)));
            int x = (int) (Math.random() * 1000);
            int y = (int) (Math.random() * 600);
            int size = (int) (Math.random() * 4) + 1;
            g.fillOval(x, y, size, size);
        }
        
        g.setColor(new Color(200, 50, 50, 100));
        g.fillRect(0, 0, 200, 600);
        
        g.setColor(new Color(50, 50, 200, 100));
        g.fillRect(800, 0, 200, 600);
        
        g.dispose();
    }
    
    public void setShowStartScreen(boolean show) {
        this.showStartScreen = show;
    }
    
    public void startGame() {
        showStartScreen = false;
        gameRunning = true;
        gameTimer.start();
        
        roundTimer = 99;
        if (roundTimerTimer != null) {
            roundTimerTimer.stop();
        }
        roundTimerTimer = new Timer(1000, e -> {
            if (!gamePaused && gameRunning && winner == null && !showStartScreen) {
                roundTimer--;
                if (roundTimer <= 0) {
                    determineWinnerByTime();
                }
            }
        });
        roundTimerTimer.start();
    }
    
    public void stopGame() {
        gameRunning = false;
        gameTimer.stop();
        if (roundTimerTimer != null) {
            roundTimerTimer.stop();
        }
    }
    
    private void resetGame() {
        player1.reset();
        player2.reset();
        player1HealthBar.reset();
        player2HealthBar.reset();
        player1EnergyBar.reset();
        player2EnergyBar.reset();
        roundTimer = 99;
        winner = null;
    }
    
    private void determineWinnerByTime() {
        if (player1.getHealth() > player2.getHealth()) {
            winner = "玩家1";
        } else if (player2.getHealth() > player1.getHealth()) {
            winner = "玩家2";
        } else {
            winner = "平局";
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (showStartScreen) {
            startScreenPulse += 0.05f;
            repaint();
            return;
        }
        
        if (!gamePaused && gameRunning && winner == null) {
            updateGame();
        }
        repaint();
    }
    
    private void updateGame() {
        updatePlayer(player1, "player1");
        updatePlayer(player2, "player2");
        
        player1.update();
        player2.update();
        
        checkCollisions();
        checkWinCondition();
        
        updateEnergy();
    }
    
    private void updatePlayer(Character player, String playerId) {
        if (game.isKeyPressed(playerId, "left")) {
            player.moveLeft();
        }
        if (game.isKeyPressed(playerId, "right")) {
            player.moveRight();
        }
        if (game.isKeyPressed(playerId, "up")) {
            player.jump();
        }
        
        if (game.isKeyPressed(playerId, "punch")) {
            player.punch();
        }
        if (game.isKeyPressed(playerId, "kick")) {
            player.kick();
        }
        if (game.isKeyPressed(playerId, "block")) {
            player.block();
        }
        if (game.isKeyPressed(playerId, "special")) {
            player.specialAttack();
        }
    }
    
    private void checkCollisions() {
        if (player1.isAttacking() && player1.getHitbox().intersects(player2.getBodyBox())) {
            int damage = player1.getCurrentAttackDamage();
            if (player2.isBlocking()) {
                damage = damage / 3;
            }
            player2.takeDamage(damage);
            player2HealthBar.setHealth(player2.getHealth());
            
            if (player1.isSpecialAttacking()) {
                player1EnergyBar.setEnergy(0);
            }
        }
        
        if (player2.isAttacking() && player2.getHitbox().intersects(player1.getBodyBox())) {
            int damage = player2.getCurrentAttackDamage();
            if (player1.isBlocking()) {
                damage = damage / 3;
            }
            player1.takeDamage(damage);
            player1HealthBar.setHealth(player1.getHealth());
            
            if (player2.isSpecialAttacking()) {
                player2EnergyBar.setEnergy(0);
            }
        }
    }
    
    private void checkWinCondition() {
        if (player1.getHealth() <= 0) {
            winner = "玩家2";
        } else if (player2.getHealth() <= 0) {
            winner = "玩家1";
        }
    }
    
    private void updateEnergy() {
        if (player1.isAttacking() || player1.isHit()) {
            player1EnergyBar.addEnergy(2);
        }
        if (player2.isAttacking() || player2.isHit()) {
            player2EnergyBar.addEnergy(2);
        }
        
        player1.setEnergy(player1EnergyBar.getEnergy());
        player2.setEnergy(player2EnergyBar.getEnergy());
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (showStartScreen) {
            drawStartScreen(g2d);
            return;
        }
        
        g2d.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        
        player1HealthBar.draw(g2d);
        player2HealthBar.draw(g2d);
        player1EnergyBar.draw(g2d);
        player2EnergyBar.draw(g2d);
        
        drawRoundTimer(g2d);
        
        player1.draw(g2d);
        player2.draw(g2d);
        
        if (winner != null) {
            drawGameOver(g2d);
        }
        
        drawControls(g2d);
    }
    
    private void drawStartScreen(Graphics2D g2d) {
        g2d.drawImage(startScreenBackground, 0, 0, getWidth(), getHeight(), null);
        
        float alpha = 0.7f + (float) Math.sin(startScreenPulse) * 0.3f;
        
        g2d.setColor(new Color(255, 100, 50, (int) (alpha * 255)));
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 72));
        String title = "真人快打";
        FontMetrics fm = g2d.getFontMetrics();
        int titleX = (getWidth() - fm.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, 200);
        
        g2d.setColor(new Color(200, 200, 255));
        g2d.setFont(new Font("Arial", Font.BOLD, 36));
        String subtitle = "MORTAL KOMBAT";
        fm = g2d.getFontMetrics();
        int subX = (getWidth() - fm.stringWidth(subtitle)) / 2;
        g2d.drawString(subtitle, subX, 260);
        
        g2d.setColor(new Color(200, 50, 50));
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 20));
        String vs = "VS";
        fm = g2d.getFontMetrics();
        int vsX = (getWidth() - fm.stringWidth(vs)) / 2;
        g2d.drawString(vs, vsX, 350);
        
        g2d.setColor(new Color(255, 100, 100));
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 24));
        String p1 = "玩家1 (红色)";
        fm = g2d.getFontMetrics();
        g2d.drawString(p1, 100, 350);
        
        g2d.setColor(new Color(100, 100, 255));
        String p2 = "玩家2 (蓝色)";
        g2d.drawString(p2, getWidth() - 100 - fm.stringWidth(p2), 350);
        
        float flashAlpha = 0.5f + (float) Math.sin(startScreenPulse * 2) * 0.5f;
        g2d.setColor(new Color(255, 255, 0, (int) (flashAlpha * 255)));
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 28));
        String start = "按 空格键 或 回车键 开始游戏";
        fm = g2d.getFontMetrics();
        int startX = (getWidth() - fm.stringWidth(start)) / 2;
        g2d.drawString(start, startX, 450);
        
        g2d.setColor(new Color(200, 200, 200));
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        String help = "按 F1 查看键位设置  |  按 F11 切换全屏";
        fm = g2d.getFontMetrics();
        int helpX = (getWidth() - fm.stringWidth(help)) / 2;
        g2d.drawString(help, helpX, 520);
    }
    
    private void drawRoundTimer(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 36));
        String timerText = String.format("%02d", roundTimer);
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(timerText)) / 2;
        g2d.drawString(timerText, x, 60);
    }
    
    private void drawGameOver(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        g2d.setColor(Color.RED);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 60));
        String message = winner.equals("平局") ? "平局!" : winner + " 获胜!";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(message)) / 2;
        g2d.drawString(message, x, getHeight() / 2);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 24));
        String restart = "按 R 键重新开始";
        fm = g2d.getFontMetrics();
        x = (getWidth() - fm.stringWidth(restart)) / 2;
        g2d.drawString(restart, x, getHeight() / 2 + 50);
    }
    
    private void drawControls(Graphics2D g2d) {
        g2d.setColor(new Color(255, 255, 255, 150));
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        String p1Controls = "玩家1: WASD移动, J拳, K踢, L防御, U必杀";
        String p2Controls = "玩家2: 方向键移动, 1拳, 2踢, 3防御, 0必杀";
        String otherControls = "F11: 全屏切换, F1: 键位设置, R: 重置游戏";
        
        g2d.drawString(p1Controls, 10, getHeight() - 50);
        g2d.drawString(p2Controls, 10, getHeight() - 35);
        g2d.drawString(otherControls, 10, getHeight() - 20);
    }
    
    public void setGamePaused(boolean paused) {
        this.gamePaused = paused;
    }
    
    public void resetGameAction() {
        resetGame();
        if (roundTimerTimer != null) {
            roundTimerTimer.stop();
        }
        roundTimer = 99;
        roundTimerTimer = new Timer(1000, e -> {
            if (!gamePaused && gameRunning && winner == null) {
                roundTimer--;
                if (roundTimer <= 0) {
                    determineWinnerByTime();
                }
            }
        });
        roundTimerTimer.start();
    }
}