# Mikroskobik Dünya: Hücre Savaşı - Tower Defense Oyunu

Nesneye Yönelik Programlama (OOP) ilkelerini kullanarak geliştirilmiş bir Kule Savunma oyunu.

## Proje Özellikleri

### OOP İlkeleri
- **Kalıtım (Inheritance)**: Enemy ve Tower sınıfları için abstract base class'lar
- **Polimorfizm (Polymorphism)**: Farklı düşman ve kule türleri için aynı interface
- **Kapsülleme (Encapsulation)**: Private değişkenler ve getter/setter metodları
- **Soyutlama (Abstraction)**: Abstract metodlar ile davranış tanımlamaları

### Oyun Konsepti: Mikroskobik Dünya - Bağışıklık Sistemi
- **Düşmanlar**: Bacteria (Bakteri - Standart), ArmoredSuperbacteria (Zırhlı Süperbakteri), Virus (Virüs - Uçan)
- **Kuleler**: MacrophageTower (Makrofaj Kulesi), NeutrophilBombardment (Nötrofil Bombardımanı), AntibodyGenerator (Antikor Jeneratörü)
- **Terminoloji**: Can → Hücre Bütünlüğü (Shield Integrity), Para → Bağışıklık Parçacıkları (Energy Credits), Zırh → Zırh Değeri (Armor Rating)

### Oyun Mekaniği
- 2 dalga sistemli oyun
- 3 farklı düşman türü
- 3 farklı kule türü
- Zırh ve hasar hesaplama formülleri
- Yavaşlatma efektleri
- Alan hasarı (AOE) mekaniği

## Gereksinimler

- Java 11 veya üzeri
- JavaFX SDK (OpenJDK 11+ ile birlikte gelir veya ayrı indirilebilir)

## Kurulum ve Çalıştırma

### Maven ile (Önerilen)

```bash
# Projeyi derle
mvn clean compile

# Çalıştır
mvn javafx:run
```

### Manuel Çalıştırma

```bash
# Sınıfları derle
javac -d out --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml src/main/java/com/towerdefense/**/*.java

# Çalıştır
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp out com.towerdefense.gui.MainMenu
```

## Oyun Kontrolleri

1. **Ana Menü**: "Oyunu Başlat" butonuna tıklayarak oyunu başlatın
2. **Kule İnşa**: Sağ paneldeki kule butonlarına tıklayın, sonra haritada uygun bir yere tıklayın
3. **Oyun Akışı**: Düşmanlar otomatik olarak yol boyunca ilerler, kuleler otomatik olarak hedef alır ve saldırır

## Proje Yapısı

```
src/main/java/com/towerdefense/
├── model/          # Oyun varlıkları (Düşmanlar, Kuleler)
├── engine/         # Oyun motoru ve simülasyon mantığı
├── gui/            # JavaFX GUI bileşenleri
└── util/           # Yardımcı sınıflar (Logger, PathPoint)
```

## Simülasyon Günlüğü

Oyun sırasında tüm olaylar `savunma_gunlugu.txt` dosyasına kaydedilir:
- Oyun başlangıcı
- Kule inşaları
- Dalga başlangıçları
- Düşman girişleri
- Kule saldırıları ve hasar hesaplamaları
- Düşman ölümleri ve ödüller
- Oyun sonu durumu

## Geliştirici Notları

- Oyun motoru ve GUI ayrı modüller olarak tasarlanmıştır
- Tüm oyun mantığı GameEngine sınıfında merkezileştirilmiştir
- GUI sadece görselleştirme ve kullanıcı etkileşimi için kullanılır






