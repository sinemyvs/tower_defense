package com.towerdefense.model;

import java.util.List;

/**
 * Abstract base class for all tower types.
 * Implements encapsulation, inheritance, and polymorphism principles.
 */
public abstract class Tower {
    protected String towerId;
    protected double x, y;
    protected double range;
    protected double baseDamage;
    protected double fireRate; // shots per second
    protected double lastFireTime;
    protected int cost;
    
    // Kuleyi oluşturur
    public Tower(String towerId, double x, double y, double range, double baseDamage, double fireRate, int cost) {
        this.towerId = towerId;
        this.x = x;
        this.y = y;
        this.range = range;
        this.baseDamage = baseDamage;
        this.fireRate = fireRate;
        this.lastFireTime = 0;
        this.cost = cost;
    }
    
    // Soyut metodlar - polimorfizm
    public abstract boolean canTarget(Enemy enemy);
    public abstract double calculateDamage(Enemy enemy);
    public abstract void applyEffect(Enemy enemy, double currentTime);
    public abstract Enemy selectTarget(List<Enemy> enemies, double baseX, double baseY);
    public abstract String getTowerType();
    
    // Kulenin ateş edip edemeyeceğini kontrol eder
    public boolean canFire(double currentTime) {
        return (currentTime - lastFireTime) >= (1000.0 / fireRate);
    }
    
    // Düşmana olan mesafeyi hesaplar
    public double distanceTo(Enemy enemy) {
        double dx = x - enemy.getX();
        double dy = y - enemy.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    // Düşmanın menzil içinde olup olmadığını kontrol eder
    public boolean isInRange(Enemy enemy) {
        return distanceTo(enemy) <= range;
    }
    
    // Kule ateş eder ve son ateş zamanını günceller
    public void fire(double currentTime) {
        this.lastFireTime = currentTime;
    }
    
    // Getter ve Setter metodları - kapsülleme
    public String getTowerId() { return towerId; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getRange() { return range; }
    public double getBaseDamage() { return baseDamage; }
    public int getCost() { return cost; }
}






