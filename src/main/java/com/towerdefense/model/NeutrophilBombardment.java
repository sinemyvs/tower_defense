package com.towerdefense.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Nötrofil Bombardımanı - Bağışıklık sisteminin granülosit hücresi
 * - Virüsleri hedefleyemez (hücre zarından içeri girmiş)
 * - Her 3 saniyede bir atış yapar
 * - Alan hasarı (50 piksel yarıçap) - enzim salınımı
 * - Maliyet: 75 bağışıklık parçacığı
 */
public class NeutrophilBombardment extends Tower {
    private static final double AOE_RADIUS = 50.0;
    
    // Nötrofil bombardıman kulesini oluşturur
    public NeutrophilBombardment(String towerId, double x, double y) {
        super(towerId, x, y, 200, 30, 1.0/3.0, 75); // 1 shot per 3 seconds = 1/3 shots per second
    }
    
    // Düşmanın hedeflenip hedeflenemeyeceğini kontrol eder (virüsleri hedefleyemez)
    @Override
    public boolean canTarget(Enemy enemy) {
        return !enemy.isFlying(); // Uçan düşmanları hedefleyemez
    }
    
    // Düşmana verilecek hasarı hesaplar
    @Override
    public double calculateDamage(Enemy enemy) {
        // Tüm uçmayan düşmanlara aynı hasar
        double armor = enemy.getArmorRating();
        double netDamage = baseDamage * (1 - (armor / (armor + 100.0)));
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
    
    // Alan hasarı kapsamındaki düşmanları döndürür
    public List<Enemy> getAOEEnemies(Enemy primaryTarget, List<Enemy> allEnemies) {
        List<Enemy> aoeEnemies = new ArrayList<>();
        
        for (Enemy enemy : allEnemies) {
            if (enemy.isAlive() && !enemy.isFlying() && enemy != primaryTarget) {
                double dx = primaryTarget.getX() - enemy.getX();
                double dy = primaryTarget.getY() - enemy.getY();
                double dist = Math.sqrt(dx * dx + dy * dy);
                
                if (dist <= AOE_RADIUS) {
                    aoeEnemies.add(enemy);
                }
            }
        }
        
        return aoeEnemies;
    }
    
    // Kule tipini döndürür
    @Override
    public String getTowerType() {
        return "NötrofilBombardımanı";
    }
}

