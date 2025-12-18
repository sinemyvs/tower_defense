package com.towerdefense.model;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Antikor Jeneratörü - Bağışıklık sisteminin antikor üretim kulesi
 * - Tüm düşman türlerine aynı hasar verir
 * - Düşmanları 3 saniye boyunca %50 yavaşlatır (protein bağlanması)
 * - Her 2 saniyede bir atış yapar
 * - Maliyet: 70 bağışıklık parçacığı
 */
public class AntibodyGenerator extends Tower {
    // Antikor jeneratör kulesini oluşturur
    public AntibodyGenerator(String towerId, double x, double y) {
        super(towerId, x, y, 180, 10, 0.5, 70);
    }
    
    // Düşmanın hedeflenip hedeflenemeyeceğini kontrol eder (tüm düşmanları hedefleyebilir)
    @Override
    public boolean canTarget(Enemy enemy) {
        return true; // Can target all enemy types
    }
    
    // Düşmana verilecek hasarı hesaplar
    @Override
    public double calculateDamage(Enemy enemy) {
        // Tüm düşman türlerine aynı hasar
        double armor = enemy.getArmorRating();
        double netDamage = baseDamage * (1 - (armor / (armor + 100.0)));
        return netDamage;
    }
    
    // Düşmanı %50 yavaşlatır (3 saniye)
    @Override
    public void applyEffect(Enemy enemy, double currentTime) {
        // Düşmanı 3 saniye boyunca %50 yavaşlat
        enemy.applySlow(0.5, 3000, currentTime);
    }
    
    // Üsse en yakın düşmanı hedef seçer
    @Override
    public Enemy selectTarget(List<Enemy> enemies, double baseX, double baseY) {
        List<Enemy> inRange = enemies.stream()
            .filter(e -> e.isAlive() && isInRange(e) && canTarget(e))
            .collect(Collectors.toList());
        
        if (inRange.isEmpty()) {
            return null;
        }
        
        // Üsse en yakın düşmanı seç
        Enemy closestToBase = null;
        double minDistToBase = Double.MAX_VALUE;
        
        for (Enemy enemy : inRange) {
            double dx = baseX - enemy.getX();
            double dy = baseY - enemy.getY();
            double distToBase = Math.sqrt(dx * dx + dy * dy);
            
            if (distToBase < minDistToBase) {
                minDistToBase = distToBase;
                closestToBase = enemy;
            }
        }
        
        return closestToBase;
    }
    
    // Kule tipini döndürür
    @Override
    public String getTowerType() {
        return "AntikorJeneratörü";
    }
}

