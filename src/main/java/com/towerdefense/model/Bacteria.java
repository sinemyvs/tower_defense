package com.towerdefense.model;

/**
 * Bakteri - Standart düşman
 * Uçmayan, standart can (50), zırhsız, standart hız (50)
 */
public class Bacteria extends Enemy {
    // Bakteri düşmanını oluşturur
    public Bacteria(String enemyId) {
        super(enemyId, 50, 0, 50, false);
    }
    
    // Bakteri öldürüldüğünde verilen ödülü döndürür
    @Override
    public int getReward() {
        return 10;
    }
    
    // Üsse ulaştığında verdiği hasarı döndürür
    @Override
    public int getBaseDamage() {
        return 5;
    }
    
    // Düşman tipini döndürür
    @Override
    public String getEnemyType() {
        return "Bakteri";
    }
}

