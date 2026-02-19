# Softmax Action Selection Tabanlı İstemci Taraflı Yük Dengeleyici

Bu proje, dağıtık sistemlerde performansları zamanla değişen (non-stationary) sunucular arasında yük dağıtımını optimize etmek amacıyla geliştirilmiştir. Geleneksel yöntemlerin aksine, geçmiş performans verilerinden öğrenen ve dinamik durumlara adapte olabilen bir yapay zeka yaklaşımı (Reinforcement Learning - Softmax) kullanılmıştır.

##  Proje Özeti
Sistem, K adet farklı sunucudan oluşan bir kümeye gelen istekleri yönetir. Sunucuların yanıt süreleri (latency) sabit değildir; hem gürültülüdür hem de sistem yüküne bağlı olarak zamanla değişim gösterir.

### Neden Softmax?
* **Round-Robin/Random Sorunu:** Bu algoritmalar sunucu performansındaki düşüşleri fark edemez ve yavaşlayan sunucuya iş göndermeye devam eder.
* **Softmax Çözümü:** Her sunucuya bir başarı puanı atar. Performansı yüksek olan sunucuya daha fazla istek gönderilmesini sağlar (Exploitation), ancak diğer sunucuları da performansları iyileşebilir düşüncesiyle denemeye devam eder (Exploration).

##  Teknik Detaylar

### 1. Nümerik Stabilite (Numerical Stability)
Softmax algoritması üstel ($e^x$) fonksiyonlar kullanır. Sunucu puanları büyüdüğünde Java'daki `Double` veri tipi taşma (overflow) hatası verebilir. Bu projede, her puandan maksimum değerin çıkarıldığı **"Stability Trick"** yöntemi uygulanarak sistemin çökmesi engellenmiştir.

### 2. Dinamik Ortam (Non-Stationary Environment)
Gerçek dünya senaryosunu simüle etmek için 500. istekten sonra sisteme bir performans şoku verilir:
- Başlangıçta en hızlı olan sunucu (Sunucu 0) yavaşlatılır.
- Başlangıçta en yavaş olan sunucu (Sunucu 4) hızlandırılır.
Algoritmanın bu değişimi fark edip trafiği yeni hızlı sunucuya yönlendirmesi hedeflenmiştir.

### 3. Öğrenme Mekanizması
Sunucudan gelen her yanıt bir ödül (reward) olarak işlenir. Gecikme ne kadar azsa ödül o kadar yüksek kabul edilir. Puanlar, **Artımlı Güncelleme (Incremental Update)** formülü ile güncellenir:
`Yeni_Puan = Eski_Puan + Alpha * (Ödül - Eski_Puan)`

##  Kurulum ve Çalıştırma
1. Projeyi bir Java IDE'si (IntelliJ IDEA önerilir) ile açın.
2. `YukDengeleyiciUygulamasi.java` dosyasını çalıştırın.
3. Konsol çıktısından, 500. adımdan sonra trafiğin otomatik olarak yeni performanslı sunucuya kayışını gözlemleyin.

##  Teknoloji Yığını
* **Programlama Dili:** Java
* **Geliştirme Ortamı:** IntelliJ IDEA
* **Metodoloji:** Agentic Coding (Gemini AI destekli geliştirme süreci)

---
*Bu proje, Dağıtık Sistemler dersi ödevi kapsamında "Mühendislik Yaklaşımı" ile hazırlanmıştır.*
