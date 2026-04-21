package com.zhenrenkuaida;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class EnergyBar {
    private int x, y;
    private int width, height;
    private int maxEnergy;
    private int currentEnergy;
    private boolean isFull;
    private float pulsePhase;
    
    private Color backgroundColor;
    private Color borderColor;
    private Color energyColor;
    private Color energyFullColor;
    
    private boolean isPlayer1;
    private Font chineseFont;
    
    public EnergyBar(int x, int y, int width, int height, boolean isPlayer1) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isPlayer1 = isPlayer1;
        
        this.maxEnergy = 100;
        this.currentEnergy = 0;
        this.isFull = false;
        this.pulsePhase = 0;
        
        try {
            chineseFont = new Font("微软雅黑", Font.BOLD, 10);
        } catch (Exception e) {
            chineseFont = new Font("Dialog", Font.BOLD, 10);
        }
        
        this.backgroundColor = new Color(30, 30, 30, 180);
        this.borderColor = new Color(150, 150, 150);
        this.energyColor = new Color(255, 200, 0);
        this.energyFullColor = new Color(255, 150, 0);
    }
    
    public void setEnergy(int energy) {
        this.currentEnergy = Math.max(0, Math.min(maxEnergy, energy));
        this.isFull = currentEnergy >= maxEnergy;
    }
    
    public void addEnergy(int amount) {
        setEnergy(currentEnergy + amount);
    }
    
    public int getEnergy() {
        return currentEnergy;
    }
    
    public int getMaxEnergy() {
        return maxEnergy;
    }
    
    public boolean isFull() {
        return isFull;
    }
    
    public void reset() {
        currentEnergy = 0;
        isFull = false;
        pulsePhase = 0;
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        pulsePhase += 0.1f;
        
        int arc = 8;
        RoundRectangle2D backgroundRect = new RoundRectangle2D.Float(x, y, width, height, arc, arc);
        
        g2d.setColor(backgroundColor);
        g2d.fill(backgroundRect);
        
        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.draw(backgroundRect);
        
        float energyPercent = (float) currentEnergy / maxEnergy;
        int energyWidth = (int) (width * energyPercent);
        
        if (energyWidth > 0) {
            Color currentEnergyColor = isFull ? energyFullColor : energyColor;
            
            if (isFull) {
                float brightness = 0.7f + (float) Math.sin(pulsePhase) * 0.3f;
                currentEnergyColor = new Color(
                    Math.min(255, (int) (currentEnergyColor.getRed() * brightness)),
                    Math.min(255, (int) (currentEnergyColor.getGreen() * brightness)),
                    currentEnergyColor.getBlue()
                );
            }
            
            RoundRectangle2D energyRect;
            if (isPlayer1) {
                energyRect = new RoundRectangle2D.Float(x + 1, y + 1, energyWidth - 2, height - 2, arc - 2, arc - 2);
            } else {
                energyRect = new RoundRectangle2D.Float(
                    x + width - energyWidth + 1,
                    y + 1,
                    energyWidth - 2,
                    height - 2,
                    arc - 2,
                    arc - 2
                );
            }
            
            GradientPaint gradient = new GradientPaint(
                x, y, currentEnergyColor,
                x, y + height, currentEnergyColor.darker()
            );
            
            g2d.setPaint(gradient);
            g2d.fill(energyRect);
            
            g2d.setColor(new Color(255, 255, 255, 40));
            RoundRectangle2D highlightRect = new RoundRectangle2D.Float(
                isPlayer1 ? x + 1 : x + width - energyWidth + 1,
                y + 1,
                energyWidth - 2,
                (height - 2) / 2,
                arc - 2,
                arc - 2
            );
            g2d.fill(highlightRect);
        }
        
        if (isFull) {
            float alpha = 0.3f + (float) Math.sin(pulsePhase) * 0.2f;
            g2d.setColor(new Color(255, 200, 0, (int) (alpha * 255)));
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(backgroundRect);
        }
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        FontMetrics fm = g2d.getFontMetrics();
        
        String energyText = currentEnergy + "/" + maxEnergy;
        int textX = isPlayer1 ? x + width - fm.stringWidth(energyText) - 8 : x + 8;
        int textY = y + height / 2 + fm.getAscent() / 2 - 1;
        
        g2d.setColor(Color.BLACK);
        g2d.drawString(energyText, textX + 1, textY + 1);
        g2d.setColor(Color.WHITE);
        g2d.drawString(energyText, textX, textY);
        
        if (isFull) {
            g2d.setFont(chineseFont);
            fm = g2d.getFontMetrics();
            String readyText = "必杀就绪!";
            int readyX = isPlayer1 ? x + 8 : x + width - fm.stringWidth(readyText) - 8;
            int readyY = y - 5;
            
            float pulse = (float) Math.sin(pulsePhase * 2);
            Color textColor = new Color(
                255,
                150 + (int) (pulse * 100),
                0
            );
            
            g2d.setColor(textColor);
            g2d.drawString(readyText, readyX, readyY);
        }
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