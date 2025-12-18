package com.towerdefense.gui;

/**
 * Represents a visual projectile/beam effect when a tower fires
 */
public class ProjectileEffect {
    public enum EffectType {
        PHAGOCYTOSIS_BEAM,
        ENZYMATIC_GRENADE,
        ANTIBODY_BINDING
    }
    
    private EffectType type;
    private double startX, startY;
    private double endX, endY;
    private double currentX, currentY; // For moving projectiles
    private double lifetime; // Total lifetime in milliseconds
    private double age; // Current age in milliseconds
    private boolean isMoving; // Whether this effect moves (plasma) or is instant (laser/ion)
    
    // Mermi efektini oluşturur
    public ProjectileEffect(EffectType type, double startX, double startY, double endX, double endY, double lifetime) {
        this.type = type;
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.currentX = startX;
        this.currentY = startY;
        this.lifetime = lifetime;
        this.age = 0;
        this.isMoving = (type == EffectType.ENZYMATIC_GRENADE);
    }
    
    // Mermi efektini günceller ve yaşam süresini kontrol eder
    public boolean update(double deltaTime) {
        age += deltaTime;
        
        if (isMoving) {
            // Mermiyi hedefe doğru hareket ettir
            double dx = endX - startX;
            double dy = endY - startY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            double speed = distance / lifetime; // pixels per millisecond
            
            if (distance > 0) {
                double progress = Math.min(age / lifetime, 1.0);
                currentX = startX + dx * progress;
                currentY = startY + dy * progress;
            }
        }
        
        return age < lifetime;
    }
    
    public EffectType getType() { return type; }
    public double getStartX() { return startX; }
    public double getStartY() { return startY; }
    public double getEndX() { return endX; }
    public double getEndY() { return endY; }
    public double getCurrentX() { return currentX; }
    public double getCurrentY() { return currentY; }
    public double getAge() { return age; }
    public double getLifetime() { return lifetime; }
    public boolean isMoving() { return isMoving; }
    public double getProgress() { return age / lifetime; }
}




