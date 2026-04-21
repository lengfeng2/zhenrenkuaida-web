package com.zhenrenkuaida;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class HealthBar {
    private String playerName;
    private int x, y;
    private int width, height;
    private int maxHealth;
    private int currentHealth;
    private boolean isPlayer1;
    
    private Color backgroundColor;
    private Color borderColor;
    private Color healthColor;
    private Color healthLowColor;
    private Color healthCriticalColor;
    
    private float damageFlash;
    
    private Font chineseFont;
    
    public HealthBar(String playerName, int x, int y, int width, int height, boolean isPlayer1) {
        this.playerName = playerName;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isPlayer1 = isPlayer1;
        
        this.maxHealth = 100;
        this.currentHealth = maxHealth;
        
        try {
            chineseFont = new Font("微软雅黑", Font.BOLD, 14);
        } catch (Exception e) {
            chineseFont = new Font("Dialog", Font.BOLD, 14);
        }
        
        this.backgroundColor = new Color(40, 40, 40, 200);
        this.borderColor = new Color(200, 200, 200);
        
        if (isPlayer1) {
            this.healthColor = new Color(200, 50, 50);
            this.healthLowColor = new Color(255, 150, 0);
            this.healthCriticalColor = new Color(255, 50, 0);
        } else {
            this.healthColor = new Color(50, 50, 200);
            this.healthLowColor = new Color(0, 150, 255);
            this.healthCriticalColor = new Color(0, 50, 255);
        }
        
        this.damageFlash = 0;
    }
    
    public void setHealth(int health) {
        if (health < currentHealth) {
            damageFlash = 1.0f;
        }
        this.currentHealth = Math.max(0, Math.min(maxHealth, health));
    }
    
    public int getHealth() {
        return currentHealth;
    }
    
    public int getMaxHealth() {
        return maxHealth;
    }
    
    public void reset() {
        currentHealth = maxHealth;
        damageFlash = 0;
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int arc = 10;
        RoundRectangle2D backgroundRect = new RoundRectangle2D.Float(x, y, width, height, arc, arc);
        
        g2d.setColor(backgroundColor);
        g2d.fill(backgroundRect);
        
        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(backgroundRect);
        
        float healthPercent = (float) currentHealth / maxHealth;
        int healthWidth = (int) (width * healthPercent);
        
        if (healthWidth > 0) {
            Color currentHealthColor;
            if (healthPercent <= 0.2f) {
                currentHealthColor = healthCriticalColor;
            } else if (healthPercent <= 0.5f) {
                currentHealthColor = healthLowColor;
            } else {
                currentHealthColor = healthColor;
            }
            
            if (damageFlash > 0) {
                int red = Math.min(255, currentHealthColor.getRed() + (int) (damageFlash * 100));
                currentHealthColor = new Color(
                    red,
                    currentHealthColor.getGreen(),
                    currentHealthColor.getBlue(),
                    currentHealthColor.getAlpha()
                );
                damageFlash -= 0.05f;
            }
            
            RoundRectangle2D healthRect;
            if (isPlayer1) {
                healthRect = new RoundRectangle2D.Float(x + 2, y + 2, healthWidth - 4, height - 4, arc - 2, arc - 2);
            } else {
                healthRect = new RoundRectangle2D.Float(
                    x + width - healthWidth + 2, 
                    y + 2, 
                    healthWidth - 4, 
                    height - 4, 
                    arc - 2, 
                    arc - 2
                );
            }
            
            GradientPaint gradient;
            if (isPlayer1) {
                gradient = new GradientPaint(
                    x, y, currentHealthColor,
                    x, y + height, currentHealthColor.darker()
                );
            } else {
                gradient = new GradientPaint(
                    x + width, y, currentHealthColor,
                    x + width, y + height, currentHealthColor.darker()
                );
            }
            
            g2d.setPaint(gradient);
            g2d.fill(healthRect);
            
            g2d.setColor(new Color(255, 255, 255, 50));
            RoundRectangle2D highlightRect = new RoundRectangle2D.Float(
                isPlayer1 ? x + 2 : x + width - healthWidth + 2,
                y + 2,
                healthWidth - 4,
                (height - 4) / 2,
                arc - 2,
                arc - 2
            );
            g2d.fill(highlightRect);
        }
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics fm = g2d.getFontMetrics();
        
        String healthText = currentHealth + "/" + maxHealth;
        int textX = isPlayer1 ? x + width - fm.stringWidth(healthText) - 10 : x + 10;
        int textY = y + height / 2 + fm.getAscent() / 2 - 2;
        
        g2d.setColor(Color.BLACK);
        g2d.drawString(healthText, textX + 1, textY + 1);
        g2d.setColor(Color.WHITE);
        g2d.drawString(healthText, textX, textY);
        
        g2d.setFont(chineseFont);
        fm = g2d.getFontMetrics();
        int nameX = isPlayer1 ? x + 10 : x + width - fm.stringWidth(playerName) - 10;
        int nameY = y - 8;
        
        g2d.setColor(isPlayer1 ? new Color(255, 100, 100) : new Color(100, 100, 255));
        g2d.drawString(playerName, nameX, nameY);
    }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }
}