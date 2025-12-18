package com.towerdefense.engine;

import com.towerdefense.gui.ProjectileEffect;
import com.towerdefense.model.*;
import com.towerdefense.util.Logger;
import com.towerdefense.util.PathPoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Simülasyon mantığını yöneten ana oyun motoru
 */
public class GameEngine {
    private int shieldIntegrity; // oyuncu canı
    private int energyCredits; // oyuncu parası
    private int currentWave;
    private int totalWaves = 2;
    private boolean gameOver;
    private boolean gameWon;
    
    private List<Enemy> enemies;
    private List<Tower> towers;
    private List<PathPoint> pathPoints;
    private List<ProjectileEffect> projectileEffects;
    private double baseX, baseY;
    
    private double gameTime;
    private Random random;
    
    // Dalga yönetimi
    private boolean waveInProgress;
    private int enemiesSpawnedInWave;
    private int totalEnemiesInWave;
    private double lastEnemySpawnTime;
    private double enemySpawnInterval = 1000; // Düşmanlar arası 1 saniye
    
    // Oyun motorunu başlatır ve başlangıç değerlerini ayarlar
    public GameEngine() {
        this.shieldIntegrity = 100;
        this.energyCredits = 200;
        this.currentWave = 0;
        this.gameOver = false;
        this.gameWon = false;
        this.enemies = new ArrayList<>();
        this.towers = new ArrayList<>();
        this.pathPoints = new ArrayList<>();
        this.projectileEffects = new ArrayList<>();
        this.random = new Random();
        this.waveInProgress = false;
        this.gameTime = 0;
        
        // Yolu başlat
        initializePath();
        
        // Üs konumu (yolun sonu)
        baseX = pathPoints.get(pathPoints.size() - 1).x;
        baseY = pathPoints.get(pathPoints.size() - 1).y;
        
        Logger.log("Simülasyon Başladı. Senaryo: 'Mikroskobik Dünya: Hücre Savaşı'. Başlangıç Hücre Bütünlüğü: 100, Bağışıklık Parçacıkları: 200.");
    }
    
    // Düşman yolunu başlatır
    private void initializePath() {
        // Biraz kısaltılmış yol - sol üstten başlar, ekrandan geçer, dikey merkeze yakın biter
        // Canvas 900x550
        pathPoints.add(new PathPoint(100, 50));    // Başlangıç (sol üst)
        pathPoints.add(new PathPoint(100, 150));
        pathPoints.add(new PathPoint(250, 150));
        pathPoints.add(new PathPoint(400, 150));
        pathPoints.add(new PathPoint(400, 260));
        pathPoints.add(new PathPoint(450, 360));   // Üs konumu (merkeze yakın)
    }
    
    // Oyun durumunu günceller (düşmanlar, kuleler, efektler)
    public void update(double deltaTime) {
        if (gameOver) return;
        
        gameTime += deltaTime;
        
        // Yavaşlatma efektlerini güncelle
        for (Enemy enemy : enemies) {
            enemy.updateSlow(gameTime);
        }
        
        // Oyun başladığında ilk dalgayı hemen başlat
        if (currentWave == 0 && !waveInProgress) {
            startNextWave();
        }
        
        // Gerekirse yeni dalga başlat (sadece önceki dalga tamamlandıysa ve tüm dalgalar bitmediyse)
        if (!waveInProgress && enemies.isEmpty() && currentWave < totalWaves) {
            startNextWave();
        }
        
        // Mevcut dalgada düşman üret
        if (waveInProgress && enemiesSpawnedInWave < totalEnemiesInWave) {
            if (gameTime - lastEnemySpawnTime >= enemySpawnInterval) {
                spawnNextEnemyInWave();
                lastEnemySpawnTime = gameTime;
            }
        }
        
        // Düşman konumlarını güncelle
        updateEnemyPositions(deltaTime);
        
        // Kule hedefleme ve ateş etme
        updateTowers(deltaTime);
        
        // Mermi efektlerini güncelle
        updateProjectileEffects(deltaTime);
        
        // Üsse ulaşan düşmanları kontrol et
        checkEnemiesReachingBase();
        
        // Ölü düşmanları kaldır
        removeDeadEnemies();
        
        // Kazanma/kaybetme koşullarını kontrol et
        checkGameConditions();
    }
    
    // Sonraki dalgayı başlatır
    private void startNextWave() {
        currentWave++;
        waveInProgress = true;
        enemiesSpawnedInWave = 0;
        lastEnemySpawnTime = gameTime;
        
        if (currentWave == 1) {
            // Dalga 1: 2 Bakteri, 1 Zırhlı Süperbakteri, 1 Virüs
            totalEnemiesInWave = 4;
            Logger.log("Dalga 1 Başladı. (Tip: Bakteri, Sayı: 2; Tip: ZırhlıSüperbakteri, Sayı: 1; Tip: Virüs, Sayı: 1)");
        } else if (currentWave == 2) {
            // Dalga 2: 5-10 düşman, her türden en az 1
            totalEnemiesInWave = 5 + random.nextInt(6); // 5 ile 10 arası
            Logger.log("Dalga 2 Başladı. (Toplam Düşman: " + totalEnemiesInWave + ", her türden en az 1)");
        }
    }
    
    // Dalgadaki sonraki düşmanı üretir
    private void spawnNextEnemyInWave() {
        Enemy enemy = null;
        String enemyId;
        
        if (currentWave == 1) {
            // Dalga 1: belirli sıra - 2 Bakteri, 1 Zırhlı Süperbakteri, 1 Virüs
            if (enemiesSpawnedInWave < 2) {
                enemyId = "Bakteri-ID" + String.format("%03d", 100 + enemiesSpawnedInWave);
                enemy = new Bacteria(enemyId);
            } else if (enemiesSpawnedInWave == 2) {
                enemyId = "ZırhlıSüperbakteri-ID" + String.format("%03d", 100 + enemiesSpawnedInWave);
                enemy = new ArmoredSuperbacteria(enemyId);
            } else {
                enemyId = "Virüs-ID" + String.format("%03d", 100 + enemiesSpawnedInWave);
                enemy = new Virus(enemyId);
            }
        } else {
            // Dalga 2: her türden en az 1, sonra rastgele
            int idNum = 200 + enemiesSpawnedInWave;
            if (enemiesSpawnedInWave < 3) {
                // İlk 3'ü her türden biri olmalı
                if (enemiesSpawnedInWave == 0) {
                    enemyId = "Bakteri-ID" + String.format("%03d", idNum);
                    enemy = new Bacteria(enemyId);
                } else if (enemiesSpawnedInWave == 1) {
                    enemyId = "ZırhlıSüperbakteri-ID" + String.format("%03d", idNum);
                    enemy = new ArmoredSuperbacteria(enemyId);
                } else {
                    enemyId = "Virüs-ID" + String.format("%03d", idNum);
                    enemy = new Virus(enemyId);
                }
            } else {
                // Kalan düşmanlar için rastgele tip
                int type = random.nextInt(3);
                if (type == 0) {
                    enemyId = "Bakteri-ID" + String.format("%03d", idNum);
                    enemy = new Bacteria(enemyId);
                } else if (type == 1) {
                    enemyId = "ZırhlıSüperbakteri-ID" + String.format("%03d", idNum);
                    enemy = new ArmoredSuperbacteria(enemyId);
                } else {
                    enemyId = "Virüs-ID" + String.format("%03d", idNum);
                    enemy = new Virus(enemyId);
                }
            }
        }
        
        // Başlangıç konumunu ayarla
        enemy.setX(pathPoints.get(0).x);
        enemy.setY(pathPoints.get(0).y);
        enemy.setPathProgress(0.0);
        
        enemies.add(enemy);
        enemiesSpawnedInWave++;
        
        String armorInfo = enemy.getArmorRating() > 0 ? 
            String.format(" (Can: %.0f/%.0f, Zırh: %.0f)", 
                enemy.getShieldIntegrity(), enemy.getMaxShieldIntegrity(), enemy.getArmorRating()) :
            String.format(" (Can: %.0f/%.0f)", 
                enemy.getShieldIntegrity(), enemy.getMaxShieldIntegrity());
        
        Logger.log("Düşman '" + enemyId + "'" + armorInfo + " haritaya girdi.");
    }
    
    // Düşman konumlarını günceller
    private void updateEnemyPositions(double deltaTime) {
        double totalPathLength = calculateTotalPathLength();
        for (Enemy enemy : enemies) {
            if (enemy.isAlive() && !enemy.hasReachedBase()) {
                enemy.move(deltaTime, totalPathLength);
                
                // Yol ilerlemesine göre konumu güncelle
                updateEnemyPositionOnPath(enemy);
            }
        }
    }
    
    // Düşmanın yol üzerindeki konumunu günceller
    private void updateEnemyPositionOnPath(Enemy enemy) {
        double progress = enemy.getPathProgress();
        int segmentCount = pathPoints.size() - 1;
        
        if (segmentCount <= 0) return;
        
        double totalPathLength = calculateTotalPathLength();
        double currentDistance = progress * totalPathLength;
        
        // Düşmanın hangi segmentte olduğunu bul
        double accumulatedDistance = 0;
        for (int i = 0; i < segmentCount; i++) {
            PathPoint p1 = pathPoints.get(i);
            PathPoint p2 = pathPoints.get(i + 1);
            double segmentLength = Math.sqrt(
                (p2.x - p1.x) * (p2.x - p1.x) + (p2.y - p1.y) * (p2.y - p1.y)
            );
            
            if (accumulatedDistance + segmentLength >= currentDistance) {
                // Düşman bu segmentte
                double localProgress = (currentDistance - accumulatedDistance) / segmentLength;
                enemy.setX(p1.x + (p2.x - p1.x) * localProgress);
                enemy.setY(p1.y + (p2.y - p1.y) * localProgress);
                return;
            }
            
            accumulatedDistance += segmentLength;
        }
        
        // Düşman sona ulaştı
        PathPoint lastPoint = pathPoints.get(pathPoints.size() - 1);
        enemy.setX(lastPoint.x);
        enemy.setY(lastPoint.y);
    }
    
    // Toplam yol uzunluğunu hesaplar
    private double calculateTotalPathLength() {
        double totalLength = 0;
        for (int i = 0; i < pathPoints.size() - 1; i++) {
            PathPoint p1 = pathPoints.get(i);
            PathPoint p2 = pathPoints.get(i + 1);
            totalLength += Math.sqrt(
                (p2.x - p1.x) * (p2.x - p1.x) + (p2.y - p1.y) * (p2.y - p1.y)
            );
        }
        return totalLength;
    }
    
    // Kuleleri günceller (hedefleme, ateş etme)
    private void updateTowers(double deltaTime) {
        for (Tower tower : towers) {
            if (tower.canFire(gameTime)) {
                Enemy target = tower.selectTarget(enemies, baseX, baseY);
                
                if (target != null) {
                    tower.fire(gameTime);
                    double damage = tower.calculateDamage(target);
                    target.takeDamage(damage);
                    tower.applyEffect(target, gameTime);
                    
                    // Görsel efekt oluştur
                    createProjectileEffect(tower, target);
                    
                    // Kule saldırısını logla
                    logTowerAttack(tower, target, damage);
                    
                    // Neutrophil Bombardment için alan hasarı işle
                    if (tower instanceof NeutrophilBombardment) {
                        NeutrophilBombardment neutrophil = (NeutrophilBombardment) tower;
                        List<Enemy> aoeEnemies = neutrophil.getAOEEnemies(target, enemies);
                        for (Enemy aoeEnemy : aoeEnemies) {
                            double aoeDamage = neutrophil.calculateDamage(aoeEnemy);
                            aoeEnemy.takeDamage(aoeDamage);
                            Logger.log("  — Yakındaki '" + aoeEnemy.getEnemyId() + "' Net Hasar " + 
                                String.format("%.0f", aoeDamage) + ".");
                        }
                    }
                }
            }
        }
    }
    
    // Mermi efektini oluşturur
    private void createProjectileEffect(Tower tower, Enemy target) {
        double startX = tower.getX();
        double startY = tower.getY();
        double endX = target.getX();
        double endY = target.getY();
        
        ProjectileEffect.EffectType effectType;
        double lifetime;
        
        if (tower instanceof MacrophageTower) {
            effectType = ProjectileEffect.EffectType.PHAGOCYTOSIS_BEAM;
            lifetime = 200; // 200ms lazer ışını
        } else if (tower instanceof NeutrophilBombardment) {
            effectType = ProjectileEffect.EffectType.ENZYMATIC_GRENADE;
            lifetime = 400; // 400ms mermi seyahat süresi
        } else if (tower instanceof AntibodyGenerator) {
            effectType = ProjectileEffect.EffectType.ANTIBODY_BINDING;
            lifetime = 250; // 250ms iyon ışını
        } else {
            effectType = ProjectileEffect.EffectType.PHAGOCYTOSIS_BEAM;
            lifetime = 200;
        }
        
        projectileEffects.add(new ProjectileEffect(effectType, startX, startY, endX, endY, lifetime));
    }
    
    // Mermi efektlerini günceller
    private void updateProjectileEffects(double deltaTime) {
        List<ProjectileEffect> toRemove = new ArrayList<>();
        for (ProjectileEffect effect : projectileEffects) {
            if (!effect.update(deltaTime)) {
                toRemove.add(effect);
            }
        }
        projectileEffects.removeAll(toRemove);
    }
    
    // Kule saldırısını loglar
    private void logTowerAttack(Tower tower, Enemy target, double damage) {
        if (tower instanceof MacrophageTower) {
            String damageInfo = "";
            if (target instanceof ArmoredSuperbacteria) {
                damageInfo = "Taban 20 → Zırhlı cezası %50 → 10; ";
            } else {
                damageInfo = "Taban 20 → ";
            }
            damageInfo += "Zırh formülü ile Net Hasar " + String.format("%.0f", damage) + ".";
            Logger.log("Kule '" + tower.getTowerId() + "', '" + target.getEnemyId() + 
                "'i hedefledi (öncelik: hücre merkezine en yakın).");
            Logger.log("Makrofaj atışı: " + damageInfo + " Kalan Can: " + 
                String.format("%.0f/%.0f", target.getShieldIntegrity(), target.getMaxShieldIntegrity()) + ".");
        } else if (tower instanceof AntibodyGenerator) {
            Logger.log("Kule '" + tower.getTowerId() + "', '" + target.getEnemyId() + 
                "'i hedefledi; Net Hasar " + String.format("%.0f", damage) + 
                ", Protein bağlanması ile yavaşlatma %50 (3 sn) uygulandı. Kalan Can: " + 
                String.format("%.0f/%.0f", target.getShieldIntegrity(), target.getMaxShieldIntegrity()) + ".");
        } else if (tower instanceof NeutrophilBombardment) {
            Logger.log("Kule '" + tower.getTowerId() + "', '" + target.getEnemyId() + 
                "'i hedefledi (öncelik: hücre merkezine en yakın).");
            Logger.log("Kule '" + tower.getTowerId() + "' ateş etti (virüsleri hedefleyemez). Enzim salınımı alan vuruşu: merkez " + 
                target.getEnemyId() + ".");
            double armor = target.getArmorRating();
            String armorInfo = armor > 0 ? " (30 taban → zırhla %" + String.format("%.0f", (armor / (armor + 100.0)) * 100) + ")." : ".";
            Logger.log("  — '" + target.getEnemyId() + "' Net Hasar " + String.format("%.0f", damage) + armorInfo + " Kalan Can: " + 
                String.format("%.0f/%.0f", target.getShieldIntegrity(), target.getMaxShieldIntegrity()) + ".");
        }
    }
    
    // Üsse ulaşan düşmanları kontrol eder ve hasar verir
    private void checkEnemiesReachingBase() {
        List<Enemy> reachedBase = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (enemy.hasReachedBase() && enemy.isAlive()) {
                reachedBase.add(enemy);
                shieldIntegrity -= enemy.getBaseDamage();
                if (shieldIntegrity < 0) {
                    shieldIntegrity = 0;
                }
                Logger.log("'" + enemy.getEnemyId() + "' hücre merkezine ulaştı. Hücre Bütünlüğü: " + 
                    shieldIntegrity + " (-" + enemy.getBaseDamage() + ").");
                
                // Can azaldıktan hemen sonra oyun kaybını kontrol et
                if (shieldIntegrity <= 0) {
                    gameOver = true;
                    gameWon = false;
                    Logger.log("SON: Hücre Bütünlüğü 0'a düştü. OYUN KAYBEDİLDİ!");
                    return; // Diğer düşmanları işlemeyi durdur
                }
            }
        }
        enemies.removeAll(reachedBase);
    }
    
    // Ölü düşmanları kaldırır ve ödül verir
    private void removeDeadEnemies() {
        List<Enemy> deadEnemies = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive()) {
                deadEnemies.add(enemy);
                energyCredits += enemy.getReward();
                Logger.log("'" + enemy.getEnemyId() + "' öldü. Ödül +" + enemy.getReward() + 
                    ". Toplam Bağışıklık Parçacığı: " + energyCredits + ".");
            }
        }
        enemies.removeAll(deadEnemies);
    }
    
    // Oyun kazanma/kaybetme koşullarını kontrol eder
    private void checkGameConditions() {
        // Önce oyun kaybını kontrol et
        if (shieldIntegrity <= 0) {
            gameOver = true;
            gameWon = false;
            Logger.log("SON: Hücre Bütünlüğü 0'a düştü. OYUN KAYBEDİLDİ!");
            return;
        }
        
        // Dalganın tamamlanıp tamamlanmadığını kontrol et (tüm düşmanlar üretildi ve haritadaki tümü halledildi)
        if (waveInProgress && enemiesSpawnedInWave >= totalEnemiesInWave && enemies.isEmpty()) {
            waveInProgress = false;
            Logger.log("Dalga " + currentWave + " tamamlandı.");
            
            // Bu son dalgaysa, oyun kazanımını hemen kontrol et
            if (currentWave == totalWaves && shieldIntegrity > 0) {
                gameOver = true;
                gameWon = true;
                Logger.log("SON: Tüm dalgalar temizlendi. OYUN KAZANILDI! (Kalan Hücre Bütünlüğü: " + 
                    shieldIntegrity + ", Toplam Bağışıklık Parçacığı: " + energyCredits + ")");
                return;
            }
        }
        
        // Oyun kazanımını kontrol et: Dokümana göre:
        // "Tüm dalgalar biter ve haritada düşman kalmazsa simülasyon durur (KAZANDINIZ)"
        // Yani gerekli: tüm dalgalar tamamlandı, tüm düşmanlar üretildi, haritada düşman kalmadı ve oyuncu hala hayatta
        if (currentWave == totalWaves && 
            enemiesSpawnedInWave >= totalEnemiesInWave && 
            enemies.isEmpty() && 
            !waveInProgress &&
            shieldIntegrity > 0) {
            gameOver = true;
            gameWon = true;
            Logger.log("SON: Tüm dalgalar temizlendi. OYUN KAZANILDI! (Kalan Hücre Bütünlüğü: " + 
                shieldIntegrity + ", Toplam Bağışıklık Parçacığı: " + energyCredits + ")");
        }
    }
    
    // Belirtilen konuma kule inşa eder
    public boolean buildTower(String towerType, double x, double y) {
        Tower tower = null;
        String towerId = null;
        int cost = 0;
        
        if (towerType.equals("MacrophageTower")) {
            cost = 50;
            if (energyCredits >= cost) {
                towerId = "MakrofajKulesi-ID" + String.format("%03d", towers.size() + 1);
                tower = new MacrophageTower(towerId, x, y);
            }
        } else if (towerType.equals("NeutrophilBombardment")) {
            cost = 75;
            if (energyCredits >= cost) {
                towerId = "NötrofilBombardımanı-ID" + String.format("%03d", towers.size() + 1);
                tower = new NeutrophilBombardment(towerId, x, y);
            }
        } else if (towerType.equals("AntibodyGenerator")) {
            cost = 70;
            if (energyCredits >= cost) {
                towerId = "AntikorJeneratörü-ID" + String.format("%03d", towers.size() + 1);
                tower = new AntibodyGenerator(towerId, x, y);
            }
        }
        
        if (tower != null && energyCredits >= cost) {
            // Konumun geçerli olup olmadığını kontrol et (yolda değil, diğer kulelere çok yakın değil)
            if (isValidTowerPosition(x, y)) {
                towers.add(tower);
                energyCredits -= cost;
                Logger.log("Kullanıcı, (" + (int)x + ", " + (int)y + ") konumuna '" + 
                    towerId + "' inşa etti. Kalan Bağışıklık Parçacığı: " + energyCredits + ".");
                return true;
            }
        }
        
        return false;
    }
    
    // Kule konumunun geçerli olup olmadığını kontrol eder
    private boolean isValidTowerPosition(double x, double y) {
        // Yola çok yakın olup olmadığını kontrol et (azaltılmış mesafe - daha yakın yerleşime izin ver)
        for (PathPoint point : pathPoints) {
            double dist = Math.sqrt((x - point.x) * (x - point.x) + (y - point.y) * (y - point.y));
            if (dist < 20) { // 30'dan 20'ye düşürüldü
                return false;
            }
        }
        
        // Üsse çok yakın olup olmadığını kontrol et
        double distToBase = Math.sqrt((x - baseX) * (x - baseX) + (y - baseY) * (y - baseY));
        if (distToBase < 35) { // Üssü korumak için
            return false;
        }
        
        // Diğer kulelere çok yakın olup olmadığını kontrol et (azaltılmış mesafe - daha yakın yerleşime izin ver)
        for (Tower tower : towers) {
            double dist = Math.sqrt((x - tower.getX()) * (x - tower.getX()) + 
                (y - tower.getY()) * (y - tower.getY()));
            if (dist < 25) { // 40'tan 25'e düşürüldü
                return false;
            }
        }
        
        return true;
    }
    
    // Getter metodları - oyun durumu bilgilerini döndürür
    public int getShieldIntegrity() { return shieldIntegrity; }
    public int getEnergyCredits() { return energyCredits; }
    public int getCurrentWave() { return currentWave; }
    public boolean isGameOver() { return gameOver; }
    public boolean isGameWon() { return gameWon; }
    public List<Enemy> getEnemies() { return enemies; }
    public List<Tower> getTowers() { return towers; }
    public List<PathPoint> getPathPoints() { return pathPoints; }
    public List<ProjectileEffect> getProjectileEffects() { return projectileEffects; }
    public double getBaseX() { return baseX; }
    public double getBaseY() { return baseY; }
    public double getGameTime() { return gameTime; }
}

