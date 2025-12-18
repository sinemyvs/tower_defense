package com.towerdefense.model;

/**
 * Zırhlı Süperbakteri - Zırhlı düşman
 * Uçmayan, %50 daha fazla can (75), kalın hücre duvarlı zırh (100), %50 daha az hız (25)
 */
public class ArmoredSuperbacteria extends Enemy {
    // Zırhlı süperbakteri düşmanını oluşturur
    public ArmoredSuperbacteria(String enemyId) {
        super(enemyId, 75, 100, 25, false);
    }
    
    // Zırhlı süperbakteri öldürüldüğünde verilen ödülü döndürür
    @Override
    public int getReward() {
        return 20;
    }
    
    // Üsse ulaştığında verdiği hasarı döndürür
    @Override
    public int getBaseDamage() {
        return 10;
    }
    
    // Düşman tipini döndürür
    @Override
    public String getEnemyType() {
        return "ZırhlıSüperbakteri";
    }
}

