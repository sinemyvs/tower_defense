package com.towerdefense.model;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Makrofaj Kulesi - Bağışıklık sisteminin fagositik hücresi
 * - Zırhlı süperbakterilere %50 daha az hasar verir (kalın hücre duvarı)
 * - Her 1 saniyede bir atış yapar
 * - Hücre merkezine en yakın düşmanı hedefler
 * - Maliyet: 50 bağışıklık parçacığı
 */
public class MacrophageTower extends Tower {
    // Makrofaj kulesini oluşturur
    public MacrophageTower(String towerId, double x, double y) {
        super(towerId, x, y, 150, 20, 1.0, 50);
    }
    
    // Düşmanın hedeflenip hedeflenemeyeceğini kontrol eder
    @Override
    public boolean canTarget(Enemy enemy) {
        return true; // Can target all enemy types
    }
    
    // Düşmana verilecek hasarı hesaplar (zırhlı düşmanlara %50 daha az)
    @Override
    public double calculateDamage(Enemy enemy) {
        double damage = baseDamage;
        
        // Zırhlı düşmanlara %50 daha az hasar
        if (enemy instanceof ArmoredSuperbacteria) {
            damage *= 0.5;
        }
        
        // Zırh formülünü uygula: Net_Hasar = Kule_Hasarı * (1 - (Zırh / (Zırh + 100.0)))
        double armor = enemy.getArmorRating();
        double netDamage = damage * (1 - (armor / (armor + 100.0)));
        
        return netDamage;
    }
    
    // Düşmana özel efekt uygular
    @Override
    public void applyEffect(Enemy enemy, double currentTime) {
        // Özel efekt yok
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
        return "MakrofajKulesi";
    }
}

