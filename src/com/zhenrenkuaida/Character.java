package com.zhenrenkuaida;

import java.awt.*;
import java.awt.geom.Rectangle2D;

public class Character {
    private String id;
    private double x, y;
    private double vx, vy;
    private boolean facingRight;
    
    private int health;
    private int maxHealth;
    private int energy;
    private int maxEnergy;
    
    private Character opponent;
    
    private boolean isJumping;
    private boolean isAttacking;
    private boolean isSpecialAttacking;
    private boolean isBlocking;
    private boolean isHit;
    private boolean isDying;
    
    private String currentAction;
    private int actionFrame;
    private int actionDuration;
    
    private int attackType;
    private int attackDamage;
    private Rectangle2D.Double hitbox;
    
    private static final double GRAVITY = 0.8;
    private static final double GROUND_Y = 380;
    private static final double MOVE_SPEED = 5;
    private static final double JUMP_FORCE = -15;
    
    private static final int WIDTH = 60;
    private static final int HEIGHT = 100;
    
    private Color bodyColor;
    private Color outlineColor;
    
    public Character(String id, double x, double y, boolean facingRight) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.facingRight = facingRight;
        
        this.maxHealth = 100;
        this.maxEnergy = 100;
        this.health = maxHealth;
        this.energy = 0;
        
        this.vx = 0;
        this.vy = 0;
        this.isJumping = false;
        this.isAttacking = false;
        this.isSpecialAttacking = false;
        this.isBlocking = false;
        this.isHit = false;
        this.isDying = false;
        
        this.currentAction = "idle";
        this.actionFrame = 0;
        this.actionDuration = 0;
        
        this.hitbox = new Rectangle2D.Double();
        
        if ("player1".equals(id)) {
            this.bodyColor = new Color(200, 50, 50);
            this.outlineColor = new Color(150, 30, 30);
        } else {
            this.bodyColor = new Color(50, 50, 200);
            this.outlineColor = new Color(30, 30, 150);
        }
    }
    
    public void setOpponent(Character opponent) {
        this.opponent = opponent;
    }
    
    public void reset() {
        this.x = "player1".equals(id) ? 150 : 750;
        this.y = 300;
        this.health = maxHealth;
        this.energy = 0;
        this.vx = 0;
        this.vy = 0;
        this.isJumping = false;
        this.isAttacking = false;
        this.isSpecialAttacking = false;
        this.isBlocking = false;
        this.isHit = false;
        this.isDying = false;
        this.currentAction = "idle";
        this.actionFrame = 0;
        this.facingRight = "player1".equals(id);
    }
    
    public void moveLeft() {
        if (!isAttacking && !isSpecialAttacking && !isDying) {
            vx = -MOVE_SPEED;
            facingRight = false;
            currentAction = "walk";
        }
    }
    
    public void moveRight() {
        if (!isAttacking && !isSpecialAttacking && !isDying) {
            vx = MOVE_SPEED;
            facingRight = true;
            currentAction = "walk";
        }
    }
    
    public void jump() {
        if (!isJumping && !isAttacking && !isSpecialAttacking && !isDying) {
            vy = JUMP_FORCE;
            isJumping = true;
            currentAction = "jump";
        }
    }
    
    public void punch() {
        if (!isAttacking && !isSpecialAttacking && !isDying && !isBlocking) {
            isAttacking = true;
            attackType = 1;
            attackDamage = 8;
            currentAction = "punch";
            actionFrame = 0;
            actionDuration = 20;
            updateHitbox();
        }
    }
    
    public void kick() {
        if (!isAttacking && !isSpecialAttacking && !isDying && !isBlocking) {
            isAttacking = true;
            attackType = 2;
            attackDamage = 12;
            currentAction = "kick";
            actionFrame = 0;
            actionDuration = 25;
            updateHitbox();
        }
    }
    
    public void block() {
        if (!isAttacking && !isSpecialAttacking && !isDying) {
            isBlocking = true;
            currentAction = "block";
            vx = 0;
        }
    }
    
    public void specialAttack() {
        if (energy >= maxEnergy && !isAttacking && !isSpecialAttacking && !isDying && !isBlocking) {
            isSpecialAttacking = true;
            isAttacking = true;
            attackType = 3;
            attackDamage = 25;
            currentAction = "special";
            actionFrame = 0;
            actionDuration = 40;
            updateHitbox();
        }
    }
    
    public void takeDamage(int damage) {
        if (!isDying) {
            health -= damage;
            isHit = true;
            
            if (health <= 0) {
                health = 0;
                isDying = true;
                currentAction = "die";
                actionFrame = 0;
                actionDuration = 60;
            }
            
            vx = facingRight ? -8 : 8;
        }
    }
    
    private void updateHitbox() {
        double hitboxX, hitboxY, hitboxWidth, hitboxHeight;
        
        if (attackType == 1) {
            hitboxWidth = 40;
            hitboxHeight = 30;
            hitboxY = y + 20;
        } else if (attackType == 2) {
            hitboxWidth = 50;
            hitboxHeight = 35;
            hitboxY = y + 50;
        } else {
            hitboxWidth = 100;
            hitboxHeight = 80;
            hitboxY = y;
        }
        
        if (facingRight) {
            hitboxX = x + WIDTH;
        } else {
            hitboxX = x - hitboxWidth;
        }
        
        hitbox.setRect(hitboxX, hitboxY, hitboxWidth, hitboxHeight);
    }
    
    public void update() {
        if (isDying) {
            actionFrame++;
            if (actionFrame >= actionDuration) {
                isDying = false;
            }
            return;
        }
        
        if (isAttacking) {
            actionFrame++;
            if (actionFrame >= actionDuration) {
                isAttacking = false;
                isSpecialAttacking = false;
                currentAction = "idle";
                hitbox.setRect(0, 0, 0, 0);
            }
        }
        
        if (!isBlocking) {
            x += vx;
            vx *= 0.8;
            if (Math.abs(vx) < 0.5) {
                vx = 0;
            }
        } else {
            isBlocking = false;
        }
        
        if (isJumping) {
            vy += GRAVITY;
            y += vy;
        }
        
        if (y >= GROUND_Y) {
            y = GROUND_Y;
            vy = 0;
            isJumping = false;
        }
        
        x = Math.max(0, Math.min(940, x));
        
        if (!isAttacking && !isSpecialAttacking && !isJumping && !isHit) {
            if (Math.abs(vx) > 0.5) {
                currentAction = "walk";
            } else {
                currentAction = "idle";
            }
        }
        
        isHit = false;
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setStroke(new BasicStroke(2));
        
        if (isDying) {
            drawDying(g2d);
            return;
        }
        
        if (isHit) {
            g2d.setColor(Color.WHITE);
        } else {
            g2d.setColor(bodyColor);
        }
        
        double scaleX = facingRight ? 1 : -1;
        double centerX = x + WIDTH / 2;
        
        g2d.translate(centerX, y);
        g2d.scale(scaleX, 1);
        g2d.translate(-WIDTH / 2, 0);
        
        drawBody(g2d);
        drawHead(g2d);
        drawArms(g2d);
        drawLegs(g2d);
        
        if (isBlocking) {
            drawBlockEffect(g2d);
        }
        
        if (isSpecialAttacking) {
            drawSpecialEffect(g2d);
        }
        
        g2d.translate(WIDTH / 2, 0);
        g2d.scale(scaleX, 1);
        g2d.translate(-centerX, -y);
    }
    
    private void drawBody(Graphics2D g2d) {
        g2d.setColor(isHit ? Color.WHITE : bodyColor);
        g2d.fillRoundRect(15, 30, 30, 45, 10, 10);
        
        g2d.setColor(outlineColor);
        g2d.drawRoundRect(15, 30, 30, 45, 10, 10);
    }
    
    private void drawHead(Graphics2D g2d) {
        g2d.setColor(isHit ? Color.WHITE : new Color(255, 200, 150));
        g2d.fillOval(18, 0, 24, 30);
        
        g2d.setColor(outlineColor);
        g2d.drawOval(18, 0, 24, 30);
        
        g2d.setColor(Color.BLACK);
        if (facingRight) {
            g2d.fillOval(32, 10, 4, 4);
        } else {
            g2d.fillOval(24, 10, 4, 4);
        }
    }
    
    private void drawArms(Graphics2D g2d) {
        int armY = 35;
        int armLength = 20;
        
        if (currentAction.equals("punch")) {
            armLength = 40;
            g2d.setColor(isHit ? Color.WHITE : bodyColor);
            g2d.fillRect(45, armY, armLength, 8);
            g2d.setColor(outlineColor);
            g2d.drawRect(45, armY, armLength, 8);
            
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(50 + armLength, armY + 4, 65 + armLength, armY + 4);
            g2d.setStroke(new BasicStroke(2));
        } else {
            g2d.setColor(isHit ? Color.WHITE : bodyColor);
            g2d.fillRect(45, armY, armLength, 8);
            g2d.setColor(outlineColor);
            g2d.drawRect(45, armY, armLength, 8);
        }
        
        g2d.setColor(isHit ? Color.WHITE : bodyColor);
        g2d.fillRect(-5, armY, 20, 8);
        g2d.setColor(outlineColor);
        g2d.drawRect(-5, armY, 20, 8);
    }
    
    private void drawLegs(Graphics2D g2d) {
        int legY = 75;
        int legLength = 25;
        
        if (currentAction.equals("kick")) {
            g2d.setColor(isHit ? Color.WHITE : bodyColor);
            g2d.fillRect(15, legY, 12, legLength);
            g2d.setColor(outlineColor);
            g2d.drawRect(15, legY, 12, legLength);
            
            g2d.setColor(isHit ? Color.WHITE : bodyColor);
            g2d.fillRect(33, legY + 5, 35, 10);
            g2d.setColor(outlineColor);
            g2d.drawRect(33, legY + 5, 35, 10);
            
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(70, legY + 10, 85, legY + 10);
            g2d.setStroke(new BasicStroke(2));
        } else if (currentAction.equals("walk")) {
            int offset = (int) (Math.sin(actionFrame * 0.5) * 5);
            g2d.setColor(isHit ? Color.WHITE : bodyColor);
            g2d.fillRect(15, legY, 12, legLength + offset);
            g2d.fillRect(33, legY, 12, legLength - offset);
            g2d.setColor(outlineColor);
            g2d.drawRect(15, legY, 12, legLength + offset);
            g2d.drawRect(33, legY, 12, legLength - offset);
        } else {
            g2d.setColor(isHit ? Color.WHITE : bodyColor);
            g2d.fillRect(15, legY, 12, legLength);
            g2d.fillRect(33, legY, 12, legLength);
            g2d.setColor(outlineColor);
            g2d.drawRect(15, legY, 12, legLength);
            g2d.drawRect(33, legY, 12, legLength);
        }
    }
    
    private void drawBlockEffect(Graphics2D g2d) {
        g2d.setColor(new Color(100, 150, 255, 100));
        g2d.fillRoundRect(10, 20, 40, 60, 15, 15);
        
        g2d.setColor(new Color(150, 200, 255));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(10, 20, 40, 60, 15, 15);
        g2d.setStroke(new BasicStroke(2));
    }
    
    private void drawSpecialEffect(Graphics2D g2d) {
        float alpha = 0.3f + (float) Math.sin(actionFrame * 0.3) * 0.2f;
        int alphaInt = (int) (alpha * 255);
        g2d.setColor(new Color(255, 100, 0, alphaInt));
        g2d.fillOval(-20, -20, 100, 140);
        
        g2d.setColor(new Color(255, 200, 0, alphaInt));
        g2d.fillOval(-10, -10, 80, 120);
        
        g2d.setColor(Color.YELLOW);
        for (int i = 0; i < 5; i++) {
            int angle = (actionFrame * 10 + i * 72) % 360;
            double rad = Math.toRadians(angle);
            int sparkX = (int) (30 + Math.cos(rad) * 50);
            int sparkY = (int) (50 + Math.sin(rad) * 60);
            g2d.fillOval(sparkX - 3, sparkY - 3, 6, 6);
        }
    }
    
    private void drawDying(Graphics2D g2d) {
        float alpha = 1.0f - (float) actionFrame / actionDuration;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        
        g2d.setColor(bodyColor);
        g2d.fillRoundRect(15, 30 + actionFrame, 30, 45, 10, 10);
        g2d.fillOval(18, actionFrame, 24, 30);
        
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }
    
    public Rectangle2D.Double getBodyBox() {
        return new Rectangle2D.Double(x, y, WIDTH, HEIGHT);
    }
    
    public Rectangle2D.Double getHitbox() {
        return hitbox;
    }
    
    public int getHealth() {
        return health;
    }
    
    public int getMaxHealth() {
        return maxHealth;
    }
    
    public void setEnergy(int energy) {
        this.energy = Math.min(maxEnergy, energy);
    }
    
    public int getEnergy() {
        return energy;
    }
    
    public int getMaxEnergy() {
        return maxEnergy;
    }
    
    public boolean isAttacking() {
        return isAttacking;
    }
    
    public boolean isSpecialAttacking() {
        return isSpecialAttacking;
    }
    
    public boolean isBlocking() {
        return isBlocking;
    }
    
    public boolean isHit() {
        return isHit;
    }
    
    public int getCurrentAttackDamage() {
        return attackDamage;
    }
}