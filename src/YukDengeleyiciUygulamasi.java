import java.util.Arrays;
import java.util.Random;

public class YukDengeleyiciUygulamasi {

    // Sunucuyu temsil eden sınıf
    static class Sunucu {
        int id;
        double ortalamaGecikme; // Milisaniye cinsinden beklenen yanıt süresi

        public Sunucu(int id, double ortalamaGecikme) {
            this.id = id;
            this.ortalamaGecikme = ortalamaGecikme;
        }

        // Sunucunun o anki yanıt süresini simüle eder (Gürültülü veri üretir)
        public double yanitAl(Random rastgele) {
            // Ortalama gecikmeye rastgele bir gürültü (sapma) ekliyoruz
            return ortalamaGecikme + rastgele.nextGaussian() * 5.0;
        }
    }

    public static void main(String[] args) {
        int sunucuSayisi = 5;       // Toplam sunucu (K)
        int toplamIstek = 1000;     // Simülasyon süresince gelecek istek sayısı
        double sicaklik = 2.0;      // Softmax Parametresi (Tau): Keşif ve sömürü dengesi

        Sunucu[] sunucular = new Sunucu[sunucuSayisi];
        double[] performansPuanlari = new double[sunucuSayisi]; // Algoritmanın öğrendiği puanlar (Q Değerleri)
        Random rastgele = new Random();

        // 1. Sunucuları farklı performanslarla başlatıyoruz
        for (int i = 0; i < sunucuSayisi; i++) {
            sunucular[i] = new Sunucu(i, 20.0 + i * 10.0); // Örn: Sunucu 0=20ms, Sunucu 4=60ms
            performansPuanlari[i] = 0.0; // Başlangıçta hepsini eşit sanıyoruz
        }

        System.out.println("--- Akıllı Yük Dengeleyici Simülasyonu Başlıyor ---");

        for (int adim = 1; adim <= toplamIstek; adim++) {

            // 2. Senaryo Değişimi: 500. istekten sonra ortam değişiyor (Non-stationary)
            if (adim == 500) {
                System.out.println("\n[UYARI] Sistem durumu değişti: Sunucu 0 çöktü (yavaşladı), Sunucu 4 hızlandı!");
                sunucular[0].ortalamaGecikme = 100.0; // Eskiden en hızlıydı, şimdi en yavaş
                sunucular[4].ortalamaGecikme = 10.0;  // Eskiden en yavaştı, şimdi en hızlı
            }

            // 3. Softmax Algoritması ile bir sunucu seçiyoruz
            int secilenSunucuIdx = softmaxSecimi(performansPuanlari, sicaklik, rastgele);

            // 4. Seçilen sunucudan yanıt süresini alıyoruz
            double gecikme = sunucular[secilenSunucuIdx].yanitAl(rastgele);

            // 5. Ödül Hesaplama: Gecikme ne kadar düşükse ödül o kadar yüksek (Ters orantı)
            double odul = 100.0 / (gecikme + 1);

            // 6. Öğrenme (Puan Güncelleme): Üstel Hareketli Ortalama formülü
            double ogrenmeOrani = 0.1; // Alpha
            performansPuanlari[secilenSunucuIdx] += ogrenmeOrani * (odul - performansPuanlari[secilenSunucuIdx]);

            // Her 200 istekte bir durumu ekrana yazdır
            if (adim % 200 == 0) {
                System.out.printf("İstek: %d | Seçilen Sunucu: %d | Güncel Puan Tablosu: %s%n",
                        adim, secilenSunucuIdx, Arrays.toString(performansPuanlari));
            }
        }
    }

    /**
     * Softmax Seçim Algoritması
     * Nümerik stabilite için değerlerden maksimumu çıkararak işlem yapar.
     */
    public static int softmaxSecimi(double[] puanlar, double sicaklik, Random rastgele) {
        // Nümerik stabilite: Taşma (overflow) hatasını önlemek için en büyük puanı buluyoruz
        double enYuksekPuan = Arrays.stream(puanlar).max().getAsDouble();

        double toplamOlasilik = 0.0;
        double[] geciciOlasiliklar = new double[puanlar.length];

        // Olasılıkları hesapla: e^((puan - max) / sicaklik)
        for (int i = 0; i < puanlar.length; i++) {
            geciciOlasiliklar[i] = Math.exp((puanlar[i] - enYuksekPuan) / sicaklik);
            toplamOlasilik += geciciOlasiliklar[i];
        }

        // Rastgele seçim (Rulet Tekerleği Yöntemi)
        double rastgeleEsik = rastgele.nextDouble() * toplamOlasilik;
        double kumulatifToplam = 0.0;

        for (int i = 0; i < geciciOlasiliklar.length; i++) {
            kumulatifToplam += geciciOlasiliklar[i];
            if (kumulatifToplam >= rastgeleEsik) {
                return i;
            }
        }
        return puanlar.length - 1;
    }
}