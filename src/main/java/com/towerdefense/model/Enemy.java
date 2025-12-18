package com.towerdefense.model;

/**
 * Abstract base class for all enemy types in the Microscopic World: Cell Battle game.
 * Implements encapsulation, inheritance, and polymorphism principles.
 */
public abstract class Enemy {
    protected String enemyId;
    protected double shieldIntegrity; // can
    protected double maxShieldIntegrity;
    protected double armorRating; // zırh
    protected double velocity; // hız
    protected double x, y;
    protected double pathProgress; // 0.0 to 1.0 along the path
    protected boolean isFlying;
    protected boolean isSlowed;
    protected double slowEndTime;
    protected double slowAmount; // 0.5 for 50% slow
    
    // Düşmanı oluşturur
    public Enemy(String enemyId, double shieldIntegrity, double armorRating, double velocity, boolean isFlying) {
        this.enemyId = enemyId;
        this.maxShieldIntegrity = shieldIntegrity;
        this.shieldIntegrity = shieldIntegrity;
        this.armorRating = armorRating;
        this.velocity = velocity;
        this.isFlying = isFlying;
        this.pathProgress = 0.0;
        this.isSlowed = false;
        this.slowAmount = 0.0;
    }
    
    // Soyut metodlar - polimorfizm
    public abstract int getReward();
    public abstract int getBaseDamage();
    public abstract String getEnemyType();
    
    // Düşmana hasar verir
    public void takeDamage(double damage) {
        shieldIntegrity -= damage;
        if (shieldIntegrity < 0) {
            shieldIntegrity = 0;
        }
    }
    
    // Düşmanı yavaşlatır
    public void applySlow(double slowPercent, double duration, double currentTime) {
        this.isSlowed = true;
        this.slowAmount = slowPercent;
        this.slowEndTime = currentTime + duration;
    }
    
    // Yavaşlatma efektini günceller
    public void updateSlow(double currentTime) {
        if (isSlowed && currentTime >= slowEndTime) {
            isSlowed = false;
            slowAmount = 0.0;
        }
    }
    
    // Yavaşlatma etkisiyle birlikte efektif hızı döndürür
    public double getEffectiveVelocity() {
        if (isSlowed) {
            return velocity * (1 - slowAmount);
        }
        return velocity;
    }
    
    // Düşmanın hayatta olup olmadığını kontrol eder
    public boolean isAlive() {
        return shieldIntegrity > 0;
    }
    
    // Düşmanın üsse ulaşıp ulaşmadığını kontrol eder
    public boolean hasReachedBase() {
        return pathProgress >= 1.0;
    }
    
    // Düşmanı yol üzerinde hareket ettirir
    public void move(double deltaTime, double totalPathLength) {
        double effectiveVel = getEffectiveVelocity();
        // Sadece ilerlemeye değil, yol uzunluğuna göre hareket et
        // deltaTime milisaniye cinsinden, hız saniyede piksel cinsinden
        // Dönüşüm: (piksel/saniye) * (milisaniye) / 1000 = piksel
        double distanceMoved = (effectiveVel * deltaTime) / 1000.0;
        double progressIncrement = distanceMoved / totalPathLength;
        pathProgress += progressIncrement;
        if (pathProgress > 1.0) {
            pathProgress = 1.0;
        }
    }
    
    // Getter ve Setter metodları - kapsülleme
    public String getEnemyId() { return enemyId; }
    public double getShieldIntegrity() { return shieldIntegrity; }
    public double getMaxShieldIntegrity() { return maxShieldIntegrity; }
    public double getArmorRating() { return armorRating; }
    public double getVelocity() { return velocity; }
    public double getX() { return x; }
    public double getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public double getPathProgress() { return pathProgress; }
    public void setPathProgress(double progress) { this.pathProgress = progress; }
    public boolean isFlying() { return isFlying; }
    public boolean isSlowed() { return isSlowed; }
}

