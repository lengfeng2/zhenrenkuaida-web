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
    private boolean gameRunning = false;
    private boolean gamePaused = false;
    
    private String winner = null;
    private int roundTimer = 99;
    private Timer roundTimerTimer;
    
    public GamePanel(MortalKombatGame game) {
        this.game = game;
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        
        initGame();
        initUI();
        
        gameTimer = new Timer(1000 / FPS, this);
    }
    
    private void initGame() {
        player1 = new Character("player1", 150, 300, true);
        player2 = new Character("player2", 750, 300, false);
        
        player1.setOpponent(player2);
        player2.setOpponent(player1);
        
        background = createBackground();
    }
    
    private void initUI() {
        player1HealthBar = new HealthBar("Player 1", 50, 30, 300, 25);
        player2HealthBar = new HealthBar("Player 2", 650, 30, 300, 25);
        
        player1EnergyBar = new EnergyBar(50, 65, 300, 15);
        player2EnergyBar = new EnergyBar(650, 65, 300, 15);
    }
    
    private BufferedImage createBackground() {
        BufferedImage bg = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = bg.createGraphics();
        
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
    
    public void startGame() {
        gameRunning = true;
        gameTimer.start();
        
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
            winner = "Player 1";
        } else if (player2.getHealth() > player1.getHealth()) {
            winner = "Player 2";
        } else {
            winner = "Draw";
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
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
            winner = "Player 2";
        } else if (player2.getHealth() <= 0) {
            winner = "Player 1";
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
        g2d.setFont(new Font("Arial", Font.BOLD, 60));
        String message = winner.equals("Draw") ? "平局!" : winner + " 获胜!";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(message)) / 2;
        g2d.drawString(message, x, getHeight() / 2);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        String restart = "按 R 键重新开始";
        fm = g2d.getFontMetrics();
        x = (getWidth() - fm.stringWidth(restart)) / 2;
        g2d.drawString(restart, x, getHeight() / 2 + 50);
    }
    
    private void drawControls(Graphics2D g2d) {
        g2d.setColor(new Color(255, 255, 255, 150));
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        
        String p1Controls = "Player 1: WASD移动, J拳, K踢, L防御, U必杀";
        String p2Controls = "Player 2: 方向键移动, 1拳, 2踢, 3防御, 0必杀";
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