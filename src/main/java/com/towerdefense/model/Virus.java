package com.towerdefense.model;

/**
 * Virüs - Uçan düşman
 * Hücre zarından içeri kolay giren, standart düşmanla aynı can (50), zırhsız, %50 daha fazla hız (75)
 */
public class Virus extends Enemy {
    // Virüs düşmanını oluşturur
    public Virus(String enemyId) {
        super(enemyId, 50, 0, 75, true);
    }
    
    // Virüs öldürüldüğünde verilen ödülü döndürür
    @Override
    public int getReward() {
        return 15;
    }
    
    // Üsse ulaştığında verdiği hasarı döndürür
    @Override
    public int getBaseDamage() {
        return 5;
    }
    
    // Düşman tipini döndürür
    @Override
    public String getEnemyType() {
        return "Virüs";
    }
}

